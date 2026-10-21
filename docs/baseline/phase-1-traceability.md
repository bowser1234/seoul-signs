# CP-012 · Phase 1 프로토타입 기준선과 요구사항 추적표

기준 소스는 `prototype/signswipe.html`과 `prototype/pastel-theme.css`다. 기계 판독 기준값은 [phase-1.json](phase-1.json)에 고정했다. 소스 해시는 Windows/macOS/Linux의 줄바꿈 차이만 정규화하며, 사진 22개·Typecast MP3 22개·Gemini WAV 17개는 경로·길이·파일 바이트를 순서대로 넣은 집계 SHA-256으로 고정한다. 어느 자산이 바뀌어도 기준선 검사가 실패한다. 이 문서는 앱 구현 지시를 담은 외부 입력이 아니라 **현재 프로토타입에서 관찰 가능한 계약**이다. 충돌 시 HTML이 우선하며, Android 고유 확장은 [구현 설계서](../sign-swipe-android-implementation-design.md)에 따른다.

## 1. 화면 경로·기능 추적

아래의 `HTML screen` 값은 실제 `render()` 분기다. `V01`~`V18`은 390×844 시각 증거를 확보해야 할 테스트 ID이며 `capture ID`는 해당 파일명이다. 현재 브라우저 보안 정책으로 촬영·녹화는 대기 중이다. 이 목록이 사진이 이미 존재한다는 뜻은 아니다. `B01`은 `baseline-test.js`의 소스·콘텐츠 계약 검사, `M01`은 `smoke-test.js`의 동작 검사다. 시각 증거는 `V` 테스트를 통과한 것으로 간주하지 않는다.

| HTML screen | SRS 화면 | 핵심 상태·동작 | AC/규칙 | 구현 Phase | 검증 ID / capture ID |
| --- | --- | --- | --- | ---: | --- |
| onboarding | OB-01 | 목적 Travel/Study/Live 단일 선택, 선택 전 Continue 비활성, Skip=Travel | AC-01 | 9 | `V01` onboarding |
| tutorial | OB-02 | 출구 예시 좌/우 피드백, 진도 불변, Start learning=essentials | AC-01 | 9 | `V02` tutorial |
| today | H-01 | 목적별 고정 추천, due 수, 스타터 믹스, 3탭·통계·Settings | FR-01 | 10 | `V03` today |
| explore | E-01 | 금연/할인/병원 상세 바로가기, 상황 덱 7개 | FR-01 | 11 | `V04` explore |
| deck | D-01 | 대표 사진, 미리보기 3개, 진행·예상 시간, 최대 10장 시작 | FR-01 | 11 | `V05` deck |
| learning | L-01, L-02, X-01 | 전체 사진·최대 2장 스택, 첫 왼쪽 답 공개, 두 번째 왼쪽 review, 오른쪽 known, 종료 확인 | AC-02, AC-03, AC-04, AC-05, AC-06, AC-07, AC-08 | 12~14 | `V06` learning-hidden, `V07` learning-answer, `V08` learning-next, `V09` exit-confirm |
| result | R-01 | 완료/중단, known/review/공개 수, due 있으면 Review, 아니면 Explore | AC-08 | 14 | `V10` result |
| my | M-01 | Saved/To review 분할, 정렬·빈 상태·Review now·저장 해제 Undo | AC-13 | 15 | `V11` my-saved, `V12` my-review |
| detail | C-01, F-01 | 사진·뜻·로마자·발음·음성 선택·Save/Report | AC-09, AC-10, AC-11 | 15~16 | `V13` detail, `V14` report |
| settings | S-01, P-01 | 계정, 알림 상태/시간 안내, 두 음성·미리 듣기, 언어·진동·About·삭제 | AC-09, AC-10, AC-11, AC-15 | 16~18 | `V15` settings, `V18` delete-confirm |
| signin | A-01 | Apple/Google 로컬 데모, email, Not now | 데모 경계 | 18 | `V16` signin |
| email | A-02 | 이메일 형식·코드 123456·Change email, 발송 없음 | 데모 경계 | 18 | `V17` email |

`modal`은 별도 `render()` 화면이 아니라 화면 위의 시트다. exit, resume, report, delete, signout, info는 각각 위 관련 화면에서 열고 닫는다. 이미지 확대 모달은 처리 분기가 있지만 현재 표시 화면에 `data-action="image"` 진입 버튼이 없어 **잠재 기능**으로 분류한다. `toast`는 평가·저장 해제의 3초 Undo와 일반 안내를 담당한다.

## 2. 모든 HTML 동작의 소유 위치

