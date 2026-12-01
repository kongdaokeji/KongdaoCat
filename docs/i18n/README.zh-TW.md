<div align="center">
  <img src="../assets/icon.png" alt="KongdaoCat" width="84" height="84" />
  <h1>KongdaoCat — 開源 3D 桌面打字小黑貓 & AI 伴侶</h1>
  <p>
    <strong>免費開源的 3D / 2D 透明置頂桌面打字小貓 & AI 程式開發伴侶<br>輕量 Rust + Tauri v2 打造 · 甩拋物理 · 桌面漫遊 · 睡覺模式 · 自訂形象 · AI 伴侶聯動 · OBS 免摳像</strong>
  </p>

  <p>
    <a href="../../README.md">简体中文</a> &nbsp;·&nbsp; <strong>繁體中文</strong> &nbsp;·&nbsp; <a href="../../README.en.md">English</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ja.md">日本語</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ko.md">한국어</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.de.md">Deutsch</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.es.md">Español</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.pt-BR.md">Português</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ru.md">Русский</a>
  </p>

  <p>
    <a href="https://kongdaokeji.top/"><img src="https://img.shields.io/badge/Website-kongdaokeji.top-d4f044?style=flat-square&logo=googlechrome&logoColor=111" alt="Website" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/releases/latest"><img src="https://img.shields.io/github/v/release/kongdaokeji/KongdaoCat?style=flat-square&color=38bdf8" alt="Latest Release" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/blob/main/LICENSE"><img src="https://img.shields.io/github/license/kongdaokeji/KongdaoCat?style=flat-square&color=22c55e" alt="MIT License" /></a>
    <img src="https://img.shields.io/badge/Platform-Windows%2011%2F10-818cf8?style=flat-square" alt="Platform" />
  </p>
</div>

## 🖼 應用截圖

<table>
  <tr>
    <td align="center" width="25%" valign="top"><img src="../product/3d.png" alt="3D 立體形態" width="240" /><br /><sub>3D 立體形態</sub></td>
    <td align="center" width="25%" valign="top"><img src="../product/2d.png" alt="2D 經典形態" width="240" /><br /><sub>2D 經典形態</sub></td>
  </tr>
  <tr>
    <td align="center" width="25%" valign="top"><img src="../product/typing.png" alt="打字即時互動" width="240" /><br /><sub>打字即時互動</sub></td>
    <td align="center" width="25%" valign="top"><img src="../product/ui-menu.png" alt="空島藍設定面板" width="240" /><br /><sub>空島藍設定面板</sub></td>
  </tr>
</table>

---

## ✨ 功能特性

- **打字 / 滑鼠互動**：跟隨輸入做出動作與表情，輸密碼自動閉眼
- **3D / 2D 雙形態**：三渲二 3D 與經典 2D 自由切換，3 款內建花色（小黑貓 / 布偶貓 / 大肥魚），另支援自訂形象
- **甩拋彈射**：按住快速甩出，拋物線飛行、邊緣彈跳、滑行落地；雙擊也可彈飛
- **桌面漫遊**：閒置時沿螢幕底部散步，走到邊緣探頭張望
- **睡覺模式**：一鍵安靜入睡，提醒靜音、偶爾說夢話，拿起即醒
- **自訂形象**：匯入透明 PNG / GIF / WebP 作為寵物外觀
- **AI 伴侶聯動**：本地 AI 編程助手狀態聯動（思考 / 工作中 / 等待確認 / 完成 / 出錯），離席自動系統通知
- **OBS 透明源**：直播畫面免摳像透明掛件
- **多語言**：9 種語言介面

---

## 📥 下載

### 🪟 Windows 10 / 11（x64 單檔，免安裝）

| Channel | Link |
|---|---|
| GitHub Release | [v3.0.1 · KongdaoCat.exe](https://github.com/kongdaokeji/KongdaoCat/releases/latest) |

### 其他平台（macOS / Linux / Android）

多平台原始碼已就緒，官方建置包將於後續版本發布；目前可從原始碼自行建置。

---

## 🛠 從原始碼建置（Windows）

```bash
git clone https://github.com/kongdaokeji/KongdaoCat.git
npm install
npm run tauri build -- --no-bundle  # 產物：src-tauri/target/release/KongdaoCat.exe
```

需要 Node.js 18+、Rust stable 與 WebView2 Runtime。macOS / Linux（含麒麟 V10）與 Android 建置鏈路見 `src-kylin/` 與 `android/` 目錄。

---

## 🎬 實機演示

<table>
  <tr>
    <td align="center" width="50%" valign="top"><img src="../wake-pet-demo.webp" alt="wake demo" width="380" /><br /><sub>午睡打盹 → 吵醒起床氣 → 摸頭呼嚕消氣</sub></td>
    <td align="center" width="50%" valign="top"><img src="../whale-demo.webp" alt="whale demo" width="300" /><br /><sub>大肥魚形態：鼠鍵尾三線同動。</sub></td>
  </tr>
</table>

---

## 💖 贊助支援

如果這隻小貓對你有幫助，歡迎請空島喝杯奶茶 ☕ 你的支持是我們持續維護的動力，感謝每一位支持者！

<div align="center">

<img src="../assets/support.png" alt="support" width="280" />

</div>


## 💬 回饋與交流

遇到問題或有建議，歡迎加入 QQ 交流群，或直接在 GitHub 提交 Issue。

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

## 📄 授權條款

本專案基於 [MIT License](../../LICENSE) 開源，在此感謝上游開源專案的貢獻。
