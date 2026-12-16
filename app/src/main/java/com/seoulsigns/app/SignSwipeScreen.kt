package com.seoulsigns.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.seoulsigns.app.data.CardCatalog
import com.seoulsigns.app.data.ExploreDeck
import com.seoulsigns.app.data.ExploreDeckCatalog
import com.seoulsigns.app.domain.SignCard
import com.seoulsigns.app.domain.GameSignStyle
import com.seoulsigns.app.domain.Voice
import com.seoulsigns.core.learning.AnswerMatcher
import com.seoulsigns.core.learning.GameAction
import com.seoulsigns.core.learning.GameStatus
import com.seoulsigns.core.learning.LearningAction
import com.seoulsigns.core.learning.LearningState
import com.seoulsigns.core.learning.SignGameState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

private val Coral = Color(0xFFFF526D)
private val Purple = Color(0xFF9561FF)
private val Mint = Color(0xFF31C79D)
private val Ink = Color(0xFF22202A)
private val Paper = Color(0xFFFFFCF6)

@Composable
fun SignSwipeScreen(viewModel: LearningViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val settings = remember(context) { context.getSharedPreferences("signswipe-settings", Context.MODE_PRIVATE) }
    var japanese by remember { mutableStateOf(settings.getBoolean("japanese", false)) }
    val toggleLanguage = {
        val updated = !japanese
        japanese = updated
        settings.edit().putBoolean("japanese", updated).apply()
    }
    var settingsOpen by remember { mutableStateOf(false) }
    var route by remember { mutableStateOf(if (state.hasResumableSession) "resume" else "welcome") }
    var purpose by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf("Today") }
    var leaveConfirmation by remember { mutableStateOf(false) }
    var guessCard by remember { mutableStateOf<SignCard?>(null) }
    var guessText by remember { mutableStateOf("") }
    var guessError by remember { mutableStateOf(false) }
    var wrongAnswerCardId by remember { mutableStateOf<String?>(null) }
    var wrongAnswerText by remember { mutableStateOf("") }

    val openAnswerInput: (SignCard) -> Unit = { card ->
        guessCard = card
        guessText = if (japanese) card.answerPrefixJapanese else card.answerPrefixEnglish
        guessError = false
    }

    if (route == "resume") {
        AlertDialog(
            onDismissRequest = { },
            containerColor = Paper,
            title = { Text(if (japanese) "学習を再開しますか？" else "Resume your session?", color = Ink, fontWeight = FontWeight.Bold) },
            text = { Text(if (japanese) "前回の続きから再開できます。" else "Your previous learning session is ready to continue.", color = Ink) },
            confirmButton = {
                TextButton(onClick = { route = "learning" }) { Text(if (japanese) "再開" else "Resume", color = Purple) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.discardResumableSession(); route = "menu" }) { Text(if (japanese) "終了して今日へ" else "End session", color = Coral) }
            },
        )
        return
    }

    if (route == "welcome") {
        WelcomeScreen(
            japanese = japanese,
            purpose = purpose,
            onPurpose = { purpose = it },
            onContinue = { route = "tutorial" },
            onSkip = { route = "tutorial" },
        )
        return
    }
    if (route == "tutorial") {
        TutorialScreen(
            japanese = japanese,
            onBack = { route = "welcome" },
            onStart = { route = "menu" },
        )
        return
    }

    if (route == "menu") {
        MainMenuScreen(
            selectedTab = selectedTab,
            japanese = japanese,
            voice = state.voice,
            hasResumableSession = state.hasResumableSession,
            bookmarks = state.bookmarks,
            allCards = viewModel.allCards(),
            onSelectTab = { selectedTab = it },
            onLanguage = toggleLanguage,
            onVoice = viewModel::setVoice,
            onPreviewVoice = { viewModel.play("exit", it) },
            onStartDeck = { viewModel.startDeck(it); route = "learning" },
            onStartGame = {
                wrongAnswerCardId = null
                wrongAnswerText = ""
                viewModel.startGame()
                route = "learning"
            },
            onResumeSession = { route = "learning" },
            onStartCard = { viewModel.startCard(it); route = "learning" },
            onStartSaved = { viewModel.startSavedCards(); route = "learning" },
            onToggleSaved = viewModel::toggleBookmark,
        )
        return
    }

    BackHandler(enabled = route == "learning") { leaveConfirmation = true }

    val game = state.game
    val session = game?.let {
        LearningState(
            cards = it.cards,
            index = it.index,
            answerVisible = it.answerVisible,
            completed = it.status != GameStatus.PLAYING,
        )
    } ?: state.session
    val current = session.current?.id?.let(viewModel::card)
    val next = session.next?.id?.let(viewModel::card)
    var detailsCardId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(current?.id, session.answerVisible) {
        if (session.answerVisible) detailsCardId = current?.id
    }
    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Paper)) {
            if (game != null && game.status != GameStatus.PLAYING) {
                GameOverScreen(
                    game = game,
                    previousScores = state.gameScoreHistory.dropLast(1).asReversed(),
                    japanese = japanese,
                    onPlayAgain = {
                        wrongAnswerCardId = null
                        wrongAnswerText = ""
                        viewModel.startGame()
                    },
                    onToday = { selectedTab = "Today"; route = "menu" },
                )
            } else if (current != null) {
                key(current.id) {
                    SwipePhotoCard(
                        card = current,
                        next = next,
                        index = session.index,
                        total = session.cards.size,
                        japanese = japanese,
                        answerVisible = session.answerVisible,
                        gameMode = game != null,
                        onAction = { action ->
                            if (game == null) {
                                viewModel.act(action)
                            } else {
                                when (action) {
                                    LearningAction.RevealAnswer -> viewModel.gameAct(GameAction.RevealAnswer)
                                    LearningAction.CloseAnswer -> viewModel.gameAct(GameAction.CloseAnswer)
                                    LearningAction.SwipeLeft -> viewModel.gameAct(
                                        if (session.answerVisible) GameAction.MarkUnknown else GameAction.RevealAnswer,
                                    )
                                    LearningAction.SwipeRight -> openAnswerInput(current)
                                }
                            }
                        },
                    )
                }
                if (session.answerVisible || detailsCardId == current.id) {
                    CardInfoPanel(
                        card = current,
                        japanese = japanese,
                        onListen = { viewModel.play(current.id) },
                        modifier = Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, top = 26.dp, bottom = 128.dp),
                    )
                }
                BottomControls(
                    revealed = session.answerVisible,
                    saved = current.id in state.bookmarks,
                    japanese = japanese,
                    onUndo = viewModel::undo,
                    onReview = {
                        if (game == null) {
                            viewModel.act(if (session.answerVisible) LearningAction.SwipeLeft else LearningAction.RevealAnswer)
                        } else if (game.wrongAnswerPending) {
                            viewModel.gameAct(GameAction.ContinueAfterWrong)
                            wrongAnswerCardId = null
                            wrongAnswerText = ""
                        } else {
                            viewModel.gameAct(GameAction.MarkUnknown)
                        }
                    },
                    onSave = { viewModel.toggleBookmark(current.id) },
                    onKnown = { openAnswerInput(current) },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
                )
            } else {
                CompletionScreen(
                    known = session.knownIds.size,
                    review = session.reviewIds.size,
                    japanese = japanese,
                    onRestart = viewModel::restartCurrentSession,
                    onToday = { selectedTab = "Today"; route = "menu" },
                )
            }

            TopBar(
                deck = state.deck,
                index = session.index,
                total = session.cards.size,
                japanese = japanese,
                game = game,
                onSettings = { settingsOpen = true },
                onQuit = { leaveConfirmation = true },
                onDeck = viewModel::startDeck,
                modifier = Modifier.align(Alignment.TopCenter),
            )

            if (current != null && !session.answerVisible && detailsCardId != current.id && (game == null || game.status == GameStatus.PLAYING)) {
                Surface(
                    modifier = if (game != null) {
                        Modifier.align(Alignment.BottomCenter).padding(horizontal = 24.dp).padding(bottom = 190.dp)
                    } else Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
                    color = Color.White.copy(alpha = .86f),
                    shape = CircleShape,
                    shadowElevation = 4.dp,
                ) {
                    Text(
                        if (japanese) {
                            if (game != null) "わからないときは左へスワイプ · タップで答えを見る" else "写真をタップまたは左へスワイプして答えを見る"
                        } else {
                            if (game != null) "Swipe left if unsure · tap to reveal" else "Tap photo or swipe left to reveal"
                        },
                        Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                        color = Ink,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            AnimatedVisibility(
                visible = state.feedback != null,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 110.dp),
            ) {
                Surface(color = Ink.copy(alpha = .88f), shape = CircleShape) {
                    val feedback = if (japanese) when (state.feedback) {
                        "Saved for later." -> "あとで見返せるよう保存しました。"
                        "Removed from saved signs." -> "保存した看板から削除しました。"
                        "Gemini recording unavailable. Playing Typecast instead." -> "Geminiの録音がないため、Typecastの音声を再生します。"
                        "Voice clip unavailable; using your device's Korean voice." -> "音声クリップがないため、端末の韓国語音声で再生します。"
                        "Your device's Korean voice is unavailable." -> "端末の韓国語音声を利用できません。"
                        "Audio could not be played." -> "音声を再生できませんでした。"
                        "No recording is available for this sign." -> "この看板の音声は用意されていません。"
                        else -> state.feedback.orEmpty()
                    } else state.feedback.orEmpty()
                    Text(feedback, color = Color.White, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
                }
            }
        }
    }

    if (session.answerVisible && current != null) {
        if (guessCard == null) {
            AnswerDialog(
                card = current,
                japanese = japanese,
                wrongAnswer = wrongAnswerText.takeIf { wrongAnswerCardId == current.id },
                gameWrongPending = game?.wrongAnswerPending == true,
                onClose = {
                    if (game?.wrongAnswerPending == true) {
                        viewModel.gameAct(GameAction.ContinueAfterWrong)
                        wrongAnswerCardId = null
                        wrongAnswerText = ""
                    } else if (game != null) viewModel.gameAct(GameAction.CloseAnswer)
                    else viewModel.act(LearningAction.CloseAnswer)
                },
                onReview = {
                    if (game == null) viewModel.act(LearningAction.SwipeLeft)
                    else if (game.wrongAnswerPending) {
                        viewModel.gameAct(GameAction.ContinueAfterWrong)
                        wrongAnswerCardId = null
                        wrongAnswerText = ""
                    } else viewModel.gameAct(GameAction.MarkUnknown)
                },
                onGotIt = { if (game?.wrongAnswerPending != true) openAnswerInput(current) },
            )
        }
    }
    guessCard?.let { card ->
        GuessMeaningDialog(
            card = card,
            japanese = japanese,
            value = guessText,
            showEmptyError = guessError,
            onValueChange = { guessText = it; guessError = false },
            onDismiss = { guessCard = null; guessError = false },
            onSubmit = {
                if (guessText.isBlank()) {
                    guessError = true
                } else {
                    val expected = if (japanese) card.japanese else card.english
                    guessCard = null
                    if (AnswerMatcher.matches(guessText, expected)) {
                        wrongAnswerCardId = null
                        wrongAnswerText = ""
                        if (game == null) viewModel.act(LearningAction.SwipeRight)
                        else viewModel.gameAct(GameAction.CorrectAnswer)
                    } else {
                        wrongAnswerCardId = card.id
                        wrongAnswerText = guessText.trim()
                        if (game == null) viewModel.act(LearningAction.RevealAnswer)
                        else viewModel.gameAct(GameAction.WrongAnswer)
                    }
                }
            },
        )
    }
    if (settingsOpen) {
        VoiceDialog(japanese, state.voice, onSelect = viewModel::setVoice, onPreview = { voice -> current?.let { viewModel.play(it.id, voice) } }, onDismiss = { settingsOpen = false })
    }
    if (leaveConfirmation) {
        AlertDialog(
            onDismissRequest = { leaveConfirmation = false },
            containerColor = Paper,
            title = { Text(if (japanese) { if (game != null) "ゲームを終了しますか？" else "学習を中断しますか？" } else { if (game != null) "Leave this game?" else "Leave this session?" }, color = Ink, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (game != null) {
                        if (japanese) "このゲームの進み具合は保存されません。" else "This no-repeat game won’t be saved. You can start a fresh run later."
                    } else {
                        if (japanese) "進み具合は24時間保存され、次回再開できます。" else "Your progress will be saved for 24 hours so you can resume later."
                    },
                    color = Ink,
                )
            },
            confirmButton = {
                TextButton(onClick = { leaveConfirmation = false; selectedTab = "Today"; route = "menu" }) { Text(if (japanese) "今日へ戻る" else "Back to Today", color = Purple) }
            },
            dismissButton = {
                TextButton(onClick = { leaveConfirmation = false }) { Text(if (japanese) "学習を続ける" else "Keep learning", color = Ink) }
            },
        )
    }
}

