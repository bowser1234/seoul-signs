# SignSwipe interactive prototype

Open [signswipe.html](signswipe.html) in a desktop or mobile browser. Keep `pastel-theme.css`, `assets/street-signs/`, and `assets/audio/` beside it. The app uses local photos and audio, and its font falls back to installed system fonts when offline.

The prototype covers onboarding, Today, Explore, deck details, full-screen photographic sign quizzes, a visible stack of upcoming cards, a first left swipe that reveals the answer without scoring, a second left swipe that records review and advances, right-swipe known/next-photo interaction, bookmark, three-second undo, review queue, session results, saved cards, issue reporting, and settings/account preview flows. An image enlargement modal exists in the code but has no visible entry button in the current screens. The sample library includes signs such as `금연`, `할인`, `병원`, `응급실`, `위험`, and `우체국`. The desktop side panel includes shortcuts for reviewing individual screens.

Progress is saved in this browser when local storage is available. Authentication, cross-device sync, content reporting, and reminders are local simulations in this design file. The prototype has 22 cards across the same eight decks.

All 22 card photos are generated scenes with the Korean word printed into a plausible physical sign in the image—subway, market, restaurant, cafe, shopping street, palace area, riverside, pharmacy, hospital, hotel, and the new [postoffice.png](assets/street-signs/postoffice.png). None of these cards use an HTML text overlay. The generated scene prompts are recorded in [street-signs/PROMPTS.md](assets/street-signs/PROMPTS.md). They depict fictional places, not verified real-world locations.

The light reference theme uses a cream canvas and milk-white surfaces, lilac primary and save controls, coral review controls, mint confirmation controls, and lemon-colored tips. The photographic learning card sits in a rounded white frame with upcoming cards stacked behind it. Its answer remains hidden until the learner chooses “Don't know” or swipes left; the answer sheet then rises below the photo. Learning and detail photos fit the complete source image so Korean letters cannot be cropped when the answer appears; a blurred copy fills any spare space. The card is not tap-to-flip.

## Typecast voice assets

The speaker controls play the 22 downloaded MP3 files in `assets/audio/`. The generation setup uses the Typecast voice **은경**, model `ssfm-v30`, Korean language, and the normal emotion preset. The audio manifest records the generated files and persistent attribution. The `우체국` card has a downloaded Typecast recording. To regenerate just that card without replacing the other clips, run `npm run generate:audio -- postoffice` with the key set locally.

To regenerate the files locally, keep the API key outside the project and run:

```powershell
$env:TYPECAST_API_KEY = '<your Typecast API key>'
npm install
npm run generate:audio
Remove-Item Env:TYPECAST_API_KEY
```

The confirmed 은경 voice ID and persistent Typecast attribution are stored in `typecast.config.json` as `voice_id=tc_6a7446c19f2d7dfed990a900`, `source=api-page`, and `generated_by=codex`. The API key is never written to the HTML, configuration, manifest, or generated audio directory. The generator detects the returned bytes, as the Typecast SDK can label MP3 data as WAV when the response content type is generic.

## Gemini Flash voice option

Settings offers Typecast / Gemini Flash voice choices, with a short preview for each. The choice is saved locally and also appears on the quiz answer sheet and sign details. Both options play downloaded local files; the app never calls a TTS service during playback. Currently Typecast covers 22/22 cards and Gemini covers 17/22. If Gemini is selected for one of the five signs without a Gemini file, playback uses Typecast and says so on screen. Once a Gemini clip is generated and its catalog updated, the app uses it after a reload.

Gemini WAV files are stored separately in `assets/audio/gemini/`. `catalog.js` identifies ready recordings and the voice name, so the page also works when opened directly as a local file.

### 준비 사항

1. [Google AI Studio](https://aistudio.google.com/apikey)에서 프로젝트를 선택하거나 만들고 Gemini API 키를 발급합니다. 키 값은 채팅으로 보내지 않습니다.
2. 해당 프로젝트에서 `gemini-3.8-flash-tts` 사용 권한과 할당량을 확인합니다. 결제가 필요하다고 표시되면 해당 프로젝트의 결제 설정을 진행합니다.
3. 아래 명령은 `prototype` 폴더의 PowerShell에서 실행합니다. 키를 화면이나 명령 기록에 남기지 않도록 비밀 입력으로 받습니다.

```powershell
$geminiSecret = Read-Host 'Gemini API key' -AsSecureString
$env:GEMINI_API_KEY = [System.Net.NetworkCredential]::new('', $geminiSecret).Password
try {
  # 먼저 출구 한 단어를 생성해서 한국어 발음을 확인합니다.
  npm run generate:audio:gemini -- exit
} finally {
  Remove-Item Env:GEMINI_API_KEY -ErrorAction SilentlyContinue
  Remove-Variable geminiSecret -ErrorAction SilentlyContinue
}
```

`signswipe.html`을 새로고침하고 출구 카드의 Gemini 버튼과 Listen으로 들어 봅니다. 기본 목소리는 `Kore`이며, 다른 기본 목소리 또는 재사용 가능한 voice ID는 `gemini-tts.config.json`의 `voice`에서 설정합니다. `style`은 기본적으로 비워 원문만 읽습니다.

같은 방식으로 키를 설정한 뒤 `npm run generate:audio:gemini -- postoffice`를 실행하면 우체국만 Gemini로 생성할 수 있습니다. 전체 누락분은 `npm run generate:audio:gemini`로 생성합니다. 생성 비용이 발생할 수 있습니다. 이미 같은 설정과 원문으로 다운로드한 WAV는 건너뛰며, 실패 후 재실행하면 이어서 생성합니다. 다시 만들려면 `npm run generate:audio:gemini -- --force`를 사용합니다. 목소리나 모델을 바꾼 경우에는 전체 생성으로 같은 목소리를 맞춥니다.

API는 완성된 WAV를 반환하는 일반 요청을 사용하며, 다운로드 후 파일 헤더를 확인합니다. 원본 Typecast MP3는 유지됩니다. Gemini API 키는 로컬 생성 환경에만 필요하며 HTML, 설정 파일, manifest에 저장되지 않습니다. 설정 변경 후에는 페이지를 새로고침합니다.

요청 시작 사이에 최소 15초 간격을 두며 429 및 일시적인 서버 오류는 최대 4회 재시도합니다. 대기 시간은 30초부터 늘어나고 서버의 Retry-After/RetryInfo도 반영합니다. 일일 할당량 초과가 응답에 명시되면 중단하며, 재실행 시 완료한 파일을 건너뜁니다. 반복해서 429가 나오면 AI Studio에서 해당 프로젝트의 실제 할당량을 확인하세요.

서버가 5분보다 긴 대기를 요청해도 최대 24시간까지 남은 시간을 1분 간격으로 표시하며 기다립니다. 기다리는 동안 Ctrl+C로 중단해도 다운로드된 파일은 유지됩니다. 오류는 간단한 안내와 실패 종료 코드로 처리하며, 요청 타이머는 응답 처리가 끝나면 해제합니다.

공식 API 참고: [Gemini TTS](https://ai.google.dev/gemini-api/docs/speech-generation).
