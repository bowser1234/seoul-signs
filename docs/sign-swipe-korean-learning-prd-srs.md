# SignSwipe 한국어 간판 학습 앱 — 최종 PRD + SRS

| 항목 | 결정 |
| --- | --- |
| 문서 버전 | 1.0 · Android 구현 기준 |
| 기준일 | 2026-10-21 |
| 제품/대상 | SignSwipe · 한글을 대략 읽는 한국 방문 예정자와 방문자 |
| 출시 플랫폼 | Android 세로형 모바일 앱 |
| 최초 UI 언어 | 영어. 학습 대상 문구와 발음은 한국어 |
| 인터랙션·시각 기준 | [signswipe.html](../prototype/signswipe.html) 및 [pastel-theme.css](../prototype/pastel-theme.css) |
| 콘텐츠 기준 | 프로토타입의 22개 카드, 8개 덱, 로컬 사진과 준비된 음성 파일 |

## 0. 문서 사용 원칙과 구현 범위

이 문서는 현재 동작하는 HTML 프로토타입을 Android 앱으로 옮기기 위한 제품·기능·화면·상태 명세다. 화면의 실제 배치, 색, 이미지 크롭, 전환 감각, 영어 문구는 위 두 프로토타입 파일을 최우선 시각 기준으로 삼는다. 이 문서의 수치와 규칙은 프로토타입의 동작을 설명하고 Android에서 빠뜨리지 않기 위한 것이다. 둘이 충돌하면 **현재 HTML의 사용자 경험을 우선**하고, 앱 개발 중 변경이 필요하면 문서와 디자인을 함께 개정한다.

최초 Android 구현 범위는 오프라인으로 동작하는 22개 간판 학습, 스와이프, 답 팝업, 복습, 저장, 결과, 음성 선택과 로컬 설정이다. 기존 문서에 있던 300개 카드, 서버 API, 실제 계정 동기화, 실시간 알림, 관리자 운영 기능은 이 구현의 필수 범위가 아니다. 프로토타입의 로그인·신고·알림 화면은 **시연용 로컬 흐름**이며, 배포용 앱에서 실제 기능인 것처럼 표시해서는 안 된다. 화면 재현과 실제 서비스 연동을 구분한다.

Android 구현은 Kotlin + Jetpack Compose 기반 네이티브 UI로 결정한다. HTML을 WebView로 감싼 결과가 아니라 동일한 사용자 경험을 재현한다. 생성 이미지 22개와 Typecast 녹음 22개는 첫 버전에 포함한다. 학습 기록은 기기에 저장한다. 이후 카드 공급·서버 동기화는 별도 단계다.

## 1. 제품 목표와 사용자

한글 글자는 읽지만 한국 생활 어휘를 아직 모르는 사용자가 **실제 거리에서 볼 법한 간판 사진을 먼저 보고 뜻을 추측**한다. 모르면 왼쪽으로 스와이프해 답을 확인하고, 알면 오른쪽으로 넘긴다. 정답 채점이 아닌 자기평가이며, 짧은 세션과 간격 복습으로 여행에서 유용한 단어를 익힌다.

핵심 사용자: 한국 여행 준비 중이거나 여행 중인 성인 외국인. 한글 읽기는 초급 이상, 기본 설명 언어는 영어, 학습 시간은 수분 내외다.

이번 버전의 제품 원칙은 다음과 같다.

1. 사진이 화면의 주인공이다. 학습 화면에서 사진은 거의 전체 높이를 채우고, 간판 문구는 이미지 안에 자연스럽게 보여야 한다.
2. 답은 처음부터 표시하지 않는다. 왼쪽 첫 동작이 답 팝업을 열며, 이것만으로 카드를 넘기거나 복습 횟수를 기록하지 않는다.
3. 오른쪽은 알고 있음, 답 확인 후 왼쪽 또는 Next photo는 복습 대상으로 기록한다.
4. 현재 카드 뒤에 다음 사진 카드 최대 두 장을 보이게 쌓아, 넘기기 전에 빈 배경이 드러나지 않게 한다.
5. 사진·발음은 앱에 포함된 로컬 자산을 사용한다. 학습 및 음성 재생에 인터넷이나 TTS API 키가 필요하지 않다.

## 2. 출시 범위와 제외 범위