@Composable
private fun WelcomeScreen(
    japanese: Boolean,
    purpose: String?,
    onPurpose: (String) -> Unit,
    onContinue: () -> Unit,
    onSkip: () -> Unit,
) {
    MaterialTheme {
        Column(
            Modifier.fillMaxSize().background(Paper).padding(WindowInsets.statusBars.asPaddingValues()).padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth().height(54.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Seoul Signs", color = Purple, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onSkip) { Text(if (japanese) "スキップ" else "Skip", color = Ink) }
            }
            Surface(Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(30.dp), shadowElevation = 6.dp) {
                Box {
                    PhotoImage("exit", Modifier.fillMaxSize())
                    Surface(Modifier.align(Alignment.BottomCenter).padding(12.dp), color = Color.White.copy(alpha = .9f), shape = CircleShape) {
                        Text(if (japanese) "韓国の街で出会う看板から学ぼう" else "Learn from signs you’ll see in Korea", color = Ink, modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp), fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(if (japanese) "看板が読めると、旅がもっと楽しく。" else "Read the signs. Feel at home.", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(if (japanese) "実際に訪れる場所で使われる韓国語を学びましょう。" else "Little lessons from the places you’ll actually visit.", color = Ink.copy(alpha = .72f), textAlign = TextAlign.Center, fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))
            Text(if (japanese) "学ぶ目的を選んでください" else "Why are you learning?", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            listOf("travel" to (if (japanese) "旅行" else "Travel"), "study" to (if (japanese) "勉強" else "Study"), "live" to (if (japanese) "韓国で暮らす" else "Live in Korea")).forEach { (id, label) ->
                Surface(
                    onClick = { onPurpose(id) },
                    modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
                    color = if (purpose == id) Color(0xFFF2EAFE) else Color.White,
                    shape = RoundedCornerShape(17.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (purpose == id) Purple else Color(0xFFE8DFD2)),
                ) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(when (id) { "travel" -> "✈️"; "study" -> "📚"; else -> "🏡" }, fontSize = 18.sp)
                        Spacer(Modifier.width(12.dp))
                        Text(label, color = Ink, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        if (purpose == id) Text("✓", color = Purple, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Button(
                onClick = onContinue,
                enabled = purpose != null,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp).height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple),
            ) { Text(if (japanese) "次へ" else "Continue", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        }
    }
}

@Composable
private fun TutorialScreen(japanese: Boolean, onBack: () -> Unit, onStart: () -> Unit) {
    MaterialTheme {
        Column(
            Modifier.fillMaxSize().background(Paper).padding(WindowInsets.statusBars.asPaddingValues()).padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth().height(54.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("‹  ${if (japanese) "戻る" else "Back"}", color = Purple) }
                Spacer(Modifier.weight(1f))
                Text(if (japanese) "使い方" else "How it works", color = Ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(48.dp))
            }
            Text(if (japanese) "街の看板を読んでみよう" else "Read the street.", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text(if (japanese) "まず写真を見て、意味がわかるか考えてみてください。" else "Look at the sign first. Decide whether you know what it means.", color = Ink.copy(alpha = .72f), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp, bottom = 18.dp))
            Surface(Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(28.dp), shadowElevation = 5.dp) {
                Box {
                    PhotoImage("exit", Modifier.fillMaxSize())
                    Surface(Modifier.align(Alignment.BottomCenter).padding(14.dp), color = Paper.copy(alpha = .95f), shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(if (japanese) "わからない？左へスワイプして答えを確認" else "Don’t know? Swipe left to reveal the answer", color = Ink, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            Text(if (japanese) "わかった？右へスワイプして次の写真へ" else "Know it? Swipe right to move to the next photo", color = Ink, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            Text(if (japanese) "あとで見たい看板は保存できます" else "Save useful signs to revisit them later", color = Ink, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 12.dp).height(56.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                Text(if (japanese) "学習を始める" else "Start learning", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun MainMenuScreen(
    selectedTab: String,
    japanese: Boolean,
    voice: Voice,
    hasResumableSession: Boolean,
    bookmarks: Set<String>,
    allCards: List<SignCard>,
    onSelectTab: (String) -> Unit,
    onLanguage: () -> Unit,
    onVoice: (Voice) -> Unit,
    onPreviewVoice: (Voice) -> Unit,
    onStartDeck: (String) -> Unit,
    onStartGame: () -> Unit,
    onResumeSession: () -> Unit,
    onStartCard: (String) -> Unit,
    onStartSaved: () -> Unit,
    onToggleSaved: (String) -> Unit,
) {
    val tabs = listOf(
        Triple("Today", if (japanese) "今日" else "Today", Icons.Default.PlayArrow),
        Triple("Explore", if (japanese) "見つける" else "Explore", Icons.Default.Explore),
        Triple("Saved", if (japanese) "保存" else "Saved", Icons.Default.BookmarkBorder),
        Triple("Profile", if (japanese) "設定" else "Profile", Icons.Default.Person),
    )
    MaterialTheme {
        Column(Modifier.fillMaxSize().background(Paper).padding(WindowInsets.statusBars.asPaddingValues())) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Seoul Signs", color = Purple, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                    Text(when (selectedTab) {
                        "Today" -> if (japanese) "今日の学習を始めましょう" else "A little Korean for today"
                        "Explore" -> if (japanese) "韓国の街を知ろう" else "Learn Korean out in the city"
                        "Saved" -> if (japanese) "あとで復習" else "Keep useful signs close"
                        else -> if (japanese) "あなたの設定" else "Your learning settings"
                    }, color = Ink.copy(alpha = .68f), fontSize = 13.sp)
                }
            }
            Divider(color = Color(0xFFEDE5D9))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    "Today" -> TodayTab(japanese, bookmarks.size, hasResumableSession, onStartDeck, onStartGame, onResumeSession)
                    "Explore" -> ExploreTab(japanese, onStartDeck)
                    "Saved" -> SavedTab(japanese, allCards.filter { it.id in bookmarks }, onStartCard, onStartSaved, onToggleSaved)
                    else -> ProfileTab(japanese, voice, onLanguage, onVoice, onPreviewVoice)
                }
            }
            NavigationBar(containerColor = Paper, tonalElevation = 4.dp) {
                tabs.forEach { (id, label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == id,
                        onClick = { onSelectTab(id) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        alwaysShowLabel = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayTab(japanese: Boolean, savedCount: Int, hasResumableSession: Boolean, onStartDeck: (String) -> Unit, onStartGame: () -> Unit, onResumeSession: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (japanese) "今日の学習" else "Your Korean today", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text(if (japanese) "短いレッスンから始めましょう" else "A few useful signs go a long way.", color = Ink.copy(alpha = .68f), fontSize = 14.sp)
            }
            Surface(color = Color(0xFFF1E9FF), shape = CircleShape) {
                Text(if (japanese) "保存 $savedCount" else "Saved $savedCount", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
        Surface(color = Color.White, shape = RoundedCornerShape(24.dp), shadowElevation = 2.dp) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PhotoImage("exit", Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(18.dp)))
                Text(if (japanese) "まず覚えたい看板" else "Everyday signs, made easy", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(if (japanese) "出口、薬局、トイレなど、旅先ですぐ役立つ10語。" else "Learn 10 words you’ll use around town, from exits to pharmacies.", color = Ink.copy(alpha = .72f), fontSize = 14.sp)
                Button(onClick = { onStartDeck("Essentials") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple), shape = RoundedCornerShape(16.dp)) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (japanese) "10語のレッスンを始める" else "Start the 10-word lesson", fontWeight = FontWeight.Bold)
                }
            }
        }
        Surface(color = Color(0xFFF2EDFF), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (japanese) "看板チャレンジ" else "Sign challenge", color = Purple, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Text(if (japanese) "たくさんの一語看板がランダムに出題され、1回のプレイで同じ問題は出ません。" else "A large pool of one-word sign prompts, shuffled with no repeats per run.", color = Ink.copy(alpha = .75f), fontSize = 13.sp)
                Text(if (japanese) "正解 +5点 · ヒント +1点 · 3回ミスで終了" else "Correct +5 · Hint +1 · Game ends after 3 misses", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Button(onClick = onStartGame, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Coral)) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (japanese) "ゲームをプレイ" else "Play the sign game", fontWeight = FontWeight.Bold)
                }
            }
        }
        if (hasResumableSession) OutlinedButton(onClick = onResumeSession, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Text(if (japanese) "前回の続きから再開" else "Resume your last lesson")
        }
    }
}

@Composable
private fun ExploreTab(japanese: Boolean, onStartDeck: (String) -> Unit) {
    var selectedDeck by remember { mutableStateOf<ExploreDeck?>(null) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(if (japanese) "どこから始めますか？" else "Where would you like to start?", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 2.dp))
        }
        items(ExploreDeckCatalog.decks, key = { it.id }) { deck ->
            val count = deck.cardIds.size
            MenuDeckTile(
                deck = deck,
                japanese = japanese,
                count = count,
                onClick = { selectedDeck = deck },
            )
        }
    }
    selectedDeck?.let { deck ->
        AlertDialog(
            onDismissRequest = { selectedDeck = null },
            containerColor = Paper,
            title = { Text(if (japanese) deck.titleJa else deck.titleEn, color = Ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PhotoImage(deck.photoId, Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(18.dp)))
                    Text(if (japanese) deck.descriptionJa else deck.descriptionEn, color = Ink)
                    Text("${deck.cardIds.size} ${if (japanese) "枚の看板" else if (deck.cardIds.size == 1) "sign" else "signs"}", color = Purple, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDeck = null; onStartDeck(deck.id) }) { Text(if (japanese) "このデッキを始める" else "Start this deck", color = Purple) }
            },
            dismissButton = {
                TextButton(onClick = { selectedDeck = null }) { Text(if (japanese) "閉じる" else "Close", color = Ink) }
            },
        )
    }
}

@Composable
private fun MenuDeckTile(deck: ExploreDeck, japanese: Boolean, count: Int, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.White, shape = RoundedCornerShape(22.dp), shadowElevation = 2.dp) {
        Row(Modifier.fillMaxWidth().height(124.dp).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            PhotoImage(deck.photoId, Modifier.size(width = 104.dp, height = 104.dp).clip(RoundedCornerShape(16.dp)))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.Center) {
                Text(if (japanese) deck.titleJa else deck.titleEn, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("$count ${if (japanese) "枚の看板" else if (count == 1) "sign" else "signs"}", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(if (japanese) deck.descriptionJa else deck.descriptionEn, color = Ink.copy(alpha = .68f), fontSize = 11.sp, maxLines = 2, lineHeight = 15.sp)
            }
            Icon(Icons.Default.PlayArrow, contentDescription = if (japanese) "学習を始める" else "Start learning", tint = Coral)
        }
    }
}

@Composable
private fun SavedTab(japanese: Boolean, cards: List<SignCard>, onStartCard: (String) -> Unit, onStartSaved: () -> Unit, onToggleSaved: (String) -> Unit) {
    var selectedCard by remember { mutableStateOf<SignCard?>(null) }
    if (cards.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = Purple, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(10.dp))
            Text(if (japanese) "保存した看板はまだありません" else "No saved signs yet", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(if (japanese) "学習中にブックマークして、あとで復習しましょう。" else "Bookmark a sign while learning to find it here.", color = Ink.copy(alpha = .68f), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Button(onClick = onStartSaved, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple), shape = RoundedCornerShape(16.dp)) {
                Text(if (japanese) "保存した看板を練習" else "Practice saved signs")
            }
            LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(cards, key = { it.id }) { card ->
                    Surface(onClick = { selectedCard = card }, color = Color.White, shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.fillMaxWidth().height(90.dp).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            PhotoImage(card.id, Modifier.size(width = 88.dp, height = 74.dp).clip(RoundedCornerShape(12.dp)))
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(card.korean, color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                                Text(if (japanese) card.japanese else card.english, color = Coral, fontWeight = FontWeight.SemiBold)
                            }
                            IconButton(onClick = { onToggleSaved(card.id) }) { Icon(Icons.Default.BookmarkBorder, contentDescription = if (japanese) "保存を解除" else "Remove saved sign", tint = Purple) }
                        }
                    }
                }
            }
        }
    }
    selectedCard?.let { card -> CardDetailDialog(card, japanese, onDismiss = { selectedCard = null }, onPractice = { selectedCard = null; onStartCard(card.id) }) }
}

@Composable
private fun CardDetailDialog(card: SignCard, japanese: Boolean, onDismiss: () -> Unit, onPractice: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = { Text(card.korean, color = Ink, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PhotoImage(card.id, Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(18.dp)))
                Text("[${card.romanization}]", color = Purple, fontWeight = FontWeight.Bold)
                Text(if (japanese) card.japanese else card.english, color = Coral, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(if (japanese) card.contextJapanese else card.contextEnglish, color = Ink)
            }
        },
        confirmButton = { TextButton(onClick = onPractice) { Text(if (japanese) "この看板を練習" else "Practice this sign", color = Purple) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (japanese) "閉じる" else "Close", color = Ink) } },
    )
}

@Composable
private fun ProfileTab(japanese: Boolean, voice: Voice, onLanguage: () -> Unit, onVoice: (Voice) -> Unit, onPreviewVoice: (Voice) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(if (japanese) "アプリ設定" else "App settings", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Surface(onClick = onLanguage, color = Color.White, shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Language, contentDescription = null, tint = Purple)
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text(if (japanese) "表示言語" else "Display language", color = Ink, fontWeight = FontWeight.Bold)
                    Text(if (japanese) "日本語" else "English", color = Ink.copy(alpha = .68f), fontSize = 13.sp)
                }
                Text(if (japanese) "EN" else "日本語", color = Purple, fontWeight = FontWeight.Bold)
            }
        }
        Surface(color = Color.White, shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(if (japanese) "韓国語の音声" else "Korean pronunciation", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(if (japanese) "使いたい音声を選び、試聴できます。" else "Choose a voice and preview the pronunciation.", color = Ink.copy(alpha = .68f), fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                VoiceOption("Typecast · Eunkyung", Voice.TYPECAST, voice, onVoice, onPreviewVoice, japanese)
                VoiceOption("Gemini", Voice.GEMINI, voice, onVoice, onPreviewVoice, japanese)
            }
        }
        Surface(color = Color(0xFFFFF8DF), shape = RoundedCornerShape(18.dp)) {
            Text(
                if (japanese) "収録済みの音声はオフラインで再生できます。音声がない看板は、端末に韓国語音声があればそれを使います。"
                else "Recorded clips work offline. For missing clips, we use your device’s Korean speech voice if available.",
                color = Ink,
                modifier = Modifier.padding(16.dp),
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun TopBar(deck: String, index: Int, total: Int, japanese: Boolean, game: SignGameState?, onSettings: () -> Unit, onQuit: () -> Unit, onDeck: (String) -> Unit, modifier: Modifier = Modifier) {
    val step = if (total == 0) 0 else (index + 1).coerceAtMost(total)
    Column(modifier.fillMaxWidth().padding(WindowInsets.statusBars.asPaddingValues()).padding(horizontal = 14.dp, vertical = 8.dp)) {
        Surface(color = Paper.copy(alpha = .94f), shape = RoundedCornerShape(28.dp), shadowElevation = 8.dp) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Seoul", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text("Signs", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
                Spacer(Modifier.weight(1f))
                Text(deckLabel(deck, japanese), color = Coral, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                TextButton(
                    onClick = onQuit,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp),
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = Coral, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(if (japanese) "中断" else "Quit", color = Coral, fontSize = 13.sp)
                }
                IconButton(onClick = onSettings, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.Settings, if (japanese) "音声設定" else "Voice settings", tint = Ink) }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (game == null) {
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else step.toFloat() / total },
                    modifier = Modifier.weight(1f).height(7.dp).clip(CircleShape),
                    color = Purple,
                    trackColor = Color.White.copy(alpha = .82f),
                )
                Text("  $step / $total", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            } else {
                Text(
                    if (japanese) "正解 ${game.correctAnswers} · ${game.score}点" else "${game.correctAnswers} correct · ${game.score} pts",
                    color = Mint,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    if (japanese) "ミス ${game.mistakes}/3" else "Miss ${game.mistakes}/3",
                    color = if (game.mistakes == 0) Purple else Coral,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        if (game == null) DeckSelector(deck, japanese, onSelect = onDeck)
    }
}

@Composable
private fun DeckSelector(deck: String, japanese: Boolean, onSelect: (String) -> Unit) {
    // The selector is self-contained so the current deck remains available from every learning card.
    val decks = listOf("Essentials", "Transport", "Restaurants", "Cafes", "Shops", "Everyday", "Health", "Stay")
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(onClick = { expanded = true }, color = Color.White.copy(alpha = .83f), shape = CircleShape) {
            Text("▾  ${deckLabel(deck, japanese)}", modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
        androidx.compose.material3.DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            decks.forEach { name -> androidx.compose.material3.DropdownMenuItem(text = { Text(deckLabel(name, japanese)) }, onClick = { onSelect(name); expanded = false }) }
        }
    }
}

private fun deckLabel(deck: String, japanese: Boolean): String = if (!japanese) deck else when (deck) {
    "Essentials" -> "基本"
    "Transport" -> "交通"
    "Restaurants" -> "レストラン"
    "Cafes" -> "カフェ"
    "Shops" -> "お店"
    "Everyday" -> "日常"
    "Health" -> "健康"
    "Stay" -> "宿泊"
    "Saved signs" -> "保存した看板"
    "Game" -> "ゲーム"
    else -> deck
}

@Composable
private fun SwipePhotoCard(card: SignCard, next: SignCard?, index: Int, total: Int, japanese: Boolean, answerVisible: Boolean, gameMode: Boolean, onAction: (LearningAction) -> Unit) {
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val gamePhotoId = gameSignPhotoId(card)
    val bitmap by androidx.compose.runtime.produceState<Bitmap?>(initialValue = null, key1 = if (gameMode) gamePhotoId else card.id) {
        value = withContext(Dispatchers.IO) { loadStreetSignBitmap(context, if (gameMode) gamePhotoId else card.id) }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val widthPx = constraints.maxWidth.toFloat()
        if (next != null) {
            val nextModifier = Modifier.fillMaxSize().padding(horizontal = 5.dp, vertical = 7.dp).graphicsLayer { scaleX = .98f; scaleY = .98f; alpha = .7f }
            if (gameMode) GameSignPhoto(next, japanese, nextModifier) else PhotoImage(next.id, nextModifier, alpha = .55f)
        }
        Box(
            Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp)
                .graphicsLayer { translationX = offset.value; rotationZ = offset.value / 45f }
                .pointerInput(card.id, answerVisible) {
                    var dragX = 0f
                    detectDragGestures(
                        onDragStart = { dragX = 0f },
                        onDrag = { change, amount -> change.consume(); dragX += amount.x; scope.launch { offset.snapTo(dragX) } },
                        onDragEnd = {
                            val direction = when { dragX < -100f -> -1; dragX > 100f -> 1; else -> 0 }
                            scope.launch {
                                if (direction == 0) offset.animateTo(0f, tween(180))
                                else {
                                    offset.animateTo(widthPx * direction, tween(180))
                                    onAction(if (direction < 0) LearningAction.SwipeLeft else LearningAction.SwipeRight)
                                    offset.snapTo(0f)
                                }
                            }
                        },
                        onDragCancel = { scope.launch { offset.animateTo(0f) } },
                    )
                }
                .clickablePhoto { if (!answerVisible) onAction(LearningAction.RevealAnswer) },
        ) {
            if (bitmap != null) {
                Image(bitmap!!.asImageBitmap(), contentDescription = if (japanese) "韓国の街にある${card.korean}の看板" else "${card.korean} sign in a Korean street", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Box(Modifier.fillMaxSize().background(Color(0xFFDDD4CF)), contentAlignment = Alignment.Center) { Text(card.korean, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = Ink) }
            }
            if (gameMode) GameSignTextOnPhoto(card)
            if (!gameMode) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .16f)))
        }
    }
}

