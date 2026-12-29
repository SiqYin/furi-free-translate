<p align="center">
  <a href="README.md">English</a> &nbsp;·&nbsp;
  <a href="README.zh-CN.md">简体中文</a> &nbsp;·&nbsp;
  <a href="README.zh-TW.md"><strong>[ 繁體中文 ]</strong></a> &nbsp;·&nbsp;
  <a href="README.ja.md">日本語</a> &nbsp;·&nbsp;
  <a href="README.fr.md">Français</a> &nbsp;·&nbsp;
  <a href="README.de.md">Deutsch</a>
</p>

<p align="center">
  <img src="assets/icon.png" width="128" alt="弗利免費翻譯圖示" />
</p>

<h1 align="center">弗利免費翻譯</h1>
<p align="center"><strong>Furi Free Translate · フリー無料翻訳</strong><br>支援 Android / Windows / Linux 的免費開源 AI 翻譯軟體 · Material You 設計 · 內嵌 Index Translate</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="最新版本" /></a>
  <img src="https://img.shields.io/badge/Platforms-Android%20%7C%20Windows%20%7C%20Linux-2D5F8B" alt="Android | Windows | Linux" />
  <img src="https://img.shields.io/badge/Languages-151-3DDC84" alt="151 種語言" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT 授權" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ 下載最新版本（APK / Windows / Linux）</strong></a>
</p>

> [!TIP]
> **特別鳴謝 [Index Translate](https://github.com/bilibili/Index-Translate)** —— bilibili Index 團隊開源的免費多語言與多模態翻譯大型模型系列。

## 功能特色

- **全量收錄 151 種語言**：完整涵蓋 [Index-Translate 官方技術報告](https://arxiv.org/abs/2609.40181)（Appendix C）全部 **150 種語言/變體**，並保留繁體中文（`zh-TW`），支援以母語名、中文名、英文名、短碼與論文代碼即時搜尋。
- **Android / Windows / Linux 跨平台**：採用 Kotlin + Compose Multiplatform（`:shared` / `:app` / `:desktop`），桌面版內建精簡 JRE，免另裝 Java。
- **相機 AR 即時懸浮翻譯 & 圖片翻譯（v0.3.0）**：
  - **Android**：相機權限授權後即進入 Google Translate 風格即時 AR 懸浮翻譯（CameraX + ML Kit + `Index-Translate-2B`），並支援切換至視覺直譯模式；拍照或從相簿選圖會自動擷取原文並以 `Index-Translate-35B-A3B` 正式翻譯。
  - **Windows / Linux**：支援開啟圖片檔案、貼上剪貼簿截圖（`Ctrl+V`）及一鍵擷取螢幕進行端到端視覺翻譯。
- **即時 + 正式翻譯**：輸入時使用 `Index-Translate-2B` 即時預覽；按 **Enter** 切換為 `Index-Translate-35B-A3B` 正式翻譯。
- **佔位按鈕說明**：v0.3.0 中相機／圖片按鈕已正式啟用；「立即翻譯」與麥克風按鈕仍為佔位提示。

## 下載與安裝

前往 [最新 Release](https://github.com/SiqYin/furi-free-translate/releases/latest)（所有檔案皆附 `.sha256` 校驗檔）：

| 平台 | 檔案 | 說明 |
|---|---|---|
| **Android 7.0+** | `furi-free-translate-<版本>.apk` | 永久簽章，可直接覆蓋舊版本並保留資料 |
| **Windows x64** | `furi-free-translate-<版本>-windows-x64.msi` / `.zip` | 內建精簡 JRE |
| **Linux x64** | `furi-free-translate-<版本>-linux-x64.deb` / `.tar.gz` | 內建精簡 JRE；Debian/Ubuntu 推薦 `.deb` |

## 授權

[MIT](LICENSE) © 2026 SiqYin
