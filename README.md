<p align="center">
  <a href="README.en.md">English</a> | <strong>简体中文</strong>
</p>

<p align="center">
  <img src="assets/icon.png" alt="PixelPlayerOLX 图标" width="160"/>
</p>

<h1 align="center">PixelPlayerOLX Lyricon</h1>

<p align="center">
  <a href="https://github.com/Ckey1225/PixelPlayerOLX/releases">
    <img src="https://img.shields.io/badge/Fork-AI%20%E4%BF%AE%E6%94%B9%E7%89%88-orange?style=for-the-badge" alt="AI 修改版">
  </a>
  <a href="https://github.com/Ckey1225/PixelPlayerOLX/releases">
    <img src="https://img.shields.io/github/v/release/Ckey1225/PixelPlayerOLX?include_prereleases&logo=github&style=for-the-badge&label=%E6%9C%80%E6%96%B0%E7%89%88%E6%9C%AC" alt="最新版本">
  </a>
  <img src="https://img.shields.io/badge/Android-11%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 11+">
  <img src="https://img.shields.io/badge/License-GPLv3-blue?style=for-the-badge" alt="GPLv3 许可证">
</p>

<p align="center">
  一款安卓音乐播放器，派生自 <a href="https://github.com/PixelPlayerHQ/PixelPlayerOSS">PixelPlayerOSS</a>，
  新增了与 <a href="https://github.com/lyswhut/lx-music-mobile">lx-music-mobile</a> 兼容的在线音源（自定义音源）与播放列表互通的导入/导出等功能。
  本仓库是上游 <a href="https://github.com/MiNoMinoaa/PixelPlayerOLX">MiNoMinoaa/PixelPlayerOLX</a> 的 <strong>AI 修改版分支</strong>。
</p>

