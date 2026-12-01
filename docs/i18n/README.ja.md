<div align="center">
  <img src="../assets/icon.png" alt="KongdaoCat" width="84" height="84" />
  <h1>KongdaoCat — オープンソース 3D デスクトップ猫 & AI コンパニオン</h1>
  <p>
    <strong>無料・オープンソースの透過デスクトップ猫 & AI コーディング伴侶<br>軽量 Rust + Tauri v2 · 投げフィジックス · デスクトップ散歩 · おやすみモード · カスタムモデル · AI 連動 · OBS オーバーレイ</strong>
  </p>

  <p>
    <a href="../../README.md">简体中文</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp; <a href="../../README.en.md">English</a> &nbsp;·&nbsp; <strong>日本語</strong> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ko.md">한국어</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.de.md">Deutsch</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.es.md">Español</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.pt-BR.md">Português</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ru.md">Русский</a>
  </p>

  <p>
    <a href="https://kongdaokeji.top/"><img src="https://img.shields.io/badge/Website-kongdaokeji.top-d4f044?style=flat-square&logo=googlechrome&logoColor=111" alt="Website" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/releases/latest"><img src="https://img.shields.io/github/v/release/kongdaokeji/KongdaoCat?style=flat-square&color=38bdf8" alt="Latest Release" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/blob/main/LICENSE"><img src="https://img.shields.io/github/license/kongdaokeji/KongdaoCat?style=flat-square&color=22c55e" alt="MIT License" /></a>
    <img src="https://img.shields.io/badge/Platform-Windows%2011%2F10-818cf8?style=flat-square" alt="Platform" />
  </p>
</div>

## 🖼 スクリーンショット

<table>
  <tr>
    <td align="center" width="25%" valign="top"><img src="../product/3d.png" alt="3D モード" width="240" /><br /><sub>3D モード</sub></td>
    <td align="center" width="25%" valign="top"><img src="../product/2d.png" alt="2D クラシック" width="240" /><br /><sub>2D クラシック</sub></td>
  </tr>
  <tr>
    <td align="center" width="25%" valign="top"><img src="../product/typing.png" alt="タイピング反応" width="240" /><br /><sub>タイピング反応</sub></td>
    <td align="center" width="25%" valign="top"><img src="../product/ui-menu.png" alt="アイスブルー設定パネル" width="240" /><br /><sub>アイスブルー設定パネル</sub></td>
  </tr>
</table>

---

## ✨ 機能

- **タイピング / マウス反応** — 入力に合わせて動きと表情が変化、パスワード入力時は自動で目を閉じる
- **3D / 2D デュアルモード** — 3D と 2D を自由切替、3 種の毛色（黒猫 / ラグドール / 大肥魚）、カスタムにも対応
- **投げフィジックス** — 速く放すと放物線飛行・端でバウンド・滑って着地。ダブルクリックでも発射
- **デスクトップ散歩** — アイドル時に画面下部を歩き、端で覗き込む
- **おやすみモード** — 通知をミュートして眠り、ときどき寝言。持ち上げると起きる
- **カスタムモデル** — 透過 PNG / GIF / WebP をペットの外観として読み込み
- **AI コンパニオン連動** — AI コーディング助手の状態連動（思考 / 作業 / 確認待ち / 完了 / エラー）+ 離席時のシステム通知
- **OBS オーバーレイ** — 透過ソースで配信にそのまま使える
- **9 言語** — 日本語 / 简体中文 / English ほか

---

## 📥 ダウンロード

### 🪟 Windows 10 / 11（x64 ポータブル、インストール不要）

| Channel | Link |
|---|---|
| GitHub Release | [v3.0.1 · KongdaoCat.exe](https://github.com/kongdaokeji/KongdaoCat/releases/latest) |

### その他のプラットフォーム（macOS / Linux / Android）

マルチプラットフォームのソースは準備済み。公式ビルドは今後のリリースで提供予定。それまではソースからビルド可能です。

---

## 🛠 ソースからビルド（Windows）

```bash
git clone https://github.com/kongdaokeji/KongdaoCat.git
npm install
npm run tauri build -- --no-bundle  # 出力: src-tauri/target/release/KongdaoCat.exe
```

Node.js 18+、Rust stable、WebView2 Runtime が必要。macOS / Linux（Kylin V10 含む）と Android は `src-kylin/` と `android/` を参照。

---

## 🎬 デモ

<table>
  <tr>
    <td align="center" width="50%" valign="top"><img src="../wake-pet-demo.webp" alt="wake demo" width="380" /><br /><sub>昼寝 → 起き床気 → なでなででご機嫌</sub></td>
    <td align="center" width="50%" valign="top"><img src="../whale-demo.webp" alt="whale demo" width="300" /><br /><sub>クジラ娘：マウス / キーボード / 尻尾の三線同期。</sub></td>
  </tr>
</table>

---

## 💖 サポート

この猫が役に立ったら、空島にお茶をおごってあげてください ☕ 応援ありがとうございます！

<div align="center">

<img src="../assets/support.png" alt="support" width="280" />

</div>


## 💬 フィードバック

不具合やご要望があれば、QQグループまたは Issue でお知らせください。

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

## 📄 ライセンス

[MIT License](../../LICENSE) で公開。上流オープンソースプロジェクトに感謝します。
