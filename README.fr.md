<p align="center">
  <a href="README.md">English</a> &nbsp;·&nbsp;
  <a href="README.zh-CN.md">简体中文</a> &nbsp;·&nbsp;
  <a href="README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp;
  <a href="README.ja.md">日本語</a> &nbsp;·&nbsp;
  <a href="README.fr.md"><strong>[ Français ]</strong></a> &nbsp;·&nbsp;
  <a href="README.de.md">Deutsch</a>
</p>

<p align="center">
  <img src="assets/icon.png" width="128" alt="Icône Furi Free Translate" />
</p>

<h1 align="center">Furi Free Translate</h1>
<p align="center"><strong>弗利免费翻译 · フリー無料翻訳</strong><br>Traducteur IA libre et open source pour Android, Windows &amp; Linux · Material You · Index Translate</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="Dernière version" /></a>
  <img src="https://img.shields.io/badge/Platforms-Android%20%7C%20Windows%20%7C%20Linux-2D5F8B" alt="Android | Windows | Linux" />
  <img src="https://img.shields.io/badge/Languages-151-3DDC84" alt="151 langues" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="Licence MIT" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ Télécharger la dernière version (APK / Windows / Linux)</strong></a>
</p>

> [!TIP]
> **Merci tout particulier à [Index Translate](https://github.com/bilibili/Index-Translate)** (équipe Index de bilibili), le moteur multilingue et multimodal libre et gratuit utilisé par défaut.

## Fonctionnalités

- **151 langues prises en charge** : couvre les **150 langues/variétés** du rapport officiel [Index-Translate](https://arxiv.org/abs/2609.40181) (Appendix C) plus le chinois traditionnel (`zh-TW`), avec recherche par nom natif, anglais, chinois ou code.
- **Multiplateforme (Android, Windows & Linux)** : architecture Kotlin + Compose Multiplatform (`:shared` / `:app` / `:desktop`) avec JRE allégé intégré sur ordinateur.
- **Traduction caméra AR en direct & image (v0.3.0)** :
  - **Android** : superposition AR en temps réel style Google Traduction (CameraX + ML Kit + `Index-Translate-2B`), mode Vision direct, et traduction formelle `Index-Translate-35B-A3B` après capture ou sélection dans la galerie.
  - **Windows / Linux** : ouverture d'image, collage du presse-papiers (`Ctrl+V`) et capture d'écran via Index-Translate Vision.
- **Boutons temporaires** : en v0.3.0 le bouton caméra/image est actif ; « Traduire » et le microphone restent temporairement indisponibles.

## Téléchargement

Voir la [dernière release](https://github.com/SiqYin/furi-free-translate/releases/latest) (APK Android, MSI/ZIP Windows, DEB/tar.gz Linux, tous accompagnés de `.sha256`).

## Licence

[MIT](LICENSE) © 2026 SiqYin
