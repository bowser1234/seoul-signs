package com.seoulsigns.core.learning

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SignGameTest {
    @Test fun newRunShufflesCardsAndRemovesDuplicateIds() {
        val input = listOf(LearningCard("a"), LearningCard("b"), LearningCard("a"), LearningCard("c"))

        val game = SignGameFactory.create(input, Random(41))

        assertEquals(3, game.cards.size)
        assertEquals(3, game.cards.map(LearningCard::id).distinct().size)
        assertEquals(setOf("a", "b", "c"), game.cards.map(LearningCard::id).toSet())
    }

    @Test fun correctAnswerAddsScoreAndAdvancesWithoutMistake() {
        val state = gameWithThreeCards()

        val next = SignGameReducer.reduce(state, GameAction.CorrectAnswer)

        assertEquals(5, next.score)
        assertEquals(1, next.correctAnswers)
        assertEquals(1, next.index)
        assertEquals(0, next.mistakes)
        assertFalse(next.answerVisible)
    }

    @Test fun hintAddsOnePointOnlyOnceForTheSameCard() {
        val revealed = SignGameReducer.reduce(gameWithThreeCards(), GameAction.RevealAnswer)
        val closed = SignGameReducer.reduce(revealed, GameAction.CloseAnswer)
        val revealedAgain = SignGameReducer.reduce(closed, GameAction.RevealAnswer)

        assertEquals(1, revealed.score)
        assertEquals(1, revealedAgain.score)
    }

    @Test fun wrongAnswerShowsCorrectionAndContinueDoesNotCountTwice() {
        val state = gameWithThreeCards()
        val wrong = SignGameReducer.reduce(state, GameAction.WrongAnswer)

        assertEquals(1, wrong.mistakes)
        assertTrue(wrong.answerVisible)
        assertTrue(wrong.wrongAnswerPending)

        val next = SignGameReducer.reduce(wrong, GameAction.ContinueAfterWrong)
        assertEquals(1, next.mistakes)
        assertEquals(1, next.index)
        assertFalse(next.answerVisible)
    }

    @Test fun thirdMistakeEndsGameAndHidesCurrentCard() {
        var state = gameWithThreeCards()
        repeat(2) {
            state = SignGameReducer.reduce(state, GameAction.WrongAnswer)
            state = SignGameReducer.reduce(state, GameAction.ContinueAfterWrong)
        }

        val gameOver = SignGameReducer.reduce(state, GameAction.WrongAnswer)

        assertEquals(3, gameOver.mistakes)
        assertEquals(GameStatus.GAME_OVER, gameOver.status)
        assertNull(gameOver.current)
    }

    @Test fun unknownAnswerCountsAsMistakeAndMovesToNextCard() {
        val next = SignGameReducer.reduce(gameWithThreeCards(), GameAction.MarkUnknown)

        assertEquals(1, next.mistakes)
        assertEquals(1, next.index)
        assertFalse(next.answerVisible)
    }

    private fun gameWithThreeCards() = SignGameFactory.create(
        listOf(LearningCard("a"), LearningCard("b"), LearningCard("c")),
        Random(1),
    )
}
