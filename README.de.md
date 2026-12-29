<p align="center">
  <a href="README.md">English</a> &nbsp;·&nbsp;
  <a href="README.zh-CN.md">简体中文</a> &nbsp;·&nbsp;
  <a href="README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp;
  <a href="README.ja.md">日本語</a> &nbsp;·&nbsp;
  <a href="README.fr.md">Français</a> &nbsp;·&nbsp;
  <a href="README.de.md"><strong>[ Deutsch ]</strong></a>
</p>

<p align="center">
  <img src="assets/icon.png" width="128" alt="Furi Free Translate Symbol" />
</p>

<h1 align="center">Furi Free Translate</h1>
<p align="center"><strong>弗利免费翻译 · フリー無料翻訳</strong><br>Kostenloser Open-Source-KI-Übersetzer für Android, Windows &amp; Linux · Material You · Index Translate</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="Neueste Version" /></a>
  <img src="https://img.shields.io/badge/Platforms-Android%20%7C%20Windows%20%7C%20Linux-2D5F8B" alt="Android | Windows | Linux" />
  <img src="https://img.shields.io/badge/Languages-151-3DDC84" alt="151 Sprachen" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT-Lizenz" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ Neueste Version herunterladen (APK / Windows / Linux)</strong></a>
</p>

> [!TIP]
> **Besonderer Dank gilt [Index Translate](https://github.com/bilibili/Index-Translate)** (bilibili Index Team) — der kostenlosen, offenen mehrsprachigen und multimodalen Übersetzungsmodellfamilie.

## Funktionen

- **151 unterstützte Sprachen**: Alle **150 Sprachen/Varietäten** aus dem offiziellen [Index-Translate-Bericht](https://arxiv.org/abs/2609.40181) (Appendix C) plus traditionelles Chinesisch (`zh-TW`), durchsuchbar nach Eigenname, Englisch, Chinesisch oder Code.
- **Plattformübergreifend (Android, Windows & Linux)**: Kotlin + Compose Multiplatform (`:shared` / `:app` / `:desktop`) mit gebündelter kompakter JRE auf dem Desktop.
- **Kamera-AR-Live-Overlay & Bildübersetzung (v0.3.0)**:
  - **Android**: Echtzeit-Overlay im Google-Übersetzer-Stil (CameraX + ML Kit + `Index-Translate-2B`), direkter Vision-Modus sowie `Index-Translate-35B-A3B`-Übersetzung nach Aufnahme oder Galerieauswahl.
  - **Windows / Linux**: Bilddatei öffnen, Screenshot einfügen (`Strg+V`) oder Bildschirm aufnehmen mit Index-Translate Vision.
- **Platzhalter-Schaltflächen**: In v0.3.0 ist der Kamera-/Bild-Button aktiv; „Jetzt übersetzen“ und das Mikrofon bleiben vorerst Platzhalter.

## Download

Alle Pakete (Android APK, Windows MSI/ZIP, Linux DEB/tar.gz) inkl. `.sha256` stehen unter [Releases](https://github.com/SiqYin/furi-free-translate/releases/latest) bereit.

## Lizenz

[MIT](LICENSE) © 2026 SiqYin
