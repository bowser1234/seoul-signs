package com.seoulsigns.app

import androidx.lifecycle.ViewModel
import com.seoulsigns.app.domain.Catalog
import com.seoulsigns.app.domain.AudioPlayer
import com.seoulsigns.app.domain.BookmarkStore
import com.seoulsigns.app.domain.SignCard
import com.seoulsigns.app.domain.Voice
import com.seoulsigns.app.domain.VoicePreference
import com.seoulsigns.app.domain.toLearningCards
import com.seoulsigns.core.learning.LearningAction
import com.seoulsigns.core.learning.LearningReducer
import com.seoulsigns.core.learning.LearningState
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
) {
    val current: SignCard? = null
}

@HiltViewModel
class LearningViewModel @Inject constructor(
    private val catalog: Catalog,
    private val voicePreference: VoicePreference,
    private val audioPlayer: AudioPlayer,
    private val bookmarkStore: BookmarkStore,
) : ViewModel() {
    private val _state = MutableStateFlow(LearningUiState(voice = voicePreference.get(), bookmarks = bookmarkStore.all()))
    val state: StateFlow<LearningUiState> = _state.asStateFlow()
    private var cards = catalog.cards
    private var previousState: LearningState? = null

    init { startDeck("Essentials") }

    fun card(id: String): SignCard? = catalog.cards.find { it.id == id }
    fun allCards(): List<SignCard> = catalog.cards

    fun startDeck(deck: String) {
        previousState = null
        cards = catalog.cardsFor(deck)
        _state.value = _state.value.copy(deck = deck, session = LearningState(cards.toLearningCards()), feedback = null)
    }

    fun startCard(cardId: String) {
        val card = catalog.cards.find { it.id == cardId } ?: return
        previousState = null
        cards = listOf(card)
        _state.value = _state.value.copy(deck = card.korean, session = LearningState(cards.toLearningCards()), feedback = null)
    }

    fun startSavedCards() {
        previousState = null
        cards = catalog.cards.filter { it.id in bookmarkStore.all() }
        _state.value = _state.value.copy(deck = "Saved signs", session = LearningState(cards.toLearningCards()), feedback = null)
    }

    fun act(action: LearningAction) {
        val old = _state.value.session
        val next = LearningReducer.reduce(old, action)
        if (next != old && next.index > old.index) previousState = old
        _state.value = _state.value.copy(session = next, feedback = null)
    }

    fun undo() {
        previousState?.let { previous ->
            _state.value = _state.value.copy(session = previous, feedback = null)
            previousState = null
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
}
