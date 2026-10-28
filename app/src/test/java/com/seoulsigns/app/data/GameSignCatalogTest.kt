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

        assertTrue("Expected a large catalog of realistic sign prompts", cards.size >= 10_000)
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
    fun `location-prefixed game sign still accepts its core localized meaning`() {
        val pharmacy = GameSignCatalog.cards.first { it.id == "game-tongyeong-dara-pharmacy" }

        assertTrue(AnswerMatcher.matches("Pharmacy", pharmacy.english))
        assertTrue(AnswerMatcher.matches("Drugstore", pharmacy.english))
        assertTrue(pharmacy.contextEnglish.contains("Dara Park"))
    }

    @Test
    fun `game cards keep geographic names and omit commercial brand locations`() {
        val cards = GameSignCatalog.cards
        val brandedPrefixes = listOf("코엑스", "알펜시아", "에버랜드", "성심당", "레고랜드", "쁘띠프랑스", "서피비치", "스페이스워크")

        assertTrue(cards.any { it.korean.startsWith("대관령") })
        assertTrue(cards.none { card -> brandedPrefixes.any(card.korean::startsWith) })
    }
}
