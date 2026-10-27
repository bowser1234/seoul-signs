package com.seoulsigns.core.learning

data class LearningCard(val id: String)

enum class CardEvaluation { KNOWN, REVIEW }

data class LearningState(
    val cards: List<LearningCard>,
    val index: Int = 0,
    val answerVisible: Boolean = false,
    val completed: Boolean = false,
    val knownIds: Set<String> = emptySet(),
    val reviewIds: Set<String> = emptySet(),
) {
    val current: LearningCard? get() = cards.getOrNull(index)
    val next: LearningCard? get() = cards.getOrNull(index + 1)
}

sealed interface LearningAction {
    data object SwipeLeft : LearningAction
    data object SwipeRight : LearningAction
    data object RevealAnswer : LearningAction
    data object CloseAnswer : LearningAction
}

/** Pure reducer: a first left gesture reveals; a second left gesture records REVIEW. */
object LearningReducer {
    fun reduce(state: LearningState, action: LearningAction): LearningState {
        if (state.completed || state.current == null) return state
        return when (action) {
            LearningAction.RevealAnswer -> state.copy(answerVisible = true)
            LearningAction.CloseAnswer -> state.copy(answerVisible = false)
            LearningAction.SwipeLeft -> if (!state.answerVisible) {
                state.copy(answerVisible = true)
            } else {
                state.evaluate(CardEvaluation.REVIEW)
            }
            LearningAction.SwipeRight -> state.evaluate(CardEvaluation.KNOWN)
        }
    }

    private fun LearningState.evaluate(evaluation: CardEvaluation): LearningState {
        val id = current?.id ?: return this
        val nextIndex = index + 1
        return copy(
            index = nextIndex,
            answerVisible = false,
            completed = nextIndex >= cards.size,
            knownIds = if (evaluation == CardEvaluation.KNOWN) knownIds + id else knownIds,
            reviewIds = if (evaluation == CardEvaluation.REVIEW) reviewIds + id else reviewIds,
        )
    }
}
