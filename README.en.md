<div align="center">
  <img src="docs/assets/icon.png" alt="KongdaoCat" width="84" height="84" />
  <h1>KongdaoCat — Open-source 3D Desktop Typing Cat & AI Companion</h1>
  <p>
    <strong>Free & open-source transparent always-on-top desktop typing cat & AI coding companion<br>Lightweight Rust + Tauri v2 · Fling physics · Desktop wandering · Sleep mode · Custom model · AI companion sync · OBS overlay</strong>
  </p>

  <p>
    <a href="./README.md">简体中文</a> &nbsp;·&nbsp; <a href="docs/i18n/README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp; <strong>English</strong> &nbsp;·&nbsp; <a href="docs/i18n/README.ja.md">日本語</a> &nbsp;·&nbsp; <a href="docs/i18n/README.ko.md">한국어</a> &nbsp;·&nbsp; <a href="docs/i18n/README.de.md">Deutsch</a> &nbsp;·&nbsp; <a href="docs/i18n/README.es.md">Español</a> &nbsp;·&nbsp; <a href="docs/i18n/README.pt-BR.md">Português</a> &nbsp;·&nbsp; <a href="docs/i18n/README.ru.md">Русский</a>
  </p>

  <p>
    <a href="https://kongdaokeji.top/"><img src="https://img.shields.io/badge/Website-kongdaokeji.top-d4f044?style=flat-square&logo=googlechrome&logoColor=111" alt="Website" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/releases/latest"><img src="https://img.shields.io/github/v/release/kongdaokeji/KongdaoCat?style=flat-square&color=38bdf8" alt="Latest Release" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/blob/main/LICENSE"><img src="https://img.shields.io/github/license/kongdaokeji/KongdaoCat?style=flat-square&color=22c55e" alt="MIT License" /></a>
    <img src="https://img.shields.io/badge/Platform-Windows%2011%2F10-818cf8?style=flat-square" alt="Platform" />
  </p>
</div>

## 🖼 Screenshots

<table>
  <tr>
    <td align="center" width="25%" valign="top"><img src="docs/product/3d.png" alt="3D mode" width="240" /><br /><sub>3D mode</sub></td>
    <td align="center" width="25%" valign="top"><img src="docs/product/2d.png" alt="2D classic" width="240" /><br /><sub>2D classic</sub></td>
  </tr>
  <tr>
    <td align="center" width="25%" valign="top"><img src="docs/product/typing.png" alt="Live typing reaction" width="240" /><br /><sub>Live typing reaction</sub></td>
    <td align="center" width="25%" valign="top"><img src="docs/product/ui-menu.png" alt="Ice-blue settings panel" width="240" /><br /><sub>Ice-blue settings panel</sub></td>
  </tr>
</table>

---

## ✨ Features

- **Typing / mouse interaction** — reacts to your keystrokes with actions & expressions; auto-closes eyes when you type passwords
- **3D / 2D dual mode** — toon-shaded 3D and classic 2D, 3 built-in coats (Black / Ragdoll / Dafeiyu), plus custom skins
- **Fling physics** — drag & throw with ballistic flight, edge bouncing and skid; double-click to launch
- **Desktop wandering** — strolls along the screen bottom when idle, peeks at screen edges
- **Sleep mode** — one-click nap that mutes alerts, with occasional sleep-talk; pick it up to wake
- **Custom model** — import transparent PNG / GIF / WebP as the pet look
- **AI companion sync** — status sync with local AI coding assistants (thinking / working / waiting / done / error) + system notification when you are away
- **OBS overlay** — transparent, chroma-free source for live streaming
- **9 languages** — zh-CN / zh-TW / en / ja / ko / de / es / pt / ru

---

## 📥 Download

### 🪟 Windows 10 / 11 (x64 portable, no install)

| Channel | Link |
|---|---|
| GitHub Release | [v3.0.1 · KongdaoCat.exe](https://github.com/kongdaokeji/KongdaoCat/releases/latest) |

### Other platforms (macOS / Linux / Android)

Multi-platform sources are ready; official builds ship in a later release. Build from source in the meantime.

---

## 🛠 Build from source (Windows)

```bash
git clone https://github.com/kongdaokeji/KongdaoCat.git
npm install
npm run tauri build -- --no-bundle  # output: src-tauri/target/release/KongdaoCat.exe
```

Requires Node.js 18+, Rust stable and WebView2 Runtime. macOS / Linux (incl. Kylin V10) and Android toolchains live in `src-kylin/` and `android/`.

---

## 🎬 Live demo

<table>
  <tr>
    <td align="center" width="50%" valign="top"><img src="docs/wake-pet-demo.webp" alt="wake demo" width="380" /><br /><sub>Nap → grumpy wake-up → purr it away; BigFish form: mouse / keyboard / tail three-line sync.</sub></td>
    <td align="center" width="50%" valign="top"><img src="docs/whale-demo.webp" alt="whale demo" width="300" /><br /><sub>Nap → grumpy wake-up → purr it away; BigFish form: mouse / keyboard / tail three-line sync.</sub></td>
  </tr>
</table>

---

## 💖 Support

If this little cat helps you, buy Kongdao a milk tea ☕ Your support keeps development going — thanks to every supporter!

<div align="center">

<img src="docs/assets/support.png" alt="support" width="280" />

</div>


## 💬 Feedback

Found a bug or have an idea? Join our QQ group or open an Issue.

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

## 📄 License

Released under the [MIT License](./LICENSE). Credits to the upstream open-source project.
