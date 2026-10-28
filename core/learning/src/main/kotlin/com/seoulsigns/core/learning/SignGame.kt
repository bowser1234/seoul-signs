package com.seoulsigns.core.learning

import kotlin.random.Random

enum class GameStatus { PLAYING, GAME_OVER, CLEARED }

data class SignGameState(
    val cards: List<LearningCard>,
    val index: Int = 0,
    val mistakes: Int = 0,
    val correctAnswers: Int = 0,
    val score: Int = 0,
    val answerVisible: Boolean = false,
    val hintedCardIds: Set<String> = emptySet(),
    val wrongAnswerPending: Boolean = false,
    val status: GameStatus = if (cards.isEmpty()) GameStatus.CLEARED else GameStatus.PLAYING,
) {
    val current: LearningCard? get() = if (status == GameStatus.PLAYING) cards.getOrNull(index) else null
    val next: LearningCard? get() = if (status == GameStatus.PLAYING) cards.getOrNull(index + 1) else null
}

sealed interface GameAction {
    data object RevealAnswer : GameAction
    data object CloseAnswer : GameAction
    data object CorrectAnswer : GameAction
    data object WrongAnswer : GameAction
    data object MarkUnknown : GameAction
    data object ContinueAfterWrong : GameAction
}

object SignGameFactory {
    /** Builds one shuffled run with each card ID appearing at most once. */
    fun create(cards: List<LearningCard>, random: Random = Random.Default): SignGameState {
        val uniqueCards = cards.distinctBy(LearningCard::id).shuffled(random)
        return SignGameState(cards = uniqueCards)
    }
}

object SignGameReducer {
    const val MAX_MISTAKES = 3

    fun reduce(state: SignGameState, action: GameAction): SignGameState {
        if (state.status != GameStatus.PLAYING || state.current == null) return state
        return when (action) {
            GameAction.RevealAnswer -> {
                val cardId = state.current!!.id
                if (cardId in state.hintedCardIds) state.copy(answerVisible = true)
                else state.copy(answerVisible = true, score = state.score + 1, hintedCardIds = state.hintedCardIds + cardId)
            }
            GameAction.CloseAnswer -> state.copy(answerVisible = false)
            GameAction.CorrectAnswer -> state.advance(score = state.score + 5, correctAnswers = state.correctAnswers + 1)
            GameAction.WrongAnswer -> state.registerWrong(showAnswer = true)
            GameAction.MarkUnknown -> state.registerWrong(showAnswer = false)
            GameAction.ContinueAfterWrong -> if (state.wrongAnswerPending) state.advance() else state
        }
    }

    private fun SignGameState.registerWrong(showAnswer: Boolean): SignGameState {
        val newMistakes = mistakes + 1
        if (newMistakes >= MAX_MISTAKES) {
            return copy(mistakes = newMistakes, answerVisible = false, wrongAnswerPending = false, status = GameStatus.GAME_OVER)
        }
        val updated = copy(
            mistakes = newMistakes,
            answerVisible = showAnswer,
            wrongAnswerPending = showAnswer,
        )
        return if (showAnswer) updated else updated.advance()
    }

    private fun SignGameState.advance(score: Int = this.score, correctAnswers: Int = this.correctAnswers): SignGameState {
        val nextIndex = index + 1
        return copy(
            index = nextIndex,
            score = score,
            correctAnswers = correctAnswers,
            answerVisible = false,
            wrongAnswerPending = false,
            status = if (nextIndex >= cards.size) GameStatus.CLEARED else GameStatus.PLAYING,
        )
    }
}
