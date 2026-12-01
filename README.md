<div align="center">
  <img src="docs/assets/icon.png" alt="KongdaoCat" width="84" height="84" />
  <h1>KongdaoCat — 开源 3D 桌面打字小黑猫 & AI 伴侣</h1>
  <p>
    <strong>免费开源的 3D / 2D 透明置顶桌面打字小猫 & AI 编程伴侣<br>轻量 Rust + Tauri v2 打造 · 甩抛物理 · 桌面漫游 · 睡觉模式 · 自定义形象 · AI 伴侣联动 · OBS 免抠像</strong>
  </p>

  <p>
    <strong>简体中文</strong> &nbsp;·&nbsp; <a href="docs/i18n/README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp; <a href="./README.en.md">English</a> &nbsp;·&nbsp; <a href="docs/i18n/README.ja.md">日本語</a> &nbsp;·&nbsp; <a href="docs/i18n/README.ko.md">한국어</a> &nbsp;·&nbsp; <a href="docs/i18n/README.de.md">Deutsch</a> &nbsp;·&nbsp; <a href="docs/i18n/README.es.md">Español</a> &nbsp;·&nbsp; <a href="docs/i18n/README.pt-BR.md">Português</a> &nbsp;·&nbsp; <a href="docs/i18n/README.ru.md">Русский</a>
  </p>

  <p>
    <a href="https://kongdaokeji.top/"><img src="https://img.shields.io/badge/Website-kongdaokeji.top-d4f044?style=flat-square&logo=googlechrome&logoColor=111" alt="Website" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/releases/latest"><img src="https://img.shields.io/github/v/release/kongdaokeji/KongdaoCat?style=flat-square&color=38bdf8" alt="Latest Release" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/blob/main/LICENSE"><img src="https://img.shields.io/github/license/kongdaokeji/KongdaoCat?style=flat-square&color=22c55e" alt="MIT License" /></a>
    <img src="https://img.shields.io/badge/Platform-Windows%2011%2F10-818cf8?style=flat-square" alt="Platform" />
  </p>
</div>

## 🖼 应用截图

<table>
  <tr>
    <td align="center" width="25%" valign="top"><img src="docs/product/3d.png" alt="3D 立体形态" width="240" /><br /><sub>3D 立体形态</sub></td>
    <td align="center" width="25%" valign="top"><img src="docs/product/2d.png" alt="2D 经典形态" width="240" /><br /><sub>2D 经典形态</sub></td>
  </tr>
  <tr>
    <td align="center" width="25%" valign="top"><img src="docs/product/typing.png" alt="打字实时互动" width="240" /><br /><sub>打字实时互动</sub></td>
    <td align="center" width="25%" valign="top"><img src="docs/product/ui-menu.png" alt="空岛蓝设置面板" width="240" /><br /><sub>空岛蓝设置面板</sub></td>
  </tr>
</table>

---

## ✨ 功能特性

- **打字 / 鼠标互动**：跟随输入做出动作与表情，输密码自动闭眼
- **3D / 2D 双形态**：三渲二 3D 与经典 2D 像素风自由切换，3 款内置花色（小黑猫 / 布偶猫 / 大肥鱼），另支持自定义形象
- **甩抛弹射**：按住快速甩出，抛物线飞行、边缘弹跳、滑行落地；双击也可弹飞
- **桌面漫游**：闲置时沿屏幕底部散步，走到边缘探头张望
- **睡觉模式**：一键安静入睡，提醒静音、偶尔说梦话，拿起即醒
- **自定义形象**：导入透明 PNG / GIF / WebP 作为宠物外观
- **AI 伴侣联动**：本地 AI 编程助手状态联动（思考 / 工作中 / 等待确认 / 完成 / 出错），离席自动系统通知
- **OBS 透明源**：直播画面免抠像透明挂件
- **多语言**：简中 / 繁中 / 英 / 日 / 韩 / 德 / 西 / 葡 / 俄 9 种语言

---

## 📥 下载

### 🪟 Windows 10 / 11（x64 单文件，免安装）

| 渠道 | 链接 |
|---|---|
| GitHub Release | [v3.0.1 · KongdaoCat.exe](https://github.com/kongdaokeji/KongdaoCat/releases/latest) |

### 其他平台（macOS / Linux / Android）

多平台源码已就绪，官方构建包将在后续版本发布；当前可从源码自行构建。

---

## 🛠 从源码构建（Windows）

```bash
git clone https://github.com/kongdaokeji/KongdaoCat.git
npm install
npm run tauri build -- --no-bundle  # 产物：src-tauri/target/release/KongdaoCat.exe
```

需要 Node.js 18+、Rust stable 与 WebView2 Runtime。macOS / Linux（含麒麟 V10）与 Android 构建链路见 `src-kylin/` 与 `android/` 目录。

---

## 🎬 实机演示

<table>
  <tr>
    <td align="center" width="50%" valign="top"><img src="docs/wake-pet-demo.webp" alt="wake demo" width="380" /><br /><sub>午睡打盹 → 吵醒起床气 → 摸头呼噜消气</sub></td>
    <td align="center" width="50%" valign="top"><img src="docs/whale-demo.webp" alt="whale demo" width="300" /><br /><sub>大肥鱼形态：鼠键尾三线同动。</sub></td>
  </tr>
</table>

---

## 💖 赞赏支持

如果这只小猫对你有帮助，欢迎请空岛喝杯奶茶 ☕ 你的支持是我们持续维护的动力，感谢每一位支持者！

<div align="center">

<img src="docs/assets/support.png" alt="support" width="280" />

</div>


## 💬 反馈与交流

遇到问题或有建议，欢迎加入 QQ 交流群，或直接在 GitHub 提交 Issue。

| | |
|---|---|
| **QQ Group** | 1137098404 |
| **Issues** | [GitHub Issues](https://github.com/kongdaokeji/KongdaoCat/issues) |
| **Discussions** | [交流区 / Community](https://github.com/kongdaokeji/KongdaoCat/discussions) |

---

<div align="center">

<a href="https://star-history.com/#kongdaokeji/KongdaoCat&type=date&legend=bottom-right">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=kongdaokeji/KongdaoCat&type=date&theme=dark&legend=bottom-right" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=kongdaokeji/KongdaoCat&type=date&legend=bottom-right" />
    <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=kongdaokeji/KongdaoCat&type=date&legend=bottom-right" />
  </picture>
</a>

</div>

---

## 📄 许可证

本项目基于 [MIT License](./LICENSE) 开源，在此感谢上游开源项目的贡献。