@Composable
private fun gameSignPhotoId(card: SignCard): String = when (card.id) {
    "game-cafe", "game-hongdae-cafe" -> "cafe"
    "game-gangnam-pharmacy" -> "pharmacy"
    "game-hongdae-entrance" -> "entrance"
    "game-busan-station" -> "subwaystation"
    else -> when (card.gameSignStyle ?: GameSignStyle.SERVICE) {
        GameSignStyle.STORE -> "game/storefront-daily"
        GameSignStyle.WAYFINDING -> "game/transit-daily"
        GameSignStyle.SERVICE -> "game/clinic-daily"
        GameSignStyle.NOTICE -> "game/notice-daily"
    }
}

@Composable
private fun GameSignPhoto(card: SignCard, japanese: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val photoId = gameSignPhotoId(card)
    val bitmap by androidx.compose.runtime.produceState<Bitmap?>(initialValue = null, key1 = photoId) {
        value = withContext(Dispatchers.IO) { loadStreetSignBitmap(context, photoId) }
    }
    Box(modifier.clip(RoundedCornerShape(36.dp))) {
        if (bitmap != null) {
            Image(bitmap!!.asImageBitmap(), contentDescription = if (japanese) "韓国の街にある${card.korean}の看板" else "${card.korean} sign in a Korean street", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            GameSignTextOnPhoto(card)
        }
    }
}

@Composable
private fun GameSignTextOnPhoto(card: SignCard) {
    val style = card.gameSignStyle ?: GameSignStyle.SERVICE
    val centerY = when (style) {
        GameSignStyle.STORE -> .385f
        GameSignStyle.WAYFINDING -> .345f
        GameSignStyle.SERVICE -> .31f
        GameSignStyle.NOTICE -> .425f
    }
    val textColor = when (style) {
        GameSignStyle.STORE -> Color(0xFF3A2C20)
        GameSignStyle.WAYFINDING -> Color(0xFF29313B)
        GameSignStyle.SERVICE -> Color(0xFF1D2D49)
        GameSignStyle.NOTICE -> Color(0xFF183A35)
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.align(Alignment.Center).offset(y = maxHeight * (centerY - .5f))
                .fillMaxWidth(.77f).height(maxHeight * .17f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = card.korean,
                color = textColor,
                fontSize = when {
                    card.korean.length > 8 -> 22.sp
                    card.korean.length > 6 -> 25.sp
                    card.korean.length > 4 -> 29.sp
                    else -> 37.sp
                },
                lineHeight = 1.12.em,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                softWrap = false,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PhotoImage(cardId: String, modifier: Modifier = Modifier, alpha: Float = 1f) {
    val context = LocalContext.current
    val bitmap by androidx.compose.runtime.produceState<Bitmap?>(initialValue = null, key1 = cardId) {
        value = withContext(Dispatchers.IO) { loadStreetSignBitmap(context, cardId) }
    }
    if (bitmap != null) Image(bitmap!!.asImageBitmap(), contentDescription = null, modifier = modifier.clip(RoundedCornerShape(36.dp)), contentScale = ContentScale.Crop, alpha = alpha)
}

private fun loadStreetSignBitmap(context: Context, cardId: String): Bitmap? {
    for (extension in listOf("jpg", "png")) {
        val decoded = runCatching {
            context.assets.open("street-signs/$cardId.$extension").use(BitmapFactory::decodeStream)
        }.getOrNull()
        if (decoded != null) return decoded
    }
    return null
}

@Composable
private fun CardInfoPanel(card: SignCard, japanese: Boolean, onListen: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Paper.copy(alpha = .96f)).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(card.korean, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                if (card.romanization.isNotBlank()) Text("[${card.romanization}]", color = Purple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            OutlinedButton(onClick = onListen, shape = CircleShape) {
                Icon(Icons.Default.Headphones, contentDescription = null, tint = Purple, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (japanese) "聞く" else "LISTEN", color = Purple, fontWeight = FontWeight.Bold)
            }
        }
        Text(if (japanese) card.japanese else card.english, color = Coral, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Surface(color = Color(0xFFFFF8DF), shape = RoundedCornerShape(20.dp)) {
            Text(if (japanese) card.contextJapanese else card.contextEnglish, Modifier.fillMaxWidth().padding(14.dp), color = Ink, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun BottomControls(revealed: Boolean, saved: Boolean, japanese: Boolean, onUndo: () -> Unit, onReview: () -> Unit, onSave: () -> Unit, onKnown: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 28.dp).navigationBarsPadding(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        RoundAction("↶", if (japanese) "元に戻す" else "Undo", Color.White, Purple, onUndo)
        RoundAction("×", if (japanese) "わからない" else "Don't know", Color(0xFFFFE8EC), Coral, onReview)
        RoundAction("♧", if (japanese) if (saved) "保存済み" else "保存" else if (saved) "Saved" else "Save", Color(0xFFF1EAFE), Purple, onSave)
        RoundAction("✓", if (japanese) "わかった" else "Got it", Mint, Color.White, onKnown, large = true)
    }
}

@Composable
private fun RoundAction(glyph: String, label: String, fill: Color, foreground: Color, onClick: () -> Unit, large: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(onClick = onClick, shape = CircleShape, color = fill, shadowElevation = 5.dp, modifier = Modifier.size(if (large) 64.dp else 52.dp)) {
            Box(contentAlignment = Alignment.Center) { Text(glyph, color = foreground, fontSize = if (large) 34.sp else 28.sp, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(3.dp))
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AnswerDialog(card: SignCard, japanese: Boolean, wrongAnswer: String?, gameWrongPending: Boolean, onClose: () -> Unit, onReview: () -> Unit, onGotIt: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Paper,
        title = { Text(card.korean, color = Ink, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column {
                if (card.romanization.isNotBlank()) {
                    Text("[${card.romanization}]", color = Purple, fontWeight = FontWeight.Bold)
                }
                Text(if (japanese) card.japanese else card.english, color = Coral, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(if (japanese) card.contextJapanese else card.contextEnglish, color = Ink)
                if (wrongAnswer != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (japanese) "「$wrongAnswer」は違います。正しい意味を確認してください。" else "“$wrongAnswer” isn’t quite right. Here’s the meaning.",
                        color = Coral,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (gameWrongPending) {
                        Button(onClick = onReview, colors = ButtonDefaults.buttonColors(containerColor = Mint)) { Text(if (japanese) "次へ" else "Continue") }
                    } else {
                        TextButton(onClick = onReview) { Text(if (japanese) "わからない" else "Don't Know", color = Coral) }
                        Button(onClick = onGotIt, colors = ButtonDefaults.buttonColors(containerColor = Mint)) { Text(if (japanese) "わかった" else "Got it") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(if (japanese) "閉じる" else "Close") } },
    )
}

@Composable
private fun GameOverScreen(game: SignGameState, previousScores: List<Int>, japanese: Boolean, onPlayAgain: () -> Unit, onToday: () -> Unit) {
    val failed = game.status == GameStatus.GAME_OVER
    Column(
        Modifier.fillMaxSize().background(Paper).verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Text(if (japanese) "Seoul Signs ゲーム" else "Seoul Signs Game", color = Purple, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Text(
            if (japanese) {
                if (failed) "ゲームオーバー" else "すべての看板を見ました！"
            } else {
                if (failed) "Game over" else "You saw every sign!"
            },
            color = Ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
        Text(
            if (japanese) "今回のスコア: ${game.score}点" else "Your score: ${game.score} points",
            color = Purple,
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
        Text(
            if (japanese) "正解 ${game.correctAnswers}問 · ミス ${game.mistakes}/3" else "${game.correctAnswers} correct · ${game.mistakes}/3 misses",
            color = Ink.copy(alpha = .72f),
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(if (japanese) "これまでのスコア" else "Previous game scores", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (previousScores.isEmpty()) {
                    Text(if (japanese) "次のプレイから記録がここに表示されます。" else "Scores from earlier games will appear here.", color = Ink.copy(alpha = .65f), fontSize = 13.sp)
                } else {
                    previousScores.forEachIndexed { index, score ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (japanese) "${index + 1}回目" else "Game ${index + 1}", color = Ink.copy(alpha = .72f), fontSize = 14.sp)
                            Text(if (japanese) "${score}点" else "$score pts", color = Purple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text(if (japanese) "もう一度プレイ" else "Play again", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(onClick = onToday, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(18.dp)) {
            Text(if (japanese) "今日に戻る" else "Back to Today")
        }
    }
}

@Composable
private fun GuessMeaningDialog(
    card: SignCard,
    japanese: Boolean,
    value: String,
    showEmptyError: Boolean,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = { Text(if (japanese) "意味を入力" else "What does it mean?", color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (japanese) "「${card.korean}」の意味を日本語で入力してください。" else "Type the meaning of “${card.korean}” in English.",
                    color = Ink,
                )
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(if (japanese) "意味" else "Meaning") },
                    isError = showEmptyError,
                    supportingText = if (showEmptyError) {
                        { Text(if (japanese) "答えを入力してください。" else "Enter an answer to continue.") }
                    } else null,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSubmit) { Text(if (japanese) "確認" else "Check", color = Purple) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (japanese) "キャンセル" else "Cancel", color = Ink) }
        },
    )
}

@Composable
private fun VoiceDialog(japanese: Boolean, voice: Voice, onSelect: (Voice) -> Unit, onPreview: (Voice) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = { Text(if (japanese) "音声設定" else "Voice settings", color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (japanese) "韓国語の発音音声を選べます。音声は試聴または「聞く」を押したときに再生されます。" else "Choose your Korean pronunciation voice. Recordings play only when you tap Listen.", color = Ink)
                VoiceOption("Typecast · Eunkyung", Voice.TYPECAST, voice, onSelect, onPreview, japanese)
                VoiceOption("Gemini", Voice.GEMINI, voice, onSelect, onPreview, japanese)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (japanese) "完了" else "Done") } },
    )
}

@Composable
private fun VoiceOption(title: String, option: Voice, selected: Voice, onSelect: (Voice) -> Unit, onPreview: (Voice) -> Unit, japanese: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { onSelect(option) }, modifier = Modifier.weight(1f)) { Text((if (selected == option) "● " else "○ ") + title, color = if (selected == option) Purple else Ink, maxLines = 1, softWrap = false) }
        TextButton(onClick = { onPreview(option) }) { Text(if (japanese) "試聴" else "Preview", color = Coral) }
    }
}

@Composable
private fun CompletionScreen(known: Int, review: Int, japanese: Boolean, onRestart: () -> Unit, onToday: () -> Unit) {
    val practiced = known + review
    Column(Modifier.fillMaxSize().background(Paper).padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (japanese) "おつかれさま！" else "Nice work!", fontSize = 38.sp, color = Purple, fontWeight = FontWeight.ExtraBold)
        Text(if (japanese) "${practiced}枚の看板を練習しました" else "You practiced $practiced ${if (practiced == 1) "sign" else "signs"}", color = Ink, fontSize = 18.sp)
        Spacer(Modifier.height(18.dp))
        Text(if (japanese) "✓ 覚えた：$known　↻ 復習：$review" else "✓  Known: $known      ↻  Review: $review", color = Ink)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRestart, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text(if (japanese) "もう一度練習" else "Practice again") }
        TextButton(onClick = onToday) { Text(if (japanese) "今日に戻る" else "Back to Today", color = Ink) }
    }
}

private fun Modifier.clickablePhoto(onClick: () -> Unit): Modifier = clickable(onClick = onClick)
