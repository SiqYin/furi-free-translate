<p align="center">
  <a href="README.md">English</a> &nbsp;·&nbsp;
  <a href="README.zh-CN.md">简体中文</a> &nbsp;·&nbsp;
  <a href="README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp;
  <a href="README.ja.md"><strong>[ 日本語 ]</strong></a> &nbsp;·&nbsp;
  <a href="README.fr.md">Français</a> &nbsp;·&nbsp;
  <a href="README.de.md">Deutsch</a>
</p>

<p align="center">
  <img src="assets/icon.png" width="128" alt="フリー無料翻訳 アイコン" />
</p>

<h1 align="center">フリー無料翻訳</h1>
<p align="center"><strong>Furi Free Translate · 弗利免费翻译</strong><br>Material You デザインの無料オープンソース AI 翻訳アプリ · Index Translate 搭載</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="最新リリース" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Design-Material%20You-2D5F8B" alt="Material You" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT ライセンス" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ 最新版 APK をダウンロード</strong></a>
</p>

> **名前の由来**：英語名の **Furi** は、英語の **free** を日本語の **フリー**（*furī*）と音写したものに由来します。日本語名 **フリー無料翻訳** は「無料の翻訳」をそのまま表し、中国語名 **弗利免费翻译** の「弗利（Fú lì）」も *free* に近い響きです。無料で使えて、オープンソースでもあります。

