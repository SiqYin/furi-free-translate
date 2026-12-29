<p align="center">
  <a href="README.md">English</a> &nbsp;·&nbsp;
  <a href="README.zh-CN.md">简体中文</a> &nbsp;·&nbsp;
  <a href="README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp;
  <a href="README.ja.md"><strong>[ 日本語 ]</strong></a> &nbsp;·&nbsp;
  <a href="README.fr.md">Français</a> &nbsp;·&nbsp;
  <a href="README.de.md">Deutsch</a>
</p>

<p align="center">
  <img src="assets/icon.png" width="128" alt="フリー無料翻訳アイコン" />
</p>

<h1 align="center">フリー無料翻訳</h1>
<p align="center"><strong>Furi Free Translate · 弗利免费翻译</strong><br>Android / Windows / Linux 対応の無料・オープンソース AI 翻訳アプリ · Material You · Index Translate 搭載</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="最新リリース" /></a>
  <img src="https://img.shields.io/badge/Platforms-Android%20%7C%20Windows%20%7C%20Linux-2D5F8B" alt="Android | Windows | Linux" />
  <img src="https://img.shields.io/badge/Languages-151-3DDC84" alt="151 言語" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT ライセンス" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ 最新版をダウンロード（APK / Windows / Linux）</strong></a>
</p>

> [!TIP]
> **[Index Translate](https://github.com/bilibili/Index-Translate)**（bilibili Index チーム）に特別な感謝を。無料公開の多言語・マルチモーダル翻訳モデルが本アプリの既定エンジンです。

## 主な機能

- **151 言語に対応**：[Index-Translate 公式技術レポート](https://arxiv.org/abs/2609.40181)（Appendix C）の全 **150 言語/変種** に繁体字中国語（`zh-TW`）を追加。母語名・英語名・中国語名・コードで高速検索できます。
- **Android / Windows / Linux マルチプラットフォーム**：Kotlin + Compose Multiplatform（`:shared` / `:app` / `:desktop`）で構成。デスクトップ版は軽量 JRE を同梱しており、Java の別途インストールは不要です。
- **カメラ AR リアルタイム翻訳 & 画像翻訳（v0.3.0）**：
  - **Android**：カメラボタンが有効化されました。権限許可後、Google 翻訳風のリアルタイム AR オーバーレイ翻訳（CameraX + ML Kit + `Index-Translate-2B`）とビジョン直訳モードを切り替えられます。撮影またはアルバム選択で原文を自動抽出し、`Index-Translate-35B-A3B` で正式翻訳します。
  - **Windows / Linux**：画像ファイルを開く・クリップボード貼り付け（`Ctrl+V`）・画面キャプチャから `Index-Translate-35B-A3B` ビジョンで翻訳できます。
- **リアルタイム + 正式翻訳**：入力中は `Index-Translate-2B`、**Enter** で `Index-Translate-35B-A3B` 正式翻訳を実行します。
- **プレースホルダーボタン**：v0.3.0 ではカメラ／画像ボタンが有効になり、「今すぐ翻訳」とマイクボタンのみプレースホルダーのままです。

## ダウンロード

[最新 Release](https://github.com/SiqYin/furi-free-translate/releases/latest) から各プラットフォーム向けファイルをダウンロードしてください（すべて `.sha256` 付き）。

| プラットフォーム | ファイル | 備考 |
|---|---|---|
| **Android 7.0+** | `furi-free-translate-<version>.apk` | 恒久署名済み、上書き更新でデータ保持 |
| **Windows x64** | `furi-free-translate-<version>-windows-x64.msi` / `.zip` | 軽量 JRE 同梱 |
| **Linux x64** | `furi-free-translate-<version>-linux-x64.deb` / `.tar.gz` | 軽量 JRE 同梱（Debian/Ubuntu は `.deb`） |

## ライセンス

[MIT](LICENSE) © 2026 SiqYin
