<div align="center">
  <img src="../assets/icon.png" alt="KongdaoCat" width="84" height="84" />
  <h1>KongdaoCat — Open-Source 3D Desktop-Katze & KI-Begleiter</h1>
  <p>
    <strong>Kostenlose, Open-Source transparente Desktop-Katze & KI-Coding-Begleiter<br>Leichtgewichtig Rust + Tauri v2 · Wurf-Physik · Desktop-Streunen · Schlafmodus · Eigenes Modell · KI-Sync · OBS-Overlay</strong>
  </p>

  <p>
    <a href="../../README.md">简体中文</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp; <a href="../../README.en.md">English</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ja.md">日本語</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ko.md">한국어</a> &nbsp;·&nbsp; <strong>Deutsch</strong> &nbsp;·&nbsp; <a href="../../docs/i18n/README.es.md">Español</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.pt-BR.md">Português</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ru.md">Русский</a>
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
    <td align="center" width="25%" valign="top"><img src="../product/3d.png" alt="3D-Modus" width="240" /><br /><sub>3D-Modus</sub></td>
    <td align="center" width="25%" valign="top"><img src="../product/2d.png" alt="2D klassisch" width="240" /><br /><sub>2D klassisch</sub></td>
  </tr>
  <tr>
    <td align="center" width="25%" valign="top"><img src="../product/typing.png" alt="Tippen-Reaktion" width="240" /><br /><sub>Tippen-Reaktion</sub></td>
    <td align="center" width="25%" valign="top"><img src="../product/ui-menu.png" alt="Eisblaues Menü" width="240" /><br /><sub>Eisblaues Menü</sub></td>
  </tr>
</table>

---

## ✨ Funktionen

- **Tippen / Maus-Interaktion** — reagiert auf Eingaben; schließt die Augen bei Passwörtern
- **3D / 2D-Dualmodus** — 3D und klassisch 2D, 3 eingebaute Fellvarianten (Schwarz / Ragdoll / Dafeiyu)
- **Wurf-Physik** — schnelles Loslassen = ballistischer Flug, Abpraller, Rutschen; Doppelklick startet auch
- **Desktop-Streunen** — spaziert im Leerlauf am unteren Bildschirmrand und schaut an Rändern vorbei
- **Schlafmodus** — stumm geschalteter Nickerchen mit gelegentlichem Schlafgespräch; hochheben zum Aufwachen
- **Eigenes Modell** — transparente PNG / GIF / WebP als Haustier-Look importieren
- **KI-Sync** — Statusanzeige lokaler KI-Coding-Assistenten + Systembenachrichtigung bei Abwesenheit
- **OBS-Overlay** — transparente Quelle für Livestreams
- **9 Sprachen**

---

## 📥 Download

### 🪟 Windows 10 / 11 (x64 portabel, keine Installation)

| Channel | Link |
|---|---|
| GitHub Release | [v3.0.1 · KongdaoCat.exe](https://github.com/kongdaokeji/KongdaoCat/releases/latest) |

### Weitere Plattformen (macOS / Linux / Android)

Quellcode für weitere Plattformen ist fertig; offizielle Builds folgen in späteren Releases. Bis dahin aus dem Quellcode bauen.

---

## 🛠 Aus dem Quellcode bauen (Windows)

```bash
git clone https://github.com/kongdaokeji/KongdaoCat.git
npm install
npm run tauri build -- --no-bundle  # Ergebnis: src-tauri/target/release/KongdaoCat.exe
```

Node.js 18+, Rust stable und WebView2 Runtime erforderlich. macOS / Linux (inkl. Kylin V10) und Android: siehe `src-kylin/` und `android/`.

---

## 🎬 Demo

<table>
  <tr>
    <td align="center" width="50%" valign="top"><img src="../wake-pet-demo.webp" alt="wake demo" width="380" /><br /><sub>Nickerchen → verschlafenes Aufwachen → Streicheln; BigFish: Maus / Tastatur / Schwanz synchron.</sub></td>
    <td align="center" width="50%" valign="top"><img src="../whale-demo.webp" alt="whale demo" width="300" /><br /><sub>Nickerchen → verschlafenes Aufwachen → Streicheln; BigFish: Maus / Tastatur / Schwanz synchron.</sub></td>
  </tr>
</table>

---

## 💖 Unterstützung

Wenn dir diese Katze hilft, gönn Kongdao einen Milchtee ☕ Danke an jeden Unterstützer!

<div align="center">

<img src="../assets/support.png" alt="support" width="280" />

</div>


## 💬 Feedback

Fehler oder eine Idee? Tritt unserer QQ-Gruppe bei oder öffne ein Issue.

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

## 📄 Lizenz

Veröffentlicht unter der [MIT License](../../LICENSE). Dank an das Upstream-Projekt.
