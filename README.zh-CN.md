<p align="center">
  <a href="README.md">English</a> &nbsp;·&nbsp;
  <a href="README.zh-CN.md"><strong>[ 简体中文 ]</strong></a> &nbsp;·&nbsp;
  <a href="README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp;
  <a href="README.ja.md">日本語</a> &nbsp;·&nbsp;
  <a href="README.fr.md">Français</a> &nbsp;·&nbsp;
  <a href="README.de.md">Deutsch</a>
</p>

<p align="center">
  <img src="assets/icon.png" width="128" alt="弗利免费翻译图标" />
</p>

<h1 align="center">弗利免费翻译</h1>
<p align="center"><strong>Furi Free Translate · フリー無料翻訳</strong><br>免费开源的 AI 翻译软件 · Material You 设计 · 内嵌 Index Translate</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="最新版本" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Design-Material%20You-2D5F8B" alt="Material You" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT 许可" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ 下载最新版 APK</strong></a>
</p>

> **名字的由来**：“弗利”是英文 **free** 的音译，英文名 **Furi** 则源自日语 **フリー**（*furī*，对英语 free 的音译），日文名 **フリー無料翻訳** 把“免费翻译”直接写了出来。免费使用，也自由开源。

> [!TIP]
> **特别鸣谢 [Index Translate](https://github.com/bilibili/Index-Translate)** —— bilibili Index 团队开源的免费多语言翻译大模型系列。它是本应用默认的翻译引擎，没有它就没有这个应用。

## 功能特性

- **谷歌翻译式主界面** —— 打开即进入翻译界面：大尺寸输入窗口；左下为输入语言（支持自动检测），右下为输出语言；中间双向箭头可一键互换两种语言，有译文时译文会回填到输入框。
- **实时翻译 + 正式翻译** —— 输入时自动使用轻量模型（`Index-Translate-2B`）实时翻译；按下 **Enter** 后切换到大模型（`Index-Translate-35B-A3B`）进行正式翻译。
- **按需出现的输出栏** —— 输入文本后，输入区下方才滑入一条小分割条和输出栏；支持复制、语言检测提示与「实时 / 正式」模型标识。
- **收藏与历史记录** —— 左上角两个小按钮分别进入收藏和历史记录。按 Enter 产生正式译文后，可一键收藏这一组输入与输出；正式翻译会自动写入历史记录（最多 200 条，可单条删除或清空）。
- **占位按钮** —— 语言行下方按谷歌翻译布局放置了「立即翻译」、麦克风、相机三个按钮；0.2.0 版本点击会弹出气泡提示「暂未开放，敬请期待」。
- **Material You** —— Android 12+ 动态取色，回退色板取自 *wugniu_zyinzozin* / *wugniu_yundu* 参考站点的蓝色 Material 3 配色。弹簧气泡分段控件、按压缩放、互换按钮旋转、输出栏展开、页面滑动过渡与胶囊气泡提示等流畅动效。
- **设置** —— 明色 / 暗色 / 跟随系统（默认跟随系统）；界面语言（跟随系统、English、简体中文、繁體中文、日本語、Français、Deutsch）。
- **翻译引擎** —— 设置 → 翻译引擎。默认已填好 Index Translate（`https://index-translate.bilibili.com/v1`，正式模型 `Index-Translate-35B-A3B`，实时模型 `Index-Translate-2B`）；也可以切换为自定义模型，填写任意 OpenAI 兼容接口地址、API Key 与模型名。配置只保存在本机。
- **自动检测更新** —— 启动时静默检查 GitHub Release。发现新版本自动弹窗：**立即更新** 跳转到对应的 GitHub Release 页面；**暂不更新** 后，该版本存续期间不再主动提醒，但检测到更新的版本时仍会再次弹窗。

## 下载与安装

1. 打开 [最新版本 Release](https://github.com/SiqYin/furi-free-translate/releases/latest)。
2. 下载 `furi-free-translate-<版本号>.apk`（同时提供 `.sha256` 校验文件）。
3. 在 Android 8.0 及以上设备安装（需允许安装未知来源应用）。无需登录、无广告、无追踪。

## 翻译引擎

| 档位 | 默认模型 | 触发时机 |
|---|---|---|
| 轻量（实时） | `Index-Translate-2B` | 输入时自动触发（带防抖） |
| 正式（大模型） | `Index-Translate-35B-A3B` | 按下 **Enter** 或输入法发送键时 |

默认接口为 Index Translate 免费公共 API（`https://index-translate.bilibili.com/v1`，OpenAI 兼容 `/chat/completions`，无需 API Key）。如需使用自己的模型，进入 **设置 → 翻译引擎 → 自定义模型**，填写 OpenAI 兼容的接口地址、API Key、正式模型与实时模型（可选）。表单默认预填 Index Translate 的值，只需改动需要的地方。

## 签名与覆盖安装

- 永久发布签名密钥（不入 Git）：证书 SHA-256 为 `8F:F2:29:19:BB:CC:64:F4:2C:AE:08:8C:B1:D1:E1:89:4C:4A:75:46:43:BC:E4:10:10:11:B9:F9:2E:C4:D0:24`。
- 后续版本沿用同一 `applicationId`（`com.siqyin.furitranslate`）、同一签名密钥并递增 `versionCode`，可直接覆盖安装，保留设置、API Key、收藏与历史记录。

## 从源码构建

环境要求：JDK 17、Android SDK Platform 35、Build-Tools 35.0.0。

```bash
git clone https://github.com/SiqYin/furi-free-translate.git
cd furi-free-translate

# 单元测试（32 项）
./gradlew testDebugUnitTest

# 调试版 APK
./gradlew assembleDebug

# 正式签名 APK：可创建 keystore.properties
#   storeFile=furi-release.jks
#   storePassword=...
#   keyAlias=furi
#   keyPassword=...
# 或设置环境变量 KEYSTORE_PATH / KEYSTORE_PASSWORD / KEY_ALIAS / KEY_PASSWORD
./gradlew assembleRelease
```

推送形如 `v0.1.0` 的标签会触发 GitHub Actions：运行测试 → 用仓库 Secrets 中的永久密钥构建签名 Release APK → `apksigner` 验签 → 发布 GitHub Release 并附带 APK 与 SHA-256 文件。

## 项目结构

```
app/src/main/java/com/siqyin/furitranslate/
├── core/                 语言目录、互换规则、离线语言检测 · Prompt 构建
├── data/prefs/           DataStore 偏好、收藏与历史记录
├── data/translate/       OpenAI 兼容翻译引擎（实时 / 正式两档）
├── data/update/          GitHub Release 更新检查 + SemVer 与跳过版本规则
└── ui/                   ViewModel、Material You 主题、组件与页面
app/src/main/res/values*/ 6 种界面语言：en、zh-CN、zh-TW、ja、fr、de
app/src/test/             单元测试（语言、Prompt、引擎、更新、记录列表）
.github/workflows/        CI：测试、签名构建、发布 GitHub Release
```

## 开源许可

[MIT](LICENSE) © 2026 SiqYin

## 致谢

- **[Index Translate](https://github.com/bilibili/Index-Translate)**（bilibili Index 团队）—— 免费开源的翻译大模型系列，也是本应用默认的引擎。感谢让高质量翻译对所有人免费。
- 界面动效与配色参考：[wugniu_zyinzozin](https://github.com/SiqYin/wugniu_zyinzozin)、[wugniu_yundu](https://github.com/SiqYin/wugniu_yundu)。
