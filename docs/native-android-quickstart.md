# Seoul Signs 네이티브 Android 시작하기

## 현재 구현 범위

이 프로젝트에는 `prototype/signswipe.html`의 핵심 학습 흐름을 옮긴 Kotlin Android 앱이 있습니다.

- 22개 간판 사진과 8개 학습 덱을 앱에 포함합니다.
- 타이틀/목적 선택 화면과 스와이프 안내 화면에서 학습을 시작합니다.
- 메인 메뉴는 `Today · Explore · Streets · Saved · Profile` 탭으로 구성되어 있습니다.
- Today에서 스타터 학습을 시작하고, Explore에서 덱 소개를 확인한 뒤 학습할 수 있습니다. Streets와 Saved의 간판을 열면 카드 상세를 확인하고 개별 연습을 시작할 수 있습니다.
- Profile 설정에서만 영어/일본어와 Typecast/Gemini 음성을 선택합니다. 학습/온보딩/메뉴 상단에는 언어 전환 버튼을 두지 않습니다.
- 사진 카드 좌우 스와이프, 탭/첫 왼쪽 스와이프 답 공개, `Review`/`Got it` 평가와 마지막 카드 결과를 지원합니다.
- 다음 사진을 카드 뒤에 보이게 하며, 화면 밖으로 드래그하면 현재 포인터 이동이 끝나도록 Android 터치 입력을 사용합니다.
- Typecast 은경 22개 및 Gemini 17개 로컬 녹음을 포함합니다. 설정에서 제공자를 선택하고 직접 재생할 수 있습니다. Gemini 녹음이 없는 5개 카드는 Typecast 음성으로 자동 대체하고 화면에 안내합니다.
- 영어/일본어 학습 뜻과 맥락 전환, 음성 선택, 북마크의 로컬 저장을 지원합니다.
- 학습 화면 상단의 X 또는 기기 뒤로 가기로 중단을 요청할 수 있습니다. 확인하면 Today로 돌아가고, 진도는 기기에 저장되어 24시간 안에 이어할 수 있습니다.
- 계정·신고·알림 흐름과 서버 동기화는 아직 구현하지 않았으며 CP-012 후속 Phase 대상입니다.

## 실행

Android Studio에서 저장소 루트 `C:\Users\websp\genai06`를 열고 Gradle 동기화 후 `app` 구성을 실행합니다. Android SDK 36과 JDK 17이 필요합니다.

Windows 터미널에서는 다음 작업을 사용할 수 있습니다.

```powershell
./gradlew.bat :core:learning:test
./gradlew.bat :app:installDebug
```

앱 ID는 `com.seoulsigns.app`, 화면 이름은 `Seoul Signs`입니다. Debug APK는 `app/build/outputs/apk/debug/app-debug.apk`에 생성됩니다.

## 구조

- `core/learning`: 화면/Android API와 독립된 학습 상태 전이 규칙 및 단위 테스트
- `app`: 네이티브 Compose UI, Hilt 구성 루트, 콘텐츠·음성·환경설정 어댑터
- `app/src/main/assets`: 패키징되는 사진 및 오프라인 음성 파일

개발 시 비밀 키나 TTS API 키는 필요하지 않습니다. 음성 파일은 빌드 자산으로만 재생합니다.
