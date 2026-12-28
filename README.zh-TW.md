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
<p align="center"><strong>Furi Free Translate · フリー無料翻訳</strong><br>免費開源的 AI 翻譯軟體 · Material You 設計 · 內嵌 Index Translate</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="最新版本" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Design-Material%20You-2D5F8B" alt="Material You" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT 授權" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ 下載最新版 APK</strong></a>
</p>

> **名字的由來**：「弗利」是英文 **free** 的音譯，英文名 **Furi** 源自日語 **フリー**（*furī*，對英語 free 的音譯），日文名 **フリー無料翻訳** 直接把「免費翻譯」寫了出來。免費使用，也自由開源。

> [!TIP]
> **特別感謝 [Index Translate](https://github.com/bilibili/Index-Translate)** —— bilibili Index 團隊開源的免費多語言翻譯大型模型系列。它是本應用程式預設的翻譯引擎，沒有它就沒有這個應用程式。

## 功能特色

- **Google 翻譯式主介面** —— 開啟即進入翻譯介面：大尺寸輸入視窗；左下為輸入語言（支援自動偵測），右下為輸出語言；中間雙向箭頭可一鍵互換兩種語言，有譯文時譯文會回填到輸入框。
- **即時翻譯 + 正式翻譯** —— 輸入時自動使用輕量模型（`Index-Translate-2B`）即時翻譯；按下 **Enter** 後切換至大型模型（`Index-Translate-35B-A3B`）進行正式翻譯。
- **需要時才出現的輸出欄** —— 輸入文字後，輸入區下方才滑入一條小分隔條與輸出欄；支援複製、語言偵測提示與「即時 / 正式」模型標示。
- **收藏與歷史記錄** —— 左上角兩個小按鈕分別進入收藏與歷史記錄。按 Enter 產生正式譯文後，可一鍵收藏這組輸入與輸出；正式翻譯會自動寫入歷史記錄（最多 200 筆，可單筆刪除或清除）。
- **預留按鈕** —— 語言列下方依 Google 翻譯版面配置了「立即翻譯」、麥克風、相機三個按鈕；0.2.0 版點擊會彈出氣泡提示「暫未開放，敬請期待」。
- **Material You** —— Android 12+ 動態取色，回退色板取自 *wugniu_zyinzozin* / *wugniu_yundu* 參考網站的藍色 Material 3 配色。彈簧氣泡分段控制項、按壓縮放、互換按鈕旋轉、輸出欄展開、頁面滑動轉場與膠囊氣泡提示等流暢動效。
- **設定** —— 淺色 / 深色 / 跟隨系統（預設跟隨系統）；介面語言（跟隨系統、English、简体中文、繁體中文、日本語、Français、Deutsch）。
- **翻譯引擎** —— 設定 → 翻譯引擎。預設已填好 Index Translate（`https://index-translate.bilibili.com/v1`，正式模型 `Index-Translate-35B-A3B`，即時模型 `Index-Translate-2B`）；也可切換為自訂模型，填寫任意 OpenAI 相容介面位址、API Key 與模型名稱。設定只儲存在本機。
- **自動檢查更新** —— 啟動時靜默檢查 GitHub Release。發現新版本自動彈窗：**立即更新** 跳轉至對應的 GitHub Release 頁面；**暫不更新** 後，該版本存續期間不再主動提醒，但偵測到更新的版本時仍會再次彈窗。

## 下載與安裝

1. 開啟 [最新版本 Release](https://github.com/SiqYin/furi-free-translate/releases/latest)。
2. 下載 `furi-free-translate-<版本號>.apk`（同時提供 `.sha256` 校驗檔）。
3. 在 Android 8.0 以上裝置安裝（需允許安裝未知來源應用程式）。無需登入、無廣告、無追蹤。

## 翻譯引擎

| 等級 | 預設模型 | 觸發時機 |
|---|---|---|
| 輕量（即時） | `Index-Translate-2B` | 輸入時自動觸發（含防抖） |
| 正式（大型） | `Index-Translate-35B-A3B` | 按下 **Enter** 或輸入法傳送鍵時 |

預設介面為 Index Translate 免費公共 API（`https://index-translate.bilibili.com/v1`，OpenAI 相容 `/chat/completions`，無需 API Key）。若想使用自己的模型，請進入 **設定 → 翻譯引擎 → 自訂模型**，填寫 OpenAI 相容的介面位址、API Key、正式模型與即時模型（選填）。表單預設預填 Index Translate 的值，只需修改需要的地方。

## 簽章與覆蓋安裝

- 永久發布簽章金鑰（不入 Git）：憑證 SHA-256 為 `8F:F2:29:19:BB:CC:64:F4:2C:AE:08:8C:B1:D1:E1:89:4C:4A:75:46:43:BC:E4:10:10:11:B9:F9:2E:C4:D0:24`。
- 後續版本沿用相同 `applicationId`（`com.siqyin.furitranslate`）、相同簽章金鑰並遞增 `versionCode`，可直接覆蓋安裝，保留設定、API Key、收藏與歷史記錄。

## 從原始碼建置

環境需求：JDK 17、Android SDK Platform 35、Build-Tools 35.0.0。

```bash
git clone https://github.com/SiqYin/furi-free-translate.git
cd furi-free-translate

# 單元測試（32 項）
./gradlew testDebugUnitTest

# 偵錯版 APK
./gradlew assembleDebug

# 正式簽章 APK：可建立 keystore.properties
#   storeFile=furi-release.jks
#   storePassword=...
#   keyAlias=furi
#   keyPassword=...
# 或設定環境變數 KEYSTORE_PATH / KEYSTORE_PASSWORD / KEY_ALIAS / KEY_PASSWORD
./gradlew assembleRelease
```

推送形如 `v0.1.0` 的標籤會觸發 GitHub Actions：執行測試 → 以儲存庫 Secrets 中的永久金鑰建置簽章 Release APK → `apksigner` 驗簽 → 發布 GitHub Release 並附上 APK 與 SHA-256 檔案。

## 專案結構

```
app/src/main/java/com/siqyin/furitranslate/
├── core/                 語言目錄、互換規則、離線語言偵測 · Prompt 建構
├── data/prefs/           DataStore 偏好、收藏與歷史記錄
├── data/translate/       OpenAI 相容翻譯引擎（即時 / 正式兩級）
├── data/update/          GitHub Release 更新檢查 + SemVer 與略過版本規則
└── ui/                   ViewModel、Material You 主題、元件與頁面
app/src/main/res/values*/ 6 種介面語言：en、zh-CN、zh-TW、ja、fr、de
app/src/test/             單元測試（語言、Prompt、引擎、更新、記錄清單）
.github/workflows/        CI：測試、簽章建置、發布 GitHub Release
```

## 開源授權

[MIT](LICENSE) © 2026 SiqYin

## 致謝

- **[Index Translate](https://github.com/bilibili/Index-Translate)**（bilibili Index 團隊）—— 免費開源的翻譯大型模型系列，也是本應用程式預設的引擎。感謝讓高品質翻譯對所有人免費。
- 介面動效與配色參考：[wugniu_zyinzozin](https://github.com/SiqYin/wugniu_zyinzozin)、[wugniu_yundu](https://github.com/SiqYin/wugniu_yundu)。
