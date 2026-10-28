package com.seoulsigns.core.learning

import java.util.Locale
import java.text.Normalizer

/** Matches a typed meaning against a localized answer, its variants, and curated synonyms. */
object AnswerMatcher {
    private val synonymsByCanonicalAnswer = mapOf(
        // English cards
        "exit" to setOf("way out"),
        "transfer" to setOf("change lines", "line change"),
        "platform" to setOf("train platform", "railway platform"),
        "entrance" to setOf("entry", "way in"),
        "restaurant" to setOf("eatery", "dining place", "dining establishment"),
        "takeout" to setOf("takeaway", "to go", "carryout", "takeout food"),
        "menu" to setOf("food menu", "menu list"),
        "cafe" to setOf("coffee shop", "coffeehouse", "coffee house"),
        "order" to setOf("ordering", "place an order"),
        "open" to setOf("open now", "currently open", "now open"),
        "discount" to setOf("sale", "on sale", "price reduction", "markdown"),
        "sale" to setOf("sales event", "bargain sale", "sale event"),
        "specialprice" to setOf("special offer", "discounted price", "bargain price"),
        "checkout" to setOf("payment", "pay here"),
        "restroom" to setOf("bathroom", "toilet", "washroom", "wc", "loo"),
        "information" to setOf("info", "information desk", "help desk"),
        "postoffice" to setOf("postal office", "mail office"),
        "nosmoking" to setOf("smoking prohibited", "smoking forbidden", "no smoking allowed"),
        "danger" to setOf("hazard", "dangerous area"),
        "pharmacy" to setOf("drugstore", "chemist", "apothecary"),
        "hospital" to setOf("medical center", "medical centre", "clinic"),
        "emergencyroom" to setOf("er", "emergency department", "a&e", "casualty"),
        "checkin" to setOf("hotel check-in", "hotel registration"),
        "guestrooms" to setOf("guest room", "hotel rooms", "hotel room", "rooms"),
        "parkinglot" to setOf("parking", "car park", "parking garage"),
        "busstop" to setOf("bus shelter"),
        "subwaystation" to setOf("metro station", "underground station", "subway stop"),
        "bank" to setOf("bank branch"),
        "currencyexchange" to setOf("money exchange", "foreign exchange", "currency conversion"),
        "laundry" to setOf("laundromat", "laundrette", "laundry shop"),
        "drycleaner" to setOf("dry cleaner", "dry cleaning shop"),
        "hairsalon" to setOf("hairdresser", "hairdressing salon"),
        "elevator" to setOf("lift"),
        "stairs" to setOf("staircase", "stairway"),
        "touristinformation" to setOf("tourist info", "tourist information center", "visitor information center", "visitor center"),
        "businesshours" to setOf("opening hours", "operating hours", "shop hours"),
        "closed" to setOf("not open", "shop closed", "day off"),
        "streetfoodstall" to setOf("food stall", "street food stand"),
        "parcelocker" to setOf("package locker", "delivery locker", "parcel box"),
        "gasstation" to setOf("petrol station", "filling station", "service station"),
        "lostandfound" to setOf("lost property", "lost property office", "lost and found office"),
        "taxistand" to setOf("taxi rank", "taxi bay"),
        "evchargingstation" to setOf("electric vehicle charging station", "ev charger", "charging station"),
        "atm" to setOf("cash machine", "cashpoint", "cash dispenser", "現金自動預払機", "現金引き出し機", "現金引出し機"),
        "publicphone" to setOf("payphone", "pay phone", "telephone booth", "phone booth"),
        "nursingroom" to setOf("lactation room", "baby care room", "mother and baby room"),

        // Japanese cards. Keep these localized so learners answer in their selected language.
        "出口" to setOf("でぐち"),
        "乗り換え" to setOf("乗換", "乗り継ぎ", "乗継"),
        "ホーム" to setOf("プラットホーム", "乗り場"),
        "入口" to setOf("入り口", "いりぐち"),
        "食堂" to setOf("飲食店", "食事処"),
        "レストラン" to setOf("飲食店", "食事処"),
        "持ち帰り" to setOf("テイクアウト", "お持ち帰り"),
        "メニュー" to setOf("品書き", "お品書き"),
        "カフェ" to setOf("喫茶店", "コーヒーショップ"),
        "注文" to setOf("オーダー", "オーダ"),
        "営業中" to setOf("開店中", "営業しています"),
        "割引" to setOf("値引き", "セール", "割引き"),
        "セール" to setOf("バーゲン", "売り出し"),
        "特価" to setOf("特別価格", "お買い得価格"),
        "お会計" to setOf("会計", "お支払い"),
        "トイレ" to setOf("お手洗い", "化粧室"),
        "案内" to setOf("案内所", "インフォメーション"),
        "郵便局" to setOf("ゆうびんきょく"),
        "禁煙" to setOf("喫煙禁止", "タバコ禁止", "たばこ禁止"),
        "危険" to setOf("危ない", "きけん"),
        "薬局" to setOf("ドラッグストア", "薬店", "くすりや"),
        "病院" to setOf("医院", "診療所", "医療機関"),
        "救急外来" to setOf("救急科", "救急部"),
        "チェックイン" to setOf("宿泊手続き", "宿泊の受付"),
        "客室" to setOf("お部屋", "宿泊室", "ホテルの部屋"),
        "駐車場" to setOf("パーキング", "駐車スペース"),
        "バス停" to setOf("バス停留所"),
        "地下鉄駅" to setOf("地下鉄の駅", "地下鉄"),
        "銀行" to setOf("銀行支店"),
        "両替" to setOf("両替所", "外貨両替", "外貨両替所"),
        "クリーニング店" to setOf("洗濯屋", "クリーニング屋", "コインランドリー"),
        "美容室" to setOf("美容院", "ヘアサロン"),
        "エレベーター" to setOf("昇降機"),
        "階段" to setOf("階段の入口"),
        "観光案内所" to setOf("観光情報センター", "観光案内", "観光インフォメーション"),
        "営業時間" to setOf("営業時刻", "営業時間案内"),
        "休業日" to setOf("定休日", "休み", "お休み"),
        "屋台" to setOf("屋台料理", "露店"),
        "宅配ロッカー" to setOf("宅配ボックス", "荷物受取ロッカー"),
        "ガソリンスタンド" to setOf("給油所", "ガソリン給油所"),
        "忘れ物センター" to setOf("遺失物センター", "遺失物取扱所", "忘れ物窓口"),
        "タクシー乗り場" to setOf("タクシー待ち場"),
        "ev充電スポット" to setOf("電気自動車充電所", "充電ステーション", "ev充電所"),
        "公衆電話" to setOf("電話ボックス", "公衆電話機"),
        "授乳室" to setOf("ベビールーム", "赤ちゃん休憩室", "授乳スペース"),
    )
    private val normalizedSynonymsByCanonicalAnswer = synonymsByCanonicalAnswer.entries
        .groupBy({ normalize(it.key) }, { it.value })
        .mapValues { (_, synonymSets) -> synonymSets.flatten().toSet() }

