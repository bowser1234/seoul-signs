package com.seoulsigns.app.data

import com.seoulsigns.app.domain.SignCard

data class ExploreDeck(
    val id: String,
    val titleEn: String,
    val titleJa: String,
    val descriptionEn: String,
    val descriptionJa: String,
) {
    val cards: List<SignCard> get() = CardCatalog.cardsFor(id)
    val cardIds: List<String> get() = cards.map(SignCard::id)
    val photoId: String get() = cardIds.firstOrNull() ?: "exit"
}

object ExploreDeckCatalog {
    val decks = listOf(
        ExploreDeck("Essentials", "First signs in Korea", "韓国でまず覚えたい看板", "Useful words you’ll notice everywhere.", "街のあちこちで見かける便利な言葉。"),
        ExploreDeck("Transport", "Transport", "交通", "Find exits, platforms, bus stops, and taxis.", "出口・ホーム・バス停・タクシーの案内。"),
        ExploreDeck("Restaurants", "Restaurants", "レストラン", "Read menus and dining signs.", "メニューや食事の案内。"),
        ExploreDeck("Cafes", "Cafes", "カフェ", "Order a drink and take a break.", "注文やカフェで使う言葉。"),
        ExploreDeck("Shops", "Shops", "お店", "Find shopping, money, laundry, and opening-hour signs.", "買い物・両替・洗濯・営業時間の案内。"),
        ExploreDeck("Everyday", "Everyday signs", "街で見かける案内", "Find facilities, deliveries, and visitor help.", "施設・荷物・観光案内など。"),
        ExploreDeck("Health", "Health & safety", "健康・安全", "Find a pharmacy, hospital, or family room.", "薬局・病院・授乳室を探すときに。"),
        ExploreDeck("Stay", "Accommodation", "宿泊", "Check in, find your room, and handle laundry.", "チェックイン・客室・洗濯の案内。"),
    )
}
