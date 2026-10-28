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
        SignCard("sale", "할인 / 세일", "harin / seil", "Discount / sale", "割引・セール", "This item is available at a lower price.", "商品を通常より安く買えるという案内です。"),
        SignCard("specialprice", "특가", "teukga", "Special price", "特価", "Selected items are offered at a special low price.", "一部の商品を、特別な価格で販売しています。"),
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
        SignCard("parking", "주차장", "juchajang", "Parking lot", "駐車場", "Park your car in this facility.", "車を駐車するときに利用する場所です。"),
        SignCard("busstop", "버스정류장", "beoseu-jeongnyujang", "Bus stop", "バス停", "Wait here to board a local bus.", "ここで路線バスを待ち、乗車します。"),
        SignCard("subwaystation", "지하철역", "jihacheol-yeok", "Subway station", "地下鉄駅", "Enter here to take the subway.", "地下鉄に乗るための駅はこちらです。"),
        SignCard("bank", "은행", "eunhaeng", "Bank", "銀行", "Visit for banking services or cash access.", "預金や送金などの銀行手続きができます。"),
        SignCard("currencyexchange", "환전", "hwanjeon", "Currency exchange", "両替", "Exchange foreign cash for Korean won here.", "外国のお金を韓国ウォンに両替できます。"),
        SignCard("laundry", "세탁소", "setakso", "Laundry / dry cleaner", "クリーニング店", "Leave clothes here for washing or dry cleaning.", "衣類の洗濯やクリーニングを頼めるお店です。"),
        SignCard("hairsalon", "미용실", "miyongsil", "Hair salon", "美容室", "Get a haircut or hairstyle service here.", "カットやヘアセットをしてもらえるお店です。"),
        SignCard("elevator", "엘리베이터", "ellibeiteo", "Elevator", "エレベーター", "Use this to travel between floors.", "階と階の間を移動するときに使います。"),
        SignCard("stairs", "계단", "gyedan", "Stairs", "階段", "Walk up or down between floors here.", "階を上り下りするときに使う段差です。"),
        SignCard("touristinfo", "관광안내소", "gwangwang-annaeso", "Tourist information", "観光案内所", "Ask for maps, directions, and local visitor help here.", "地図や道順、観光について相談できます。"),
        SignCard("businesshours", "영업시간", "yeongeop-sigan", "Business hours", "営業時間", "Check the times when this business is open.", "お店や施設が営業している時間を確認できます。"),
        SignCard("closed", "휴무", "hyumu", "Closed", "休業日", "This business is taking the day off and is not open.", "このお店や施設は休みで、営業していません。"),
        SignCard("streetfood", "포장마차", "pojangmacha", "Street food stall", "屋台", "A casual street stall serving quick food and drinks.", "軽食や飲み物を気軽に楽しめる街の屋台です。"),
        SignCard("parcelocker", "무인택배함", "muin-taekbaeham", "Parcel locker", "宅配ロッカー", "Collect or leave a delivery in this self-service locker.", "荷物の受け取りや預け入れに使う無人ロッカーです。"),
        SignCard("gasstation", "주유소", "juyuso", "Gas station", "ガソリンスタンド", "Refuel a car here.", "車にガソリンを入れる場所です。"),
        SignCard("lostfound", "분실물센터", "bunsil-mul-senteo", "Lost and found", "忘れ物センター", "Ask here about items lost in this facility or on transit.", "施設や交通機関でなくした物を問い合わせる窓口です。"),
        SignCard("taxistand", "택시승강장", "taeksi-seunggangjang", "Taxi stand", "タクシー乗り場", "Wait here to get into a taxi.", "ここでタクシーを待って乗車します。"),
        SignCard("evcharging", "전기차 충전소", "jeongicha-chungjeonso", "EV charging station", "EV充電スポット", "Charge an electric vehicle here.", "電気自動車を充電できる場所です。"),
        SignCard("atm", "현금인출기", "hyeongeum-inchulgi", "ATM", "ATM", "Withdraw cash from this machine.", "この機械で現金を引き出せます。"),
        SignCard("publicphone", "공중전화", "gongjung-jeonhwa", "Public phone", "公衆電話", "Make a phone call using a public telephone.", "誰でも利用できる電話です。"),
        SignCard("nursingroom", "수유실", "suyusil", "Nursing room", "授乳室", "A private room for feeding and caring for a baby.", "授乳や赤ちゃんのお世話に使える個室です。"),
    )

    private val decks = mapOf(
        "Essentials" to listOf("exit", "pharmacy", "open", "restroom", "cafe", "restaurant", "checkin", "transfer", "order", "information"),
        "Transport" to listOf("exit", "transfer", "platform", "entrance", "busstop", "subwaystation", "taxistand"),
        "Restaurants" to listOf("restaurant", "takeout", "menu"),
        "Cafes" to listOf("cafe", "order"),
        "Shops" to listOf("open", "sale", "specialprice", "checkout", "bank", "currencyexchange", "laundry", "hairsalon", "businesshours", "closed", "atm", "gasstation"),
        "Everyday" to listOf("restroom", "information", "postoffice", "nosmoking", "danger", "parking", "stairs", "elevator", "touristinfo", "parcelocker", "lostfound", "publicphone", "nursingroom", "streetfood"),
        "Health" to listOf("hospital", "pharmacy", "emergency", "nursingroom"),
        "Stay" to listOf("checkin", "rooms", "laundry"),
    )
    override fun cardsFor(deck: String) = (decks[deck] ?: decks.getValue("Essentials")).mapNotNull { id -> cards.find { it.id == id } }
}
