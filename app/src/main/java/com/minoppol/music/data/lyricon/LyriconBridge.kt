package com.minoppol.music.data.lyricon

import android.content.Context
import android.media.session.PlaybackState
import android.os.SystemClock
import com.minoppol.music.R
import io.github.proify.lyricon.lyric.model.Song
import io.github.proify.lyricon.provider.ConnectionListener
import io.github.proify.lyricon.provider.LyriconFactory
import io.github.proify.lyricon.provider.LyriconProvider
import io.github.proify.lyricon.provider.ProviderLogo
import io.github.proify.lyricon.provider.ProviderMetadata
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import timber.log.Timber

/**
 * Native Lyricon (词幕) provider bridge running inside PixelPlayerOLX.
 *
 * - providerPackageName / playerPackageName are both this app's package name: the app declares
 *   the `lyricon_module` metadata in its own manifest and also owns the active MediaSession.
 * - All provider calls are serialized on one worker thread.
 * - Boolean `setPlaybackState(playing)` puts Lyricon into manual position mode, where the
 *   position is read directly from shared memory. We therefore write `setPosition` at ~20 Hz
 *   while playing so word-level highlighting stays smooth.
 */
class LyriconBridge(private val appContext: Context) {
    private companion object {
        const val TAG = "LyriconBridge"
        const val HEALTH_INTERVAL_MS = 3_000L
        const val RECONNECT_THROTTLE_MS = 10_000L
        const val SEEK_THRESHOLD_MS = 1_500L
        const val PROVIDER_NAME = "PixelPlayerOLX"
        const val PROVIDER_AUTHOR = "Ckey"
        const val PROVIDER_DESCRIPTION = "PixelPlayerOLX 词幕状态栏歌词支持"
    }