| 구분 | Android 첫 구현 |
| --- | --- |
| 포함 | 온보딩, Today, Explore, 덱 소개, 전체 화면 카드 학습, 답 팝업, 북마크, 실행 취소, 복습 큐, 결과, My cards, 카드 상세, 설정, 두 음성 선택/미리 듣기, 로컬 저장 |
| 포함 콘텐츠 | 실제 프로토타입과 같은 22개 카드 및 사진, 기본 덱 1개와 상황 덱 7개 |
| 시연 흐름 | 로그인·이메일 코드, 신고, 복습 알림, 데이터 삭제의 화면 구조와 로컬 상태 변화 |
| 제외 | 실계정·메일 발송·기기 간 동기화·신고 서버 전송·푸시 알림·관리자 기능·카메라 번역·사용자 위치 기반 추천·자동 정답 채점 |

시연 흐름은 개발·사용성 테스트 빌드에서만 프로토타입과 동일하게 보여준다. 공개 배포 전에는 실서비스로 연결하거나, 해당 진입과 실제 기능을 암시하는 문구를 숨기거나 바꿔야 한다. 특히 “Sign in to sync progress”, “Send report”, “Review reminders”는 현재 프로토타입만으로는 실제 동기화·전송·알림을 의미하지 않는다.

## 3. 정보 구조와 전체 여정

- 첫 실행: 목적 선택 → 사용법 → 10장 스타터 덱 → 결과 → Today.
- 재실행: Today → 추천 덱 / 복습 / Explore / My cards / Settings.
- Explore → 상황 덱 소개 → 학습. Explore의 금연·할인·병원 바로가기 → 카드 상세.
- My cards → Saved 또는 To review → 카드 상세 또는 복습 시작.
- 학습: 사진 질문 → 오른쪽은 안다/다음 사진. 왼쪽 첫 동작은 답 팝업/같은 사진. 답 팝업에서 Next photo 또는 다시 왼쪽은 복습 기록/다음 사진, 오른쪽은 안다 기록/다음 사진, 답 닫기는 미공개 상태 복귀.
- 마지막 카드 평가 → 3초 Undo 기회 → 결과.
- Today 우상단 프로필 → Settings → 음성·데모 계정·설정·삭제.

하단 탭은 Today, Explore, My cards의 3개이며 학습·결과·상세·설정 화면에서는 보이지 않는다. 앱을 다시 열 때 24시간 이내의 미완료 세션이 있으면 이어하기 확인 시트를 먼저 보여준다.

## 4. 화면 명세

아래 화면 ID는 Android 화면설계서·내비게이션 그래프·테스트 사례의 공통 키다. 화면별 실제 카피와 시각 요소는 HTML을 기준으로 한다.

### OB-01 목적 선택

- 최초 실행 또는 데모 계정 삭제 후 표시. 상단 브랜드와 Skip, 출구 사진, “Read the signs. Feel at home.”, “Why are you learning?” 질문을 배치한다.
- Travel / Study / Live in Korea 중 하나만 선택 가능. 선택 전 Continue 비활성. Skip은 Travel을 저장한다.
- 선택 또는 Skip 후 OB-02로 이동한다. 목적은 Today 추천에만 사용한다. 첫 학습 세션은 목적과 무관하게 10장 스타터 덱이다.

### OB-02 사용법

- 출구 사진 예시, “What does this sign mean?”, 왼쪽은 답 보기, 오른쪽은 다음 사진, 북마크 안내를 보여준다.
- 예시를 좌우로 움직이면 문구와 피드백만 바뀌며 실제 학습 진행도는 기록하지 않는다. Start learning은 예시 조작 여부와 무관하게 스타터 덱을 시작한다.

### H-01 Today

- 상단 인사와 Settings 진입용 프로필 아이콘, 현재 복습 건수와 Review now/Explore signs, 목적별 추천 덱, 10장 스타터 믹스 링크, 상황 카테고리, Signs seen/Saved signs 통계를 순서대로 둔다.
- 추천 덱은 Travel=Transport, Study=Everyday signs, Live in Korea=Shops로 고정한다. 현재 프로토타입은 학습 이력에 따라 추천 덱을 자동 변경하지 않는다.
- 복습 건수가 0이면 “You’re all caught up”과 Explore signs, 1건 이상이면 Review now를 표시한다. Signs seen은 평가 기록이 있는 고유 카드 수다.

### E-01 Explore

- 상단 “Choose where you’ll use Korean.”, 금연·할인·병원 바로가기 카드, 7개 상황 덱 목록과 하단 탭을 표시한다.
- 바로가기 탭은 카드 상세로, 덱 탭은 D-01로 이동한다. 덱별 사진·설명·카드 수·이미 본 수를 표시한다. 검색/필터는 없다.

### D-01 덱 소개

- 대표 사진, 덱 제목/설명, 카드 수와 예상 시간, 첫 3개 한국어 미리보기, 학습 진도, Start N signs 또는 Practice this deck을 표시한다.
- N은 실제 세션 카드 수이며 최대 10이다. 예상 시간 표기는 카드 수 × 0.45분을 반올림하고 최소 1분이다.
- 이미 본 수가 전체와 같으면 Practice this deck으로 문구를 바꾼다. 시작 시 새 세션을 만든다.

