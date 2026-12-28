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
<p align="center"><strong>弗利免费翻译 · フリー無料翻訳</strong><br>A free, open-source AI translator with Material You design, powered by Index Translate</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="Latest release" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Design-Material%20You-2D5F8B" alt="Material You" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT License" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ Download the latest APK</strong></a>
</p>

> **Why "Furi"?** *Furi* comes from the Japanese **フリー** (*furī*), a transliteration of the English word **free** — free as in free of charge and free as in open source. The Chinese name **弗利免费翻译** ("Fú lì") sounds like *free*, and the Japanese name **フリー無料翻訳** spells it out literally.

> [!TIP]
> **Special thanks to [Index Translate](https://github.com/bilibili/Index-Translate)** — the free, open-source multilingual translation model family from bilibili's Index Team. It is the default engine of this app, and this app would not exist without it.

## Features

- **Google Translate-style home screen** — launches straight into translation: a large input card, the source language on the left (with auto-detect), the target language on the right, and a bidirectional swap button in the middle that exchanges the languages and moves the translation back into the input.
- **Live + formal translation** — while you type, a lightweight model (`Index-Translate-2B`) translates in real time; press **Enter** to switch to the large model (`Index-Translate-35B-A3B`) for the formal translation.
- **Output appears only when needed** — once there is text to translate, a small divider and the output card slide in below the input; copy, detected-language hint and a live/formal model badge are included.
- **Favorites & history** — two small buttons at the top-left open Favorites and History. After a formal (Enter) translation you can bookmark that input/output pair; formal translations are saved to history automatically (up to 200 entries, removable individually or clearable at once).
- **Placeholder actions** — the "Translate", microphone and camera buttons sit under the language row in a Google Translate-like layout. In v0.2.0 they are placeholders and show the bubble toast "Coming soon — stay tuned".
- **Material You** — dynamic color on Android 12+, with a blue Material 3 fallback palette inspired by the *wugniu_zyinzozin* / *wugniu_yundu* reference sites. Springy bubble segmented controls, press-scale feedback, a rotating swap button, expanding output panel, sliding screen transitions and a pill-shaped bubble toast.
- **Settings** — Light / Dark / Follow system (default follows the system); app language (follow system, English, 简体中文, 繁體中文, 日本語, Français, Deutsch).
- **Translation engine** — Settings → Translation engine. Index Translate is prefilled by default (`https://index-translate.bilibili.com/v1`, formal model `Index-Translate-35B-A3B`, live model `Index-Translate-2B`); switch to any OpenAI-compatible endpoint with your own base URL, API key and model. Settings are stored only on device.
- **Automatic update check** — checks GitHub Releases silently on launch. If a newer version exists, a dialog offers **Update now** (opens the matching GitHub Release page) and **Not now** (that version stays silent for as long as it is the newest one; any later version prompts again).

## Download & install

1. Open the [latest release](https://github.com/SiqYin/furi-free-translate/releases/latest).
2. Download `furi-free-translate-<version>.apk` (a `.sha256` file is provided for verification).
3. Install it on Android 8.0+ (unknown sources allowed). No account, no ads, no tracking.

## Translation engine

| Tier | Default model | When it runs |
|---|---|---|
| Lightweight (live) | `Index-Translate-2B` | Automatically while typing (debounced) |
| Formal (large) | `Index-Translate-35B-A3B` | When you press **Enter** / the IME send action |

The default endpoint is the free public Index Translate API (`https://index-translate.bilibili.com/v1`, OpenAI-compatible `/chat/completions`, no API key needed). To use your own model, go to **Settings → Translation engine → Custom model** and enter an OpenAI-compatible base URL, API key, formal model and (optionally) live model. The form is prefilled with the Index Translate values so you only change what you need.

## Signing & in-place upgrades

- Permanent release keystore (not in Git): certificate SHA-256 `8F:F2:29:19:BB:CC:64:F4:2C:AE:08:8C:B1:D1:E1:89:4C:4A:75:46:43:BC:E4:10:10:11:B9:F9:2E:C4:D0:24`.
- Every future release keeps the same `applicationId` (`com.siqyin.furitranslate`), the same signing key and an incremented `versionCode`, so it installs directly over the previous version and keeps your settings, API key, favorites and history.

## Build from source

Requirements: JDK 17, Android SDK Platform 35, Build-Tools 35.0.0.

```bash
git clone https://github.com/SiqYin/furi-free-translate.git
cd furi-free-translate

# Unit tests (32 cases)
./gradlew testDebugUnitTest

# Debug APK
./gradlew assembleDebug

# Signed release APK: either create keystore.properties
#   storeFile=furi-release.jks
#   storePassword=...
#   keyAlias=furi
#   keyPassword=...
# or export KEYSTORE_PATH / KEYSTORE_PASSWORD / KEY_ALIAS / KEY_PASSWORD
./gradlew assembleRelease
```

Pushing a tag such as `v0.1.0` runs the GitHub Actions workflow, which tests, builds the signed release APK with the permanent keystore (stored in repository secrets), verifies the signature with `apksigner`, and publishes the GitHub Release with the APK and its SHA-256 file.

## Project structure

```
app/src/main/java/com/siqyin/furitranslate/
├── core/                 Languages (catalog, swap rules, offline detection) · Prompts
├── data/prefs/           DataStore preferences, favorites & history records
├── data/translate/       OpenAI-compatible TranslationEngine (live / formal tiers)
├── data/update/          GitHub Release checker + SemVer / skipped-version rules
└── ui/                   ViewModel, Material You theme, components & screens
app/src/main/res/values*/ 6 UI languages: en, zh-CN, zh-TW, ja, fr, de
app/src/test/             Unit tests (languages, prompts, engine, updates, record lists)
.github/workflows/        CI: tests, signed release build, GitHub Release publishing
```

## License

[MIT](LICENSE) © 2026 SiqYin

## Acknowledgements

- **[Index Translate](https://github.com/bilibili/Index-Translate)** by bilibili Index Team — the free open-source translation model family and default engine. Thank you for making high-quality translation free for everyone.
- UI motion and palette references: [wugniu_zyinzozin](https://github.com/SiqYin/wugniu_zyinzozin) and [wugniu_yundu](https://github.com/SiqYin/wugniu_yundu).
