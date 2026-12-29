<p align="center">
  <a href="README.md"><strong>[ English ]</strong></a> &nbsp;·&nbsp;
  <a href="README.zh-CN.md">简体中文</a> &nbsp;·&nbsp;
  <a href="README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp;
  <a href="README.ja.md">日本語</a> &nbsp;·&nbsp;
  <a href="README.fr.md">Français</a> &nbsp;·&nbsp;
  <a href="README.de.md">Deutsch</a>
</p>

<p align="center">
  <img src="assets/icon.png" width="128" alt="Furi Free Translate icon" />
</p>

<h1 align="center">Furi Free Translate</h1>
<p align="center"><strong>弗利免费翻译 · フリー無料翻訳</strong><br>A free, open-source AI translator for Android, Windows &amp; Linux · Material You · Powered by Index Translate</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="Latest release" /></a>
  <img src="https://img.shields.io/badge/Platforms-Android%20%7C%20Windows%20%7C%20Linux-2D5F8B" alt="Android | Windows | Linux" />
  <img src="https://img.shields.io/badge/Languages-151-3DDC84" alt="151 languages" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT License" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ Download the latest release (APK / Windows / Linux)</strong></a>
</p>

> **Why "Furi"?** *Furi* comes from the Japanese **フリー** (*furī*), a transliteration of the English word **free** — free as in free of charge and free as in open source. The Chinese name **弗利免费翻译** ("Fú lì") sounds like *free*, and the Japanese name **フリー無料翻訳** spells it out literally.

> [!TIP]
> **Special thanks to [Index Translate](https://github.com/bilibili/Index-Translate)** — the free, open-source multilingual & multimodal translation model family from bilibili's Index Team. It is the default engine of this app, and this app would not exist without it.

## Features

- **Google Translate-style home screen** — launches straight into translation: a large input card, source language (with auto-detect) on the left, target language on the right, and a bidirectional swap button in the middle.
- **151 languages supported** — covers all **150 languages/varieties** from the official [Index-Translate technical report](https://arxiv.org/abs/2609.40181) (Appendix C: 22 core + 128 additional), plus Traditional Chinese (`zh-TW`). Search instantly by native name, English name, Chinese name, ISO code, or Appendix C code.
- **Live + formal translation** — while you type, `Index-Translate-2B` translates in real time; press **Enter** to switch to `Index-Translate-35B-A3B` for the formal translation.
- **Camera AR live overlay & image translation (v0.3.0)**:
  - **Android**: Tap the camera button to request camera access and launch **Google Translate-style live floating overlay translation** (CameraX + on-device ML Kit text detection + `Index-Translate-2B` batch translation), with one-tap toggle to **Vision** mode (and automatic fallback for scripts outside ML Kit). **Capture a photo or pick from gallery** to automatically extract text and translate with `Index-Translate-35B-A3B` Vision, with overlay/original toggle, copy, favorite, history, and open-in-home.
  - **Windows / Linux**: Open an image file, paste a clipboard screenshot (`Ctrl+V`), or capture the screen to translate end-to-end with `Index-Translate-35B-A3B` Vision.
- **Cross-platform (Android, Windows & Linux)** — built with Kotlin & Compose Multiplatform (`:shared` / `:app` / `:desktop`). Material You dynamic color on Android 12+ and a calm blue Material 3 palette on desktop.
- **Favorites & history** — bookmark formal results and image translations; formal translations are recorded automatically (up to 200 entries).
- **Placeholder actions** — in v0.3.0, the "Translate" pill button and microphone button remain placeholders ("Coming soon — stay tuned"); the camera/image button is now active.
- **Settings, custom engine & auto-update** — Light / Dark / System theme, 6 UI languages (English, 简体中文, 繁體中文, 日本語, Français, Deutsch), any OpenAI-compatible `/chat/completions` engine, and silent GitHub Release update checks.

## Download & install

Open the [latest release](https://github.com/SiqYin/furi-free-translate/releases/latest) (all assets include `.sha256` checksums):

| Platform | Asset | Notes |
|---|---|---|
| **Android 7.0+** | `furi-free-translate-<version>.apk` | Permanently signed; installs right over older versions |
| **Windows x64** | `furi-free-translate-<version>-windows-x64.msi` / `.zip` | Bundled trimmed JRE, no Java install needed |
| **Linux x64** | `furi-free-translate-<version>-linux-x64.deb` / `.tar.gz` | Bundled trimmed JRE; `.deb` for Debian/Ubuntu |

## Translation engine

| Tier | Default model | When it runs |
|---|---|---|
| Lightweight (live / AR) | `Index-Translate-2B` | While typing (debounced) & live camera preview |
| Formal (text / vision) | `Index-Translate-35B-A3B` | On **Enter**, captured photos, and desktop image translation |

Default endpoint: `https://index-translate.bilibili.com/v1` (OpenAI-compatible `/chat/completions`, no API key required). Switch to any OpenAI-compatible server under **Settings → Translation engine → Custom model**.

## Signing & in-place upgrades (Android)

- Permanent release keystore (not in Git): certificate SHA-256 `8F:F2:29:19:BB:CC:64:F4:2C:AE:08:8C:B1:D1:E1:89:4C:4A:75:46:43:BC:E4:10:10:11:B9:F9:2E:C4:D0:24`.
- Every release keeps `applicationId` (`com.siqyin.furitranslate`), the same signing key, and the same DataStore keys (`furi_prefs`).

## Build from source

Requirements: JDK 17; Android SDK Platform 35 & Build-Tools 35.0.0 for `:app`.

```bash
git clone https://github.com/SiqYin/furi-free-translate.git
cd furi-free-translate

# Run all unit tests
./gradlew :shared:desktopTest :app:testDebugUnitTest :desktop:test

# Build Android signed release APK (with keystore.properties or env vars)
./gradlew :app:assembleRelease

# Build Desktop distributable / installer (Windows MSI or Linux DEB)
./gradlew :desktop:createDistributable
./gradlew :desktop:packageMsi   # on Windows
./gradlew :desktop:packageDeb   # on Linux
```

## Project structure

```
shared/   Compose Multiplatform shared core (151 languages, prompts, engine, update checker, 6-lang strings, Material You UI)
app/      Android app (DataStore persistence, CameraX + ML Kit AR live overlay & photo translation)
desktop/  Windows & Linux desktop app (JSON config persistence, file/clipboard/screenshot vision translation, jpackage)
assets/   Brand icon (icon.svg, icon.png, icon.ico)
.github/  Multi-platform CI & Release workflow + release notes
```

## License

[MIT](LICENSE) © 2026 SiqYin

## Acknowledgements

- **[Index Translate](https://github.com/bilibili/Index-Translate)** by bilibili Index Team — the free open-source multilingual & multimodal translation model family and default engine.
- UI motion and palette references: [wugniu_zyinzozin](https://github.com/SiqYin/wugniu_zyinzozin) and [wugniu_yundu](https://github.com/SiqYin/wugniu_yundu).
