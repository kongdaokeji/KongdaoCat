<div align="center">
  <img src="../assets/icon.png" alt="KongdaoCat" width="84" height="84" />
  <h1>KongdaoCat — 오픈소스 3D 데스크톱 타이핑 고양이 & AI 컴패니언</h1>
  <p>
    <strong>무료 · 오픈소스 투명 데스크톱 고양이 & AI 코딩 컴패니언<br>가벼운 Rust + Tauri v2 · 던지기 물리 · 데스크톱 로밍 · 수면 모드 · 커스텀 모델 · AI 연동 · OBS 오버레이</strong>
  </p>

  <p>
    <a href="../../README.md">简体中文</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.zh-TW.md">繁體中文</a> &nbsp;·&nbsp; <a href="../../README.en.md">English</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ja.md">日本語</a> &nbsp;·&nbsp; <strong>한국어</strong> &nbsp;·&nbsp; <a href="../../docs/i18n/README.de.md">Deutsch</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.es.md">Español</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.pt-BR.md">Português</a> &nbsp;·&nbsp; <a href="../../docs/i18n/README.ru.md">Русский</a>
  </p>

  <p>
    <a href="https://kongdaokeji.top/"><img src="https://img.shields.io/badge/Website-kongdaokeji.top-d4f044?style=flat-square&logo=googlechrome&logoColor=111" alt="Website" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/releases/latest"><img src="https://img.shields.io/github/v/release/kongdaokeji/KongdaoCat?style=flat-square&color=38bdf8" alt="Latest Release" /></a>
    <a href="https://github.com/kongdaokeji/KongdaoCat/blob/main/LICENSE"><img src="https://img.shields.io/github/license/kongdaokeji/KongdaoCat?style=flat-square&color=22c55e" alt="MIT License" /></a>
    <img src="https://img.shields.io/badge/Platform-Windows%2011%2F10-818cf8?style=flat-square" alt="Platform" />
  </p>
</div>

## 🖼 스크린샷

<table>
  <tr>
    <td align="center" width="25%" valign="top"><img src="../product/3d.png" alt="3D 모드" width="240" /><br /><sub>3D 모드</sub></td>
    <td align="center" width="25%" valign="top"><img src="../product/2d.png" alt="2D 클래식" width="240" /><br /><sub>2D 클래식</sub></td>
  </tr>
  <tr>
    <td align="center" width="25%" valign="top"><img src="../product/typing.png" alt="타이핑 반응" width="240" /><br /><sub>타이핑 반응</sub></td>
    <td align="center" width="25%" valign="top"><img src="../product/ui-menu.png" alt="아이스블루 설정 패널" width="240" /><br /><sub>아이스블루 설정 패널</sub></td>
  </tr>
</table>

---

## ✨ 기능

- **타이핑 / 마우스 반응** — 입력에 따라 동작과 표정이 변화, 비밀번호 입력 시 자동으로 눈을 감음
- **3D / 2D 듀얼 모드** — 3D와 2D 자유 전환, 3 가지 털 색(검은 고양이 / 랙돌 / 다페이위), 커스텀 지원
- **던지기 물리** — 빠르게 놓으면 포물선 비행 · 가장자리 바운스 · 미끄러지는 착지, 더블클릭으로도 발사
- **데스크톱 로밍** — 유휴 시 화면 하단을 산책, 가장자리에서 엿보기
- **수면 모드** — 알림 음소거 및 졸기, 가끔 잠꼬대, 들어올리면 기상
- **커스텀 모델** — 투명 PNG / GIF / WebP를 반려묘 외형으로 가져오기
- **AI 컴패니언 연동** — AI 코딩 어시스턴트 상태 연동(생각 / 작업 / 확인 대기 / 완료 / 오류) + 자리 비움 시 시스템 알림
- **OBS 오버레이** — 투명 소스로 방송에 바로 사용
- **9 개 언어** — 한국어 / 简体中文 / English 등

---

## 📥 다운로드

### 🪟 Windows 10 / 11 (x64 포터블, 설치 불필요)

| Channel | Link |
|---|---|
| GitHub Release | [v3.0.1 · KongdaoCat.exe](https://github.com/kongdaokeji/KongdaoCat/releases/latest) |

### 기타 플랫폼 (macOS / Linux / Android)

멀티플랫폼 소스는 준비 완료. 공식 빌드는 추후 릴리스에서 제공 예정. 그 전에는 소스에서 빌드할 수 있습니다.

---

## 🛠 소스에서 빌드 (Windows)

```bash
git clone https://github.com/kongdaokeji/KongdaoCat.git
npm install
npm run tauri build -- --no-bundle  # 결과: src-tauri/target/release/KongdaoCat.exe
```

Node.js 18+, Rust stable, WebView2 Runtime 필요. macOS / Linux(키클린 V10 포함)와 Android는 `src-kylin/`, `android/` 참조.

---

## 🎬 데모

<table>
  <tr>
    <td align="center" width="50%" valign="top"><img src="../wake-pet-demo.webp" alt="wake demo" width="380" /><br /><sub>낮잠 → 기상 난폭 → 쓰다듬기로 진정</sub></td>
    <td align="center" width="50%" valign="top"><img src="../whale-demo.webp" alt="whale demo" width="300" /><br /><sub>고래소녀: 마우스 / 키보드 / 꼬리 3선 동기화.</sub></td>
  </tr>
</table>

---

## 💖 후원

이 고양이가 도움이 되었다면 공도에게 밀크티 한 잔 사주세요 ☕ 응원 감사합니다!

<div align="center">

<img src="../assets/support.png" alt="support" width="280" />

</div>


## 💬 피드백

문제나 제안이 있으면 QQ 그룹 또는 Issue로 알려주세요.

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

## 📄 라이선스

[MIT License](../../LICENSE)로 공개. 업스트림 오픈소스 프로젝트에 감사드립니다.