> ## ⚠️ AI 修改版 / 非官方分支 / 含破坏性修改
>
> 本仓库由 [Ckey1225](https://github.com/Ckey1225) 维护，基于上游 [MiNoMinoaa/PixelPlayerOLX](https://github.com/MiNoMinoaa/PixelPlayerOLX)。
>
> - **AI 修改**：本分支的代码、构建脚本与文档经过 AI 大量修改/重写，可能存在错误、行为变化或与上游不兼容之处。
> - **破坏性修改（Breaking Changes）**：维护者对项目做了一些破坏性修改，包括但不限于移除或改写原文档中的官方发布/官网指引、替换构建与发布流程、修改默认行为等。**不保证与上游版本兼容，也不保证数据/配置可无损迁移。**
> - **安装风险**：本分支 APK 通常使用临时 CI 签名，与官方版签名不同；安装前请先**卸载官方版并备份数据**，否则可能安装失败或丢失数据。
> - **非官方**：本项目**不是** PixelPlayerOLX、PixelPlayerOSS、lx-music-mobile 或任何音乐平台的官方版本，也未获得上述原作者的背书。使用本分支产生的一切后果由使用者自行承担。
> - **已知改动**：内置**词幕（Lyricon）状态栏歌词**支持与开关；保留上游依赖版本，仅新增词幕 Provider 依赖；新增 GitHub Actions 云端构建工作流；改写 README/标题以标明 AI 修改与破坏性修改。

> **注意：** PixelPlayerOLX 是一个独立的派生项目。它**不是** PixelPlayerOSS、lx-music-mobile或任何音乐平台的官方版本，也未获得上述原作者的背书。

<p align="center">本软件实现了lx音源导入播放平台在线功能仅用于满足个人需求自用，且只有在导入并启用音源脚本时平台在线功能方可生效，本软件不托管、不存储、不拥有任何受版权保护的音频内容</p>
<p align="center">上游官网（已不再适用于本分支）: https://minominoaa.github.io/PixelPlayerOLX ｜ 本分支仓库: https://github.com/Ckey1225/PixelPlayerOLX</p>

## 软件截图

<p align="center">
  <img src="assets/screenshot1.webp" alt="截图 1" width="22%"/>
  <img src="assets/screenshot2.webp" alt="截图 2" width="22%"/>
  <img src="assets/screenshot3.webp" alt="截图 3" width="22%"/>
  <img src="assets/screenshot4.webp" alt="截图 4" width="22%"/>
</p>

## 简介

PixelPlayerOLX 派生自 [PixelPlayerOSS](https://github.com/PixelPlayerHQ/PixelPlayerOSS)，上游为 [MiNoMinoaa/PixelPlayerOLX](https://github.com/MiNoMinoaa/PixelPlayerOLX)。它保留了上游项目以本地播放、可自托管为核心的基础，并新增了一套在线音源（自定义音源 / "Lx音乐"）系统，其设计参考了 [lx-music-mobile](https://github.com/lyswhut/lx-music-mobile)。

> **本分支（AI 修改版）说明**：本仓库不是上游的简单镜像。它由 AI 参与修改，并包含维护者的破坏性改动，例如：移除上游官方发布/官网入口、改写文档、加入词幕（Lyricon）状态栏歌词支持与云端 CI 构建等。部分上游行为、配置或发布方式可能已被删除、替换或不兼容；升级前请备份并做好无法回退的准备。

本地播放、自托管媒体库和离线使用默认可用。在线音源功能是可选的，只有在你导入并启用音源脚本（或登录支持的平台）后才会生效。

包名：`com.minoppol.music`


PixelPlayerOSS 坚持 FOSS（自由开源软件）方向，移除了不属于该方向的集成（Telegram、网易云、QQ 音乐、Google Drive、Gemini、投屏、Wear OS、Play 商店付费、Firebase、Crashlytics 以及 Google Play 服务的运行时依赖）。

PixelPlayerOLX 在这套 FOSS 基础之上，加回了一套*可选的、由用户掌控的*在线音源系统，实现时参考了 [lx-music-mobile](https://github.com/lyswhut/lx-music-mobile)：

- 一个沙箱化的 **QuickJS** 脚本引擎，用于运行兼容 lx-music-mobile 的音源脚本。
- 内置多个平台的官方 API 路径，与脚本配合使用，以选出可用的最佳音质。
- 对需要登录的平台提供基本的登录。
- 支持 `.lxmc` 歌单导入/导出，可与 lx-music-mobile 共享歌单。

离线/自托管体验始终是本应用的核心。

## 功能

### 继承自 PixelPlayerOSS

| 方面 | 亮点 |
| --- | --- |
| 播放 | Media3 播放引擎、FFmpeg 支持、无缝播放、淡入淡出、自定义过渡、队列控制、随机播放、循环播放、睡眠定时、外部文件播放 |
| 媒体库 | 本地扫描 MP3、FLAC、AAC、OGG、WAV、M4A，支持专辑、艺术家、流派、文件夹、收藏、歌单、统计数据与元数据编辑 |
| 自托管 | 支持 Navidrome/Subsonic 与 Jellyfin 登录、同步、串流、封面以及应用私有目录的离线下载 |
| 歌词 | 内嵌歌词、本地 `.lrc` 文件、歌词导入/编辑、可选的 LRCLIB 联网查询 |
| 封面 | 本地封面、专辑封面配色提取、可选的 Deezer 艺术家图片查询 |
| 元数据 | 按需通过 MusicBrainz 匹配录音、发行版与艺术家标识符 |
| 界面 | Jetpack Compose、Material 3、动态取色、浅色/深色主题、Glance 小部件、带动画的播放界面 |
| 备份 | 偏好设置、歌单、收藏、歌词、统计数据与应用状态的备份/恢复 |

### PixelPlayerOLX 新增

| 方面 | 亮点 |
| --- | --- |
| 在线音源 | 兼容 lx-music-mobile 的音源脚本，可从 `.js` 文件或 URL 导入，在应用内"Lx音乐"页管理 |
| 脚本引擎 | 沙箱化 QuickJS 运行时（`user-api-preload.js` 桥接），脚本间相互隔离，支持 lx-music 的 `lx_setup` API |
| 平台 | 内置各大平台的web浏览路径；音源脚本还可声明更多来源 |
| 音质 | 分平台选择音质（母带、杜比全景声、24bit FLAC、FLAC、320kbps、128kbps），支持自动降档/回退 |
| 歌单 | 导入/导出 `.lxmc`（落雪 / lx-music）歌单，可与 lx-music-mobile 互通 |
| 下载 | 下载在线曲目并可选音质，音源歌曲还提供缓存/离线路径 |
| 账号 | 对支持的平台提供基于web的基本登录后的公开数据展示服务 |

### 本分支（AI 修改版）新增与破坏性改动

| 方面 | 说明 |
| --- | --- |
| AI 修改 | 代码、构建脚本与文档经 AI 修改/重写，不保证正确性与上游兼容性 |
| 词幕支持 | 内置词幕（Lyricon）Provider，支持状态栏/锁屏歌词、逐字高亮、翻译与罗马音，可在歌词设置中开关 |
| 依赖说明 | 保留上游依赖版本，仅新增 Lyricon Provider 依赖（`io.github.proify.lyricon:provider:0.1.70`） |
| 云端构建 | 新增 GitHub Actions 工作流 `.github/workflows/lyricon-build.yml`，在云端构建并发布 release APK |
| 破坏性修改 | 改写原文档与标题、移除上游官方发布/官网指引、CI 使用临时签名、可能改变默认行为/配置兼容性；安装前请备份并卸载官方版 |

## Lx音乐音源（自定义音源）

"Lx音乐"页让你通过**音源脚本**搜索并播放来自在线平台的音乐。音源脚本就是一个普通的 JavaScript 文件，实现了 lx-music-mobile 的音源 API（`lx_setup`）。

- 脚本运行在相互隔离的 QuickJS 实例中，某个脚本缓慢或失败不会影响其他脚本。
- 你可以启用多个音源：优先尝试首选脚本，然后是已启用的备选脚本，最后是内置官方 API 路径——以可用的最佳音质为准。
- 你可以从本地 `.js` 文件或 URL 导入脚本，启用/停用脚本，以及删除脚本（长按脚本）。

> **安全提示：** 部分脚本会要求你登录。请只使用你信任的脚本。

## 在线服务与数据来源

| 服务 | 用途 | 默认状态 |
| --- | --- | --- |
| Navidrome/Subsonic | 自托管媒体库同步、串流与离线下载 | 需用户登录 |
| Jellyfin | 自托管媒体库同步、串流与离线下载 | 需用户登录 |
| Lx音乐音源 | 通过导入的音源脚本进行可选的在线搜索/播放 | 启用脚本前关闭 |
| 各平台 | 官方 Web 服务 | 使用前关闭 |
| MusicBrainz | 按需匹配元数据并补充标识符 | 仅在请求时 |
| LRCLIB | 当缺少本地或内嵌歌词时联网搜索歌词 | 开启 |
| Deezer | 获取缺失的艺术家图片并缓存到本地 | 关闭 |
| ListenBrainz | 可选的 scrobble 记录（含自托管的 Maloja 兼容服务器） | 关闭 |

LRCLIB 和 Deezer 部分默认开启，也可以之后在 `设置 > 音乐管理 > 可选在线服务` 中开启/关闭。



## 下载

> **警告：** 本分支为 AI 修改版并含破坏性修改，发布包由云端 CI 使用临时签名构建，与上游官方版签名不同。安装前请先卸载官方版并备份数据。

版本发布在本 fork 的 GitHub：

```text
https://github.com/Ckey1225/PixelPlayerOLX/releases
```

也可以在 GitHub Actions 的 `Lyricon Cloud Build` 工作流中查看/下载构建产物。

安装时下载适合你设备的 APK 并安装：`arm64-v8a` 适用于绝大多数现代设备，`armeabi-v7a` 适用于较老的 32 位设备。

## 上游项目与署名

PixelPlayerOLX 派生自 [PixelPlayerOSS](https://github.com/PixelPlayerHQ/PixelPlayerOSS)，上游为 [MiNoMinoaa/PixelPlayerOLX](https://github.com/MiNoMinoaa/PixelPlayerOLX)。部分在线音源功能在实现时参考了 [lx-music-mobile](https://github.com/lyswhut/lx-music-mobile) 与各音源脚本，多平台灵感来自 [lx-lxwalnut-music-mobile](https://github.com/WalnutBai/lx-lxwalnut-music-mobile)。相关许可证与版权均予以保留。

| 项目 | 仓库 | 许可证 | 版权 / 署名 |
| --- | --- | --- | --- |
| PixelPlayerOLX（上游） | https://github.com/MiNoMinoaa/PixelPlayerOLX | GPL-3.0 | 版权所有 © 2026 MiNoMinoaa |
| PixelPlayerOSS | https://github.com/PixelPlayerHQ/PixelPlayerOSS | GPL-3.0 | 版权所有 © 2026 Duhan（lostf1sh） |
| Pixel Player（PixelPlayerOSS 的上游） | https://github.com/PixelPlayerHQ/PixelPlayer | 专有（原 MIT） | 版权所有 © Theo Vilardo（theovilardo）；Logo 设计归 **Aureal** |
| lx-music-mobile | https://github.com/lyswhut/lx-music-mobile | Apache-2.0 | 版权所有 © lyswhut |
| lx-lxwalnut-music-mobile | https://github.com/WalnutBai/lx-lxwalnut-music-mobile | Apache-2.0 | 版权所有 © WalnutBai |

本项目的 Lx音乐音源脚本系统兼容 lx-music-mobile 的音源 API，并参考其实现（Apache-2.0）。未从 lx-music-mobile 或 lx-lxwalnut-music-mobile 派生任何代码。

## 图标署名与第三方声明

本项目的应用图标是基于以下开源音乐播放器项目的图标资源创作的衍生作品：

- **lx-music-mobile**  
  仓库：https://github.com/lyswhut/lx-music-mobile  
  许可证：Apache License 2.0  
  原始图标资源在 Apache License 2.0 下被使用和修改。  
  lx-music-mobile 同时声明，其项目中包含的部分图片、字体及其他资源可能来自互联网，未必归项目本身所有。

- **PixelPlayerOSS**  
  仓库：https://github.com/PixelPlayerHQ/PixelPlayerOSS  
  许可证：GNU General Public License v3.0 (GPL-3.0)  
  据 PixelPlayerOSS 项目所述，原始图标/Logo 设计署名归 **Aureal**。

本仓库中经过组合/修改的图标仅用于标识、署名及衍生作品记录。  
本项目**不是** lx-music-mobile 或 PixelPlayerOSS 的官方版本，也未获得其原作者背书。

所有相关版权归原作者所有。  
如果你是此处所用资源的版权持有者，并希望要求移除或修改，请提交 issue 或联系仓库维护者。

## 免责声明——请尊重版权

在线音源功能通过第三方平台的公开 API 以及用户提供的音源脚本来获取数据。本项目：

- 不托管、不存储、不拥有任何受版权保护的音频内容。
- 无法核实第三方音源或脚本所返回内容的合法性、准确性或授权情况。
- 免费提供，仅用于技术学习与研究，与任何音乐平台无从属关系，也未获其背书。
- 应在遵守当地法律及所访问平台条款的前提下使用。

**请尊重版权，支持官方平台。** 请勿以侵犯艺术家、唱片公司或平台权益的方式使用本软件。只使用你获授权使用的音源脚本与账号。

## 参与贡献

欢迎贡献。请提交改动聚焦的 issue 或 pull request，并尽可能附上测试/构建结果。

漏洞报告见 [SECURITY.md](SECURITY.md)

隐私政策：[PRIVACY.md](PRIVACY.md)

## 致谢

感谢以下项目及其维护者对开源社区的贡献：

- [PixelPlayerOSS](https://github.com/PixelPlayerHQ/PixelPlayerOSS)
- [lx-music-mobile](https://github.com/lyswhut/lx-music-mobile)
- [lx-lxwalnut-music-mobile](https://github.com/WalnutBai/lx-lxwalnut-music-mobile)
- 各位音源脚本维护者

## 许可证

PixelPlayerOLX 基于 [GNU General Public License v3.0](LICENSE) 授权（`SPDX-License-Identifier: GPL-3.0-or-later`）。

```
PixelPlayerOLX
Copyright (C) 2026 MiNoMinoaa

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
```

PixelPlayerOLX 派生自 PixelPlayerOSS（GPL-3.0，版权所有 © 2026 Duhan（lostf1sh））。部分在线音源功能在实现时参考了 lx-music-mobile（Apache-2.0，版权所有 © lyswhut），部分功能实现灵感来自 lx-lxwalnut-music-mobile（Apache-2.0，版权所有 © WalnutBai），并在各自许可证下使用。

分发的 APK 包含以各自许可证授权的第三方组件。特别地，可选的 FFmpeg 解码依赖 `org.jellyfin.media3:media3-ffmpeg-decoder` 为 GPL-3.0；详见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

<p align="center">
  本 AI 修改版分支由 <a href="https://github.com/Ckey1225">Ckey1225</a> 维护（AI 参与修改，含破坏性改动）<br/>
  上游由 <a href="https://github.com/MiNoMinoaa">MiNoMinoaa</a> 维护
</p>
