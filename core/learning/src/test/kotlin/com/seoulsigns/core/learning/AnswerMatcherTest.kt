package com.seoulsigns.core.learning

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerMatcherTest {
    @Test fun englishAnswerIgnoresCaseAndSpacing() {
        assertTrue(AnswerMatcher.matches("  post OFFICE ", "Post office"))
    }

    @Test fun slashSeparatedTranslationsAcceptEitherMeaning() {
        assertTrue(AnswerMatcher.matches("discount", "Sale / discount"))
        assertTrue(AnswerMatcher.matches("SALE", "Sale / discount"))
    }

    @Test fun pharmacyAcceptsCommonEnglishSynonyms() {
        assertTrue(AnswerMatcher.matches("Pharmacy", "Pharmacy"))
        assertTrue(AnswerMatcher.matches("Drugstore", "Pharmacy"))
        assertTrue(AnswerMatcher.matches("drug store", "Pharmacy / Apothecary"))
        assertTrue(AnswerMatcher.matches("chemist", "Pharmacy"))
        assertFalse(AnswerMatcher.matches("chemist", "Hospital"))
    }

    @Test fun commonEnglishSignMeaningsAcceptSynonyms() {
        assertTrue(AnswerMatcher.matches("way out", "Exit"))
        assertTrue(AnswerMatcher.matches("Bathroom", "Restroom"))
        assertTrue(AnswerMatcher.matches("Smoking prohibited", "No smoking"))
        assertTrue(AnswerMatcher.matches("ER", "Emergency room"))
        assertTrue(AnswerMatcher.matches("postal office", "Post office"))
        assertTrue(AnswerMatcher.matches("café", "Cafe"))
    }

    @Test fun japaneseSignMeaningsAcceptLocalizedSynonyms() {
        assertTrue(AnswerMatcher.matches("お手洗い", "トイレ"))
        assertTrue(AnswerMatcher.matches("食事処", "食堂・レストラン"))
        assertTrue(AnswerMatcher.matches("値引き", "割引"))
        assertTrue(AnswerMatcher.matches("乗換", "乗り換え"))
    }

    @Test fun addedGameCardsAcceptCommonEnglishAlternatives() {
        assertTrue(AnswerMatcher.matches("car park", "Parking lot"))
        assertTrue(AnswerMatcher.matches("metro station", "Subway station"))
        assertTrue(AnswerMatcher.matches("money exchange", "Currency exchange"))
        assertTrue(AnswerMatcher.matches("dry cleaning shop", "Laundry / dry cleaner"))
        assertTrue(AnswerMatcher.matches("lift", "Elevator"))
        assertTrue(AnswerMatcher.matches("opening hours", "Business hours"))
        assertTrue(AnswerMatcher.matches("taxi rank", "Taxi stand"))
        assertTrue(AnswerMatcher.matches("payphone", "Public phone"))
        assertTrue(AnswerMatcher.matches("cash machine", "ATM"))
    }

    @Test fun addedGameCardsAcceptCommonJapaneseAlternatives() {
        assertTrue(AnswerMatcher.matches("バス停留所", "バス停"))
        assertTrue(AnswerMatcher.matches("地下鉄の駅", "地下鉄駅"))
        assertTrue(AnswerMatcher.matches("美容院", "美容室"))
        assertTrue(AnswerMatcher.matches("宅配ボックス", "宅配ロッカー"))
        assertTrue(AnswerMatcher.matches("電話ボックス", "公衆電話"))
        assertTrue(AnswerMatcher.matches("ベビールーム", "授乳室"))
        assertFalse(AnswerMatcher.matches("ガソリンスタンド", "銀行"))
    }

    @Test fun japaneseAnswerIgnoresSurroundingPunctuation() {
        assertTrue(AnswerMatcher.matches("『出口』", "出口"))
    }

    @Test fun incorrectAndBlankAnswersAreRejected() {
        assertFalse(AnswerMatcher.matches("entrance", "Exit"))
        assertFalse(AnswerMatcher.matches("   ", "Exit"))
    }
}
