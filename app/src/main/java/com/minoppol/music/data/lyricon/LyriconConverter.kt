package com.minoppol.music.data.lyricon

import com.minoppol.music.data.model.SyncedLine
import com.minoppol.music.data.model.SyncedWord
import io.github.proify.lyricon.lyric.model.LyricWord
import io.github.proify.lyricon.lyric.model.RichLyricLine
import io.github.proify.lyricon.lyric.model.Song

/**
 * Converts PixelPlayerOLX synced lyrics into Lyricon (词幕) provider models.
 *
 * Times are in milliseconds. Lyricon discards lines whose `end <= begin` or whose text is blank,
 * so every emitted line and word is normalized to a valid non-empty range.
 */
object LyriconConverter {
    private const val DEFAULT_LINE_MS = 10_000L

    fun toSong(
        id: String,
        title: String,
        artist: String,
        durationMs: Long,
        lines: List<SyncedLine>,
    ): Song {
        val sorted = lines
            .filter { it.line.isNotBlank() }
            .sortedBy { it.time }

        val out = ArrayList<RichLyricLine>(sorted.size)
        for (index in sorted.indices) {
            val current = sorted[index]
            val begin = current.time.toLong().coerceAtLeast(0L)
            // Use the next strictly later line as the end. Lyrics with duplicate timestamps
            // (e.g. repeated/translated lines at the same ms) must not stretch a line to the
            // end of the track, which made line switches appear stuck/slow.
            val nextBegin = sorted
                .asSequence()
                .drop(index + 1)
                .map { it.time.toLong() }
                .firstOrNull { it > begin }
            val fallbackEnd = if (durationMs > begin) durationMs else begin + DEFAULT_LINE_MS
            var end = nextBegin ?: fallbackEnd
            if (end <= begin) end = begin + 1L

            val words = convertWords(current.words, begin, end)
            out += RichLyricLine(
                begin = begin,
                end = end,
                text = current.line,
                words = words,
                translation = current.translation
                    ?.takeIf { it.isNotBlank() && it.trim() != "//" },
                roma = current.romanization?.takeIf { it.isNotBlank() },
            )
        }

        val total = if (durationMs > 0L) durationMs else (out.lastOrNull()?.end ?: 0L)
        return Song(
            id = id,
            name = title,
            artist = artist,
            duration = total,
            lyrics = out.takeIf { it.isNotEmpty() },
        )
    }

    fun toBasicSong(
        id: String,
        title: String,
        artist: String,
        durationMs: Long,
    ): Song = Song(
        id = id,
        name = title,
        artist = artist,
        duration = durationMs.coerceAtLeast(0L),
    )

    private data class WordAccumulator(
        val begin: Long,
        var end: Long,
        var text: String,
    )

    private fun convertWords(
        words: List<SyncedWord>?,
        lineBegin: Long,
        lineEnd: Long,
    ): List<LyricWord>? {
        if (words.isNullOrEmpty()) return null

        val maxStart = (lineEnd - 1L).coerceAtLeast(lineBegin)
        val merged = ArrayList<WordAccumulator>(words.size)
        for (word in words) {
            val text = word.word.trim()
            if (text.isEmpty()) continue
            val time = word.time.toLong().coerceIn(lineBegin, maxStart)
            val explicitEnd = word.endTime?.toLong()?.takeIf { it > time }
            // Upstream trims whitespace from each SyncedWord and uses startsNewWord to mark a
            // space-separated word boundary. Lyricon joins LyricWord texts directly, so restore
            // that space on the previous word while keeping every timed token as its own word.
            if (merged.isNotEmpty() && word.startsNewWord) {
                val last = merged.last()
                if (!last.text.endsWith(' ')) {
                    last.text = last.text + " "
                }
            }
            merged += WordAccumulator(
                begin = time,
                end = explicitEnd ?: -1L,
                text = text,
            )
        }
        if (merged.isEmpty()) return null

        val out = ArrayList<LyricWord>(merged.size)
        for (index in merged.indices) {
            val current = merged[index]
            val nextBegin = merged.getOrNull(index + 1)?.begin ?: lineEnd
            val wordBegin = current.begin.coerceIn(lineBegin, maxStart)
            val upperBound = lineEnd.coerceAtLeast(wordBegin + 1L)
            var wordEnd = if (current.end > wordBegin) current.end else nextBegin
            if (wordEnd <= wordBegin) wordEnd = wordBegin + 1L
            wordEnd = wordEnd.coerceIn(wordBegin + 1L, upperBound)
            out += LyricWord(
                begin = wordBegin,
                end = wordEnd,
                text = current.text,
            )
        }
        return out
    }
}