    fun matches(input: String, expectedAnswer: String): Boolean {
        val normalizedInput = normalize(input)
        if (normalizedInput.isEmpty()) return false

        val canonicalAnswers = expectedAnswer.split(Regex("[/／,、・|]"))
            .map(::normalize)
            .filter(String::isNotEmpty)
        val acceptedAnswers = buildSet {
            canonicalAnswers.forEach { canonical ->
                add(canonical)
                normalizedSynonymsByCanonicalAnswer[canonical]
                    .orEmpty()
                    .map(::normalize)
                    .forEach(::add)
            }
        }
        return normalizedInput in acceptedAnswers
    }

    private fun normalize(value: String): String {
        val decomposed = Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        val result = StringBuilder(decomposed.length)
        var previousBase: Char? = null
        decomposed.forEach { char ->
            val isCombiningMark = Character.getType(char) == Character.NON_SPACING_MARK.toInt()
            if (isCombiningMark) {
                // Strip Latin accents (café -> cafe), but keep Japanese dakuten/handakuten
                // so distinct kana remain distinct and localized synonym keys still match.
                if (previousBase?.let { Character.UnicodeScript.of(it.code) != Character.UnicodeScript.LATIN } == true) {
                    result.append(char)
                }
            } else {
                if (char.isLetterOrDigit()) result.append(char)
                previousBase = char
            }
        }
        return result.toString()
    }
}
