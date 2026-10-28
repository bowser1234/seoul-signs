package com.seoulsigns.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExploreDeckCatalogTest {
    @Test
    fun `shops and stay counts match the cards that learning starts`() {
        assertEquals(12, ExploreDeckCatalog.decks.single { it.id == "Shops" }.cards.size)
        assertEquals(3, ExploreDeckCatalog.decks.single { it.id == "Stay" }.cards.size)
    }

    @Test
    fun `every explore deck resolves to unique catalog cards`() {
        ExploreDeckCatalog.decks.forEach { deck ->
            assertTrue("${deck.id} should not be empty", deck.cards.isNotEmpty())
            assertEquals("${deck.id} should not contain duplicate signs", deck.cardIds.size, deck.cardIds.toSet().size)
            assertTrue("${deck.id} should use known cards", deck.cards.all { it in CardCatalog.cards })
        }
    }
}
