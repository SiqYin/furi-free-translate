<p align="center">
  <a href="README.md">English</a> &nbsp;·&nbsp;
  <a href="README.zh-CN.md">简体中文</a> &nbsp;·&nbsp;
  <a href="README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp;
  <a href="README.ja.md">日本語</a> &nbsp;·&nbsp;
  <a href="README.fr.md"><strong>[ Français ]</strong></a> &nbsp;·&nbsp;
  <a href="README.de.md">Deutsch</a>
</p>

<p align="center">
  <img src="assets/icon.png" width="128" alt="Icône de Furi Free Translate" />
</p>

<h1 align="center">Furi Free Translate</h1>
<p align="center"><strong>弗利免费翻译 · フリー無料翻訳</strong><br>Un traducteur IA gratuit et open source au design Material You, propulsé par Index Translate</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="Dernière version" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Design-Material%20You-2D5F8B" alt="Material You" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="Licence MIT" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ Télécharger le dernier APK</strong></a>
</p>

> **Pourquoi « Furi » ?** *Furi* vient du japonais **フリー** (*furī*), une translittération du mot anglais **free** — gratuit et libre à la fois. Le nom chinois **弗利免费翻译** (« Fú lì ») sonne comme *free*, et le nom japonais **フリー無料翻訳** l'écrit littéralement.

