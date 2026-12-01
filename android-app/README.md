# 📱 사진 자동 정리 (안드로이드 앱)

폰에 쌓인 사진을 **기기 안에서 AI로 분류**하고, **촬영 지역(EXIF GPS)을 최상위 폴더로** 삼아
`Pictures/사진정리/` 아래에 **실제 파일을 옮겨 주는** 안드로이드 앱입니다.

- 패키지: `com.kosoo.photoorganizer`
- 버전: 1.0.0 (versionCode 1)
- 지원: Android 8.0(API 26) 이상 · targetSdk 34
- 사진은 외부로 전송되지 않습니다 (ML Kit 온디바이스 모델, API 키 없음, 무료)
- APK 내려받기: [photo-organizer.apk](https://github.com/moocho-kosoo/Kosoo/releases/download/photo-organizer-v1.0.0/photo-organizer.apk) (약 62MB)

---

## 1. 중요한 점 (웹앱과 다른 점)

기존 [organizer 웹앱](../organizer/)은 브라우저 안에서 분류만 하고 ZIP으로 내려받습니다.
이 안드로이드 앱은 다릅니다.

| | 웹앱 (organizer/) | 이 앱 (APK) |
|---|---|---|
| 사진 접근 | 사용자가 고른 사진 | 폰의 사진 폴더를 직접 스캔 |
| 분류 결과 | ZIP 다운로드 | **폰 폴더에 실제 파일 이동/복사** |
| 지역 폴더 | 없음 | **EXIF GPS → `지역명/분류` 최상위 폴더** |
| 되돌리기 | 해당 없음 | 최근 이동 작업 원상 복구 |

## 2. 폴더가 만들어지는 규칙

정리 결과는 항상 `Pictures/사진정리/` 아래에 만들어집니다.

```
Pictures/사진정리/
├── 강원 강릉시/
│   ├── 풍경/
│   ├── 음식/
│   └── 인물/
├── 서울 성북구/
│   ├── 인물/
│   └── 문서_캡처/
└── 위치미상/
    └── 문서_캡처/      (스크린샷처럼 GPS가 없는 사진)
```

- **지역별 최상위 폴더 묶기**(기본 켜짐)가 켜져 있고, 스캔한 사진에서 **서로 다른 지역이 2곳 이상**이면
  `사진정리/지역명/분류/` 2단계로 만듭니다. 예) `Pictures/사진정리/강원 강릉시/풍경/`
- 사진이 **한 지역에만** 모여 있거나 토글을 끄면, 쓸데없는 폴더를 겹치지 않고
  `Pictures/사진정리/풍경/`, `Pictures/사진정리/인물/` 처럼 **1단계**로 바로 정리합니다.
- 위치 정보가 없는 사진(스크린샷, 저장 이미지)은 **위치미상** 폴더에 모읍니다.
  토글을 끄면 `위치미상` 없이 바로 분류 폴더로 들어갑니다.
- 분류 폴더 6종: **인물 · 풍경 · 음식 · 동물 · 문서_캡처 · 기타**
  (사용자가 원하는 폴더 이름과 매칭 키워드를 추가할 수 있습니다)

### 지역명은 어떻게 만드나

1. 사진의 EXIF에서 위도·경도를 읽습니다 (`ACCESS_MEDIA_LOCATION` + `androidx.exifinterface`).
2. 안드로이드 기본 `Geocoder`(한국어)로 시/군/구 단위 이름을 만듭니다.
   예) `서울 성북구`, `강원 강릉시`, `부산 수영구`, 해외는 `국가_도시` (예: `일본_도쿄`)
3. 지오코딩은 느리기 때문에 **0.01도 격자 단위로 결과를 캐시**합니다(앱 저장소에 보관, 다음 실행에도 재사용).
4. 네트워크가 없거나 지오코더가 실패하면 **좌표 격자 이름**(예: `좌표_37.6_127.1`)으로 묶고,
   GPS 값 자체가 없으면 **위치미상**으로 처리합니다.

## 3. 분류 방식 (온디바이스, 무료)

| ML Kit 모델 | 쓰임 |
|---|---|
| 얼굴 감지 (`face-detection`) | 얼굴이 잡히면 **인물** |
| 이미지 라벨링 (`image-labeling`) | 라벨을 한글/영문 키워드 사전과 대조해 점수화 |
| 글자 인식 (`text-recognition-korean`) | 글자가 많이 읽히거나 스크린샷이면 **문서_캡처** |
| 파일명·경로 규칙 | `Screenshot_...`, `DCIM/Screenshots` 등은 **문서_캡처** |

