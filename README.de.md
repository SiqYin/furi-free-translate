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
<p align="center"><strong>弗利免费翻译 · フリー無料翻訳</strong><br>Ein kostenloser, quelloffener KI-Übersetzer im Material-You-Design, angetrieben von Index Translate</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="Neueste Version" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Design-Material%20You-2D5F8B" alt="Material You" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT-Lizenz" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ Neuestes APK herunterladen</strong></a>
</p>

> **Warum „Furi“?** *Furi* stammt vom japanischen **フリー** (*furī*) ab, einer Lautschrift des englischen Wortes **free** – kostenlos und frei zugleich. Der chinesische Name **弗利免费翻译** („Fú lì“) klingt wie *free*, und der japanische Name **フリー無料翻訳** schreibt es wörtlich hin.

> [!TIP]
> **Besonderer Dank an [Index Translate](https://github.com/bilibili/Index-Translate)** – die kostenlose, quelloffene Familie mehrsprachiger Übersetzungsmodelle des Index-Teams von bilibili. Sie ist die Standard-Engine dieser App – ohne sie gäbe es diese App nicht.

## Funktionen

- **Startbildschirm im Google-Übersetzer-Stil** – die App öffnet direkt die Übersetzung: große Eingabekarte, Ausgangssprache links (mit automatischer Erkennung), Zielsprache rechts und ein Tausch-Button in der Mitte, der die Sprachen tauscht und die Übersetzung zurück in das Eingabefeld übernimmt.
- **Live- + formelle Übersetzung** – beim Tippen übersetzt ein leichtgewichtiges Modell (`Index-Translate-2B`) in Echtzeit; mit **Enter** wechselt die App auf das große Modell (`Index-Translate-35B-A3B`) für die formelle Übersetzung.
- **Ausgabe nur bei Bedarf** – sobald Text zum Übersetzen da ist, gleiten ein kleiner Trenner und die Ausgabekarte unter die Eingabe; mit Kopieren, Hinweis auf die erkannte Sprache und Modell-Badge (Live / Formell).
- **Favoriten & Verlauf** – zwei kleine Schaltflächen oben links öffnen Favoriten und Verlauf. Nach einer formellen Übersetzung (Enter) lässt sich das Eingabe-/Ausgabe-Paar als Favorit speichern; formelle Übersetzungen landen automatisch im Verlauf (bis zu 200 Einträge, einzeln oder komplett löschbar).
- **Platzhalter-Schaltflächen** – „Jetzt übersetzen“, Mikrofon und Kamera stehen unter der Sprachzeile im Google-Übersetzer-Layout. In v0.1.0 zeigen sie den Sprechblasen-Hinweis „Noch nicht verfügbar – bald mehr“.
- **Material You** – dynamische Farben ab Android 12+, mit einer blauen Material-3-Fallback-Palette nach Vorbild der Referenzseiten *wugniu_zyinzozin* / *wugniu_yundu*. Federnde Bubble-Segmentsteuerung, Druck-Skalierung, drehender Tausch-Button, ausfahrende Ausgabekarte, gleitende Bildschirmübergänge und eine pillenförmige Sprechblase.
- **Einstellungen** – Hell / Dunkel / Systemeinstellung folgen (Standard: System); App-Sprache (System, English, 简体中文, 繁體中文, 日本語, Français, Deutsch).
- **Übersetzungs-Engine** – Einstellungen → Übersetzungs-Engine. Index Translate ist standardmäßig vorausgefüllt (`https://index-translate.bilibili.com/v1`, formelles Modell `Index-Translate-35B-A3B`, Live-Modell `Index-Translate-2B`); du kannst auf jeden OpenAI-kompatiblen Endpunkt mit eigener Basis-URL, eigenem API-Schlüssel und Modell wechseln. Die Einstellungen bleiben nur auf dem Gerät.
- **Automatische Update-Prüfung** – prüft beim Start still die GitHub Releases. Gibt es eine neuere Version, bietet ein Dialog **Jetzt aktualisieren** (öffnet die passende GitHub-Release-Seite) und **Später** (diese Version bleibt stumm, solange sie die neueste ist; eine noch neuere Version meldet sich wieder).

## Download & Installation

1. Öffne die [neueste Version](https://github.com/SiqYin/furi-free-translate/releases/latest).
2. Lade `furi-free-translate-<Version>.apk` herunter (eine `.sha256`-Datei liegt zur Prüfung bei).
3. Installiere sie auf Android 8.0+ (Installation aus unbekannten Quellen erlauben). Kein Konto, keine Werbung, kein Tracking.

## Übersetzungs-Engine

| Stufe | Standardmodell | Auslöser |
|---|---|---|
| Leichtgewichtig (Live) | `Index-Translate-2B` | Automatisch beim Tippen (mit Entprellung) |
| Formell (groß) | `Index-Translate-35B-A3B` | **Enter**-Taste / Sende-Aktion der Tastatur |

Der Standard-Endpunkt ist die kostenlose öffentliche Index-Translate-API (`https://index-translate.bilibili.com/v1`, OpenAI-kompatibel unter `/chat/completions`, kein API-Schlüssel nötig). Für ein eigenes Modell gehe zu **Einstellungen → Übersetzungs-Engine → Eigenes Modell** und gib eine OpenAI-kompatible Basis-URL, einen API-Schlüssel, das formelle Modell und (optional) das Live-Modell ein. Das Formular ist mit den Index-Translate-Werten vorausgefüllt – ändere nur, was du brauchst.

## Signierung & Direktinstallation

- Dauerhafter Release-Signaturschlüssel (nicht im Git): Zertifikat-SHA-256 `8F:F2:29:19:BB:CC:64:F4:2C:AE:08:8C:B1:D1:E1:89:4C:4A:75:46:43:BC:E4:10:10:11:B9:F9:2E:C4:D0:24`.
- Jede künftige Version behält dieselbe `applicationId` (`com.siqyin.furitranslate`), denselben Signaturschlüssel und eine erhöhte `versionCode` – sie lässt sich direkt darüber installieren und behält Einstellungen, API-Schlüssel, Favoriten und Verlauf.

## Aus dem Quellcode bauen

Voraussetzungen: JDK 17, Android SDK Platform 35, Build-Tools 35.0.0.

```bash
git clone https://github.com/SiqYin/furi-free-translate.git
cd furi-free-translate

# Unit-Tests (32 Fälle)
./gradlew testDebugUnitTest

# Debug-APK
./gradlew assembleDebug

# Signiertes Release-APK: entweder keystore.properties anlegen
#   storeFile=furi-release.jks
#   storePassword=...
#   keyAlias=furi
#   keyPassword=...
# oder KEYSTORE_PATH / KEYSTORE_PASSWORD / KEY_ALIAS / KEY_PASSWORD setzen
./gradlew assembleRelease
```

Ein gepushter Tag wie `v0.1.0` startet den GitHub-Actions-Workflow: Tests → Build des signierten Release-APK mit dem dauerhaften Schlüssel aus den Repository-Secrets → Prüfung mit `apksigner` → Veröffentlichung der GitHub Release mit APK und SHA-256-Datei.

## Projektstruktur

```
app/src/main/java/com/siqyin/furitranslate/
├── core/                 Sprachen (Katalog, Tauschregeln, Offline-Erkennung) · Prompts
├── data/prefs/           DataStore-Einstellungen, Favoriten- und Verlaufseinträge
├── data/translate/       OpenAI-kompatible TranslationEngine (Live- / Formell-Stufe)
├── data/update/          GitHub-Release-Prüfer + SemVer- und Überspring-Regeln
└── ui/                   ViewModel, Material-You-Theme, Komponenten & Bildschirme
app/src/main/res/values*/ 6 UI-Sprachen: en, zh-CN, zh-TW, ja, fr, de
app/src/test/             Unit-Tests (Sprachen, Prompts, Engine, Updates, Listen)
.github/workflows/        CI: Tests, signierter Build, GitHub-Release-Veröffentlichung
```

## Lizenz

[MIT](LICENSE) © 2026 SiqYin

## Danksagung

- **[Index Translate](https://github.com/bilibili/Index-Translate)** vom bilibili-Index-Team – die freie Open-Source-Familie von Übersetzungsmodellen und Standard-Engine dieser App. Danke, dass hochwertige Übersetzungen für alle kostenlos sind.
- Referenzen für Bewegung und Farbpalette: [wugniu_zyinzozin](https://github.com/SiqYin/wugniu_zyinzozin) und [wugniu_yundu](https://github.com/SiqYin/wugniu_yundu).
