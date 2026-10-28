package com.seoulsigns.app

import androidx.lifecycle.ViewModel
import com.seoulsigns.app.data.GameSignCatalog
import com.seoulsigns.app.domain.Catalog
import com.seoulsigns.app.domain.AudioPlayer
import com.seoulsigns.app.domain.BookmarkStore
import com.seoulsigns.app.domain.SignCard
import com.seoulsigns.app.domain.LearningSessionStore
import com.seoulsigns.app.domain.GameScoreHistoryStore
import com.seoulsigns.app.domain.SavedLearningSession
import com.seoulsigns.app.domain.Voice
import com.seoulsigns.app.domain.VoicePreference
import com.seoulsigns.app.domain.toLearningCards
import com.seoulsigns.core.learning.LearningAction
import com.seoulsigns.core.learning.LearningReducer
import com.seoulsigns.core.learning.LearningState
import com.seoulsigns.core.learning.GameAction
import com.seoulsigns.core.learning.SignGameFactory
import com.seoulsigns.core.learning.SignGameReducer
import com.seoulsigns.core.learning.SignGameState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LearningUiState(
    val deck: String = "Essentials",
    val session: LearningState = LearningState(emptyList()),
    val voice: Voice = Voice.TYPECAST,
    val feedback: String? = null,
    val bookmarks: Set<String> = emptySet(),
    val hasResumableSession: Boolean = false,
    val game: SignGameState? = null,
    val gameScoreHistory: List<Int> = emptyList(),
) {
    val current: SignCard? = null
}