### L-01 학습 질문 — 답 미공개

- 화면을 채우는 간판 사진 위에 상단 닫기·덱 이름·현재 번호/총수·진행 막대, 중앙 “What does this sign mean?”, 안전 카드의 “Safety sign”, 하단 4개 원형 동작 버튼을 겹친다.
- 사진 속 대상 문구가 보이되 영어 뜻·로마자·설명은 이 상태에서 표시하지 않는다. 한국어 문구를 별도의 큰 정답 레이블로 미리 보여주지 않는다.
- 사진 뒤에는 다음 카드의 사진 최대 두 장이 살짝 보이는 스택을 유지한다. 남은 사진이 적으면 다음 사진 한 장 또는 Nice work 완료 카드를 뒷장으로 채운다.
- 하단 버튼은 왼쪽부터 Undo, 모른다/Show answer, Save sign, I know it이다. 시각 아이콘만 보여도 각 버튼의 접근성 이름은 동작을 설명해야 한다.
- 왼쪽 첫 스와이프/Show answer는 L-02를 열고 카드 번호·평가·복습 횟수를 바꾸지 않는다. 오른쪽/I know it은 즉시 known 평가 후 다음 사진으로 이동한다.

### L-02 학습 답 팝업

- **같은 사진 위** 하단에서 부드럽게 올라오는 밝은 답 시트다. 사진을 다른 화면으로 바꾸지 않는다.
- THE ANSWER, 한국어, 로마자, 영어 뜻, 한 줄 맥락 설명, Typecast/Gemini 음성 선택, Listen, Save, Next photo를 표시한다. 시트는 내용이 길면 내부 스크롤된다.
- Next photo 또는 답이 열린 상태의 왼쪽 재스와이프/하단 중앙 버튼은 review 평가 후 다음 사진으로 이동한다. 답이 열린 뒤 오른쪽/I know it은 known 평가 후 다음 사진으로 이동한다.
- 팝업의 닫기 버튼은 평가 없이 L-01 미공개 상태로 돌아간다. 팝업을 여는 것 자체는 “틀림”으로 집계하지 않는다.
- 음성 선택 변경은 앱 전체 기본 발음 설정에 즉시 반영되고 저장된다. Save는 스와이프 평가와 무관하다.

### X-01 학습 종료 확인

- 학습 상단 닫기 또는 Android 뒤로 가기에서 “End this session?” 시트를 띄운다. Keep learning은 같은 카드로 복귀, End session은 평가한 카드가 있으면 R-01, 없으면 시작 화면으로 돌아간다.
- 답 팝업이 열렸을 때 Android 뒤로 가기는 먼저 답 팝업을 닫는다. 상단 닫기는 종료 확인을 연다.

### R-01 세션 결과

- 완료/중단 제목, “You saw N signs”, I know it 수, Practice again 수, 뜻 공개 수, 자기평가이지 시험 점수가 아니라는 문구, 다음 제안, Back to Today를 표시한다.
- due 카드가 있으면 Review N signs, 없으면 Explore next deck을 표시한다. N은 이번 세션에서 확정한 평가 수다. 마지막 평가 직후에도 3초간 Undo를 허용한 뒤 결과로 이동한다.

### M-01 My cards

- Saved / To review 분할 선택. Saved는 저장 순서의 역순, To review는 복습 예정 시각이 이른 순서다.
- Saved 행은 사진·한국어·영어 뜻·카테고리와 제거 아이콘. 제거 직후 3초 Undo가 가능하다.
- To review에는 현재 시각 이전에 복습할 카드만 표시한다. 1개 이상이면 Review now가 복습 세션을 시작한다. 두 목록 모두 비었을 때 각기 빈 상태 문구와 Explore signs 진입을 제공한다.
- 행 탭은 C-01로 이동한다.

### C-01 카드 상세

- My cards의 행 또는 Explore 바로가기에서 진입한다. 사진, 카테고리, 한국어, 로마자, 발음 재생, 음성 선택, 영어 뜻, 맥락 설명, Save/Remove, Report를 표시한다.
- 상세 화면은 학습 자기평가를 추가하지 않는다. 여기의 음성 선택도 전역 설정이다. Report는 F-01을 연다.
- 현재 HTML의 신고 진입은 이 화면에 있다. 학습 답 팝업에 신고 버튼을 임의로 추가하지 않는다.

### S-01 Settings