- 세 모델은 **폰 안에서만** 동작하며 사진을 서버로 보내지 않습니다.
- 점수가 가장 높은 폴더를 고르고, 애매하면 `기타`로 둡니다.
- 커스텀 폴더 키워드가 라벨·글자에 잡히면 그 폴더를 **우선**합니다.
  예) 폴더 `영수증`, 키워드 `receipt, 영수증, invoice`

## 4. 설치 방법

1. 폰에서 위 APK 링크를 눌러 **photo-organizer.apk** 를 내려받습니다.
2. 처음 설치할 때 나오는 **"출처를 알 수 없는 앱"** 안내에서
   사용하는 브라우저(또는 파일 관리자)의 설치 허용을 켭니다.
   - Android 8~9: 설정 → 앱 → 특별한 접근 → 알 수 없는 앱 설치 → 브라우저 허용
   - Android 10 이상: 안내 창의 **설정** 버튼 → 해당 앱 **허용**
3. 설치 후 앱을 열고 **권한** 카드에서 두 가지를 허용합니다.
   - **사진 접근 권한 허용** → "사진과 동영상" 허용 (Android 13 이상)
   - **모든 파일 접근 권한 허용** → 시스템 설정 화면이 열리면 목록에서 **사진 자동 정리**를 찾아 **허용**
     (Android 11 이상. 이 권한이 있어야 폴더 사이로 파일을 실제로 옮길 수 있습니다.)

> 사진 접근 권한만 있고 모든 파일 접근이 없으면 **분류·미리보기까지는 되지만 이동/되돌리기는 실패**합니다.

## 5. 사용 순서

1. **스캔할 폴더** 선택 (기본: `DCIM/Camera`, `DCIM/Screenshots`, `Pictures`, `Download`)
2. **정리 방식** 선택
   - 이동(원본 위치에서 옮김) / 복사(원본 유지)
   - 지역별 최상위 폴더로 묶기 (기본 켜짐)
   - 위치 정보 없는 사진은 '위치미상' 폴더로 묶기 (기본 켜짐)
   - 커스텀 폴더 관리
3. **사진 검색 및 AI 분류 시작** → 사진 수에 따라 수십 초~수 분
4. **분류 미리보기**에서 확인
   - 위쪽 칩에서 `지역` → `분류 폴더` 순서로 좁혀 봅니다.
   - 사진을 탭하면 지역·분류 폴더를 바꿀 수 있고, 바뀐 경로가 `→ Pictures/사진정리/…` 로 표시됩니다.
5. **정리 실행** → 실제 이동/복사 후 갤러리에 새 폴더가 바로 나타납니다.
6. 잘못 옮겼으면 메인 화면의 **최근 정리 되돌리기** 로 원래 위치로 복구합니다.

## 6. 안전장치

- **이동/복사 토글**: 복사 모드는 원본을 그대로 두고 사본만 만듭니다.
- **되돌리기**: 최근 이동 작업(최대 10회분 기록)을 원래 경로로 되돌립니다. 복사 작업은 원본이 남아 있어 되돌릴 대상이 없습니다.
- **이름 충돌**: 대상 폴더에 같은 이름이 있으면 `사진_1.jpg` 처럼 번호를 붙입니다.
- **자기 폴더 제외**: `Pictures/사진정리/` 는 스캔 대상에서 자동으로 빠져 같은 사진을 반복 처리하지 않습니다.

## 7. 빌드 방법

요구 사항: JDK 17, Android SDK(platform 34, build-tools 34.0.0)

```bash
cd android-app
echo "sdk.dir=/path/to/Android/sdk" > local.properties   # 없으면 ANDROID_HOME 사용
./gradlew :app:assembleDebug
# 결과: app/build/outputs/apk/debug/app-debug.apk
```

검사·테스트:

```bash
./gradlew :app:testDebugUnitTest   # 로직 + 화면 스모크 테스트(Robolectric)
./gradlew :app:lintDebug
```

GitHub Actions 로 빌드하려면 `.github/workflows/build-android-apk.yml` 이 필요합니다.
이 저장소에는 Pickle GitHub 앱의 `workflows` 권한이 없어 워크플로 파일을 직접 올릴 수 없어서,
바로 쓸 수 있는 파일을 [`ci/build-android-apk.yml`](ci/build-android-apk.yml) 에 두었습니다.
GitHub 웹에서 `Add file → Create new file` 로 `.github/workflows/build-android-apk.yml` 을 만들어
그 내용을 붙여 넣으면 APK 빌드와 Releases 첨부가 자동으로 돌아갑니다.

## 8. 프로젝트 구조

