package com.seoulsigns.core.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningReducerTest {
    private fun state() = LearningState(listOf(LearningCard("exit"), LearningCard("hospital")))

    @Test fun firstLeftSwipeRevealsAnswerWithoutAdvancing() {
        val next = LearningReducer.reduce(state(), LearningAction.SwipeLeft)
        assertTrue(next.answerVisible)
        assertEquals(0, next.index)
        assertTrue(next.reviewIds.isEmpty())
    }

    @Test fun secondLeftSwipeRecordsReviewAndAdvances() {
        val revealed = LearningReducer.reduce(state(), LearningAction.SwipeLeft)
        val next = LearningReducer.reduce(revealed, LearningAction.SwipeLeft)
        assertEquals(1, next.index)
        assertEquals(setOf("exit"), next.reviewIds)
        assertFalse(next.answerVisible)
    }

    @Test fun rightSwipeRecordsKnownWithoutRevealing() {
        val next = LearningReducer.reduce(state(), LearningAction.SwipeRight)
        assertEquals(setOf("exit"), next.knownIds)
        assertFalse(next.answerVisible)
        assertEquals(1, next.index)
    }

    @Test fun answerCanBeClosedWithoutEvaluation() {
        val revealed = LearningReducer.reduce(state(), LearningAction.RevealAnswer)
        val closed = LearningReducer.reduce(revealed, LearningAction.CloseAnswer)
        assertFalse(closed.answerVisible)
        assertEquals(0, closed.index)
        assertTrue(closed.knownIds.isEmpty() && closed.reviewIds.isEmpty())
    }

    @Test fun lastEvaluationCompletesAndFurtherActionsAreNoOp() {
        val finalCard = state().copy(index = 1)
        val completed = LearningReducer.reduce(finalCard, LearningAction.SwipeRight)
        assertTrue(completed.completed)
        assertNull(completed.current)
        assertEquals(completed, LearningReducer.reduce(completed, LearningAction.SwipeLeft))
    }
}