- Today 우상단 프로필에서 진입. Account, Learning, Pronunciation voice, App, Privacy 구역 순서다.
- Pronunciation voice는 Typecast · 은경과 Gemini Flash · Kore의 단일 선택 항목이다. 선택 상태를 명확히 표시하고 즉시 로컬 저장한다. 각 항목의 미리 듣기 버튼은 “출구”를 재생하며 선택 상태를 바꾸지 않는다.
- 현재 파일 준비 수는 Typecast 22/22, Gemini 17/22로 표시한다. Gemini를 고른 상태에서 녹음이 없는 다섯 카드(우체국 포함)는 Typecast로 자동 대체하고 그 사실을 화면에 알린다.
- Review reminders는 프로토타입에서 상태 토글일 뿐 실제 알림이 아니다. Reminder time은 7:00 PM 안내 모달, Language는 English 안내 모달이다. Haptics 토글 상태는 저장하지만 HTML에는 실제 진동이 없다. Android 네이티브 구현에서는 켜짐일 때 경미한 조작 피드백을 연결하고 꺼짐이면 발생시키지 않는다.
- Delete learning data, 데모 계정 삭제, About this prototype으로 이동할 수 있다.

### A-01/A-02 시연용 로그인

- A-01에는 Apple, Google, email, Not now 진입이 있다. Apple/Google은 외부 인증을 호출하지 않고 데모 계정 상태만 저장한다.
- A-02는 이메일 형식을 검사하고 2단계에서 프로토타입 코드 123456을 검사한다. 이메일 발송·서버 인증·동기화는 없다. 화면과 카피는 내부 시연 범위로 분리한다.
- 로그아웃 확인 후 계정 표시만 제거한다. 현재 로컬 학습 진도는 그대로 남는다.

### F-01 시연용 신고, P-01 삭제, 기타 팝업

- 신고: Translation is wrong / Image is unclear or inappropriate / Other 중 한 가지 필수, 선택 설명 최대 500자. Send report는 카드 ID·사유·설명·시각을 로컬에 추가하고 감사 메시지를 띄운다. 서버 전송은 없다.
- 학습 데이터 삭제: 북마크·진도·신고·진행 중 세션을 지우고 설정으로 돌아간다. 목적·음성 선택·알림/진동 설정은 유지한다.
- 데모 계정 삭제: 위 학습 데이터를 지우고 계정도 제거한 뒤 온보딩으로 돌아간다. 실제 서버 계정 삭제를 뜻하지 않는다.
- 진행 중 세션이 있으면 재실행 시 “Resume your session?”에서 Resume 또는 End session을 고른다.

## 5. 카드·덱·미디어 목록

### 5.1 덱

| 덱 ID | 화면 제목 | 카드 순서 | 수 |
| --- | --- | --- | ---: |
| essentials | First signs in Korea | exit, pharmacy, open, restroom, cafe, restaurant, checkin, transfer, order, information | 10 |
| transport | Transport | exit, transfer, platform, entrance | 4 |
| restaurants | Restaurants | restaurant, takeout, menu | 3 |
| cafes | Cafes | cafe, order | 2 |
| shops | Shops | open, sale, checkout | 3 |
| everyday | Everyday signs | restroom, information, postoffice, nosmoking, danger | 5 |
| health | Health & safety | hospital, pharmacy, emergency | 3 |
| accommodation | Accommodation | checkin, rooms | 2 |

Explore에는 essentials를 제외한 7개 덱만 나열한다. essentials는 Today의 스타터 믹스 링크와 첫 학습에 사용한다. 중복 카드가 여러 덱에 속해도 진행도·저장 상태는 카드 ID 기준으로 공유한다.

### 5.2 카드 원문

아래 원문은 HTML의 카드 배열과 일치한다. 이미지 경로는 모두 prototype/assets/street-signs/{id}.png이다. 최초 Android 빌드의 카드 데이터는 이 표와 프로토타입 자산을 그대로 묶는다.

