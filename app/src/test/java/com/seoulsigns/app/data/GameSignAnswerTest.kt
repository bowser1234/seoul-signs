package com.seoulsigns.app.data

import com.seoulsigns.core.learning.AnswerMatcher
import org.junit.Assert.assertTrue
import org.junit.Test

class GameSignAnswerTest {
    @Test
    fun `game sign answers accept their displayed alternatives in both languages`() {
        assertTrue(AnswerMatcher.matches("BOGO", GameSignCatalog.cards.single { it.id == "game-one-plus-one" }.english))
        assertTrue(AnswerMatcher.matches("drugstore", GameSignCatalog.cards.single { it.id == "game-pharmacy" }.english))
        assertTrue(AnswerMatcher.matches("fire exit", GameSignCatalog.cards.single { it.id == "game-emergency-exit" }.english))
        assertTrue(AnswerMatcher.matches("薬局", GameSignCatalog.cards.single { it.id == "game-pharmacy" }.japanese))
    }
}
