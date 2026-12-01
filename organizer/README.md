<div align="center">

# 📸 AI 사진 폴더 자동정리

**폰 사진을 AI가 내용 보고 알아서 폴더로 나눠 주는 웹앱**

설치도, 회원가입도, 서버 업로드도 없습니다. 사진은 이 기기 안에서만 처리됩니다.

[![바로 쓰기](https://img.shields.io/badge/%EB%B0%94%EB%A1%9C_%EC%93%B0%EA%B8%B0-moocho--kosoo.github.io-4f46e5?style=for-the-badge&labelColor=111827&logo=googlechrome&logoColor=white)](https://moocho-kosoo.github.io/Kosoo/organizer/)

![설치 없음](https://img.shields.io/badge/%EC%84%A4%EC%B9%98_%EC%97%86%EC%9D%8C-%ED%8C%8C%EC%9D%BC_%ED%95%98%EB%82%98%EB%A1%9C_%EC%8B%A4%ED%96%89-4f46e5?style=flat-square&labelColor=111827)
![회원가입 없음](https://img.shields.io/badge/%ED%9A%8C%EC%9B%90%EA%B0%80%EC%9E%85_%EC%97%86%EC%9D%8C-%EB%A1%9C%EA%B7%B8%EC%9D%B8_%EB%B6%88%ED%95%84%EC%9A%94-4f46e5?style=flat-square&labelColor=111827)
![서버 없음](https://img.shields.io/badge/%EC%84%9C%EB%B2%84_%EC%97%86%EC%9D%8C-%EA%B8%B0%EA%B8%B0_%EC%95%88%EC%97%90%EC%84%9C%EB%A7%8C_%EC%B2%98%EB%A6%AC-4f46e5?style=flat-square&labelColor=111827)

<img src="app.png" width="360" alt="AI 사진 폴더 자동정리 화면">

</div>

---

## 🖼️ 이런 앱입니다

갤러리에 쌓인 사진 수천 장을 밤새 넘겨 보며 정리하는 대신, 사진을 통째로 넣고 AI가 나눠 놓은 폴더를 훑어보기만 하면 됩니다.
분류는 **CLIP**(오픈소스 이미지 인식 모델)을 **zero-shot** 방식으로 씁니다. 사진과 폴더 이름표를 나란히 놓고 가장 잘 맞는 폴더를 고르는 방식이라, 사진을 미리 학습시킬 필요가 없습니다.
그래서 폴더를 새로 만들면 **이미 넣어 둔 사진까지 새 기준으로 다시** 분류됩니다.

## ✨ 주요 기능

| | 기능 | 내용 |
|---|---|---|
| 🤖 | **브라우저 내장 AI 자동 분류** | CLIP(`Xenova/clip-vit-base-patch32`, q8)으로 사진 내용을 보고 폴더 자동 지정. 추론은 브라우저 안에서만 돌고 사진은 전송되지 않습니다 |
| 🗂️ | **기본 폴더 6종** | 👤 인물 · 🏞️ 풍경 · 🍚 음식 · 🐾 동물 · 📄 문서\_캡처 · 📦 기타 |
| ➕ | **커스텀 폴더 추가** | 폴더 이름(한글) + 키워드(영어)로 원하는 분류 기준 추가 — 예: `자동차` + `car, truck, vehicle` |
| 🇰🇷 | **한글 키워드 자동 변환** | `사람`·`강아지`·`고양이`·`바다`·`노을`·`영수증`·`스크린샷`·`잠수` 등은 내부에서 CLIP이 잘 알아듣는 영어 힌트(`dog`, `sea beach`, `scuba diving` …)로 바꿔 씁니다 |
| 🔁 | **새 폴더 기준 재분류** | 폴더를 추가하면 이미 올린 사진 전체를 새 라벨 기준으로 다시 분류합니다 |
| 👆 | **수동 폴더 이동** | 사진을 누르면 미리보기 시트가 올라오고, 옮길 폴더를 누르면 바로 이동합니다 |
| 📦 | **폴더별 / 전체 ZIP 다운로드** | `이 폴더만 ZIP`은 지금 보고 있는 폴더만, `폴더별 ZIP 다운로드`는 폴더마다 디렉터리로 나눠 담은 ZIP 한 파일(`사진정리_전체_날짜.zip`)을 만듭니다. 안에 `폴더별 사진 수.txt`로 장수 요약도 함께 들어갑니다 (외부 라이브러리 없이 직접 생성) |
| 📊 | **진행률 표시** | 모델 다운로드 %와 사진 분석 `n / m` 카운터 |
| 🔒 | **초기화** | 올린 사진 목록과 결과를 메모리에서 비웁니다 |

## 🔐 프라이버시와 비용

- **사진은 어디로도 가지 않습니다.** 업로드 단계가 없고 추론은 브라우저(WASM/WebGPU) 안에서만 이루어집니다. API 키도, 계정도, 클라우드 저장도 없습니다.
- **완전 무료**입니다. 뒤에 서버가 없어서 사용량 제한·크레딧·결제가 없습니다.
- 처음 한 번만 AI 모델(약 **155MB**)과 라이브러리(Transformers.js)를 CDN에서 내려받습니다. **와이파이 권장**. 이후에는 브라우저 캐시에서 불러와 몇 초 만에 시작합니다.
- 인터넷이 필요한 때는 **첫 모델 다운로드 순간뿐**입니다. 한 번 받아 두면 분류 자체는 네트워크 없이도 동작합니다.

## 📱 사용법

### 폰에서 (Android Chrome / iPhone Safari)

1. <https://moocho-kosoo.github.io/Kosoo/organizer/> 를 엽니다. 홈 화면에 추가하면 앱처럼 실행됩니다.
2. 첫 방문이면 모델(약 155MB)을 내려받습니다. 와이파이에서 기다려 주세요.
3. `사진 선택하기` → 정리할 사진을 여러 장 고릅니다.
4. 상단 진행 막대가 끝나면 탭에서 폴더별 결과를 확인합니다.
5. 사진을 눌러 원하는 폴더로 옮기고, `폴더별 ZIP 다운로드`로 받습니다.

### PC에서 (Chrome / Edge / Safari)

1. 같은 주소를 엽니다. 사진 여러 장 또는 폴더를 끌어다 놓아도 됩니다.
2. 결과 확인 후 ZIP을 내려받아 사진 앱이나 클라우드에 풀어 둡니다.

### 팁

- ZIP 안에서 폴더는 **디렉터리**로 들어가고, 같은 이름의 사진은 `_2` 같은 번호가 붙어 덮어쓰이지 않습니다. 한 ZIP이 800MB를 넘으면 안내가 뜨니 `이 폴더만 ZIP`으로 나눠 받으세요.
- 애매한 사진은 `기타`로 몰립니다. `기타`가 많다면 필요한 폴더를 추가해 다시 분류해 보세요.
- 폴더 이름은 한글, 키워드는 영어로 적을 때 가장 정확합니다.
- 폰에서는 한 번에 100~300장씩 넣는 편이 안정적입니다.

## 🌐 지원 브라우저

Android Chrome, iOS Safari, 데스크톱 Chrome · Edge · Safari 최신 버전.
첫 모델 로딩이 무거워서 아주 오래된 기기에서는 느릴 수 있습니다.

## 📁 파일 구성

```
Kosoo/
├─ index.html          ← 사진 띠 분할 앱 (다른 앱)
├─ organizer/
│  ├─ index.html       ← 이 앱 전체. 이 파일 하나로 동작합니다
│  ├─ app.png          ← README 화면 이미지
│  └─ README.md
└─ README.md
```

`organizer/index.html`은 빌드 과정이 없는 단일 파일입니다. 내려받아 브라우저로 열면 열리지만, AI 모델을 CDN에서 받아야 하므로 **온라인 주소로 여는 것을 권합니다**.

---

<div align="center">

# 📸 AI Photo Folder Organizer

**A web app that sorts your phone photos into folders by what is in them — entirely on your device.**

No install, no sign-up, no upload. Your photos never leave your phone.

[![Open the app](https://img.shields.io/badge/Open_the_app-moocho--kosoo.github.io-4f46e5?style=for-the-badge&labelColor=111827&logo=googlechrome&logoColor=white)](https://moocho-kosoo.github.io/Kosoo/organizer/)

</div>

## 🖼️ What it is

Instead of swiping through thousands of photos by hand, drop them all in and review the folders the AI has already built.
Classification uses **CLIP**, an open-source image model, in **zero-shot** mode: each photo is compared against your folder labels and assigned to the closest match, so nothing needs to be trained on your pictures first.
Because of that, adding a new folder **re-classifies every photo already loaded** against the new labels.

## ✨ Key features

| | Feature | What it does |
|---|---|---|
| 🤖 | **On-device AI classification** | CLIP (`Xenova/clip-vit-base-patch32`, q8) labels each photo inside the browser. Images are never uploaded |
| 🗂️ | **6 built-in folders** | 👤 People · 🏞️ Scenery · 🍚 Food · 🐾 Animals · 📄 Documents\_screenshots · 📦 Other |
| ➕ | **Custom folders** | Add your own with a Korean folder name and English keywords — e.g. `자동차` + `car, truck, vehicle` |
| 🇰🇷 | **Korean keyword mapping** | Korean words such as `강아지`, `바다`, `영수증` are converted to CLIP-friendly hints (`dog`, `sea beach`, `receipt`) automatically |
| 🔁 | **Re-classifies on new folders** | Adding a folder re-runs classification over every loaded photo, using all labels at once |
| 👆 | **Manual move** | Tap a photo, then tap the destination folder in the sheet that slides up |
| 📦 | **Per-folder / all ZIP download** | One folder, or one ZIP holding every folder as a directory (`사진정리_전체_날짜.zip`) with a `폴더별 사진 수.txt` count summary. Built in-page without external libraries |
| 📊 | **Live progress** | Model download percentage plus an `n / m` analysis counter |
| 🔒 | **Reset** | Clears the loaded photos and results from memory |

## 🔐 Privacy and cost

- **Photos never leave your device.** There is no upload step; inference runs in the browser (WASM/WebGPU). No API key, no account, no cloud storage.
- **Completely free.** There is no server behind it, so no quotas, credits or payments.
- The AI model (about **155 MB**) and Transformers.js are downloaded **once**, on first load. Wi-Fi recommended; afterwards they load from the browser cache in seconds.
- The only time the internet is needed is that first model download. Once cached, classification works offline.

## 📱 How to use

### On a phone (Android Chrome / iPhone Safari)

1. Open <https://moocho-kosoo.github.io/Kosoo/organizer/>. Add it to your home screen to launch it like an app.
2. The first visit downloads the model (~155 MB). Wait on Wi-Fi.
3. Tap `사진 선택하기` (Choose photos) and pick many photos at once.
4. When the progress bar finishes, browse the folder tabs.
5. Tap any photo to move it to another folder, then tap `폴더별 ZIP 다운로드` to download.

### On a desktop (Chrome / Edge / Safari)

1. Open the same link; drag in many photos, or a whole folder.
2. Review the results, unzip the downloads into your photo app or cloud drive.

### Tips

- Each folder becomes a **directory** inside the ZIP, and duplicate photo names get a `_2` suffix instead of overwriting. Over 800 MB in one archive, the app asks you to download folder by folder with `이 폴더만 ZIP`.
- Photos the model is unsure about land in `기타 / Other`. If that folder grows large, add the folders you need and re-classify.
- Best accuracy: Korean folder name, English keywords.
- On a phone, 100–300 photos per batch is the stable range.

## 🌐 Supported browsers

Android Chrome, iOS Safari, and current desktop Chrome, Edge and Safari. The first model load is heavy, so very old devices may feel slow.

---

<div align="center">
<sub>만든 사람 · <a href="https://x.com/Whiskey_Achon">@Whiskey_Achon</a></sub>
</div>