| ID | 한글 | 영어 뜻 | 로마자 | 덱 | 맥락 설명 |
| --- | --- | --- | --- | --- | --- |
| exit | 출구 | Exit | chulgu | transport | Used for an exit at a station or building. |
| transfer | 환승 | Transfer | hwanseung | transport | Follow this sign to change subway lines or buses. |
| platform | 승강장 | Platform | seunggangjang | transport | The place where you board a train. |
| entrance | 입구 | Entrance | ipgu | transport | The way into a station or building. |
| restaurant | 식당 | Restaurant | sikdang | restaurants | A place to sit down and eat. |
| takeout | 포장 | Takeout | pojang | restaurants | Ask for food to take away. |
| menu | 메뉴 | Menu | menyu | restaurants | Look here to see what food is offered. |
| cafe | 카페 | Cafe | kape | cafes | A place for coffee, tea, and a short break. |
| order | 주문 | Order | jumun | cafes | You may see this where you place an order. |
| open | 영업중 | Open | yeongeopjung | shops | This shop is open for business now. |
| sale | 할인 | Sale / discount | harin | shops | This item is available at a lower price. |
| checkout | 계산 | Checkout | gyesan | shops | Pay for your items here. |
| restroom | 화장실 | Restroom | hwajangsil | everyday | Follow this sign to find a toilet. |
| information | 안내 | Information | annae | everyday | Look here for directions or help. |
| postoffice | 우체국 | Post office | ucheguk | everyday | Look for this sign when you need to mail a letter or parcel. |
| nosmoking | 금연 | No smoking | geumyeon | everyday | Smoking is not allowed in this area. |
| danger | 위험 | Danger | wiheom | everyday | Stay alert and do not enter without permission. |
| pharmacy | 약국 | Pharmacy | yakguk | health | A place to buy medicine and speak with a pharmacist. |
| hospital | 병원 | Hospital | byeongwon | health | A place to see a doctor or receive medical care. |
| emergency | 응급실 | Emergency room | eunggeupsil | health | Go here for urgent medical treatment. |
| checkin | 체크인 | Check-in | chekeuin | accommodation | Go here to register when you arrive at your hotel. |
| rooms | 객실 | Guest rooms | gaeksil | accommodation | Follow this sign to the hotel rooms. |

Safety sign 배지는 nosmoking, danger, hospital, emergency에만 붙는다. 이 배지는 답을 누설하지 않고 주의를 환기한다.

22개 사진은 모두 **실제 촬영 사진이 아니라 실생활 간판처럼 보이도록 생성한 프로토타입 이미지**다. 우체국 카드는 로고 없는 새 생성 사진으로 교체했고 기존 사용자 제공 JPEG는 제거했다. 문구는 모두 이미지 안에 포함되며 학습 중 HTML 텍스트를 간판 위에 합성하지 않는다. Android 배포 전 한국어 철자 가독성, 간판의 자연스러움, 생성 이미지 이용 조건, 안전·의료 설명을 사람 검수로 확인한다. 사진 크롭 시 학습 대상 문구가 잘리면 전체 사진 맞춤 표시 또는 자산 수정으로 해결한다.

### 5.3 발음 자산

| 선택 | 로컬 파일 | 현재 수 | 동작 |
| --- | --- | ---: | --- |
| Typecast · 은경 | prototype/assets/audio/{id}.mp3 | 22/22 | 기본값 |
| Gemini Flash · Kore | prototype/assets/audio/gemini/{id}.wav | 17/22 | 가능한 카드에서 선택 재생 |

Gemini 미준비이지만 Typecast가 있는 ID는 hospital, emergency, checkin, rooms, postoffice이다. 이 다섯 카드에서 Gemini가 선택되어 있으면 Typecast 파일을 재생하고 “Gemini is not ready …; playing Typecast instead.”를 보여준다. 선택 자체는 유지한다. 목록에 있다고 표시된 파일이 실제로 열리지 않으면 무음으로 넘어가지 말고 재생 오류를 알려준다. 오디오 재생 중 음성을 바꾸면 이전 음성을 정지한다. 미리 듣기는 출구 카드의 요청한 제공자 파일을 사용하며 설정 선택을 변경하지 않는다. 자동 재생은 하지 않는다.

Typecast/Gemini API는 앱 런타임에 호출하지 않는다. 음성 생성·교체는 빌드 전 별도 작업이며 API 키를 앱 패키지, 소스, 로그 또는 설정 데이터에 넣지 않는다. 우체국 Typecast 녹음과 매니페스트·브라우저 준비 목록은 완료되었다. Gemini 녹음은 선택 사항이며 생성 후 파일과 준비 목록을 갱신하면 해당 카드의 Gemini 재생 경로를 사용한다.

## 6. 기능·상태 규칙

### FR-01 세션 카드 선택

- 상황 덱을 열 때 해당 덱의 카드 중 미평가 → 복습 기한 도래 → 복습 기한 미도래 순으로 정렬한다. 같은 우선순위에서는 덱 정의 순서를 유지하고 처음 10개를 선택한다.
- 복습 세션은 nextReviewAt이 현재 이하인 카드를 오래된 순서로 최대 10개 선택한다.
- 한 세션 안에서 같은 카드 ID를 두 번 넣지 않는다. 세션 시작 시 ID 배열과 시작 시각을 고정한다.

### FR-02 제스처와 답 공개

