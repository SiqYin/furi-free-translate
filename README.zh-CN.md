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
<p align="center"><strong>Furi Free Translate · フリー無料翻訳</strong><br>支持 Android / Windows / Linux 的免费开源 AI 翻译软件 · Material You 设计 · 内嵌 Index Translate</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><img src="https://img.shields.io/github/v/release/SiqYin/furi-free-translate?label=Release&color=2D5F8B" alt="最新版本" /></a>
  <img src="https://img.shields.io/badge/Platforms-Android%20%7C%20Windows%20%7C%20Linux-2D5F8B" alt="Android | Windows | Linux" />
  <img src="https://img.shields.io/badge/Languages-151-3DDC84" alt="151 种语言" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT 许可" /></a>
</p>

<p align="center">
  <a href="https://github.com/SiqYin/furi-free-translate/releases/latest"><strong>⬇ 下载最新版本（APK / Windows / Linux）</strong></a>
</p>

> **名字的由来**：“弗利”是英文 **free** 的音译，英文名 **Furi** 则源自日语 **フリー**（*furī*，对英语 free 的音译），日文名 **フリー無料翻訳** 把“免费翻译”直接写了出来。免费使用，也自由开源。

> [!TIP]
> **特别鸣谢 [Index Translate](https://github.com/bilibili/Index-Translate)** —— bilibili Index 团队开源的免费多语言与多模态翻译大模型系列。它是本应用默认的翻译引擎，没有它就没有这个应用。

## 功能特性

- **谷歌翻译式主界面** —— 打开即进入翻译界面：大尺寸输入窗口；左下为输入语言（支持自动检测），右下为输出语言；中间双向箭头一键互换两种语言并回填译文。
- **全量收录 151 种语言** —— 完整覆盖 [Index-Translate 官方技术报告](https://arxiv.org/abs/2609.40181)（Appendix C：22 种核心 + 128 种扩展）的全部 **150 种语言/变体**，并保留繁体中文（`zh-TW`）。输入与输出列表均支持按母语名、中文名、英文名、短码与论文代码实时检索。
- **实时翻译 + 正式翻译** —— 输入时自动使用 `Index-Translate-2B` 实时翻译；按下 **Enter** 切换到 `Index-Translate-35B-A3B` 进行正式翻译。
- **相机 AR 实时悬浮翻译 & 图片翻译（v0.3.0）**：
  - **Android**：点击首页最右侧照相按钮即可申请摄像头权限，进入 **谷歌翻译式实时 AR 悬浮翻译**（CameraX + 端侧 ML Kit 定位文字块 + `Index-Translate-2B` 批量悬浮覆盖），支持一键切换为 **视觉直译** 模式（遇到阿拉伯语、俄语、泰语等脚本也会自动回退到原生多模态视觉 API）；**拍照或从相册选图**后自动提取原文并调用 `Index-Translate-35B-A3B` 正式翻译，支持译文覆盖/原图切换、复制、收藏、自动入历史与填入主页。
  - **Windows / Linux**：支持打开本地图片、粘贴剪贴板截图（`Ctrl+V`）与一键截取屏幕，调用 `Index-Translate-35B-A3B` 原生多模态接口端到端翻译。
- **Android / Windows / Linux 跨平台** —— 基于 Kotlin + Compose Multiplatform 三模块架构（`:shared` / `:app` / `:desktop`），Android 12+ 动态取色，桌面端沿用蓝色 Material 3 配色与流畅动效。
- **收藏与历史记录** —— 支持收藏正式译文与图片译文；正式翻译自动写入历史记录（上限 200 条）。
- **占位按钮说明** —— v0.3.0 中照相/图片按钮已正式启用；「立即翻译」胶囊与麦克风按钮仍为占位（「暂未开放，敬请期待」）。
- **设置、自定义引擎与自动更新** —— 明色 / 暗色 / 跟随系统；6 种界面语言（English、简体中文、繁體中文、日本語、Français、Deutsch）；支持接入任意 OpenAI 兼容 `/chat/completions` 接口；启动静默检测 GitHub Release 更新。

## 下载与安装

前往 [最新版本 Release](https://github.com/SiqYin/furi-free-translate/releases/latest)（所有文件均附带 `.sha256` 校验值）：

| 平台 | 文件 | 说明 |
|---|---|---|
| **Android 7.0+** | `furi-free-translate-<版本>.apk` | 永久签名，支持直接覆盖安装旧版本并保留数据 |
| **Windows x64** | `furi-free-translate-<版本>-windows-x64.msi` / `.zip` | 自带精简 JRE，无需单独安装 Java |
| **Linux x64** | `furi-free-translate-<版本>-linux-x64.deb` / `.tar.gz` | 自带精简 JRE；Debian/Ubuntu 推荐 `.deb` |

## 翻译引擎

| 档位 | 默认模型 | 触发时机 |
|---|---|---|
| 轻量（实时 / AR） | `Index-Translate-2B` | 输入实时防抖与相机实时取景 |
| 正式（文本 / 视觉） | `Index-Translate-35B-A3B` | 按下 **Enter**、拍照定格与桌面端图片翻译 |

默认接口为 Index Translate 免费公共 API（`https://index-translate.bilibili.com/v1`，OpenAI 兼容 `/chat/completions`，无需 API Key）。也可在 **设置 → 翻译引擎 → 自定义模型** 中接入自己的模型。

## 签名与覆盖安装（Android）

- 永久发布签名密钥（不入 Git）：证书 SHA-256 为 `8F:F2:29:19:BB:CC:64:F4:2C:AE:08:8C:B1:D1:E1:89:4C:4A:75:46:43:BC:E4:10:10:11:B9:F9:2E:C4:D0:24`。
- 后续版本沿用同一 `applicationId`（`com.siqyin.furitranslate`）、同一签名密钥与同一 DataStore 键名（`furi_prefs`），可直接覆盖安装保留全部数据。

## 从源码构建

环境要求：JDK 17；构建 `:app` 另需 Android SDK Platform 35 与 Build-Tools 35.0.0。

```bash
git clone https://github.com/SiqYin/furi-free-translate.git
cd furi-free-translate

# 运行全部单元测试
./gradlew :shared:desktopTest :app:testDebugUnitTest :desktop:test

# 构建 Android 正式签名 APK（需 keystore.properties 或环境变量）
./gradlew :app:assembleRelease

# 构建桌面端独立分发包 / 安装包
./gradlew :desktop:createDistributable
./gradlew :desktop:packageMsi   # Windows
./gradlew :desktop:packageDeb   # Linux
```

## 项目结构

```
shared/   Compose Multiplatform 共享模块（151 语言、Prompt、文本/多模态引擎、更新检查、6 语字串、Material You UI）
app/      Android 客户端（DataStore、CameraX + ML Kit AR 实时悬浮翻译与拍照翻译）
desktop/  Windows & Linux 桌面客户端（JSON 配置持久化、文件/剪贴板/截屏视觉翻译、jpackage）
assets/   品牌图标（icon.svg、icon.png、icon.ico）
.github/  三平台 CI & Release 工作流与发布说明
```

## 开源许可

[MIT](LICENSE) © 2026 SiqYin

## 致谢

- **[Index Translate](https://github.com/bilibili/Index-Translate)**（bilibili Index 团队）—— 免费开源的多语言与多模态翻译模型系列，也是本应用默认引擎。
- 界面动效与配色参考：[wugniu_zyinzozin](https://github.com/SiqYin/wugniu_zyinzozin)、[wugniu_yundu](https://github.com/SiqYin/wugniu_yundu)。
