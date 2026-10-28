package com.seoulsigns.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotEquals
import org.junit.Test
import com.seoulsigns.app.domain.toLearningCards
import com.seoulsigns.core.learning.SignGameFactory
import kotlin.random.Random

class GameSignCatalogTest {
    @Test
    fun `game prompts are real single words with no duplicate text`() {
        val cards = GameSignCatalog.cards
        val gameIds = cards.map { it.id }
        val prompts = cards.map { it.korean }

        assertEquals("Only standalone sign prompts should be included", 201, cards.size)
        assertEquals(gameIds.size, gameIds.toSet().size)
        assertEquals(prompts.size, prompts.toSet().size)
        assertTrue(prompts.all { it.isNotBlank() && it.none(Char::isWhitespace) })
        assertTrue(gameIds.all { it.startsWith("game-") })
        assertTrue(gameIds.intersect(CardCatalog.cards.map { it.id }.toSet()).isEmpty())
        assertTrue(cards.all { it.gameSignStyle != null })
        assertTrue(cards.all { it.korean.isNotBlank() && it.english.isNotBlank() && it.japanese.isNotBlank() })
        assertTrue(cards.any { it.korean == "약국" })
        assertTrue(cards.any { it.korean == "금연" })
    }

    @Test
    fun `a run randomizes unique single-word prompts without repeats`() {
        val deck = GameSignCatalog.cards.toLearningCards()
        val firstRun = SignGameFactory.create(deck, Random(12))
        val secondRun = SignGameFactory.create(deck, Random(99))
        val runIds = firstRun.cards.map { it.id }

        assertEquals(GameSignCatalog.cards.size, runIds.size)
        assertEquals(runIds.size, runIds.toSet().size)
        assertNotEquals(runIds, secondRun.cards.map { it.id })
    }

}