- 가로 판별 조건은 가로 이동량이 세로 이동량의 1.15배 초과, 확정 거리는 min(80dp, 카드 폭의 25%)이다. 미달하면 카드가 제자리로 돌아온다.
- 왼쪽 첫 동작은 답 공개 전환만 수행한다. 왼쪽 두 번째 동작은 review 평가 후 사진을 넘긴다. 오른쪽은 어느 상태에서나 known 평가 후 넘긴다.
- 드래그 중 왼쪽에는 SHOW ANSWER, 오른쪽에는 GOT IT! 피드백을 보인다. 확정 애니메이션 중 중복 입력을 막는다.
- Android에서는 손가락이 앱/카드의 유효 영역을 벗어나면 현재 위치에서 제스처를 확정 또는 취소하고, 영역 밖 포인터를 따라 카드가 계속 이동하지 않게 한다. 스와이프 카드와 뒤 카드 모두 디바이스 화면 밖으로 그려지지 않는다.
- 위 스와이프나 카드 탭으로 답을 공개하지 않는다. 이 규칙은 이전 문서와 다르며 현재 HTML의 최종 규칙이다. 모든 동작에는 하단 버튼 대안이 있다.

### FR-03 평가·Undo

- known 또는 review를 확정하면 카드별 마지막 행동, 평가 시각, 답 공개 여부, 누적 횟수, 연속 known 수, 다음 복습 시각을 저장한다. 복습 수치는 정답률이 아니다.
- 확정 직후 다음 사진을 보여주고 “Marked as known” 또는 “Added to review”와 Undo를 3초 보여준다. Undo는 **마지막 평가 한 건**을 취소하고 카드 위치·공개 상태·직전 진행도 값을 복원한다. 북마크 변경은 이 평가 Undo에 포함하지 않는다.
- 다음 평가가 일어나면 이전 Undo 창을 닫는다. 세션 마지막 평가도 3초 Undo 창이 끝나야 결과로 넘어간다.
- Saved 목록에서 북마크 해제 후에는 별도의 3초 Undo가 있다.

### FR-04 복습 간격

| 확정 행동 | nextReviewAt |
| --- | --- |
| review | 즉시. 단, 같은 카드의 당일 평가가 3회째 이상이면 다음 날 |
| 첫 known, 답 미공개 | 3일 뒤 |
| 첫 known, 답 공개 후 | 7일 뒤 |
| 2회 연속 known | 14일 뒤 |
| 3회 이상 연속 known | 30일 뒤 |

review는 연속 known 수를 0으로 되돌린다. 당일 평가 횟수는 기기 현지 날짜가 바뀌면 0으로 초기화한다. 실제 due 여부는 저장된 nextReviewAt과 현재 시각을 비교한다.

### FR-05 저장·중단·재개

- 북마크는 평가와 독립이며 카드 ID 배열로 저장한다. 모든 덱과 상세에 동일한 저장 상태를 반영한다.
- 세션 중 카드 배열·현재 인덱스·평가 이력·답 공개 상태를 저장한다. 재실행이 시작 시각으로부터 24시간 이내면 이어하기 시트를 표시한다. 그 이후에는 세션만 폐기하고 이미 확정된 카드 진행도는 유지한다.
- End session 시 확정 평가가 없으면 출발 화면으로, 있으면 Session paused 결과로 이동한다.

### FR-06 설정·음성

- 선택값은 typecast 또는 gemini 중 하나이며 최초 기본값은 typecast다. 설정, 답 팝업, 카드 상세 어디에서 바꿔도 같은 값을 즉시 표시한다.
- 재생 시 선택값과 해당 카드 ID로 로컬 파일을 찾는다. Gemini 파일 미준비 카드는 Typecast 대체와 안내를 적용한다.
- 재생 파일이 손상되거나 없으면 재생 오류를 보여주고 화면·진행도를 그대로 유지한다. 발음 재생은 평가와 북마크를 바꾸지 않는다.

## 7. 로컬 데이터와 Android 구현 계약

| 엔터티 | 필드/값 | 규칙 |
| --- | --- | --- |
| Card | id, ko, en, roman, context, category, image, safety | 22개 정적 콘텐츠. id는 진도·음성·북마크 연결 키 |
| Deck | id, title, description, image, orderedCardIds | 위 8개 덱 순서 유지 |
| Preferences | onboarded, purpose, voiceProvider, notifications, haptics | 최초값 false/travel/typecast/false/true |
| CardProgress | cardId, lastAction, lastSeenAt, wasRevealed, knownCount, reviewCount, streak, dailyCount, dailyDate, nextReviewAt | 한 카드당 한 현재 상태; 평가 시 원자적 저장 |
| Session | deckId, orderedCardIds, index, events, revealed, startedAt, origin | 일시 중단·이어하기·Undo에 사용 |
| Bookmark | cardId, savedOrder | 중복 저장 방지 |
| ReportDemo | cardId, reason, details, createdAt | 내부 시연 빌드에서만 로컬 기록 |

