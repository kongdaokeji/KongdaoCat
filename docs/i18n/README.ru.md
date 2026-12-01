<div align="center">
  <img src="../assets/icon.png" alt="KongdaoCat" width="84" height="84" />
  <h1>KongdaoCat — открытая 3D-кошка для рабочего стола & ИИ-компаньон</h1>
  <p>
    <strong>Бесплатная прозрачная desktop-кошка & ИИ-помощник для программирования<br>Легковесный Rust + Tauri v2 · Физика броска · Прогулки по столу · Спящий режим · Своя модель · Синхронизация с ИИ · OBS-оверлей</strong>
  </p>

  <p>
    <a href="../../README.md">简体中文</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp; <a href="../../README.en.md">English</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ja.md">日本語</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ko.md">한국어</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.de.md">Deutsch</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.es.md">Español</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.pt-BR.md">Português</a> &nbsp;·&nbsp; <strong>Русский</strong>
  </p>

  <p>
    <a href="https://kongdaokeji.top/"><img src="https://img.shields.io/badge/Website-kongdaokeji.top-d4f044?style=flat-square&logo=googlechrome&logoColor=111" alt="Website" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/releases/latest"><img src="https://img.shields.io/github/v/release/kongdaokeji/KongdaoCat?style=flat-square&color=38bdf8" alt="Latest Release" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/blob/main/LICENSE"><img src="https://img.shields.io/github/license/kongdaokeji/KongdaoCat?style=flat-square&color=22c55e" alt="MIT License" /></a>
    <img src="https://img.shields.io/badge/Platform-Windows%2011%2F10-818cf8?style=flat-square" alt="Platform" />
  </p>
</div>

## 🖼 Скриншоты

<table>
  <tr>
    <td align="center" width="25%" valign="top"><img src="../product/3d.png" alt="3D-режим" width="240" /><br /><sub>3D-режим</sub></td>
    <td align="center" width="25%" valign="top"><img src="../product/2d.png" alt="Классический 2D" width="240" /><br /><sub>Классический 2D</sub></td>
  </tr>
  <tr>
    <td align="center" width="25%" valign="top"><img src="../product/typing.png" alt="Реакция на печать" width="240" /><br /><sub>Реакция на печать</sub></td>
    <td align="center" width="25%" valign="top"><img src="../product/ui-menu.png" alt="Ледяное синее меню" width="240" /><br /><sub>Ледяное синее меню</sub></td>
  </tr>
</table>

---

## ✨ Возможности

- **Реакция на печать / мышь** — реагирует на ввод; закрывает глаза при вводе паролей
- **Двойной режим 3D / 2D** — 3D и классический 2D, 3 встроенных окраса (чёрный / рэгдолл / Dafeiyu)
- **Физика броска** — резко отпустите — полет по параболе, отскоки, скольжение; двойной клик тоже запускает
- **Прогулки по столу** — гуляет по нижнему краю экрана в простое, выглядывает за край
- **Спящий режим** — тихий сон с уведомлениями без звука и редким сносказыванием; поднимите, чтобы разбудить
- **Своя модель** — импорт прозрачных PNG / GIF / WebP
- **Синхронизация с ИИ** — статусы локальных ИИ-ассистентов + системное уведомление, когда вас нет
- **OBS-оверлей** — прозрачный источник для стримов
- **9 языков**

---

## 📥 Загрузка

### 🪟 Windows 10 / 11 (x64 portable, без установки)

| Channel | Link |
|---|---|
| GitHub Release | [v3.0.1 · KongdaoCat.exe](https://github.com/kongdaokeji/KongdaoCat/releases/latest) |

### Другие платформы (macOS / Linux / Android)

Исходный код для других платформ готов; официальные сборки появятся в следующих релизах. Пока можно собрать из исходников.

---

## 🛠 Сборка из исходников (Windows)

```bash
git clone https://github.com/kongdaokeji/KongdaoCat.git
npm install
npm run tauri build -- --no-bundle  # результат: src-tauri/target/release/KongdaoCat.exe
```

Требуются Node.js 18+, Rust stable и WebView2 Runtime. macOS / Linux (вкл. Kylin V10) и Android: см. `src-kylin/` и `android/`.

---

## 🎬 Демо

<table>
  <tr>
    <td align="center" width="50%" valign="top"><img src="../wake-pet-demo.webp" alt="wake demo" width="380" /><br /><sub>Сон → недовольное пробуждение → поглаживания</sub></td>
    <td align="center" width="50%" valign="top"><img src="../whale-demo.webp" alt="whale demo" width="300" /><br /><sub>BigFish: синхронизация мыши / клавиатуры / хвоста.</sub></td>
  </tr>
</table>

---

## 💖 Поддержка

Если эта кошка вам помогает, угостите Kongdao молочным чаем ☕ Спасибо каждому за поддержку!

<div align="center">

<img src="../assets/support.png" alt="support" width="280" />

</div>


## 💬 Обратная связь

Нашли ошибку или есть идея? Вступите в группу QQ или создайте Issue.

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

## 📄 Лицензия

Опубликовано под [MIT License](../../LICENSE). Благодарность апстрим-проекту.