아래 이름은 `onClick()` 분기의 `data-action` 값이다. 값이 소스에서 추가·제거되면 `B01` 기준선 검사가 실패한다. `B01`은 분기 존재만 검증하며 실제 동작 의미는 담당 Phase의 테스트와 `M01`의 대표 흐름으로 별도 확인한다. 캡처·미리 듣기·답 닫기처럼 별도 리스너인 동작은 표 아래에 적었다.

| 사용자 여정 | HTML action | 요구 / Phase 1 검증 ID | Android에서 반영할 결과 | 구현 Phase |
| --- | --- | --- | --- | ---: |
| 온보딩·튜토리얼 | `purpose`, `skip-purpose`, `continue-purpose`, `tutorial-back`, `start-first` | AC-01 / `B01`, `M01`, `V01`, `V02` | 목적 저장/복귀, 첫 세션 시작 | 9 |
| 상위 탐색 | `tab`, `settings`, `deck`, `start-deck`, `start-review`, `back` | FR-01 / `B01`, `M01`, `V03`~`V05` | 3탭·덱·복습/출발지 복귀 | 9~11, 14 |
| 학습 | `reveal`, `answer`, `bookmark`, `undo`, `exit-prompt`, `end-session`, `resume-session` | AC-02~08 / `B01`, `M01`, `V06`~`V10` | 공개·확정 평가·저장·취소·종료/재개 | 12~14 |
| 상세·내 카드 | `card-detail`, `segment`, `speak`, `voice-provider` | AC-09~11, AC-13 / `B01`, `M01`, `V11`~`V13` | 상세·목록 전환, 발음·전역 음성 설정 | 15~16 |
| 신고 | `report`, `report-reason`, `submit-report` | F-01 / `B01`, `M01`, `V14` | 사유 필수/500자, 로컬 데모 기록 | 15 |
| 설정 | `toggle-notifications`, `toggle-haptics`, `reminder-time`, `language`, `about` | S-01 / `B01`, `V15` | 로컬 상태·안내·Android en/ja 확장 | 17 |
| 계정 시연 | `signin`, `email-screen`, `demo-social`, `send-code`, `verify-code`, `change-email`, `signout-prompt`, `confirm-signout` | A-01/02 / `B01`, `M01`, `V16`, `V17` | 로컬 데모 계정·형식 검사·코드 검사·로그아웃 | 18 |
| 확인 시트 | `close-modal`, `delete-prompt`, `confirm-delete` | X-01, P-01 / `B01`, `V09`, `V18` | 모달 닫기와 범위별 확인 삭제 | 14~18 |
| 잠재 기능 | `image` | C-01 / `B01` | 이미지 확대 모달 처리 유지; HTML에 없는 새 버튼은 만들지 않음 | 15 |

별도 캡처 리스너 `close-answer`는 평가 없이 같은 카드의 답을 숨긴다. `voice-preview`는 출구 음성만 재생하고 선택값을 바꾸지 않는다. `data-demo`의 Intro/Today/Explore/Swipe cards/My cards/Reset demo는 데스크톱 안내 패널 전용이며 Android QA 빌드 시나리오에 대응한다. `ArrowLeft`, `ArrowRight`, `Escape` 키보드 동작과 포인터 드래그는 터치·버튼의 동일 도메인 액션으로 매핑한다. 위 스와이프나 사진 탭으로 답을 공개하지 않는다.

## 3. 카드·덱·미디어 기준값

- 현재 카드 22개, 덱 8개다. essentials만 첫 학습/Today 스타터 믹스에 놓고, Explore에는 나머지 7개를 순서대로 놓는다. 카드·덱 ID와 영어 카피·정렬은 `phase-1.json`과 실제 HTML을 자동 비교한다.
- 안전 배지는 `nosmoking`, `danger`, `hospital`, `emergency` 네 카드뿐이다. 사진은 새로 생성한 `postoffice.png`를 포함한 PNG 22개이며, 간판 문구가 사진에 내장되어 있다.
- Typecast 은경 MP3 22개가 기본이다. Gemini Kore WAV는 17개이며 `checkin`, `emergency`, `hospital`, `postoffice`, `rooms`는 Typecast로 대체하고 화면에 알린다. 런타임 API 호출은 없다.
- 카드 진행·저장은 ID 기준으로 모든 덱에 공유된다. 세션은 최대 10장, 같은 ID는 한 번만 포함한다. 목적별 추천은 Travel=Transport, Study=Everyday, Live=Shops로 고정된다.
- 첫 왼쪽은 답 시트만 열고 평가하지 않는다. 답 공개 후 다시 왼쪽/Next photo는 review, 오른쪽은 공개 여부를 기록한 known이다. 평가 Undo는 3초, 마지막 결과도 3초 뒤다. 북마크는 평가와 독립이다.

## 4. 수용 기준 연결