원본 HTML은 브라우저 localStorage의 단일 데이터 구조를 사용한다. Android는 구조화된 로컬 저장소를 사용하되, 재실행·화면 회전·프로세스 종료 후 보이는 결과가 같아야 한다. 평가 이벤트 적용/Undo 복원은 카드 진행도와 세션 인덱스를 함께 저장해 부분 저장을 방지한다. 로그인 데모를 실제 계정 데이터로 간주하지 않는다.

Android 화면 전환과 수명주기 요구:

- 시스템 상태 표시줄·내비게이션 영역은 가짜 9:41 표시 대신 OS 영역을 사용한다. 사진은 가능한 화면을 넓게 쓰되 상단 컨트롤과 하단 버튼이 안전 영역과 겹치지 않는다.
- 진행 중 앱을 배경으로 보내거나 프로세스가 종료되어도 저장된 현재 카드와 답 공개 여부를 복구한다.
- 사진 1장과 뒷장 최대 2장의 이미지가 전환 중 동시에 유지되도록 미리 디코딩한다. 다른 덱의 자산을 무제한 메모리에 올리지 않는다.
- 선택 음성을 바꾸거나 화면을 떠날 때 재생 중인 오디오는 정지한다.
- 네트워크 연결 없이 최초 실행부터 학습·음성 재생·진도 저장이 가능해야 한다.

## 8. 시각·모션·접근성 기준

| 요소 | Android 재현 기준 |
| --- | --- |
| 전체 인상 | 밝은 크림 바탕과 밀크 화이트 표면, 라벤더 기본 동작·저장, 코랄 “모른다”, 민트 “안다”, 레몬색 팁의 가벼운 게임 감성 |
| 핵심 색 | 배경 #FAF7EE, 표면 #FFFDF8, 본문 #1E2026, 라벤더 #9B6BFF, 코랄 #FF5E62, 민트 #4EBA87, 레몬 #FEF9DE |
| 일반 화면 | 둥근 카드·알약 버튼·얕은 그림자·3개 하단 탭. 스크롤 영역과 하단 고정 동작 분리 |
| 학습 화면 | 화면에서 가장 큰 면적의 사진을 둥근 흰색 액자 안에 표시. 약한 명암 오버레이, 상단 알약형 헤더, 스택 뒷장, 사진 하단 질문, 하단 원형 버튼 |
| 답 팝업 | 왼쪽 스와이프 또는 “모른다”를 선택한 뒤에만 밝은 둥근 시트가 약 0.32초에 위로 올라옴. 사진은 시트 위쪽에 남고 시트 내부만 필요 시 스크롤 |
| 카드 확정 | 약 0.2초 안팎의 좌/우 이동·회전·페이드. 확정 즉시 뒤 사진이 보이고 다음 카드가 자연스럽게 전면으로 옴 |
| 축소 모션 | Android의 애니메이션 축소/제거 설정을 존중해 이동 효과를 줄여도 화면 상태·결과는 동일 |

390×844dp 프레임은 프로토타입의 시각 기준이며 실제 Android 화면 크기·상태 표시줄·내비게이션 방식에 유연하게 대응한다. 사진의 간판 글자가 가려지거나 크롭되면 안 된다. 버튼의 보이는 크기와 별도로 터치 목표는 최소 48dp를 확보한다. 색만으로 알고 있음/모름/저장을 구분하지 않고 접근성 이름과 선택 상태를 제공한다. 스크린 리더는 질문, 이미지 설명, 답 공개 여부, 한국어·로마자·영어 뜻, 버튼 목적을 올바른 순서로 읽게 한다. 글자 확대 시 답 시트와 설정은 스크롤 가능해야 하며 하단 필수 동작이 잘리면 안 된다.

폰트·색·테두리·그림자의 최종 세부값은 prototype/pastel-theme.css와 prototype/signswipe.html의 결과 화면을 따른다. 데스크톱의 휴대폰 목업과 안내 패널은 Android 앱 화면이 아니므로 이식하지 않는다.

## 9. 예외·품질·보안

