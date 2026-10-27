package com.seoulsigns.app.data

import com.seoulsigns.app.domain.Catalog
import com.seoulsigns.app.domain.SignCard

object CardCatalog : Catalog {
    override val cards = listOf(
        SignCard("exit", "출구", "chulgu", "Exit", "出口", "Follow this sign to leave a station or building.", "駅や建物の外へ出るときに向かう出口です。"),
        SignCard("transfer", "환승", "hwanseung", "Transfer", "乗り換え", "Change to another subway line or bus.", "別の地下鉄路線やバスに乗り換えます。"),
        SignCard("platform", "승강장", "seunggangjang", "Platform", "ホーム", "The area where you board a train.", "電車に乗る場所です。"),
        SignCard("entrance", "입구", "ipgu", "Entrance", "入口", "The way into a station or building.", "駅や建物に入るところです。"),
        SignCard("restaurant", "식당", "sikdang", "Restaurant", "食堂・レストラン", "A place to sit down and eat.", "席に座って食事をするお店です。"),
        SignCard("takeout", "포장", "pojang", "Takeout", "持ち帰り", "Ask for food to take away.", "料理を持ち帰りたいときに使う言葉です。"),
        SignCard("menu", "메뉴", "menyu", "Menu", "メニュー", "Look here to see what food is offered.", "料理や飲み物の品ぞろえを確認できます。"),
        SignCard("cafe", "카페", "kape", "Cafe", "カフェ", "A place for coffee, tea, and a short break.", "コーヒーやお茶を楽しみ、ひと休みするお店です。"),
        SignCard("order", "주문", "jumun", "Order", "注文", "You may see this where you place an order.", "料理や商品を頼むときに見る言葉です。"),
        SignCard("open", "영업중", "yeongeopjung", "Open", "営業中", "This shop is open for business now.", "このお店は今営業しています。"),
        SignCard("sale", "할인", "harin", "Discount", "割引", "This item is available at a lower price.", "商品を通常より安く買えるという案内です。"),
        SignCard("checkout", "계산", "gyesan", "Checkout", "お会計", "Pay for your items here.", "商品や食事の代金を支払います。"),
        SignCard("restroom", "화장실", "hwajangsil", "Restroom", "トイレ", "Follow this sign to find a toilet.", "トイレを探すときに見る案内です。"),
        SignCard("information", "안내", "annae", "Information", "案内", "Look here for directions or help.", "道順や施設について案内してくれる場所です。"),
        SignCard("postoffice", "우체국", "ucheguk", "Post office", "郵便局", "Look for this sign to mail a letter or parcel.", "手紙や荷物を送るときに利用する場所です。"),
        SignCard("nosmoking", "금연", "geumyeon", "No smoking", "禁煙", "Smoking is not allowed in this area.", "この場所ではタバコを吸えません。"),
        SignCard("danger", "위험", "wiheom", "Danger", "危険", "Stay alert and do not enter without permission.", "危ない場所です。許可なく入らないでください。"),
        SignCard("pharmacy", "약국", "yakguk", "Pharmacy", "薬局", "Buy medicine and speak with a pharmacist here.", "薬を買ったり、薬剤師に相談したりできます。"),
        SignCard("hospital", "병원", "byeongwon", "Hospital", "病院", "A place to see a doctor or receive medical care.", "診察や治療を受ける医療機関です。"),
        SignCard("emergency", "응급실", "eunggeupsil", "Emergency room", "救急外来", "Go here for urgent medical treatment.", "急いで診察や治療を受ける必要があるときの窓口です。"),
        SignCard("checkin", "체크인", "chekeuin", "Check-in", "チェックイン", "Register when you arrive at your hotel.", "ホテルに到着したら、ここで宿泊手続きをします。"),
        SignCard("rooms", "객실", "gaeksil", "Guest rooms", "客室", "Follow this sign to find hotel rooms.", "ホテルの宿泊用の部屋はこちらです。"),
    )

    private val decks = mapOf(
        "Essentials" to listOf("exit", "pharmacy", "open", "restroom", "cafe", "restaurant", "checkin", "transfer", "order", "information"),
        "Transport" to listOf("exit", "transfer", "platform", "entrance"),
        "Restaurants" to listOf("restaurant", "takeout", "menu"),
        "Cafes" to listOf("cafe", "order"),
        "Shops" to listOf("open", "sale", "checkout"),
        "Everyday" to listOf("restroom", "information", "postoffice", "nosmoking", "danger"),
        "Health" to listOf("hospital", "pharmacy", "emergency"),
        "Stay" to listOf("checkin", "rooms"),
    )
    override fun cardsFor(deck: String) = (decks[deck] ?: decks.getValue("Essentials")).mapNotNull { id -> cards.find { it.id == id } }
}