```
android-app/
├── app/src/main/java/com/kosoo/photoorganizer/
│   ├── MainActivity.java        권한 · 스캔 대상 · 옵션 · 스캔 시작 · 되돌리기
│   ├── PreviewActivity.java     지역>분류 미리보기 · 수동 변경 · 실제 이동 실행
│   ├── CustomFolderActivity.java 커스텀 폴더(이름+키워드) 관리
│   ├── Scanner.java             MediaStore 사진 목록
│   ├── GeoNamer.java            EXIF GPS → 한글 지역명 (Geocoder + 0.01도 캐시)
│   ├── Classifier.java          ML Kit 얼굴·라벨·글자 추론
│   ├── Scoring.java             추론 결과 → 폴더 점수
│   ├── OrgPlan.java             지역/분류 폴더 경로 규칙
│   ├── MoveEngine.java          이동·복사 · MediaScanner · 되돌리기 로그
│   ├── PhotoIO.java / Thumbs.java / PhotoAdapter.java / Session.java / AppSettings.java
├── app/src/test/java/…          Robolectric 로직·화면 스모크 테스트
└── ci/build-android-apk.yml     GitHub Actions 워크플로(복사해서 .github/workflows 로)
```

---

# 📱 Photo Organizer — Android app (English)

An Android app that classifies photos **on the device** with ML Kit and then **moves the real
files** into folders under `Pictures/사진정리/`, using the **capture location (EXIF GPS) as the
top-level folder**.

- Package `com.kosoo.photoorganizer`, version 1.0.0, Android 8.0+ (API 26), targetSdk 34
- Nothing is uploaded: bundled ML Kit models, no API key, free
- APK: [photo-organizer.apk](https://github.com/moocho-kosoo/Kosoo/releases/download/photo-organizer-v1.0.0/photo-organizer.apk) (~62 MB)

## Folder rules

```
Pictures/사진정리/
├── 강원 강릉시/풍경/        ← region (top level) / AI category
├── 서울 성북구/인물/
└── 위치미상/문서_캡처/      ← photos without GPS (screenshots)
```

- With **“group by region” ON** (default) and **2 or more distinct regions** found,
  photos go to `사진정리/<region>/<category>/`, e.g. `Pictures/사진정리/강원 강릉시/풍경/`.
- If every photo is from **one region**, or the toggle is OFF, there is no extra nesting and
  photos go straight to `Pictures/사진정리/풍경/`, `…/인물/` and so on.
- Photos without location data go to **위치미상** (“location unknown”); turn that toggle off to
  put them directly into a category folder.
- Categories: **인물 (people), 풍경 (scenery), 음식 (food), 동물 (animals), 문서_캡처 (documents/screenshots), 기타 (other)**.
  You can add custom folders with matching keywords.

### Region names

EXIF latitude/longitude (`ACCESS_MEDIA_LOCATION` + `androidx.exifinterface`) →
Android `Geocoder` in Korean → city/district names such as `서울 성북구`, `강원 강릉시`,
`부산 수영구`, or `일본_도쿄` abroad. Geocoder results are cached per 0.01° grid so repeat runs are fast.
If geocoding fails, photos are grouped by a coordinate grid name (`좌표_37.6_127.1`); if there is no
GPS at all, they are treated as location-unknown.

## Install

1. Open the APK link on the phone and download **photo-organizer.apk**.
2. Allow **“Install unknown apps”** for the browser/file manager when prompted.
3. In the app, grant **Photos permission** and **All files access**
   (Settings → special app access → All files access → 사진 자동 정리 → Allow).
   Without all-files access you can preview results but moving files will fail.

## Use

1. Pick the folders to scan (Camera, Screenshots, Pictures, Download).
2. Choose **Move** or **Copy**, keep or turn off **group by region**, choose how to treat photos
   without location, optionally add custom folders.
3. Tap **사진 검색 및 AI 분류 시작 (Scan & classify)**.
4. Review the result: region chips → category chips → tap a photo to change its target folder
   (the dialog shows `→ Pictures/사진정리/…`).
5. Tap **정리 실행 (Run)**. Files are moved/copied and the gallery updates immediately
   via `MediaScannerConnection`.
6. **최근 정리 되돌리기 (Undo last run)** puts moved files back where they came from.

## Safety

- Move vs copy toggle; copy leaves the originals in place.
- Undo keeps a log of the last 10 move batches.
- Name collisions get `_1`, `_2` suffixes.
- `Pictures/사진정리/` is excluded from scans, so nothing is processed twice.

## Build

JDK 17 + Android SDK 34 required.

```bash
cd android-app
./gradlew :app:assembleDebug     # → app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:testDebugUnitTest # logic + Robolectric activity smoke tests
```

The GitHub Actions workflow is kept at [`ci/build-android-apk.yml`](ci/build-android-apk.yml)
because the connected GitHub app lacks the `workflows` permission to push `.github/workflows/*`.
Copy it to `.github/workflows/build-android-apk.yml` in the repository to enable CI builds
and release attachments.
