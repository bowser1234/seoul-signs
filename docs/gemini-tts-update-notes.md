# Gemini TTS 업데이트 참고

작성일: 2026-10-20 (한국 시간)

## 사용자 의도와 자료의 상태

사용자는 향후 업데이트에 Gemini TTS를 사용할 수 있도록 첨부한 세 문서의 사용법을 숙지하도록 요청했다. 지금 음성 제공자를 변경하거나 음성을 생성하도록 요청한 것은 아니다.

아래 내용은 **사용자 제공 문서 기준**이다. 모델의 실제 제공 여부, SDK 버전, 요금, 할당량은 이번 작업에서 온라인 검증하거나 API 호출로 확인하지 않았다. 실제 구현 시 최신 공식 문서 및 해당 프로젝트의 API 접근 가능 여부를 확인한다.

원문 전체(언어별 예제 포함):

- [TTS 생성](references/gemini-tts/speech-generation.txt)
- [Voice design](references/gemini-tts/voice-design.txt)
- [Voice replication](references/gemini-tts/voice-replication.txt)

## 제공 문서에 따른 API 사용법

- 모델: `gemini-3.8-flash-tts`, `gemini-3.8-flash-lite-tts`. 문서상 Flash는 표현력과 음질 중심, Lite는 속도와 대량 생성 중심이며 같은 요청 스키마를 사용한다.
- SDK: Python `google-genai >= 2.25.0`, JS/TS `@google/genai >= 2.24.0` 또는 REST.
- 합성: `client.interactions.create`, REST `POST /v1beta/interactions`.
- `input`의 `user_input.content`에 text 항목을 넣고 `response_format: {type: "audio"}`를 지정한다.
- `text`에는 실제 읽을 원문을 넣는다. 지속되는 감정·속도·억양·볼륨은 `annotations`의 `{type: "speech_metadata", style: "..."}`로 분리한다.
- 웃음·숨·쉼은 `<laugh>`, `<breath>`, `<short pause>` 등 영어 태그를 필요한 위치에 넣는다. 한국어 원문에서도 태그는 영어를 사용한다. 일반 효과음 지시로 쓰지 않는다.
- 단일 화자 설정은 `generation_config.speech_config: [{voice: "Kore"}]`처럼 배열이다.
- 두 화자 설정은 `speech_config: {speakers: [{speaker: "A", voice: "Puck"}, {speaker: "B", voice: "Kore"}]}`이며 각 발화의 metadata에 일치하는 `speaker`를 지정한다. 원문에 화자 접두사를 붙이는 방식과 혼동하지 않는다.
- 단일 요청의 다중 화자는 기본 제공 목소리로 최대 2명이다. 사용자 설계·복제 목소리를 조합하려면 화자별 발화를 각각 생성하고 오디오 프레임을 결합한다.

## 오디오 처리

- 일반 요청 기본값은 완성된 WAV: 24kHz, mono, signed 16-bit little-endian PCM. SDK의 `interaction.output_audio.data`를 base64 해제하여 그대로 `.wav`로 저장한다. WAV 헤더를 다시 붙이지 않는다.
- REST 응답은 `steps[]`의 model_output/content 중 audio 데이터에서 추출한다. SDK 편의 속성은 마지막 오디오 블록을 반환한다.
- `stream: true` 기본값은 헤더 없는 raw PCM(`audio/l16`). `step.delta` 이벤트에서 audio delta를 처리한다.
- `response_format.mime_type` 및 `sample_rate`로 출력 형식/샘플레이트를 지정할 수 있다. 문서의 형식은 WAV, L16, mulaw, alaw이다. MP3 출력 지원을 가정하지 않는다.
- 발화 결합 시 raw PCM을 요청하거나 WAV 컨테이너를 파싱해서 PCM 프레임을 추출한다. WAV 파일 바이트를 그대로 이어 붙이지 않는다. 헤더 길이를 무조건 44바이트로 가정하지 않는다.

## 목소리 선택과 재사용

- 기본 목소리, Extended Voice Library, Voice design, Voice replication을 구분한다.
- `voices.list()` / `GET /v1beta/voices`로 언어, 지역, 악센트, 성별 표현, pitch, persona, context, type, search 필터 및 페이지네이션을 사용한다. 같은 필터의 여러 값은 OR, 서로 다른 필터는 AND이다. Python `type_`, REST `context` 등 이름 차이에 주의한다.
- Voice design: `voices.create`에 `type: "prompted"`, `store: true`와 자연어 목소리 설명을 넣어 `voice_...` ID를 만든다. 연령·음색·지역 악센트 등 지속 특성은 여기에 정의한다. 정확한 필드 구조는 보관한 예제를 따른다.
- prompted 목소리의 create/get 응답은 `sample_audio` WAV 미리듣기를 제공하지만 list에는 포함되지 않는다. replicated/prebuilt에는 설정되지 않는다.
- 합성에서는 같은 voice ID를 재사용하고 style은 비우거나 짧게 유지한다. 긴 인물 설정을 매 요청마다 반복하지 않는다.
- 저장 목소리는 prompted/replicated 합산 프로젝트당 200개, 마지막 사용부터 1년 보관이라는 문서 기준이 있다. 합성이나 remix 기반 목소리 사용으로 기간이 갱신된다.

## Voice replication

- `voices.create`의 `type: "replicated"`에 동일한 성인 화자의 실제 녹음인 `source_audio`와 `consent_audio`가 모두 필요하다.
- source는 깨끗한 자연 발화 10–30초. 권장 규격은 24kHz mono 16-bit WAV이며 동의 녹음과 같은 마이크·환경에서 녹음한다.
- 한국어 동의 문구는 원문 그대로: “나는 이 음성의 소유자이며 구글이 이 음성을 사용하여 음성 합성 모델을 생성할 것을 허용합니다.”
- `store: true` 기본값은 프로젝트에 저장된 `voice_...` ID를 반환하며 list/get/delete로 관리한다.
- `store: false`는 클라이언트가 보관할 암호화된 `voicekey_...`를 반환하고 문서상 유효기간은 7일이다. 영구 ID로 취급하지 않는다.

## SignSwipe에 적용할 때

현재 `prototype/generate-typecast-audio.mjs`가 Typecast로 한국어 표지판 21개의 MP3를 생성하고 `prototype/assets/audio/`와 manifest를 사용한다.

향후 전환 요청 시:

1. 실제 지원 모델/API/SDK와 접근 권한을 확인하고 한국어 단어 몇 개로 먼저 발음과 자연스러움을 비교한다.
2. 기존 카드 ID와 한국어 원문을 유지하여 단어별 오디오를 사전 생성한다. 학습 원문에 임의의 머뭇거림이나 설명을 추가하지 않는다.
3. 같은 목소리를 재사용하고 기본 낭독을 먼저 확인한 뒤 필요한 경우에만 짧은 속도/말투 지시를 넣는다.
4. API 키는 생성 환경에서만 사용하고 HTML이나 배포 파일에 넣지 않는다.
5. WAV 사용 시 재생 코드와 manifest의 경로·확장자·MIME을 함께 변경한다. 기존 MP3 경로를 유지해야 하면 실제 MP3 변환을 거친다. 확장자만 바꾸지 않는다.
6. 누락, 빈 오디오, 형식 불일치, 한국어 오발음, 재생 동작을 확인한 뒤 전체 21개를 교체한다. 실제 변경 시점에 필요한 검증을 수행한다.

공식 문서 재확인 위치: https://aistudio.google.com/docs/speech-generation, https://aistudio.google.com/docs/voice-design, https://aistudio.google.com/docs/voice-replication