    private val worker: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "lyricon-bridge").apply { isDaemon = true }
    }

    @Volatile
    private var enabled = false

    @Volatile
    private var connected = false

    private var provider: LyriconProvider? = null

    // Worker-confined state.
    private var currentSong: Song? = null
    private var lastSignature: String? = null
    private var lastPlaying: Boolean? = null
    private var lastSentPosition: Long = -1L
    private var lastRegisterAttemptAt = 0L
    private var healthFuture: ScheduledFuture<*>? = null

    // Playback snapshot used for extrapolating position between events.
    @Volatile
    private var hasPlayback = false

    @Volatile
    private var playing = false

    @Volatile
    private var basePositionMs = 0L

    @Volatile
    private var baseAtElapsed = 0L

    @Volatile
    private var speed = 1f

    fun setEnabled(shouldEnable: Boolean) {
        if (enabled == shouldEnable) return
        enabled = shouldEnable
        if (shouldEnable) {
            post {
                startOnWorker()
            }
        } else {
            post {
                stopOnWorker()
            }
        }
    }

    /** Publishes a structured song (with lyrics) to Lyricon. */
    fun setSong(song: Song?) {
        if (song == null) {
            clear()
            return
        }
        post { applySong(song) }
    }

    /**
     * Updates title/artist/duration only when the app exposes metadata without lyrics yet.
     * Never overwrites a real lyric song for the same title.
     */
    fun updateSongInfo(name: String, artist: String, durationMs: Long) {
        val title = name.trim()
        if (title.isEmpty()) return
        val cleanArtist = artist.trim()
        post {
            val existing = currentSong
            if (existing != null) {
                if (existing.name == title && existing.artist.orEmpty() == cleanArtist) return@post
                if (existing.name == title && !existing.lyrics.isNullOrEmpty()) return@post
            }
            val id = "$title|$cleanArtist|$durationMs".hashCode().toString()
            applySong(
                Song(
                    id = id,
                    name = title,
                    artist = cleanArtist,
                    duration = durationMs.coerceAtLeast(0L),
                ),
            )
        }
    }

    /** Reports a playback snapshot (state, position, speed). */
    fun setPlayback(isPlaying: Boolean, positionMs: Long, playbackSpeed: Float = 1f) {
        val pos = positionMs.coerceAtLeast(0L)
        val spd = if (playbackSpeed > 0f) playbackSpeed else 1f
        val now = SystemClock.elapsedRealtime()
        playing = isPlaying
        basePositionMs = pos
        baseAtElapsed = now
        speed = spd
        hasPlayback = true
        post {
            publishPlayback(
                isPlaying = isPlaying,
                positionMs = pos,
                playbackSpeed = spd,
                forceSeek = false,
            )
        }
    }

    /** Reports a position jump (seek, drag, song change). */
    fun setPosition(positionMs: Long) {
        val pos = positionMs.coerceAtLeast(0L)
        val now = SystemClock.elapsedRealtime()
        basePositionMs = pos
        baseAtElapsed = now
        hasPlayback = true
        val currentPlaying = playing
        val currentSpeed = speed
        post {
            publishPlayback(
                isPlaying = currentPlaying,
                positionMs = pos,
                playbackSpeed = currentSpeed,
                forceSeek = true,
            )
        }
    }

    /** Clears the current song / stops playback in Lyricon. */
    fun clear() {
        post {
            clearState()
            val p = provider?.player
            runCatching { p?.setPlaybackState(false) }
            runCatching { p?.setSong(null) }
            runCatching { p?.setPosition(0L) }
        }
    }

    /** Permanently releases the provider and worker thread (called from service onDestroy). */
    fun release() {
        enabled = false
        post {
            stopOnWorker()
            worker.shutdownNow()
        }
    }

    private fun startOnWorker() {
        if (!enabled) return
        ensureProvider()
        if (healthFuture == null) {
            healthFuture = worker.scheduleWithFixedDelay(
                { runCatching { healthCheck() } },
                HEALTH_INTERVAL_MS,
                HEALTH_INTERVAL_MS,
                TimeUnit.MILLISECONDS,
            )
        }
    }

    private fun stopOnWorker() {
        healthFuture?.cancel(false)
        healthFuture = null
        provider?.let { p ->
            runCatching { p.player.setPlaybackState(false) }
            runCatching { p.player.setSong(null) }
            runCatching { p.player.setPosition(0L) }
            runCatching { p.unregister() }
            runCatching { p.destroy() }
        }
        provider = null
        connected = false
        clearState()
    }

    private fun post(block: () -> Unit) {
        if (worker.isShutdown) return
        runCatching {
            worker.execute {
                try {
                    block()
                } catch (t: Throwable) {
                    Timber.tag(TAG).w(t, "bridge task failed")
                }
            }
        }
    }

    private fun ensureProvider() {
        if (provider != null) return
        val logo = runCatching {
            appContext.resources.openRawResource(R.raw.lyricon_logo)
                .bufferedReader()
                .use { it.readText() }
                .let { ProviderLogo.fromSvg(it) }
        }.getOrNull()
        val metadata = ProviderMetadata(
            mapOf(
                "name" to PROVIDER_NAME,
                "author" to PROVIDER_AUTHOR,
                "description" to PROVIDER_DESCRIPTION,
            ),
        )
        val created = runCatching {
            LyriconFactory.createProvider(
                context = appContext,
                providerPackageName = appContext.packageName,
                playerPackageName = appContext.packageName,
                logo = logo,
                metadata = metadata,
            )
        }.onFailure {
            Timber.tag(TAG).w(it, "createProvider failed")
        }.getOrNull() ?: return
        created.autoSync = true
        created.service.addConnectionListener(object : ConnectionListener {
            override fun onConnected(provider: LyriconProvider) {
                connected = true
                Timber.tag(TAG).i("Lyricon connected")
                post { replayState() }
            }

            override fun onReconnected(provider: LyriconProvider) {
                connected = true
                Timber.tag(TAG).i("Lyricon reconnected")
                post { replayState() }
            }

            override fun onDisconnected(provider: LyriconProvider) {
                connected = false
                Timber.tag(TAG).i("Lyricon disconnected")
            }

            override fun onConnectTimeout(provider: LyriconProvider) {
                connected = false
                Timber.tag(TAG).w("Lyricon connect timeout")
            }
        })
        provider = created
        lastRegisterAttemptAt = SystemClock.elapsedRealtime()
        val ok = runCatching { created.register() }.getOrDefault(false)
        Timber.tag(TAG).i("Lyricon register = %s", ok)
    }

    private fun healthCheck() {
        if (!enabled) return
        if (provider == null) {
            ensureProvider()
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (!connected && now - lastRegisterAttemptAt >= RECONNECT_THROTTLE_MS) {
            lastRegisterAttemptAt = now
            val ok = runCatching { provider?.register() }.getOrDefault(false)
            Timber.tag(TAG).d("Lyricon reconnect register = %s", ok)
        }
    }

    private fun replayState() {
        val p = provider ?: return
        runCatching { p.player.setDisplayTranslation(true) }
        runCatching { p.player.setDisplayRoma(true) }
        val song = currentSong
        if (song == null) {
            runCatching { p.player.setPlaybackState(false) }
            return
        }
        runCatching { p.player.setSong(song) }
        val now = SystemClock.elapsedRealtime()
        val pos = currentPositionMs(now)
        val currentPlaying = playing
        val currentSpeed = speed
        runCatching {
            p.player.setPlaybackState(
                buildPlaybackState(currentPlaying, pos, currentSpeed)
            )
        }
        runCatching { p.player.seekTo(pos) }
        lastSentPosition = pos
        lastPlaying = currentPlaying
    }

    private fun applySong(song: Song) {
        if (!enabled) return
        val signature = signatureOf(song)
        if (signature == lastSignature) return
        lastSignature = signature
        currentSong = song
        val p = provider?.player
        runCatching {
            p?.setDisplayTranslation(true)
            p?.setDisplayRoma(true)
            p?.setSong(song)
        }
        lastPlaying = null
        lastSentPosition = -1L
        if (hasPlayback) {
            val now = SystemClock.elapsedRealtime()
            val pos = currentPositionMs(now)
            val currentPlaying = playing
            val currentSpeed = speed
            runCatching {
                p?.setPlaybackState(
                    buildPlaybackState(currentPlaying, pos, currentSpeed)
                )
            }
            runCatching { p?.seekTo(pos) }
            lastPlaying = currentPlaying
            lastSentPosition = pos
        }
    }

    /**
     * Pushes a state-driven PlaybackState snapshot. Lyricon interpolates the position from
     * (position, lastPositionUpdateTime, speed) on its own ~41ms ticker, so lyrics stay smooth
     * without relying on frequent shared-memory writes.
     */
    private fun publishPlayback(
        isPlaying: Boolean,
        positionMs: Long,
        playbackSpeed: Float,
        forceSeek: Boolean,
    ) {
        if (!enabled) return
        val p = provider?.player ?: return
        val pos = positionMs.coerceAtLeast(0L)
        runCatching {
            p.setPlaybackState(
                buildPlaybackState(isPlaying, pos, playbackSpeed)
            )
        }
        val last = lastSentPosition
        val delta = if (last >= 0L) abs(pos - last) else Long.MAX_VALUE
        if (forceSeek || delta > SEEK_THRESHOLD_MS) {
            runCatching { p.seekTo(pos) }
        }
        lastSentPosition = pos
        lastPlaying = isPlaying
    }

    private fun buildPlaybackState(
        isPlaying: Boolean,
        positionMs: Long,
        playbackSpeed: Float,
    ): PlaybackState {
        val safeSpeed = if (playbackSpeed > 0f) playbackSpeed else 1f
        // Builder.setState stamps lastPositionUpdateTime with elapsedRealtime().
        return PlaybackState.Builder()
            .setState(
                if (isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                positionMs.coerceAtLeast(0L),
                safeSpeed,
            )
            .build()
    }

    private fun currentPositionMs(nowElapsed: Long = SystemClock.elapsedRealtime()): Long {
        if (!hasPlayback) return 0L
        if (!playing) return basePositionMs.coerceAtLeast(0L)
        val elapsed = (nowElapsed - baseAtElapsed).coerceAtLeast(0L)
        return (basePositionMs + (elapsed * speed).toLong()).coerceAtLeast(0L)
    }

    private fun clearState() {
        currentSong = null
        lastSignature = null
        lastPlaying = null
        lastSentPosition = -1L
        hasPlayback = false
        playing = false
        basePositionMs = 0L
        baseAtElapsed = 0L
        speed = 1f
    }

    private fun signatureOf(song: Song?): String {
        if (song == null) return ""
        val sb = StringBuilder(256)
        sb.append(song.id).append('\u0001')
            .append(song.name).append('\u0001')
            .append(song.artist).append('\u0001')
            .append(song.duration).append('\u0001')
            .append(song.lyrics?.size ?: 0)
        song.lyrics?.forEach { line ->
            sb.append('\u0002')
                .append(line.begin).append(',')
                .append(line.end).append(',')
                .append(line.text).append(',')
                .append(line.translation).append(',')
                .append(line.roma).append(',')
                .append(line.words?.size ?: 0)
            line.words?.forEach { word ->
                sb.append('\u0003')
                    .append(word.begin).append(',')
                    .append(word.end).append(',')
                    .append(word.text)
            }
        }
        return sb.toString()
    }
}
