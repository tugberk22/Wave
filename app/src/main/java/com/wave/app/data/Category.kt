package com.wave.app.data

enum class Category(val label: String) {
    RENT("Kira"),
    ELECTRICITY("Elektrik"),
    NATURAL_GAS("Doğalgaz"),
    WATER("Su"),
    INTERNET("İnternet"),
    MARKET("Market"),
    SUBSCRIPTION("Abonelik"),
    TRANSPORT("Ulaşım"),
    FOOD("Yemek"),
    HEALTH("Sağlık"),
    CLOTHING("Giyim"),
    FUN("Eğlence"),
    OTHER("Diğer");

    companion object {
        fun fromName(name: String): Category = entries.firstOrNull { it.name == name } ?: OTHER

        val quickEntryOrder = listOf(
            MARKET, FOOD, TRANSPORT, ELECTRICITY, NATURAL_GAS, WATER,
            INTERNET, RENT, SUBSCRIPTION, HEALTH, CLOTHING, FUN, OTHER
        )
    }
}

enum class GoalIcon(val label: String) {
    CAR("Araba"),
    HOUSE("Ev"),
    PHONE("Telefon"),
    COMPUTER("Bilgisayar"),
    TRAVEL("Tatil"),
    EDUCATION("Eğitim"),
    OTHER("Diğer");

    companion object {
        fun fromName(name: String): GoalIcon = entries.firstOrNull { it.name == name } ?: OTHER
    }
}
