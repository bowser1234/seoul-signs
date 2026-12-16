package com.seoulsigns.app.domain

import com.seoulsigns.core.learning.LearningCard
import com.seoulsigns.core.learning.LearningState

data class SignCard(
    val id: String,
    val korean: String,
    val romanization: String,
    val english: String,
    val japanese: String,
    val contextEnglish: String,
    val contextJapanese: String,
    val gameSignStyle: GameSignStyle? = null,
    val answerPrefixEnglish: String = "",
    val answerPrefixJapanese: String = "",
)

enum class GameSignStyle { STORE, WAYFINDING, SERVICE, NOTICE }

interface Catalog {
    val cards: List<SignCard>
    fun cardsFor(deck: String): List<SignCard>
}

enum class Voice { TYPECAST, GEMINI }
interface VoicePreference {
    fun get(): Voice
    fun set(voice: Voice)
}
interface BookmarkStore {
    fun all(): Set<String>
    fun toggle(cardId: String): Boolean
}
interface AudioPlayer {
    fun play(cardId: String, voice: Voice, onError: (String) -> Unit)
    fun stop()
}

data class SessionSnapshot(val state: LearningState, val deckId: String)

data class SavedLearningSession(
    val deckId: String,
    val cardIds: List<String>,
    val index: Int,
    val answerVisible: Boolean,
    val knownIds: Set<String>,
    val reviewIds: Set<String>,
    val savedAtMillis: Long,
)

interface LearningSessionStore {
    fun load(): SavedLearningSession?
    fun save(session: SavedLearningSession)
    fun clear()
}

interface GameScoreHistoryStore {
    fun all(): List<Int>
    fun add(score: Int)
}

fun List<SignCard>.toLearningCards() = map { LearningCard(it.id) }