> [!TIP]
> **Special Thanks: [Index Translate](https://github.com/bilibili/Index-Translate)** —— bilibili Index チームによる無料・オープンソースの多言語翻訳モデルファミリーです。本アプリの既定の翻訳エンジンであり、これなしには本アプリは存在しません。

## 機能

- **Google 翻訳風のメイン画面** —— 起動するとすぐに翻訳画面を表示。大きな入力欄、左下に翻訳元言語（自動検出対応）、右下に翻訳先言語、中央の双方向矢印で言語をワンタップ交換（訳文があれば入力欄へ戻します）。
- **リアルタイム翻訳 + 正式翻訳** —— 入力中は軽量モデル（`Index-Translate-2B`）で即時翻訳し、**Enter** キーを押すと大型モデル（`Index-Translate-35B-A3B`）による正式翻訳に切り替わります。
- **必要なときだけ現れる出力欄** —— テキストを入力すると、入力エリアの下に小さな区切りバーと出力カードがスライドイン。コピー、検出言語の表示、リアルタイム／正式のモデルバッジを備えます。
- **お気に入りと履歴** —— 左上の 2 つの小さなボタンからお気に入りと履歴を開けます。Enter による正式翻訳のあとにその入力・出力ペアをブックマークでき、正式翻訳は自動的に履歴へ保存されます（最大 200 件、1 件ずつ削除または一括削除が可能）。
- **プレースホルダーのボタン** —— 言語行の下に「今すぐ翻訳」、マイク、カメラの 3 ボタンを Google 翻訳風に配置。v0.2.0 ではプレースホルダーで、タップすると「現在準備中です。お楽しみに」というバブル通知が表示されます。
- **Material You** —— Android 12 以降で動的カラーに対応し、フォールバックは *wugniu_zyinzozin* / *wugniu_yundu* を参考にした青系 Material 3 パレット。スプリングで動くバブル式セグメントコントロール、押下時のスケール、回転する交換ボタン、出力パネルの展開、画面スライド遷移、ピル型バブル通知などの滑らかなモーション。
- **設定** —— ライト／ダーク／システムに従う（既定はシステム）。表示言語（システムに従う、English、简体中文、繁體中文、日本語、Français、Deutsch）。
- **翻訳エンジン** —— 設定 → 翻訳エンジン。既定では Index Translate が入力済み（`https://index-translate.bilibili.com/v1`、正式モデル `Index-Translate-35B-A3B`、リアルタイムモデル `Index-Translate-2B`）。OpenAI 互換のエンドポイント URL・API キー・モデルを指定してカスタムモデルに切り替えることもできます。設定は端末内にのみ保存されます。
- **自動アップデート確認** —— 起動時に GitHub Release を静かに確認します。新しいバージョンがあるとダイアログを表示し、**今すぐ更新**（該当する GitHub Release ページを開く）と **あとで**（そのバージョンが最新である間は再表示しない／さらに新しいバージョンが現れれば再表示）を選べます。

## ダウンロードとインストール

1. [最新リリース](https://github.com/SiqYin/furi-free-translate/releases/latest) を開きます。
2. `furi-free-translate-<バージョン>.apk` をダウンロードします（`.sha256` 検証ファイル付き）。
3. Android 8.0 以降の端末にインストールします（提供元不明アプリの許可が必要）。アカウント不要・広告なし・追跡なし。

## 翻訳エンジン

| 階層 | 既定モデル | 実行タイミング |
|---|---|---|
| 軽量（リアルタイム） | `Index-Translate-2B` | 入力中に自動実行（デバウンス付き） |
| 正式（大型） | `Index-Translate-35B-A3B` | **Enter** キー／IME の送信アクション時 |

既定のエンドポイントは Index Translate の無料公開 API（`https://index-translate.bilibili.com/v1`、OpenAI 互換 `/chat/completions`、API キー不要）です。自分のモデルを使う場合は **設定 → 翻訳エンジン → カスタムモデル** で、OpenAI 互換のベース URL、API キー、正式モデル、リアルタイムモデル（任意）を入力します。フォームには Index Translate の値が事前入力されているので、必要な箇所だけ変更できます。

## 署名と上書きインストール

- 恒久的なリリース署名キー（Git には含めません）：証明書 SHA-256 は `8F:F2:29:19:BB:CC:64:F4:2C:AE:08:8C:B1:D1:E1:89:4C:4A:75:46:43:BC:E4:10:10:11:B9:F9:2E:C4:D0:24`。
- 今後のバージョンも同じ `applicationId`（`com.siqyin.furitranslate`）、同じ署名キー、増加する `versionCode` を維持するため、上書きインストールでき、設定・API キー・お気に入り・履歴が保持されます。

## ソースからビルド

必要な環境：JDK 17、Android SDK Platform 35、Build-Tools 35.0.0。

```bash
git clone https://github.com/SiqYin/furi-free-translate.git
cd furi-free-translate

# ユニットテスト（32 件）
./gradlew testDebugUnitTest

# デバッグ APK
./gradlew assembleDebug

# 署名付きリリース APK：keystore.properties を作成するか
#   storeFile=furi-release.jks
#   storePassword=...
#   keyAlias=furi
#   keyPassword=...
# 環境変数 KEYSTORE_PATH / KEYSTORE_PASSWORD / KEY_ALIAS / KEY_PASSWORD を設定
./gradlew assembleRelease
```

`v0.1.0` のようなタグをプッシュすると GitHub Actions が起動し、テスト → リポジトリの Secrets にある恒久キーで署名付き Release APK をビルド → `apksigner` で検証 → APK と SHA-256 ファイルを添えて GitHub Release を公開します。

## プロジェクト構成

```
app/src/main/java/com/siqyin/furitranslate/
├── core/                 言語カタログ、交換ルール、オフライン言語検出 · プロンプト生成
├── data/prefs/           DataStore 設定、お気に入り・履歴レコード
├── data/translate/       OpenAI 互換 TranslationEngine（リアルタイム / 正式の 2 階層）
├── data/update/          GitHub Release チェッカー + SemVer・スキップ版ルール
└── ui/                   ViewModel、Material You テーマ、コンポーネント、画面
app/src/main/res/values*/ 6 言語の UI：en、zh-CN、zh-TW、ja、fr、de
app/src/test/             ユニットテスト（言語、プロンプト、エンジン、更新、レコードリスト）
.github/workflows/        CI：テスト、署名ビルド、GitHub Release 公開
```

## ライセンス

[MIT](LICENSE) © 2026 SiqYin

## 謝辞

- **[Index Translate](https://github.com/bilibili/Index-Translate)**（bilibili Index チーム）—— 無料・オープンソースの翻訳モデルファミリーであり、本アプリの既定エンジンです。高品質な翻訳を誰でも無料で使えるようにしてくださり、ありがとうございます。
- UI モーションと配色の参考：[wugniu_zyinzozin](https://github.com/SiqYin/wugniu_zyinzozin)、[wugniu_yundu](https://github.com/SiqYin/wugniu_yundu)。