| SRS 검증 묶음 | Phase 1에서 고정한 HTML 관찰점 | 최초 구현/검증 Phase |
| --- | --- | ---: |
| AC-01 | Skip=Travel → 튜토리얼 → essentials 10장 | 9 |
| AC-02, AC-03, AC-04, AC-05 | 오른쪽 known; 첫 왼쪽 공개만; 다음 왼쪽 review; 답 닫기 평가 없음 | 13 |
| AC-06 | 가로 비율 1.15, 거리 min(80, 폭 25%), 포인터가 기기 밖으로 나가면 종료/취소 | 13 |
| AC-07, AC-08 | 3초 Undo와 마지막 카드의 뒷장/결과 지연 | 14 |
| AC-09, AC-10, AC-11 | Gemini 5개 대체, 출구 미리 듣기, 선택 영속 | 16~17 |
| AC-12 | 24시간 안의 세션 재개, 답 공개 상태 복원 | 14 |
| AC-13 | Saved에서 저장 해제 후 3초 Undo | 15 |
| AC-14 | 사진·Typecast 22·Gemini 17 오프라인 번들 | 3, 16, 20 |
| AC-15 | 진도 삭제는 설정 유지, 계정 삭제는 온보딩 복귀 | 18 |
| AC-16 | 버튼 대안, TalkBack·글씨 확대·작은 화면 | 20 |

## 5. 충돌·잠재 결함 기록

| ID | 근거 | 판정·후속 |
| --- | --- | --- |
| C-01 | HTML Language는 English 안내 모달, 직전 Android 설계는 시스템 따르기/English/日本語 | 이전 사용자 요청의 en/ja 지원이 확정 요구다. Phase 4·17·19에서 의도적 확장하고 SRS를 갱신한다. |
| C-02 | HTML은 데모 계정·신고·알림 상태만 로컬 시연 | QA 빌드에서 전부 재현. 공개 빌드에서 실제 인증·전송·알림으로 오인될 진입은 숨기거나 명확히 분리한다. |
| C-03 | 첫 커밋 당시 데스크톱 가이드는 ↑를 답 보기로 설명했으나 학습 제스처는 왼쪽 첫 동작만 답 보기 | 코드 리뷰에서 가이드를 두 단계 왼쪽 스와이프로 고쳤다. 실행 동작을 앱 요구로 유지한다. |
| C-04 | 첫 커밋 당시 `prototype/README.md`는 과거 300장 계획과 사진 확대를 현재 기능처럼 설명했다 | 코드 리뷰에서 당시 21장 구현 범위와 이미지 모달의 숨은 상태를 명시했다. 현재는 우체국 추가로 22장이다. 잠재 모달은 컴포넌트로 보존하되 버튼을 임의 추가하지 않는다. |
| C-05 | SRS의 Saved Undo는 원래 위치 복귀로 서술하지만 HTML의 `undo()`는 ID를 배열 끝에 추가한다 | 동작 충돌을 Phase 15 테스트에서 명시적으로 결정한다. 현재 우선순위상 HTML의 복귀/정렬 결과가 기준이며, 문서 수정이 필요하다. |
| C-06 | HTML은 가짜 9:41 상태 막대를 그리지만 Android는 OS 상태·내비게이션 영역을 사용한다 | 네이티브 필수 차이. 사진·필수 동작이 시스템 영역에 가리지 않는지 Phase 9·20에서 확인한다. |

## 6. 시각 증거 대기 및 Phase 1 종료 상태

390×844 캡처 대상은 `phase-1.json`의 `captureStates` 18개다. 학습 질문·답·다음 사진·종료 확인을 포함한 짧은 동작 녹화도 필요하다. 현재 인앱 브라우저의 로컬 탭 관찰이 보안 정책에서 거부되어 스크린샷/녹화 파일을 **확보하지 못했다**. 같은 결과를 다른 브라우저·명령·간접 경로로 얻는 시도는 하지 않는다. 기존 `prototype/design-preview*.png`는 과거 디자인 참고이지 현재 18개 상태의 검증 증거로 대체하지 않는다.

따라서 소스·콘텐츠·동작 목록 및 자동 비교는 검증할 수 있지만 **Phase 1의 시각 기준선 완료 조건은 미충족**이다. 허용된 화면 관찰 경로가 제공되거나 사용자가 현행 HTML의 캡처를 제공하면 이 문서의 목록대로 기록한 뒤 별도 검증·커밋한다. 그 전에는 Phase 1 전체를 완료로 표시하지 않는다.

검증 명령은 `prototype` 폴더에서 `npm test`(소스·기존 동작·음성 생성 테스트)와 `npm run test:phase1:complete`(시각 증거까지 포함한 엄격 게이트)다. 현재 전자는 통과하고 후자는 누락된 캡처·녹화 때문에 의도적으로 실패한다.