> [!TIP]
> **Remerciements particuliers à [Index Translate](https://github.com/bilibili/Index-Translate)** — la famille de modèles de traduction multilingues libre et open source de l'équipe Index de bilibili. C'est le moteur par défaut de cette application, sans lequel elle n'existerait pas.

## Fonctionnalités

- **Écran d'accueil façon Google Traduction** — l'application s'ouvre directement sur la traduction : grande carte de saisie, langue source à gauche (avec détection automatique), langue cible à droite, et bouton d'inversion au centre qui échange les langues et replace la traduction dans la zone de saisie.
- **Traduction instantanée + formelle** — pendant la saisie, un modèle léger (`Index-Translate-2B`) traduit en temps réel ; appuyez sur **Entrée** pour passer au grand modèle (`Index-Translate-35B-A3B`) et obtenir la traduction formelle.
- **Zone de résultat affichée seulement au besoin** — dès qu'il y a du texte à traduire, un petit séparateur et la carte de résultat glissent sous la saisie ; copie, langue détectée et badge de modèle (instantanée / formelle) inclus.
- **Favoris et historique** — deux petits boutons en haut à gauche ouvrent les Favoris et l'Historique. Après une traduction formelle (Entrée), vous pouvez mettre en favori cette paire entrée/sortie ; les traductions formelles sont enregistrées automatiquement dans l'historique (jusqu'à 200 entrées, supprimables une à une ou en totalité).
- **Boutons provisoires** — les boutons « Traduire », micro et caméra sont disposés sous la ligne de langues comme dans Google Traduction. En v0.2.0, ils affichent la bulle « Bientôt disponible — restez à l'écoute ».
- **Material You** — couleur dynamique sur Android 12+, avec une palette Material 3 bleue de secours inspirée des sites *wugniu_zyinzozin* / *wugniu_yundu*. Contrôles segmentés à bulle animée par ressort, effet d'appui, bouton d'inversion rotatif, panneau de résultat extensible, transitions d'écran coulissantes et bulle d'information en forme de pilule.
- **Paramètres** — Clair / Sombre / Suivre le système (par défaut) ; langue de l'application (système, English, 简体中文, 繁體中文, 日本語, Français, Deutsch).
- **Moteur de traduction** — Paramètres → Moteur de traduction. Index Translate est prérempli par défaut (`https://index-translate.bilibili.com/v1`, modèle formel `Index-Translate-35B-A3B`, modèle instantané `Index-Translate-2B`) ; vous pouvez passer à n'importe quel point de terminaison compatible OpenAI avec votre URL de base, votre clé API et votre modèle. Les réglages restent sur l'appareil.
- **Vérification automatique des mises à jour** — vérifie silencieusement les GitHub Releases au lancement. Si une version plus récente existe, une boîte de dialogue propose **Mettre à jour** (ouvre la page GitHub Release correspondante) et **Plus tard** (cette version reste silencieuse tant qu'elle est la plus récente ; une version ultérieure déclenchera à nouveau l'alerte).

## Téléchargement et installation

1. Ouvrez la [dernière version](https://github.com/SiqYin/furi-free-translate/releases/latest).
2. Téléchargez `furi-free-translate-<version>.apk` (un fichier `.sha256` est fourni pour vérification).
3. Installez-le sur Android 8.0+ (sources inconnues autorisées). Aucun compte, aucune publicité, aucun pistage.

## Moteur de traduction

| Niveau | Modèle par défaut | Déclenchement |
|---|---|---|
| Léger (instantané) | `Index-Translate-2B` | Automatiquement pendant la saisie (avec anti-rebond) |
| Formel (grand modèle) | `Index-Translate-35B-A3B` | Appui sur **Entrée** / action d'envoi du clavier |

Le point de terminaison par défaut est l'API publique gratuite d'Index Translate (`https://index-translate.bilibili.com/v1`, `/chat/completions` compatible OpenAI, sans clé API). Pour utiliser votre propre modèle, allez dans **Paramètres → Moteur de traduction → Modèle personnalisé** et saisissez une URL de base compatible OpenAI, une clé API, le modèle formel et (facultativement) le modèle instantané. Le formulaire est prérempli avec les valeurs d'Index Translate : ne modifiez que ce qui est nécessaire.

## Signature et mises à jour sur place

- Clé de signature permanente (hors Git) : empreinte SHA-256 du certificat `8F:F2:29:19:BB:CC:64:F4:2C:AE:08:8C:B1:D1:E1:89:4C:4A:75:46:43:BC:E4:10:10:11:B9:F9:2E:C4:D0:24`.
- Chaque future version conserve le même `applicationId` (`com.siqyin.furitranslate`), la même clé de signature et un `versionCode` incrémenté : elle s'installe par-dessus la version précédente en conservant réglages, clé API, favoris et historique.

## Compiler depuis les sources

Prérequis : JDK 17, Android SDK Platform 35, Build-Tools 35.0.0.

```bash
git clone https://github.com/SiqYin/furi-free-translate.git
cd furi-free-translate

# Tests unitaires (32 cas)
./gradlew testDebugUnitTest

# APK de débogage
./gradlew assembleDebug

# APK de version signé : créer keystore.properties
#   storeFile=furi-release.jks
#   storePassword=...
#   keyAlias=furi
#   keyPassword=...
# ou définir KEYSTORE_PATH / KEYSTORE_PASSWORD / KEY_ALIAS / KEY_PASSWORD
./gradlew assembleRelease
```

Pousser un tag tel que `v0.1.0` déclenche le workflow GitHub Actions : tests → build de l'APK signé avec la clé permanente stockée dans les secrets du dépôt → vérification par `apksigner` → publication de la GitHub Release avec l'APK et son fichier SHA-256.

## Structure du projet

```
app/src/main/java/com/siqyin/furitranslate/
├── core/                 Langues (catalogue, règles d'échange, détection hors ligne) · Prompts
├── data/prefs/           Préférences DataStore, favoris et historique
├── data/translate/       TranslationEngine compatible OpenAI (niveaux instantané / formel)
├── data/update/          Vérificateur GitHub Release + règles SemVer / version ignorée
└── ui/                   ViewModel, thème Material You, composants et écrans
app/src/main/res/values*/ 6 langues d'interface : en, zh-CN, zh-TW, ja, fr, de
app/src/test/             Tests unitaires (langues, prompts, moteur, mises à jour, listes)
.github/workflows/        CI : tests, build signé, publication de la GitHub Release
```

## Licence

[MIT](LICENSE) © 2026 SiqYin

## Remerciements

- **[Index Translate](https://github.com/bilibili/Index-Translate)** par l'équipe Index de bilibili — la famille de modèles de traduction libre et open source, moteur par défaut de cette application. Merci de rendre une traduction de haute qualité gratuite pour tous.
- Références de mouvement et de palette : [wugniu_zyinzozin](https://github.com/SiqYin/wugniu_zyinzozin) et [wugniu_yundu](https://github.com/SiqYin/wugniu_yundu).
