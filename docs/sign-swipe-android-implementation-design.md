# SignSwipe Android 구현 설계서

| 항목 | 내용 |
| --- | --- |
| 문서 상태 | 구현 기준안 1.0 |
| 작성 기준일 | 2026-10-21 |
| 플랫폼·언어 | Android 네이티브, Kotlin, 최초 영어·일본어 지원 |
| 기능 기준 | [PRD·SRS](sign-swipe-korean-learning-prd-srs.md) |
| 화면·인터랙션 기준 | [HTML 프로토타입](../prototype/signswipe.html), [테마 CSS](../prototype/pastel-theme.css) |
| 이 문서의 역할 | 구현 경계, 의존성, 데이터 계약, 현지화, TDD·검증·출시 게이트 확정 |

## 1. 우선순위와 이번 설계의 결정

1. 간판 사진, 카드 쌓임, 왼쪽 첫 스와이프의 답 팝업, 오른쪽 평가, 복습·저장·음성 선택 등 사용자 동작은 현재 HTML을 재현한다. PRD·SRS의 화면 ID와 수용 기준을 구현 추적 키로 쓴다.
2. 이번 요청에 따라 PRD·SRS의 “영어 UI 우선/Language=English 안내” 범위는 **Android 첫 버전부터 영어와 일본어 전체 지원**으로 변경한다. 이것은 명시적 확장이다. 한글 표기와 한국어 발음 파일은 두 언어에서 동일하다.
3. 영어·일본어 지원은 버튼 번역만이 아니다. 온보딩, 덱 이름·설명, 22개 카드의 뜻·맥락·사진 접근성 설명, 결과·오류·설정·데모 흐름까지 해당 언어로 제공한다. 사용자 진도는 언어를 바꿔도 유지한다.
4. 출시용 첫 버전은 로컬 콘텐츠·학습 중심이다. 실제 계정 동기화, 신고 서버, 푸시 알림은 HTML에서 시연용이다. 데모 빌드에는 재현하되 공개 배포 빌드에는 실연동 전까지 진입과 과장된 문구를 노출하지 않는다.
5. “버그 없는 앱”을 절대 보장하는 설계는 불가능하다. 대신 결정적 도메인 규칙, 주입 가능한 외부 경계, 실패·경계 테스트, 자동화된 출시 게이트로 **알려진 치명적 결함 없이 출시**하는 것을 목표로 한다.