- 이미지 파일 로드 실패: 빈 흰 화면으로 남기지 말고 간판 ID/한국어를 식별할 수 있는 대체 표면을 표시한다. 평가 버튼과 세션 진행은 유지한다.
- 오디오 파일 실패: 화면을 유지하고 재생 실패 안내를 표시한다. Gemini 준비 목록 밖의 파일만 Typecast 자동 대체 대상이다.
- 잘못된 로컬 데이터: 앱 실행을 막지 않고 안전한 기본 설정으로 복구하되 다른 카드의 정상 진도는 가능하면 보존한다.
- 보안: TTS 생성용 API 키, 음성 서비스 인증 정보, 사용자의 이메일 입력을 로그·분석·앱 설정 자산에 남기지 않는다. 이번 오프라인 범위에는 위치 권한·마이크 권한이 필요 없다.
- 성능 목표: 일반적인 중급 Android 기기에서 학습 화면 진입 후 첫 사진을 2초 내 표시하고, 스와이프 피드백은 입력 후 즉시 시작한다. 장시간 카드 반복 후 메모리 누수·음성 중복 재생이 없어야 한다.
- 데이터 삭제: 확인 후에만 실행하며 범위를 정확히 안내한다. 진도 삭제와 데모 계정 삭제의 결과가 달라야 한다.
- 공개 배포 전 품질 게이트: 생성 사진의 한국어·실제 표기 적절성, 안전/의료 문구, 영어 번역과 발음, 사용권한을 검수한다. 데모 로그인·신고·알림은 실연동 또는 명확한 비활성화 없이 출시하지 않는다.

## 10. 수용 기준과 검증 시나리오

| ID | 입력/조건 | 완료 기준 |
| --- | --- | --- |
| AC-01 | 최초 실행 → Skip → Start learning | Travel 저장, 사용법 통과, essentials 10장 세션 시작 |
| AC-02 | 첫 카드에서 답을 보지 않고 오른쪽 스와이프 | known/wasRevealed=false 저장, 다음 사진 표시, 북마크 불변 |
| AC-03 | 첫 카드에서 왼쪽 스와이프 | 같은 사진 위 답 팝업만 열림; 카드 번호·평가·복습 큐 불변 |
| AC-04 | 답 팝업에서 Next photo 또는 다시 왼쪽 | review/wasRevealed=true 저장 후 다음 사진 |
| AC-05 | 답 팝업 닫기 | 같은 카드의 미공개 질문으로 복귀; 평가 없음 |
| AC-06 | 카드를 드래그하다 임계값 미달/유효 영역 밖으로 이동 | 제자리 복귀 또는 해당 지점에서 한 번만 확정; 디바이스 밖까지 카드가 포인터를 따라가지 않음 |
| AC-07 | 카드 평가 직후 Undo | 3초 내 카드·공개 상태·직전 진도 복원. 북마크는 유지 |
| AC-08 | 마지막 카드 평가 | 뒤 스택이 빈 화면이 아니고 3초 Undo 기회 후 결과 표시 |
| AC-09 | Gemini 선택 → 병원 발음 | Typecast 음성을 재생하고 대체 사실 표시; 전역 선택은 Gemini 유지 |
| AC-10 | 설정에서 두 음성 미리 듣기 | 각 버튼은 출구의 해당 파일을 재생하고 선택값을 바꾸지 않음 |
| AC-11 | 음성 선택 후 앱 재실행 | 선택값과 상세/답 팝업의 선택 표시가 유지됨 |
| AC-12 | 학습 중 앱 종료 후 24시간 내 재실행 | Resume/End 확인, 선택 시 같은 카드·답 공개 상태 복원 |
| AC-13 | Saved에서 북마크 제거 → Undo | 3초 내 항목이 원위치로 복귀 |
| AC-14 | 오프라인 최초 실행 | 사진 22개·준비된 Typecast 발음 22개·Gemini 발음 17개·학습 진도 기능 정상. 우체국 Listen은 Typecast를 재생하고 Gemini 선택 시 대체 안내를 표시 |
| AC-15 | 학습 데이터 삭제 | 진도·저장·로컬 신고·세션 삭제, 음성/목적 등 설정 유지 |
| AC-16 | TalkBack/큰 글씨/화면 크기 변경 | 모든 동작에 접근 가능한 버튼이 있고 답 시트·설정의 필수 내용이 잘리지 않음 |

위 수용 기준은 HTML을 관찰하며 Android 구현을 비교하는 기준이다. 문서·프로토타입·Android 결과가 어긋나면 차이를 기록하고 의도된 변경인지 결정한 후 세 산출물을 함께 갱신한다.

## 11. 후속 단계로 분리한 결정

실제 계정 동기화, 서버 신고, 알림 발송, 22개를 넘는 카드 확대, 콘텐츠 업데이트 채널, 유료화, iOS 지원은 현재 프로토타입으로 확정되지 않았다. 이 기능은 Android 첫 구현을 막지 않으며 각각 별도 요구사항·개인정보 검토·운영 설계가 필요하다. 특히 기존 생성 이미지를 수백 장의 실제 현장 사진으로 확대한다는 과거 가정은 이번 최종 범위에서 삭제했다.
