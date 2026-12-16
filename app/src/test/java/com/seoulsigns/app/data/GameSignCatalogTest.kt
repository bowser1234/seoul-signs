package com.seoulsigns.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotEquals
import org.junit.Test
import com.seoulsigns.app.domain.toLearningCards
import com.seoulsigns.core.learning.SignGameFactory
import com.seoulsigns.core.learning.AnswerMatcher
import kotlin.random.Random

class GameSignCatalogTest {
    @Test
    fun `game prompts are real single words with no duplicate text`() {
        val cards = GameSignCatalog.cards
        val gameIds = cards.map { it.id }
        val prompts = cards.map { it.korean }

            assertTrue("Expected a varied catalog of everyday sign prompts", cards.size >= 200)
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

    @Test
    fun `standalone game sign accepts its localized meaning`() {
        val pharmacy = GameSignCatalog.cards.first { it.id == "game-pharmacy" }

        assertTrue(AnswerMatcher.matches("Pharmacy", pharmacy.english))
        assertTrue(AnswerMatcher.matches("Drugstore", pharmacy.english))
        assertEquals("약국", pharmacy.korean)
    }

    @Test
    fun `game signs use standalone everyday text without geographic prefixes`() {
        val cards = GameSignCatalog.cards

        assertTrue(cards.any { it.korean == "약국" })
        assertTrue(cards.any { it.korean == "버스정류장" })
        assertTrue(cards.none { it.korean.startsWith("대관령") || it.korean.startsWith("여수") })
        assertTrue(cards.none { it.id.contains("tongyeong") || it.id.contains("daegwallyeong") })
    }
}