기술 선택은 Kotlin + Jetpack Compose, ViewModel/StateFlow의 단방향 상태 흐름, Hilt를 통한 구성 루트의 의존성 주입, Room의 구조화 데이터와 DataStore의 소형 설정이다. 공식 Android 아키텍처 가이드도 UI·데이터 계층 분리, 저장소 경유 접근, 단방향 데이터 흐름, Compose와 DI를 권장한다. [Android 아키텍처 권고](https://developer.android.com/topic/architecture/recommendations), [Hilt 가이드](https://developer.android.com/training/dependency-injection/hilt-android)

라이브러리·Gradle 플러그인 버전은 이 문서에 고정하지 않는다. 프로젝트 생성 시 공식 안정 버전의 조합을 검증하고 version catalog에 **정확한 버전으로 고정**한다. 동적 latest 버전은 사용하지 않는다.

## 2. 범위·비범위·완료 정의

### 2.1 Android 첫 버전의 기능

- 22개 고정 카드, 8개 덱, 로컬 간판 생성 이미지, 현재 Typecast 22개와 Gemini 17개 로컬 발음.
- 온보딩, Today, Explore, 덱 소개, 전체 화면 사진 카드 학습, 답 시트, 결과, My cards, 상세, 설정.
- 학습 세션의 저장·24시간 이내 재개, 복습 간격, 북마크, 평가 Undo, 저장 취소 Undo.
- 시스템 언어 따르기 / English / 日本語 언어 선택, Typecast / Gemini 음성 선택 및 미리 듣기.
- 오프라인 최초 실행. 런타임 TTS 호출·API 키·인터넷 권한 없이 핵심 학습 가능.

### 2.2 데모와 공개 빌드의 경계

| 기능 | 내부 데모 빌드 | 공개 빌드의 조건 |
| --- | --- | --- |
| Apple/Google/이메일 로그인 | HTML처럼 로컬 시연 | 실제 인증·동기화가 없으면 숨김. 특히 Android에서 Apple 버튼을 실로그인처럼 표시하지 않음 |
| 콘텐츠 신고 | 로컬 데모 기록 | 실제 전송·개인정보 안내가 없으면 숨김 |
| 복습 알림 | UI 토글과 안내 | 실제 예약·권한 처리 없으면 숨기거나 “준비 중”으로 명확히 표시 |
| 데모 계정 삭제 | 로컬 데이터 삭제 | 실계정이 생기면 별도 삭제·서버 계약 작성 |

이 구분은 제품의 진실성을 위한 것이며 화면 스타일은 프로토타입과 동일하게 유지한다. 공개 배포 여부는 기능별 플래그로 관리하되 플래그 분기가 도메인 학습 규칙에 스며들지 않게 한다.

### 2.3 완료 정의

- PRD·SRS의 AC-01~AC-16과 이 문서의 다국어·장애·경계 테스트가 통과한다.
- 영어·일본어 UI와 22개 카드 뜻·맥락이 각각 사람의 현지화 검수를 통과한다.
- 모든 필수 로컬 미디어가 빌드 검증을 통과하고, 누락 시 명세한 대체 경로가 동작한다.
- 핵심 흐름에서 미해결 P0/P1 결함, 재현 가능한 크래시, 테스트 격리 실패, 불안정한 테스트가 없다.
- 공개 빌드에는 데모 로그인·신고·알림이 실제 기능으로 오인될 여지가 없다.

## 3. 경량 헥사고날 아키텍처

### 3.1 두 Gradle 모듈로 시작

| 모듈 | 책임 | 허용 의존성 |
| --- | --- | --- |
| :core:learning | 순수 Kotlin 엔터티, 포트, 학습 규칙·유스케이스, 상태 전이, 복습·음성 경로 결정 | Kotlin/JVM 기본 라이브러리와 테스트 라이브러리. Android, Compose, Room, Hilt 미참조 |
| :app | Compose 화면, ViewModel, 탐색, Room/DataStore·파일·오디오 어댑터, Hilt 바인딩, Android 자원 | :core:learning과 Android/Jetpack 라이브러리 |

처음부터 화면마다 모듈을 쪼개지 않는다. :app 내부는 ui, adapter/content, adapter/persistence, adapter/audio, adapter/system, di 패키지로 분리한다. 카드 공급·실계정 등 독립적인 배포 이유가 생길 때만 모듈을 추가한다.

의존 방향은 **UI → 유스케이스 → 포트 ← 어댑터**다. 가장 안쪽의 학습 규칙은 Android 타입, 파일 경로, Room 엔터티, 화면 문자열, 현재 시간을 직접 모른다. Hilt는 :app의 결합 지점에서만 포트 구현을 연결한다. ViewModel에서 Room DAO나 DataStore를 직접 열지 않는다.

### 3.2 핵심 도메인 타입

| 타입 | 핵심 필드/불변식 |
| --- | --- |
| CardId, DeckId | 불변 문자열 값 객체. 빈 값 금지, 중복 ID 금지 |
| SignCard | ID, 한국어 원문, 로마자, 카테고리 ID, 사진 자산 ID, 안전 표식. 영어·일본어 문장은 여기 넣지 않음 |
| LocalizedCard | CardId, locale, 사용자에게 보이는 뜻, 자연스러운 맥락 설명, 사진 설명, 선택적 번역 메모 |
| Deck | ID, 정렬된 CardId 목록, 대표 자산 ID |
| VoiceProvider | TYPECAST 또는 GEMINI |
| CardProgress | 마지막 평가, known/review 횟수, 연속 known, 당일 평가 횟수·현지 날짜, 마지막 시각, 다음 복습 Instant |
| LearningSession | 덱 ID, 순서 고정된 CardId 목록, 인덱스, 시작 Instant, 진입 화면, 답 공개 상태, 평가 이력 |
| EvaluationEvent | 카드 ID, known/review, 공개 여부, 이전 CardProgress 스냅샷, 세션 순번 |
| Preference | 온보딩, 목적, 음성, 진동. 앱 언어는 Android per-app locale이 단일 기준 |

진도는 CardId에만 묶인다. 번역 텍스트나 언어 코드를 진도 키에 넣지 않는다. 언어를 바꾸면 같은 카드·같은 세션을 새로운 현지화 텍스트로 다시 그린다.

### 3.3 포트와 어댑터 계약

| 포트 (:core:learning) | 메서드 수준 계약 | :app 어댑터 |
| --- | --- | --- |
| ContentPort | 덱·원본 카드·현지화 카드 조회, locale별 목록 관찰 | 번들 콘텐츠 로더; 향후 서버 공급으로 대체 가능 |
| LearningStorePort | 진행도·북마크·세션 조회, 평가/Undo/삭제 원자적 변경 | Room DAO 및 트랜잭션 래퍼 |
| PreferencePort | 목적·음성·진동 관찰/변경 | DataStore |
| AppLanguagePort | 시스템 따르기·en·ja 조회/변경 | Android per-app language 어댑터 |
| AudioClipPort | 카드 ID+제공자 → 로컬 클립 존재·경로 판정 | 패키지 자산 카탈로그 |
| AudioPlaybackPort | 재생·정지·오류 반환 | Android 오디오 플레이어 |
| TimePort | 현재 Instant, 기기 ZoneId/현지 날짜 | 시스템 시간 어댑터; 테스트용 FakeClock |
| FeatureAvailabilityPort | 데모·공개 기능 노출 여부 | 빌드 구성 어댑터 |

포트는 미래의 모든 기능을 예측한 범용 인터페이스가 아니라 **현재 유스케이스가 필요로 하는 최소 동작**으로 둔다. 조회 전용과 쓰기 동작의 의미를 분명히 한다. 오류는 내부 예외 문자열을 UI까지 흘리지 않고 MissingAsset, CorruptContent, StorageUnavailable, PlaybackFailure 등 도메인 결과로 변환한다.

Hilt는 포트 구현, Room, DataStore, 오디오, Clock을 구성 루트에서 제공한다. 유스케이스와 ViewModel은 생성자 주입한다. 테스트는 같은 포트에 FakeContent, InMemoryLearningStore, FakeAudio, FakeTime 등을 주입하며 전역 싱글턴 교체나 실제 시간 대기에 의존하지 않는다. Hilt는 Android 구성 지점에만 필요하고 순수 코어 테스트는 Hilt 없이 실행한다.

### 3.4 핵심 유스케이스

| 유스케이스 | 입력 → 결과 | 경계 |
| --- | --- | --- |
| StartSession | deckId/origin → 고정된 최대 10장 세션 | ContentPort, LearningStorePort, TimePort |
| RevealAnswer | 현재 세션 → 같은 카드의 AnswerVisible | 저장 전이만 수행; 평가 이력 없음 |
| EvaluateCard | expectedCardId, known/review, eventToken → 다음 카드/결과 대기 | 진행도·세션 인덱스·이력을 한 트랜잭션으로 확정 |
| UndoEvaluation | 마지막 유효 이벤트 → 이전 카드/진도 복원 | 기존 평가 이벤트 하나만 취소 |
| GetDueCards | now → 기한 도래 CardId 순서 | 카드별 nextReviewAt 정렬 |
| ToggleBookmark | CardId → 현재 저장 상태 | 평가와 독립 |
| ResolveAudioClip | CardId, 선택 제공자 → 실제 파일/대체 여부 | Gemini 누락 시에만 Typecast 대체 |
| ChangeVoice / ChangeLanguage | 선택 → 영속화·화면 재구성 | 언어 변경은 진도·세션에 손대지 않음 |

평가 요청에는 현재 카드 ID와 화면 이벤트 토큰을 넣어 빠른 연속 탭·회전·재시도로 같은 카드가 두 번 평가되지 않게 한다. 저장소는 세션 인덱스와 CardId를 확인한 뒤 한 번만 커밋한다. Room은 구조화된 오프라인 데이터와 트랜잭션에, DataStore는 작은 설정에 적합하다. [Room 안내](https://developer.android.com/training/data-storage/room), [DataStore 안내](https://developer.android.com/topic/libraries/architecture/datastore), [Room 트랜잭션 API](https://developer.android.com/reference/kotlin/androidx/room)

## 4. 화면 상태와 제스처의 결정적 모델

### 4.1 단방향 상태 흐름

Compose는 LearningUiState를 그리기만 하고, 사용자 동작은 LearningAction으로 ViewModel에 전달한다. ViewModel은 유스케이스 결과로 StateFlow 상태를 갱신한다. 탐색·짧은 알림·오디오 재생은 별도 일회성 효과로 다루되, 중요한 상태(인덱스·답 공개·평가)는 저장소가 기준이다. 기기 회전 후 Compose의 remember 값만으로 세션을 복구하지 않는다.

화면 상태는 Hidden, AnswerVisible, Animating, UndoWindow, CompletionPending, ExitConfirmation, Result로 구분한다. 애니메이션 상태에서는 후속 평가 입력을 받지 않는다. 접근성 버튼과 제스처는 같은 Action을 보내므로 결과가 달라지지 않는다.

| 현재 | 입력 | 다음 | 영속 데이터 |
| --- | --- | --- | --- |
| Hidden | 왼쪽 확정/Show answer | AnswerVisible | revealed=true, 평가·인덱스 불변 |
| Hidden | 오른쪽 확정/I know it | Animating → UndoWindow/다음 카드 | known + wasRevealed=false |
| AnswerVisible | 다시 왼쪽/Next photo | Animating → UndoWindow/다음 카드 | review + wasRevealed=true |
| AnswerVisible | 오른쪽/I know it | Animating → UndoWindow/다음 카드 | known + wasRevealed=true |
| AnswerVisible | 답 시트 닫기 | Hidden | revealed=false, 평가 불변 |
| Hidden/AnswerVisible | 북마크 | 동일 | 북마크만 토글 |
| UndoWindow | 3초 내 Undo | 이전 카드·이전 공개 상태 | 직전 CardProgress 복원 |
| 마지막 카드 UndoWindow | 3초 경과 | Result | 세션 종료, 결과 확정 |
| Hidden/AnswerVisible | 상단 닫기 | ExitConfirmation | 평가 변화 없음 |

답 시트가 열려 있을 때 Android 시스템 뒤로 가기는 시트를 먼저 닫고, 학습 상단 X는 종료 확인으로 간다. 위 스와이프와 사진 탭은 답 공개 단축 동작이 아니다. 이는 과거 문서의 규칙이 아니라 현재 HTML의 규칙이다.

### 4.2 제스처 엔진

UI는 pointer 좌표를 받고 순수 함수 SwipeDecision에 시작점, 끝점, 카드 폭, 유효 화면 경계, 취소 여부를 넘긴다. 가로 판별은 |dx| > 1.15 × |dy|, 확정 거리는 min(80dp, 카드 폭 × 0.25)다. 경계 미달은 SnapBack, 좌측은 Left, 우측은 Right다. 시작점이 버튼·시트 안이면 카드 제스처를 시작하지 않는다.

디바이스 유효 경계를 벗어난 포인터는 그 시점에서 한 번만 완료/취소한다. 카드 위치는 화면에 클립해 경계 밖 포인터를 계속 쫓지 않는다. 두 손가락, pointer cancel, 뷰 분리, 회전 중에는 중복 평가가 없어야 한다. 화면 미러링/RTL이 미래에 추가되어도 제품의 Left/Right 의미는 별도의 명시적 결정 전까지 고정한다.

사진 뒷장은 현재 인덱스 +1, +2의 실제 이미지다. 남은 카드가 부족하면 Nice work 완료 뒷장을 사용한다. 앞장이 왼쪽/오른쪽으로 퇴장하는 동안 뒷장은 빈 프레임 없이 남고, 다음 카드가 전면으로 올라온다. 사진 레이어는 화면/카드 경계로 클립한다. reduced motion에서는 거리·회전을 줄이되 상태 순서는 같다.

### 4.3 시간·복습·Undo

- 덱 선택: 미평가 → 기한 도래 → 기한 미도래, 같은 우선순위에서는 정의 순서. 최대 10장.
- 복습: nextReviewAt ≤ 현재 Instant, 오래된 순서로 최대 10장.
- 첫 known: 답 미공개면 72시간, 답 공개 후면 168시간. 연속 두 번째는 336시간, 세 번째 이상은 720시간 후.
- review: 원칙상 즉시 복습 후보. 같은 카드의 **현지 날짜 기준** 당일 평가가 세 번째 이상이면 24시간 뒤.
- 이 시간은 HTML과 맞추기 위해 평가 시각에 24시간 단위 Duration을 더한다. “다음 날”을 자정으로 해석하지 않는다. 기기 시간대는 dailyCount의 날짜 경계에만 쓴다.
- 평가 직후 3초 Undo 창을 둔다. 마지막 평가도 창이 지나야 결과로 이동한다. 새 평가를 하면 이전 Undo 창은 닫힌다. Undo는 직전 진도 스냅샷과 세션 인덱스·공개 상태를 한 트랜잭션으로 복원한다.
- 세션은 startedAt으로부터 24시간 이내 재개 제안. 만료 시 세션만 폐기하고 확정 진도는 보존한다. 재개 시 3초 Undo 창은 새로 주지 않는다.

Timer와 시간대는 TimePort로 주입한다. 시간 계산을 Compose 애니메이션이나 오디오 플레이어에 섞지 않는다.

## 5. 콘텐츠·다국어 설계

### 5.1 언어 선택과 저장

최초 언어는 Android 앱 언어 설정이 있으면 그것을 따르고, 없으면 기기의 우선 언어 목록에서 처음 나타나는 지원 언어(en 또는 ja)를 택한다. 두 언어가 모두 없으면 en이다. Settings의 Language 행에서 System default / English / 日本語를 선택할 수 있다. 사용자가 선택한 언어는 Android의 앱별 언어 설정과 동기화하며 **별도의 DataStore 언어 값으로 이중 관리하지 않는다**. 앱 실행 중 바꾸면 현재 화면·답 시트·오류·접근성 문구를 즉시 바꾸되 카드 ID, 평가, 저장, 한국어 음성은 그대로 둔다. Android의 앱별 언어 설정과 리소스 전환은 공식 가이드를 따른다. [앱별 언어 설정](https://developer.android.com/guide/topics/resources/app-languages)

UI 리소스는 완전한 영어 기본 res/values/strings.xml과 일본어 res/values-ja/strings.xml로 나눈다. 수량 표현은 단순 문자열 연결 대신 언어별 수량 리소스와 매개변수를 쓴다. 화면에 보이는 한국어 학습 문구는 현지화 대상이 아니라 원문 데이터다. 준비되지 않은 미래 언어는 영어로 안전하게 돌아가되, **출시 대상 일본어에서 누락되어 영어가 섞이는 것은 빌드 실패 조건**이다. [Android 현지화](https://developer.android.com/guide/topics/resources/localization), [수량 문자열](https://developer.android.com/guide/topics/resources/string-resource)

### 5.2 카드·덱 번역 데이터

정적 카드의 불변 파일에는 CardId, 한글 원문, 로마자, 카테고리, 사진·음성 자산 ID, safety를 둔다. 별도 en/ja 콘텐츠 번들에는 같은 CardId의 displayMeaning, usageTip, imageAlt, 필요 시 culturalNote를 둔다. 덱도 ID는 공유하고 title/description은 locale별로 둔다. 예: assets/content/cards.json, assets/content/en.json, assets/content/ja.json. JSON은 예시이며 빌드 시 타입 안전한 데이터로 변환해도 된다.

빌드 검증기는 다음을 검사한다: 22개 ID가 고유한가, 8개 덱의 카드 참조가 모두 존재하는가, en/ja가 모든 카드·덱·UI 키를 갖는가, 뜻·맥락·사진 설명이 공백이 아닌가, 한국어 원문은 언어 간 동일한가, 사진 22개와 준비 목록의 Typecast 22개·Gemini 17개 파일이 존재하는가. 공개 빌드에서는 Typecast 기본 음성 누락을 차단한다.

### 5.3 직역 금지·문화 적합화 정책

현지화는 영어를 일본어로 기계적으로 바꾸는 작업이 아니다. 번역자는 **한국어 간판 원문과 사진 속 맥락**을 보고, 여행자가 그 상황에서 무슨 행동을 하면 되는지 자연스러운 목적 언어로 설명한다. 영어와 일본어 각각 독립적으로 작성한다. 음식·교통·쇼핑 표현은 해당 언어권 여행자가 실제로 쓰는 어휘를 택하고, 한국의 제도를 다른 나라의 제도와 같다고 단정하지 않는다. 짧은 뜻과 맥락 설명은 모두 한국어 원문의 범위를 벗어나지 않아야 한다.

| 간판 | 영어 방향 | 일본어 방향 예시 | 피할 직역·오해 |
| --- | --- | --- | --- |
| 계산 | Checkout 또는 Pay here | お会計 / ここで支払います | 計算만 적어 수학 계산으로 보이게 하지 않음 |
| 포장 | Takeout / To go | 持ち帰り / 店内で食べずに持ち帰るときに使います | 包装만 적어 선물 포장으로 오해시키지 않음 |
| 영업중 | Open | 営業中 / お店が開いていて利用できます | “운영 중” 같은 기계적 번역 |
| 환승 | Transfer | 乗り換え / 別の路線やバスに乗り換える案内です | 단순 “교환” |
| 금연 | No smoking | 禁煙 / この場所ではたばこを吸えません | 지역별 벌금·법적 범위를 근거 없이 추가 |

위 일본어 문구는 **문체 방향 예시**이지 승인된 22개 최종 번역본이 아니다. 출시 전 각 카드에 대해 한국어 원문·사진·영어·일본어를 함께 보는 검수 시트를 만들고, 일본어 모어 사용자와 한·일 이중언어 검수자가 자연스러움·정확성·길이를 확인한다. 영어도 별도 영어 모어 검수 대상이다. 안전·의료 카드에는 추가 전문 검수를 둔다. 검수 상태(draft/reviewed/approved)와 수정 사유를 콘텐츠 버전 관리에 남긴다. 자동 번역 결과를 승인 없이 패키지에 넣지 않는다.

로마자는 원본 데이터와 동일하게 유지하며 두 언어에서 한국어 음성을 들을 수 있게 한다. 일본어 이용자를 위한 가타카나 발음 힌트는 한국어 발음 오인 위험이 있으므로 이번 필수 범위에서 제외한다. 추후 추가 시 한국어 발음 검수를 별도로 거친다.

### 5.4 다국어 UI·접근성 조건

- 한국어 사진 속 글자는 번역하거나 이미지 편집으로 바꾸지 않는다. 답의 의미·상황 설명만 사용자 언어로 표시한다.
- 이미지의 미공개 상태 접근성 설명은 정답을 누설하지 않는다. 예를 들어 “한국 지하철의 간판 사진. 보이는 한글을 읽어보세요”에 해당하는 자연스러운 en/ja 표현을 사용한다. 답 공개 후에는 뜻과 설명을 읽는다. 현재 HTML의 일반적 alt 문구를 그대로 복사하지 않는다.
- 영어·일본어의 행 길이, 줄바꿈, 버튼 폭, 숫자·날짜 표현을 각각 점검한다. 사용자 언어를 바꾸어도 22개 카드 순서·저장·복습 시각이 달라지지 않는다.
- 앞으로 언어를 추가할 때는 새 현지화 번들과 리소스, 검수·테스트만 추가한다. 핵심 학습 규칙이나 ID를 언어별로 복제하지 않는다.

## 6. 이미지·음성·오프라인 자산

### 6.1 이미지

prototype/assets/street-signs의 생성 이미지 22장을 동일 카드 ID에 매핑한다. 기존 사용자 제공 우체국 JPEG는 제거하고 로고 없는 새 생성 PNG로 교체했다. HTML 학습·상세 화면은 사진 전체를 맞춰 글자가 잘리지 않게 하고 남는 부분은 흐린 배경으로 채운다. Android도 화면 비율별 전체 맞춤/초점 메타데이터를 두되 대상 한글이 가려지면 안 된다. 앞 카드와 다음 두 장만 적극 디코딩하고, 자산은 압축·품질 검증 후 앱에 묶는다. 공개 전 한글 철자·현장 자연스러움·생성 이미지 이용 조건·안전 문구를 검수한다.

### 6.2 오디오

| 제공자 | 자산 | 현황 | 규칙 |
| --- | --- | --- | --- |
| Typecast · 은경 | assets/audio/{id}.mp3 | 22/22 | 최초 기본 선택 |
| Gemini Flash · Kore | assets/audio/gemini/{id}.wav | 17/22 | 존재하는 카드에서 사용 |

Gemini가 아직 없는 hospital, emergency, checkin, rooms, postoffice는 Gemini 선택을 유지한 채 Typecast로 대체하고 이를 사용자 언어로 설명한다. Gemini 목록에 있는 파일 자체가 재생 실패하면 일반 파일 오류를 보여주며, **무조건 조용히 다른 음성으로 바꾸지 않는다**. 재생 중 제공자를 바꾸면 이전 소리를 정지한다. Settings 미리 듣기는 출구를 요청 제공자로 재생하되 선택 설정을 변경하지 않는다. 카드 답·상세의 Listen만 수동 재생하며 자동 재생하지 않는다.

오디오 파일명과 준비 상태는 빌드 시 검증한 콘텐츠 카탈로그로 읽는다. 재생 계층은 제공자 선택과 파일 경로를 직접 하드코딩하지 않는다. 앱은 TTS API를 호출하지 않고 어떤 서비스 키도 포함하지 않는다. Gemini 누락 5개가 나중에 채워지면 카탈로그와 자산을 업데이트하고 회귀 테스트를 실행한다.

## 7. 영속성·오류·보안

### 7.1 데이터 저장

Room 테이블의 최소안은 card_progress(CardId PK), bookmark(CardId PK, savedOrder), session(단일 활성 세션), session_event(sessionId+sequence PK), demo_report(내부 빌드 전용)이다. 콘텐츠는 초기 버전에서 번들 읽기 전용이므로 Room에 무조건 복제하지 않는다. DataStore에는 온보딩·목적·음성·진동 등 작은 설정을 둔다. 앱별 언어는 Android 설정을 기준으로 한다.

EvaluateCard와 Undo는 Room의 트랜잭션 안에서 진행도, 세션 인덱스, 이벤트 스냅샷을 함께 갱신한다. 실패 시 전부 롤백하고 이전 화면 상태를 보존한다. 북마크는 CardId 중복을 허용하지 않는다. 데이터 삭제는 범위가 다른 두 경로(학습 진도/데모 계정)를 테스트한다. 마이그레이션 스키마를 버전 관리하고 데이터 파괴적 재생성은 개발용 테스트에만 허용한다.

### 7.2 예외 처리

| 실패 | 사용자 경험 | 테스트 핵심 |
| --- | --- | --- |
| 이미지 누락/디코딩 실패 | 식별 가능한 대체 표면과 한국어 원문, 학습 버튼 유지 | 카드 평가 가능, 크래시 없음 |
| 오디오 자산 누락/손상 | 재생 실패 안내, 선택·진도 불변 | 실패 후 다른 카드 재생 가능 |
| 저장 공간 부족/DB 오류 | 평가 확정하지 않고 재시도 안내 | 반만 저장된 진도·세션 금지 |
| 콘텐츠 en/ja 누락 | 빌드 실패 | 출시 빌드에서 혼합 언어·빈 의미 없음 |
| 세션 참조 카드가 콘텐츠에서 사라짐 | 안전하게 세션 종료 또는 유효 카드로 복구하고 안내 | 인덱스 범위 오류 없음 |
| 기기 시간·시간대 변경 | Instant 기한 유지, 현지 날짜의 dailyCount만 재계산 | 중복 평가·음수 경과 시간 방지 |
| 앱 백그라운드·프로세스 종료 | 확정한 결과와 현재 카드 복구 | 24시간 이내 재개/이후 세션 만료 |

런타임 권한은 핵심 학습에 필요하지 않다. 위치·마이크 권한과 원격 TTS 키를 넣지 않는다. 데모 이메일 입력은 로그에 남기지 않는다. 저장된 학습 데이터는 기기 앱 전용 영역에 둔다.

### 7.3 측정 가능한 비기능 기준

| 항목 | 완료 기준 |
| --- | --- |
| 첫 화면 | 오프라인 중급 기기에서 학습 진입 후 첫 사진과 필수 버튼을 2초 이내 표시 |
| 스와이프 반응 | 손가락 이동에 카드가 지연 없이 반응하고, 확정 애니메이션은 입력 후 100ms 이내 시작 |
| 긴 세션 | 카드 200회 반복·화면 왕복·오디오 전환 후 크래시, 중복 소리, 지속적인 이미지 메모리 증가 없음 |
| 작은 화면·글자 확대 | 320dp 너비와 큰 글씨에서도 답 시트·설정이 스크롤되며 필수 버튼이 가려지지 않음 |
| 접근성 | 모든 제스처에 버튼 대안, 조작 대상 48dp 이상, TalkBack에서 미공개 답을 먼저 읽지 않음 |
| 오프라인 | 설치 후 네트워크를 끈 상태에서 온보딩부터 카드 평가·저장·두 음성 재생까지 가능 |

측정은 고정된 기준 에뮬레이터와 실제 중급 기기를 함께 사용하고, 기기·OS·빌드·측정 방법을 테스트 기록에 남긴다. 수치가 어려운 저사양 기기는 별도 성능 결함으로 분류해 디자인/이미지 크기와 함께 조정한다.

## 8. 화면 구현 지도

| PRD 화면 | 주 Composable/ViewModel | 핵심 상태·동작 | 주요 테스트 |
| --- | --- | --- | --- |
| OB-01/OB-02 | OnboardingRoute | 목적 단일 선택·Skip·튜토리얼 | 선택 전 버튼 비활성, 언어 변경 |
| H-01 | TodayRoute | due 수·목적별 추천·통계 | 0/양수 due, 3개 목적 |
| E-01/D-01 | ExploreRoute, DeckRoute | 7개 덱·금연/할인/병원·세션 시작 | 덱 순서·카드 수·10장 한도 |
| L-01/L-02 | LearningRoute | 사진 스택·제스처·답 시트·음성·Undo | 상태 전이·경계·스냅샷·TalkBack |
| X-01/R-01 | ExitSheet, ResultRoute | 종료 확인·자기평가 결과 | 0장 중단·마지막 Undo |
| M-01/C-01 | LibraryRoute, DetailRoute | 저장/복습 목록·상세·발음 | 빈 상태·정렬·독립 북마크 |
| S-01 | SettingsRoute | en/ja 언어, 음성·미리 듣기·진동 | 설정 영속·음성 대체·언어 보존 |
| A/F/P 데모 | DemoRoutes | 로컬 시연/데이터 삭제 | 공개 빌드 숨김, 삭제 범위 |

ViewModel은 화면별로 필요한 유스케이스만 받는다. Compose 컴포넌트는 가능한 한 상태와 이벤트 콜백을 인자로 받는 순수 UI로 둔다. UI가 현재 시각을 직접 읽거나 복습 시점을 계산하지 않는다. 스크린 리더 Semantics와 테스트 태그는 화면의 의미 있는 조작 단위에만 부여한다. Compose UI 테스트는 Semantics를 통해 찾고 누른다. [Compose 테스트](https://developer.android.com/develop/ui/compose/testing), [접근성 Semantics](https://developer.android.com/develop/ui/compose/accessibility/semantics)

## 9. TDD 실행 규칙과 상세 테스트 계획

### 9.1 반드시 지킬 순서

각 세로 기능 조각마다 **실패하는 테스트 작성(RED) → 최소 구현(GREEN) → 중복 제거·명명·경계 정리(REFACTOR)**를 한 작업 단위로 한다. 회귀 버그는 재현 테스트를 먼저 추가한다. 테스트를 통과시키기 위해 임의의 대기, 전체 테스트 비활성화, 구현 조건을 테스트에서 복제하는 방법을 사용하지 않는다. 테스트가 어렵다면 포트·상태 분리를 먼저 개선한다. UI 외형 비교만으로 규칙 테스트를 대체하지 않는다.

구현 순서는 ① 콘텐츠·현지화 스키마와 검증기 ② 도메인 세션/복습/Undo ③ 저장소 어댑터 ④ ViewModel ⑤ Compose 화면·제스처 ⑥ 오디오·언어 설정 ⑦ 데모 흐름과 최종 회귀다. 각 단계가 완료될 때마다 테스트와 PRD 수용 기준을 연결한다.

### 9.2 테스트 계층

| 계층 | 환경 | 대상 | 실행 시점 |
| --- | --- | --- | --- |
| 빠른 단위 테스트 | 로컬 JVM, FakeClock·FakePort | 복습 시간, 카드 선택, 상태 전이, Undo, 음성 경로, 언어 fallback | 매 변경·매 PR |
| 저장소/콘텐츠 계약 테스트 | 로컬 또는 에뮬레이터 | Room 트랜잭션·마이그레이션, DataStore, 22개 자산/번역 키 | 매 PR |
| Compose 화면 테스트 | 에뮬레이터 | 버튼·시트·내비게이션·Semantics·작은 화면 | 매 PR |
| 골든/스크린샷 테스트 | 고정 폰트·크기·로케일 | 영어/일본어 주요 상태, 스택·답 시트·빈 상태 | 매 PR의 UI 변경 |
| 앱 전체·장애 테스트 | 에뮬레이터와 실제 기기 | 오프라인, 음성 파일 디코딩, 프로세스 종료, 장시간 사용 | 병합 전·출시 전 |

테스트 다수는 빠른 단위 테스트로 두고 실제 플랫폼 동작은 에뮬레이터/기기 테스트로 확인한다. 커버리지 숫자만으로 품질을 판정하지 않는다. [Android 테스트 전략](https://developer.android.com/training/testing/fundamentals/strategies), [무엇을 테스트할지](https://developer.android.com/training/testing/fundamentals/what-to-test)

### 9.3 규칙·경계 테스트 목록

| ID | Given → When → Then |
| --- | --- |
| D01 | 덱 카드 4개, 진도 없음 → 시작 → 정의 순서의 4개만 세션에 있음 |
| D02 | 미평가·due·미도래 혼합 → 덱 시작 → 미평가→due→미도래, 같은 그룹 원래 순서 |
| D03 | due 카드 11개 → 복습 시작 → 기한 오래된 10개만, 중복 없음 |
| D04 | due 카드 0개 → 복습 시작 → 빈 상태; 세션 생성 안 함 |
| S01 | Hidden → 왼쪽 첫 확정 → 같은 CardId AnswerVisible, 진행도·인덱스 불변 |
| S02 | Hidden → 오른쪽 → known/wasRevealed=false, 다음 카드 |
| S03 | AnswerVisible → 왼쪽/Next photo → review/wasRevealed=true, 다음 카드 |
| S04 | AnswerVisible → 오른쪽 → known/wasRevealed=true, 다음 카드 |
| S05 | AnswerVisible → 닫기 → Hidden, 이벤트 0개 |
| S06 | Animating 중 연속 스와이프·더블 탭 → 이벤트 1개, 인덱스 1회 증가 |
| S07 | 카드 ID가 화면과 저장소에서 어긋난 평가 요청 → 거절, 진도 불변 |
| G01 | dx가 임계 거리 바로 아래/같음/바로 위 → SnapBack/확정 경계 정확 |
| G02 | 가로 1.15배 경계, 세로 스크롤, 역방향 변경 → 최종 판정 일관 |
| G03 | 포인터 화면 밖, cancel, 두 손가락 → 카드가 디바이스 밖을 따라가지 않고 한 번 이하 평가 |
| R01 | 첫 known 미공개/공개 → 각각 72/168시간 뒤 |
| R02 | 연속 known 2회/3회 → 336/720시간 뒤; review 후 연속 횟수 초기화 |
| R03 | review 1·2회/현지 당일 3회 → 즉시/24시간 뒤 |
| R04 | 시간대 변경·DST 경계·자정 직전/후 → Instant 기한은 동일, dailyCount는 현지 날짜로 리셋 |
| U01 | 평가 직후 2.999초 Undo → 이전 카드·진도·공개 상태 복원 |
| U02 | 3초 경과 또는 새 평가 후 Undo → 이전 평가를 늦게 취소하지 않음 |
| U03 | 마지막 카드 평가 → Undo 창 동안 결과 미표시; 만료 후 결과 |
| U04 | 저장 해제 Undo와 평가 Undo → 서로 범위를 침범하지 않음 |
| P01 | 평가 저장 중 DB 실패 → 카드/진도/세션 모두 이전 상태 |
| P02 | 재실행 23:59:59 / 24:00:00 경계 → 재개 제안/세션 폐기 |
| P03 | 화면 회전·프로세스 종료 후 AnswerVisible → 같은 사진·답 상태 복원 |
| A01 | Gemini 준비/미준비 카드 → 각각 Gemini/Typecast 파일과 대체 안내 |
| A02 | Typecast/Gemini 전환·미리 듣기 → 이전 재생 정지, 미리 듣기는 선택 불변 |
| A03 | WAV/MP3 손상·없는 파일 → 안내, 화면·진도 유지, 후속 재생 가능 |
| L01 | 앱 언어 en↔ja 전환 중 답 시트 → 카드 ID·진도·오디오 유지, 모든 문장 현지화 |
| L02 | 일본어 카드 22개/덱 8개/모든 UI 키 → 비어 있거나 영어 잔존한 필수 키가 있으면 빌드 실패 |
| L03 | 미지원 시스템 언어 → 완전한 영어 기본 리소스로 동작 |
| L04 | en/ja 200% 글씨·좁은 화면·pseudo locale → 버튼/뜻 잘림 없고 스크롤 가능 |
| L05 | 영어·일본어 전문가 리뷰 → 오역·기계적 직역·문화적 오해 0건 승인 상태 |
| X01 | 공개 빌드 → 데모 로그인·신고·알림 진입 노출 0건 |
| X02 | 데이터 삭제 범위 두 종류 → 학습 자료만/데모 계정 포함 정확히 삭제 |

도메인 상태기에는 유효 Action의 임의 순서를 생성하는 성질 기반 테스트도 추가한다. 항상 0 ≤ index ≤ ids.size, 이벤트 수 ≤ 확정 평가 수, 북마크 중복 없음, 공개만으로 진도 불변, 한 이벤트 토큰당 평가 최대 1회라는 불변식을 검사한다. 이는 모든 상태 조합을 손으로 나열하기 어려운 영역의 회귀를 찾기 위함이다.

### 9.4 기기·시각·현지화 검증

- 영어·일본어 각각 온보딩, Today, 덱, 질문/답, 결과, 저장/복습, 상세, 설정을 스크린샷 기준으로 확인한다. 사진 문구 가독성, 답 시트 상승, 뒷 카드 노출, 작은 화면/큰 글씨를 포함한다.
- TalkBack으로 숨겨진 답이 먼저 읽히지 않는지, 답 공개 후 뜻과 버튼 순서가 맞는지, 음성 선택 상태가 읽히는지 확인한다. 조작 가능한 대상은 최소 48dp 터치 영역을 확보한다. [Compose 접근성 기본값](https://developer.android.com/develop/ui/compose/accessibility/api-defaults)
- 일본어 긴 문장과 향후 언어 확장을 위해 pseudo locale을 켜서 하드코딩·문자열 이어 붙이기·레이아웃 파손을 찾는다. [의사 로케일 테스트](https://developer.android.com/guide/topics/resources/pseudolocales)
- 네트워크 끔, 저장 공간 부족, 오디오 중단, 빠른 반복 스와이프, 회전, 백그라운드/복귀, 중급·저사양 기기의 메모리 압박을 검사한다.
- 단위 테스트의 FakeAudio가 통과해도 실제 MP3/WAV 디코딩·정지·다음 재생은 최소 한 번 실제 기기/에뮬레이터에서 확인한다.

### 9.5 CI와 출시 차단 규칙

매 PR에 컴파일, 정적 분석/서식, 코어 단위 테스트, 콘텐츠·로케일 완전성 검사, 저장소 테스트, 주요 Compose 테스트를 실행한다. 화면 변경에는 영어·일본어 골든 차이를 검토한다. 병합 전 핵심 경로 에뮬레이터 테스트, 출시 전 실제 기기 오프라인·음성·TalkBack·복구 테스트를 수행한다. 실패하거나 불안정한 테스트는 무시/격리한 채 출시하지 않는다. 핵심 학습 규칙의 분기 커버리지 90% 이상을 목표로 하되 수치보다 AC와 경계 사례의 실제 검증을 우선한다.

### 9.6 PRD 수용 기준과 테스트 연결

| PRD·SRS 기준 | 이 설계의 자동/수동 확인 |
| --- | --- |
| AC-01 첫 실행 | OB-01/02 Compose 흐름, D01, en/ja 온보딩 스냅샷 |
| AC-02~05 답·평가·Undo | S01~07, G01~03, U01~04, L-01/L-02 UI 테스트 |
| AC-06~08 화면 경계·마지막 카드·오프라인 | G03, U03, X01, 오프라인 기기 시나리오 |
| AC-09~11 음성 | A01~03, 로컬 자산 검사, 실제 MP3/WAV 디코딩 |
| AC-12 세션 복구 | P01~03, 회전·프로세스 종료 기기 테스트 |
| AC-13 저장 취소 | U04, LibraryRoute UI 테스트 |
| AC-14 오프라인 자산 | 콘텐츠 빌드 검사, 비행기 모드 E2E |
| AC-15 삭제 | X02, Room 범위·트랜잭션 테스트 |
| AC-16 접근성 | L04, TalkBack·48dp·긴 문자열/작은 화면 테스트 |

이번 요청으로 추가된 영어·일본어 지원은 L01~05와 번역 승인 기록을 별도 필수 게이트로 삼는다. PRD에 없는 새 요구사항이므로 Android 구현 완료 시 PRD 언어 범위도 함께 개정한다.

## 10. Android 개발 인계 체크리스트

1. HTML의 22개 카드·8개 덱·이미지·음성 카탈로그를 콘텐츠 버전 1로 고정하고 en/ja 현지화 작성·검수 작업을 병행한다.
2. :core:learning의 포트와 테스트부터 만든다. 상태 전이·복습·Undo·음성 선택이 Android 없이 통과해야 한다.
3. Room·DataStore·자산 로더·오디오 어댑터를 붙이고 동일 계약 테스트를 Fake와 실제 어댑터에 적용한다.
4. Compose 화면은 프로토타입 스크린샷을 기준으로 순서대로 만들되 사용자 입력은 공통 Action으로 ViewModel에 전달한다.
5. 두 언어의 화면·콘텐츠·접근성·오류까지 완료한 뒤 공개 빌드 기능 노출을 점검한다.
6. 문서/프로토타입/Android 결과가 다를 때는 버그인지 의도적 변경인지 먼저 판정하고, 변경이면 해당 산출물을 함께 고친다.

## 11. 참고한 공식 Android 자료

- [Android 앱 아키텍처 권고](https://developer.android.com/topic/architecture/recommendations)
- [Hilt 의존성 주입](https://developer.android.com/training/dependency-injection/hilt-android)
- [Room 로컬 데이터](https://developer.android.com/training/data-storage/room) / [DataStore 설정](https://developer.android.com/topic/libraries/architecture/datastore)
- [앱별 언어 설정](https://developer.android.com/guide/topics/resources/app-languages) / [현지화](https://developer.android.com/guide/topics/resources/localization)
- [Compose UI 테스트](https://developer.android.com/develop/ui/compose/testing) / [Android 테스트 전략](https://developer.android.com/training/testing/fundamentals/strategies)
