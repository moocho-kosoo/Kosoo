> ### 📸 새 앱 · New app
> **AI 사진 폴더 자동정리** — 폰에 쌓인 사진을 AI가 내용을 보고 알아서 폴더로 나눠 줍니다. 100% 기기 안에서 처리, 무료, 설치 없음.
> **→ [바로 열기 · Open the app](https://moocho-kosoo.github.io/Kosoo/organizer/)**
>
> AI Photo Folder Organizer — your phone browser sorts photos into folders by what is in them. Runs entirely on your device, free, nothing to install.
> Detailed guide: **한글 / English** ↓ [아래 섹션](#-ai-사진-폴더-자동정리-korean) · [organizer/README.md](organizer/README.md)

> ### 📱 안드로이드 앱 (APK) · Android app
> **사진 자동 정리** — AI가 사진을 분류하고, **촬영 지역(EXIF GPS)을 최상위 폴더로** 삼아 폰 안에서 실제 파일을 옮겨 줍니다.
> **→ [APK 내려받기 v1.0.0 · Download APK](https://github.com/moocho-kosoo/Kosoo/releases/download/photo-organizer-v1.0.0/photo-organizer.apk)** (약 62MB)
>
> The Android app classifies photos on-device and moves the real files into `Pictures/사진정리/<region>/<category>/`.
> Full guide: [android-app/README.md](android-app/README.md) · [아래 섹션](#-사진-자동-정리-안드로이드-앱-korean)

---

<div align="center">

# ✂️ 사진 띠 분할

**사진 한 장을 세로 띠 · 가로 띠 · 격자로 정확하게 나눠 주는 웹앱**

설치도, 회원가입도, 서버 업로드도 없습니다. 사진은 이 기기 안에서만 처리됩니다.

[![바로 쓰기](https://img.shields.io/badge/%EB%B0%94%EB%A1%9C_%EC%93%B0%EA%B8%B0-moocho--kosoo.github.io-0d9488?style=for-the-badge&labelColor=111827&logo=googlechrome&logoColor=white)](https://moocho-kosoo.github.io/Kosoo/)

![설치 없음](https://img.shields.io/badge/%EC%84%A4%EC%B9%98_%EC%97%86%EC%9D%8C-%ED%8C%8C%EC%9D%BC_%ED%95%98%EB%82%98%EB%A1%9C_%EC%8B%A4%ED%96%89-0d9488?style=flat-square&labelColor=111827)
![회원가입 없음](https://img.shields.io/badge/%ED%9A%8C%EC%9B%90%EA%B0%80%EC%9E%85_%EC%97%86%EC%9D%8C-%EB%A1%9C%EA%B7%B8%EC%9D%B8_%EB%B6%88%ED%95%84%EC%9A%94-0d9488?style=flat-square&labelColor=111827)
![서버 없음](https://img.shields.io/badge/%EC%84%9C%EB%B2%84_%EC%97%86%EC%9D%8C-%EA%B8%B0%EA%B8%B0_%EC%95%88%EC%97%90%EC%84%9C%EB%A7%8C_%EC%B2%98%EB%A6%AC-0d9488?style=flat-square&labelColor=111827)

<img src="docs/app.png" width="480" alt="사진 띠 분할 화면">

</div>

---

## 🖼️ 이런 앱입니다

인스타그램 캐러셀처럼 한 장의 사진을 여러 장으로 쪼개고 싶을 때, 포토부스 띠처럼 세로로 길게 자르고 싶을 때 쓰는 도구입니다.
사진을 고르고 방향과 장수를 정하면, 나뉜 조각을 **ZIP 한 파일**, **낱장 전부**, **합본 한 장** 중 원하는 모습으로 저장하거나 바로 공유할 수 있습니다.

미리보기에서는 잘린 조각들이 흩어지지 않고 **원본 사진의 구도 그대로** 놓여서, 어디가 어떻게 나뉘는지 한눈에 확인할 수 있습니다.

<p align="center"><img src="docs/preview.jpg" width="480" alt="미리보기: 다섯 조각이 원본 구도 그대로 놓인 모습"></p>

## ✨ 주요 기능

| | 기능 | 내용 |
|---|---|---|
| 📐 | **분할 방향** | 세로 띠(열로 나누기) · 가로 띠(행으로 나누기) · 격자(열 × 행) |
| 🔢 | **장수** | 세로·가로 띠 2~20장 (3·4·5·10·20장 프리셋), 격자는 최대 20열 × 10행 = 200장 |
| 🔀 | **순서** | 순서 섞기 · 뒤집기 · 원래 순서로 — 번호와 저장 순서가 함께 바뀝니다 |
| 🎨 | **파일 형식** | PNG(무손실) · JPG(용량 작게) · WebP(고효율), 파일 이름 앞부분 지정 |
| 💾 | **저장** | ZIP 한 파일 · 나눠서 모두 · 합본 한 장(간격·배경색) · 기기 공유 시트 |
| 📤 | **공유** | 합본 1장을 미리 보고 바로 공유 (X·인스타그램·스레드·카카오톡 등 공유 시트에 뜨는 모든 앱) |
| 📱 | **SNS 용량 맞춤** | 합본이 5MB를 넘으면 JPG로 자동 변환·축소해 한 장으로 올라가게 합니다 |
| 👆 | **낱장 저장** | 미리보기에서 띠를 누르면 그 한 장이 바로 저장됩니다 |
| 📋 | **불러오기** | 사진 선택 · 드래그 앤 드롭 · 클립보드 붙여넣기(Ctrl+V), JPG · PNG · WebP · GIF |
| 🔒 | **동작 방식** | 서버 · 외부 라이브러리 · 인터넷 연결 없이 브라우저 안에서만 (ZIP 생성기까지 직접 구현) |

## 🚀 3단계면 끝납니다

1. **사진 불러오기** — `사진 선택`을 누르거나, 사진을 끌어다 놓거나, Ctrl+V로 붙여넣습니다.
2. **자르기 설정** — 세로 띠 / 가로 띠 / 격자를 고르고 장수를 정합니다. 미리보기에서 결과를 확인합니다.
3. **저장하거나 공유하기** — ZIP · 나눠서 · 합본 · 공유 중 하나를 고르면 끝입니다.

## 💾 저장 방식 한눈에

| 방식 | 결과물 | 언제 쓰나요 |
|---|---|---|
| **ZIP 저장하기** | 나뉜 조각 전부를 ZIP 한 파일로 | 한꺼번에 받아 두고 나중에 올릴 때 |
| **나눠서 저장하기** | 조각마다 파일 하나씩 | 골라서 쓰거나 순서대로 올릴 때 |
| **합본 한 장에 저장하기** | 조각을 다시 이어 붙인 이미지 1장 (간격·배경색 적용) | 한 장으로 올리고 싶을 때 |
| **공유하기** | 합본 1장을 공유 시트로 바로 전달 | X·인스타그램·카카오톡에 바로 올릴 때 |

- 합본 배경색은 투명 · 흰색 · 검정 · 노랑 · 주황빨강에서 고르거나 직접 지정할 수 있습니다.
- JPG는 투명을 지원하지 않아 투명 배경을 고르면 흰색으로 채워집니다. 배경색은 합본 한 장에만 적용됩니다.
- 공유 창에서는 낱장 공유(최대 20장) · 합본 저장 · ZIP 저장도 함께 할 수 있습니다.

## 🌐 지원 브라우저

Android Chrome, iOS Safari, 데스크톱 Chrome · Edge · Safari 최신 버전에서 동작합니다.

- 여러 파일을 한꺼번에 저장할 때 브라우저가 "여러 파일 다운로드 허용"을 물으면 허용해 주세요.
- WebP 저장을 지원하지 않는 브라우저에서는 자동으로 PNG로 저장됩니다.

## 🔐 사진은 어디로도 가지 않습니다

모든 자르기·합치기·압축은 브라우저 안에서만 이루어집니다. 사진이 서버로 전송되는 단계가 없고, 계정 로그인이나 클라우드 저장 기능도 없습니다.
그래서 인터넷이 끊겨 있어도, 파일 하나만 내려받아 열어도 그대로 쓸 수 있습니다.

## 📁 파일 구성

```
Kosoo/
├─ index.html   ← 사진 띠 분할 앱 전체. 이 파일 하나로 동작합니다
├─ organizer/   ← AI 사진 폴더 자동정리 앱 (organizer/index.html)
├─ docs/        ← README에 쓰인 화면 이미지
└─ README.md
```

`index.html`은 빌드 과정이 없는 단일 파일입니다. 내려받아 브라우저로 열면 오프라인에서도 실행됩니다.
다만 로컬 파일로 열면 브라우저 보안 정책상 `공유하기`가 막히므로, 공유까지 하려면 [웹 주소](https://moocho-kosoo.github.io/Kosoo/)로 열어 주세요.

---

# 📸 AI 사진 폴더 자동정리 (Korean)

폰 갤러리에 쌓인 사진 수천 장을 **AI가 내용을 보고 폴더로 알아서 나눠 주는** 웹앱입니다.
사진을 고르고 잠깐 기다리면 인물·풍경·음식·동물·문서·기타로 자동 분류되고, 마음에 안 드는 건 손으로 옮기면 됩니다. 마지막에 폴더별 ZIP으로 한 번에 내려받으면 끝.

**▶ 바로 열기: <https://moocho-kosoo.github.io/Kosoo/organizer/>**

설치도, 회원가입도, 서버 업로드도 없습니다. 사진은 **이 기기 안에서만** 처리됩니다.

## 🖼️ 이런 앱입니다

사진첩을 정리하려고 밤새 사진을 넘겨 보는 대신, 사진을 통째로 넣고 AI가 나눠 놓은 폴더를 훑어보기만 하면 됩니다.
분류는 **CLIP**(오픈소스 이미지 인식 모델)이 사진과 폴더 이름표를 비교해 가장 잘 맞는 폴더를 고르는 방식(zero-shot)이라, 사진을 미리 학습시킬 필요가 없습니다.

## ✨ 주요 기능

| | 기능 | 내용 |
|---|---|---|
| 🤖 | **브라우저 내장 AI 자동 분류** | CLIP 모델로 사진 내용을 보고 폴더를 자동 지정. 사진은 서버로 전송되지 않고 브라우저 안에서만 추론합니다 |
| 🗂️ | **기본 폴더 6종** | 👤 인물 · 🏞️ 풍경 · 🍚 음식 · 🐾 동물 · 📄 문서\_캡처 · 📦 기타 |
| ➕ | **커스텀 폴더 추가** | 폴더 이름(한글)과 키워드(영어)를 직접 넣어 원하는 분류 기준 추가 — 예: `자동차` + `car, truck` |
| 🇰🇷 | **한글 키워드 자동 변환** | `강아지`·`바다`·`영수증`처럼 한글로 적어도 내부에서 CLIP이 알아듣는 영어 힌트(`dog`, `sea beach`, `receipt`)로 바꿔 씁니다 |
| 🔁 | **새 폴더 기준 재분류** | 폴더를 추가하면 이미 넣어 둔 사진 전체를 새 기준으로 다시 분류합니다 (분류 비용은 라벨 수와 무관) |
| 👆 | **수동 폴더 이동** | 사진을 누르면 아래에서 시트가 올라오고, 옮길 폴더를 누르면 바로 이동합니다 |
| 📦 | **폴더별 / 전체 ZIP 다운로드** | `이 폴더만 ZIP`은 지금 보고 있는 폴더만, `폴더별 ZIP 다운로드`는 폴더마다 디렉터리로 나눠 담은 ZIP 한 파일을 만듭니다. 함께 들어가는 `폴더별 사진 수.txt`에 폴더별 장수가 기록됩니다 |
| 📊 | **진행률 표시** | 모델 다운로드 %와 사진 분석 `n / m` 진행률을 막대와 숫자로 보여 줍니다 |
| 🔒 | **초기화** | `초기화`를 누르면 올린 사진 목록과 결과를 메모리에서 비웁니다 |

## 🔐 프라이버시와 비용

- **사진은 어디로도 가지 않습니다.** 업로드 단계가 아예 없고, 추론은 브라우저 안(WASM/WebGPU)에서만 돌아갑니다. API 키도, 계정도, 클라우드 저장도 없습니다.
- **완전 무료**입니다. 서버 비용이 드는 구조가 아니라서 사용량 제한이나 결제가 없습니다.
- 처음 한 번만 AI 모델(약 **155MB**)과 라이브러리를 내려받습니다. **와이파이에서 받는 걸 권장**하고, 이후에는 브라우저 캐시에 저장돼 몇 초 안에 시작합니다.
- 인터넷이 필요한 순간은 **첫 로딩 때 모델을 받는 때뿐**입니다. 한 번 받아 두면 사진 분류 자체는 네트워크 없이도 동작합니다.

## 📱 사용법

### 폰에서 (Android Chrome / iPhone Safari)

1. 위 주소를 폰 브라우저에서 엽니다. 홈 화면에 추가해 두면 앱처럼 바로 열 수 있습니다.
2. 첫 방문이면 모델(약 155MB)을 내려받습니다. 와이파이에서 기다려 주세요.
3. `사진 선택하기`를 눌러 정리할 사진을 여러 장 고릅니다. (한 번에 많이 넣을수록 오래 걸립니다)
4. 분석이 끝나면 상단 탭에서 폴더별 결과를 확인합니다.
5. 사진을 눌러 다른 폴더로 옮기고, `폴더별 ZIP 다운로드`로 받습니다.

### PC에서 (Chrome / Edge / Safari)

1. 같은 주소를 엽니다. 폴더를 통째로 끌어다 놓아도 됩니다.
2. 결과를 확인하고 ZIP을 내려받아 사진 앱이나 클라우드에 풀어 두면 됩니다.

### 팁

- ZIP 안에서 폴더는 **디렉터리**로 들어갑니다. 한 번에 800MB를 넘으면 안내 문구가 뜨니 폴더별로(`이 폴더만 ZIP`) 나눠 받으세요.
- 분류가 애매한 사진은 `기타`로 몰립니다. `기타`가 많다면 필요한 폴더를 추가해 다시 분류해 보세요.
- 폴더 이름은 한글로, 키워드는 영어로 적는 것이 가장 정확합니다(예: `자동차` / `car, vehicle`).

## 🌐 지원 브라우저

Android Chrome, iOS Safari, 데스크톱 Chrome · Edge · Safari 최신 버전.
첫 모델 로딩이 무겁기 때문에, 아주 오래된 기기에서는 느릴 수 있습니다.

---

# 📸 AI Photo Folder Organizer (English)

A web app that **sorts the photos on your phone into folders by what is actually in them**, using an AI model that runs inside your browser.
Pick your photos, wait a moment, and they are grouped into people, scenery, food, animals, documents and everything else. Tap any photo to move it to another folder if you disagree, then download the result as one ZIP with every folder inside.

**▶ Open it: <https://moocho-kosoo.github.io/Kosoo/organizer/>**

No install, no sign-up, no upload. Your photos are processed **only on your own device**.

## 🖼️ What it is

Instead of swiping through thousands of photos by hand, drop them all in and review the folders the AI has already built.
Classification uses **CLIP**, an open-source image model, in zero-shot mode: it compares each photo against your folder labels and picks the closest match, so nothing has to be trained on your pictures first.

## ✨ Key features

| | Feature | What it does |
|---|---|---|
| 🤖 | **On-device AI classification** | CLIP runs in the browser to label each photo. Images are never uploaded anywhere |
| 🗂️ | **6 built-in folders** | 👤 People · 🏞️ Scenery · 🍚 Food · 🐾 Animals · 📄 Documents\_screenshots · 📦 Other |
| ➕ | **Custom folders** | Add your own folder with a name and English keywords — e.g. `Cars` + `car, truck, vehicle` |
| 🇰🇷 | **Korean keyword mapping** | Korean words such as `강아지`, `바다`, `영수증` are translated into CLIP-friendly English hints (`dog`, `sea beach`, `receipt`) automatically |
| 🔁 | **Re-classifies on new folders** | Adding a folder re-runs classification over every photo already loaded, using all labels at once |
| 👆 | **Manual move** | Tap a photo, then tap the destination folder in the sheet that slides up |
| 📦 | **Per-folder / all ZIP download** | `이 폴더만 ZIP` downloads only the folder you are looking at; `폴더별 ZIP 다운로드` builds one ZIP with each folder as a directory, plus a `폴더별 사진 수.txt` summary of counts |
| 📊 | **Live progress** | Model download percentage and a `n / m` analysis counter |
| 🔒 | **Reset** | Clears the loaded photo list and results from memory |

## 🔐 Privacy and cost

- **Photos never leave your device.** There is no upload step; inference runs in the browser (WASM/WebGPU). No API key, no account, no cloud storage.
- **Completely free.** There is no server behind it, so there are no quotas, credits or payments.
- The AI model (about **155 MB**) and the library are downloaded **once**, on first load. Wi-Fi is recommended; afterwards the files come from the browser cache and start-up takes seconds.
- The only moment the internet is needed is that first model download. Once cached, classification works without a network connection.

## 📱 How to use

### On a phone (Android Chrome / iPhone Safari)

1. Open the link above in your phone browser — add it to your home screen to launch it like an app.
2. On the first visit the model (~155 MB) downloads. Wait on Wi-Fi.
3. Tap `사진 선택하기` (Choose photos) and select many photos at once.
4. When analysis finishes, review the folder tabs at the top.
5. Tap a photo to move it to another folder, then tap `폴더별 ZIP 다운로드` to download.

### On a desktop (Chrome / Edge / Safari)

1. Open the same link; you can drag a whole folder onto the drop area.
2. Check the results and unzip the downloads into your photo app or cloud drive.

### Tips

- Inside the ZIP each folder is a **directory**. Above 800 MB in one archive the app asks you to download folder by folder with `이 폴더만 ZIP`.
- Photos the model is unsure about land in `기타 / Other`. If that folder is large, add the folders you need and re-classify.
- Best accuracy comes from a Korean folder name with English keywords (`자동차` / `car, vehicle`).

## 🌐 Supported browsers

Android Chrome, iOS Safari, and current desktop Chrome, Edge and Safari. The first model load is heavy, so very old devices may feel slow.

---

# 📱 사진 자동 정리 — 안드로이드 앱 (Korean)

설치형 앱입니다. 폰에 쌓인 사진을 **기기 안에서 AI가 분류**하고, **촬영 지역(EXIF GPS)을 최상위 폴더로** 삼아
`Pictures/사진정리/` 아래에 **실제 파일을 옮겨 줍니다**. 사진은 어디로도 전송되지 않고, API 키도 서버도 필요 없습니다.

[![APK 내려받기](https://img.shields.io/badge/APK_%EB%82%B4%EB%A0%A4%EB%B0%9B%EA%B8%B0-v1.0.0-1f6feb?style=for-the-badge&labelColor=111827&logo=android&logoColor=white)](https://github.com/moocho-kosoo/Kosoo/releases/download/photo-organizer-v1.0.0/photo-organizer.apk)

- 패키지 `com.kosoo.photoorganizer` · 버전 1.0.0 · Android 8.0(API 26) 이상 · 약 62MB
- 상세 설명: **[android-app/README.md](android-app/README.md)** · 빌드: `cd android-app && ./gradlew :app:assembleDebug`

## 🗂️ 폴더가 만들어지는 규칙

```
Pictures/사진정리/
├── 강원 강릉시/풍경/       ← 지역(최상위) / AI 분류(하위)
├── 서울 성북구/인물/
├── 부산 수영구/음식/
└── 위치미상/문서_캡처/     ← 스크린샷처럼 GPS가 없는 사진
```

- **지역별 최상위 폴더 묶기**(기본 켜짐) 상태에서 스캔한 사진 중 **서로 다른 지역이 2곳 이상**이면
  `사진정리/지역명/분류/` 2단계로 만듭니다. 예) `Pictures/사진정리/강원 강릉시/풍경/`
- 사진이 **한 지역에만** 모여 있거나 토글을 끄면 중복 깊이 없이 `Pictures/사진정리/풍경/`, `…/인물/` **1단계**로 정리합니다.
- 위치 정보가 없는 사진은 **위치미상** 폴더로 묶고, 토글을 끄면 위치미상 없이 곧바로 분류 폴더로 들어갑니다.
- 분류 폴더: **인물 · 풍경 · 음식 · 동물 · 문서_캡처 · 기타** + 사용자가 만드는 커스텀 폴더

**지역명 만드는 방법**: 사진 EXIF의 GPS(`ACCESS_MEDIA_LOCATION` + `androidx.exifinterface`) → 안드로이드 기본 `Geocoder`(한국어) →
`서울 성북구`, `강원 강릉시` 같은 시/군/구 이름, 해외는 `국가_도시`(예: `일본_도쿄`). 지오코딩 결과는 **0.01도 격자 단위로 캐시**해 다시 쓰고,
네트워크가 없거나 실패하면 좌표 격자명(`좌표_37.6_127.1`), GPS 자체가 없으면 `위치미상`으로 처리합니다.

## 🤖 분류 방식 (온디바이스·무료)

- **얼굴 감지**(`face-detection`) → 얼굴이 잡히면 `인물`
- **이미지 라벨링**(`image-labeling`) → 한글·영문 키워드 사전과 대조해 점수화 (`풍경`·`음식`·`동물` 등)
- **글자 인식**(`text-recognition-korean`) → 글자가 많이 읽히면 `문서_캡처`, 파일명이 `Screenshot_*` 이어도 `문서_캡처`
- 커스텀 폴더 키워드(예: `receipt, 영수증`)가 잡히면 그 폴더를 우선 적용합니다.

## 📲 설치와 사용

1. 폰에서 위 APK 버튼을 눌러 내려받고, **"출처를 알 수 없는 앱"** 안내에서 브라우저(또는 파일 관리자) 설치를 허용합니다.
2. 앱을 열고 **권한** 카드에서 ① **사진 접근 권한** ② **모든 파일 접근 권한**(설정 화면에서 이 앱 → 허용)을 켭니다.
   ※ 모든 파일 접근이 없으면 분류·미리보기까지만 되고 실제 이동은 되지 않습니다.
3. **스캔할 폴더** 선택 → **이동/복사**, **지역별 묶기**, **위치미상 폴더** 옵션 선택 → **사진 검색 및 AI 분류 시작**
4. **분류 미리보기**에서 지역 칩 → 분류 칩 순서로 확인하고, 사진을 탭해 다른 폴더로 바꿀 수 있습니다(바뀐 경로 `→ Pictures/사진정리/…` 표시).
5. **정리 실행** → 실제 파일이 옮겨지고 갤러리에 새 폴더가 바로 반영됩니다.
6. 잘못 옮겼으면 **최근 정리 되돌리기**로 원래 위치로 복구합니다(최근 10회 기록).

---

# 📱 Photo Organizer — Android app (English)

A real installable app that classifies photos **on the device** and **moves the files** into
`Pictures/사진정리/`, using the **capture location (EXIF GPS) as the top-level folder**. Nothing is uploaded.

- Package `com.kosoo.photoorganizer`, v1.0.0, Android 8.0+ (API 26), ~62 MB
- Download: [photo-organizer.apk](https://github.com/moocho-kosoo/Kosoo/releases/download/photo-organizer-v1.0.0/photo-organizer.apk)
- Full guide: **[android-app/README.md](android-app/README.md)**

## Folder rules

```
Pictures/사진정리/
├── 강원 강릉시/풍경/       ← region (top level) / AI category
├── 서울 성북구/인물/
└── 위치미상/문서_캡처/      ← photos without GPS (screenshots)
```

- With **group by region ON** (default) and **2+ distinct regions**, photos go to `사진정리/<region>/<category>/`.
- With **one region only**, or the toggle OFF, there is no extra nesting: `Pictures/사진정리/풍경/`, `…/인물/`.
- Photos without GPS go to **위치미상** (location unknown); turn that toggle off to drop them straight into a category folder.
- Categories: 인물 · 풍경 · 음식 · 동물 · 문서_캡처 · 기타, plus your own custom folders with keywords.

Region names come from EXIF GPS (`ACCESS_MEDIA_LOCATION` + `androidx.exifinterface`) → Android `Geocoder` (Korean) →
`서울 성북구`, `강원 강릉시`, or `일본_도쿄` abroad, cached per 0.01° grid. If geocoding fails a coordinate grid name is used
(`좌표_37.6_127.1`); with no GPS the photo is treated as location-unknown.

## Install and use

1. Download the APK on the phone and allow **“Install unknown apps”** for the browser.
2. Grant **Photos** access and **All files access** (Settings → special app access → All files access → 사진 자동 정리).
   Without all-files access you can preview but not move files.
3. Pick folders to scan, choose Move/Copy and the region options, then tap **사진 검색 및 AI 분류 시작**.
4. Review by region chip → category chip; tap a photo to change its target folder.
5. Tap **정리 실행** to move/copy; the gallery updates immediately.
6. **최근 정리 되돌리기** restores the last move batch.

---

<div align="center">
<sub>만든 사람 · <a href="https://x.com/Whiskey_Achon">@Whiskey_Achon</a></sub>
</div>