@HiltViewModel
class LearningViewModel @Inject constructor(
    private val catalog: Catalog,
    private val voicePreference: VoicePreference,
    private val audioPlayer: AudioPlayer,
    private val bookmarkStore: BookmarkStore,
    private val sessionStore: LearningSessionStore,
    private val gameScoreHistoryStore: GameScoreHistoryStore,
) : ViewModel() {
    private val _state = MutableStateFlow(LearningUiState(voice = voicePreference.get(), bookmarks = bookmarkStore.all(), gameScoreHistory = gameScoreHistoryStore.all()))
    val state: StateFlow<LearningUiState> = _state.asStateFlow()
    private var cards = catalog.cards
    private var cardsById = cards.associateBy(SignCard::id)
    private var previousState: LearningState? = null
    private var sessionStartedAtMillis = System.currentTimeMillis()

    init {
        val saved = sessionStore.load()?.takeIf { session ->
            System.currentTimeMillis() - session.savedAtMillis <= RESUME_WINDOW_MILLIS &&
                session.cardIds.isNotEmpty() && session.cardIds.all { id -> catalog.cards.any { it.id == id } } &&
                session.index in session.cardIds.indices
        }
        if (saved != null) {
            cards = saved.cardIds.mapNotNull { id -> catalog.cards.find { it.id == id } }
            sessionStartedAtMillis = saved.savedAtMillis
            _state.value = _state.value.copy(
                deck = saved.deckId,
                session = LearningState(
                    cards = cards.toLearningCards(),
                    index = saved.index,
                    answerVisible = saved.answerVisible,
                    knownIds = saved.knownIds,
                    reviewIds = saved.reviewIds,
                ),
                hasResumableSession = true,
            )
        } else {
            sessionStore.clear()
        }
        cardsById = cards.associateBy(SignCard::id)
    }

    fun card(id: String): SignCard? = cardsById[id] ?: catalog.cards.find { it.id == id }
    fun allCards(): List<SignCard> = catalog.cards

    fun startDeck(deck: String) {
        previousState = null
        sessionStartedAtMillis = System.currentTimeMillis()
        activateCards(catalog.cardsFor(deck))
        _state.value = _state.value.copy(deck = deck, session = LearningState(cards.toLearningCards()), feedback = null, game = null)
        persistSession()
    }

    fun restartCurrentSession() {
        if (cards.isEmpty()) return
        previousState = null
        sessionStartedAtMillis = System.currentTimeMillis()
        activateCards(cards.toList())
        _state.value = _state.value.copy(session = LearningState(cards.toLearningCards()), feedback = null, game = null)
        persistSession()
    }

    fun startGame() {
        previousState = null
        sessionStartedAtMillis = System.currentTimeMillis()
        sessionStore.clear()
        activateCards(GameSignCatalog.cards)
        val game = SignGameFactory.create(cards.toLearningCards())
        _state.value = _state.value.copy(
            deck = "Game",
            session = LearningState(emptyList()),
            game = game,
            feedback = null,
            hasResumableSession = false,
        )
    }

    fun gameAct(action: GameAction) {
        val game = _state.value.game ?: return
        val updated = SignGameReducer.reduce(game, action)
        val completedNow = game.status == com.seoulsigns.core.learning.GameStatus.PLAYING && updated.status != com.seoulsigns.core.learning.GameStatus.PLAYING
        if (completedNow) gameScoreHistoryStore.add(updated.score)
        _state.value = _state.value.copy(
            game = updated,
            feedback = null,
            gameScoreHistory = if (completedNow) gameScoreHistoryStore.all() else _state.value.gameScoreHistory,
        )
    }

    fun startCard(cardId: String) {
        val card = catalog.cards.find { it.id == cardId } ?: return
        previousState = null
        sessionStartedAtMillis = System.currentTimeMillis()
        activateCards(listOf(card))
        _state.value = _state.value.copy(deck = card.korean, session = LearningState(cards.toLearningCards()), feedback = null, game = null)
        persistSession()
    }

    fun startSavedCards() {
        previousState = null
        sessionStartedAtMillis = System.currentTimeMillis()
        activateCards(catalog.cards.filter { it.id in bookmarkStore.all() })
        _state.value = _state.value.copy(deck = "Saved signs", session = LearningState(cards.toLearningCards()), feedback = null, game = null)
        persistSession()
    }

    fun act(action: LearningAction) {
        if (_state.value.game != null) return
        val old = _state.value.session
        val next = LearningReducer.reduce(old, action)
        if (next != old && next.index > old.index) previousState = old
        _state.value = _state.value.copy(session = next, feedback = null)
        persistSession()
    }

    fun undo() {
        previousState?.let { previous ->
            _state.value = _state.value.copy(session = previous, feedback = null)
            previousState = null
            persistSession()
        }
    }

    fun setVoice(voice: Voice) {
        voicePreference.set(voice)
        _state.value = _state.value.copy(voice = voice)
    }

    fun play(cardId: String, voice: Voice = _state.value.voice) {
        audioPlayer.play(cardId, voice) { message -> feedback(message) }
    }

    fun toggleBookmark(cardId: String) {
        val saved = bookmarkStore.toggle(cardId)
        _state.value = _state.value.copy(bookmarks = bookmarkStore.all(), feedback = if (saved) "Saved for later." else "Removed from saved signs.")
    }

    fun feedback(message: String) { _state.value = _state.value.copy(feedback = message) }

    fun discardResumableSession() {
        sessionStore.clear()
        _state.value = _state.value.copy(hasResumableSession = false)
    }

    private fun persistSession() {
        val session = _state.value.session
        if (session.current == null || session.completed) {
            sessionStore.clear()
            _state.value = _state.value.copy(hasResumableSession = false)
            return
        }
        sessionStore.save(
            SavedLearningSession(
                deckId = _state.value.deck,
                cardIds = session.cards.map { it.id },
                index = session.index,
                answerVisible = session.answerVisible,
                knownIds = session.knownIds,
                reviewIds = session.reviewIds,
                savedAtMillis = sessionStartedAtMillis,
            ),
        )
        _state.value = _state.value.copy(hasResumableSession = true)
    }

    private fun activateCards(activeCards: List<SignCard>) {
        cards = activeCards
        cardsById = activeCards.associateBy(SignCard::id)
    }

    private companion object {
        const val RESUME_WINDOW_MILLIS = 24 * 60 * 60 * 1000L
    }
}
