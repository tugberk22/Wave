package com.wave.app.data

enum class CategoryGroup(val label: String) {
    FIXED("Sabit Giderler"),
    BILLS("Faturalar ve Market"),
    SUBSCRIPTIONS("Abonelikler"),
    OTHER("Diğer Harcamalar")
}

enum class Category(val label: String, val group: CategoryGroup) {
    RENT("Kira", CategoryGroup.FIXED),
    ELECTRICITY("Elektrik", CategoryGroup.BILLS),
    NATURAL_GAS("Doğalgaz", CategoryGroup.BILLS),
    WATER("Su", CategoryGroup.BILLS),
    INTERNET("İnternet", CategoryGroup.BILLS),
    MARKET("Market", CategoryGroup.BILLS),
    SUBSCRIPTION("Abonelik", CategoryGroup.SUBSCRIPTIONS),
    TRANSPORT("Ulaşım", CategoryGroup.OTHER),
    FOOD("Yemek", CategoryGroup.OTHER),
    HEALTH("Sağlık", CategoryGroup.OTHER),
    CLOTHING("Giyim", CategoryGroup.OTHER),
    FUN("Eğlence", CategoryGroup.OTHER),
    OTHER("Diğer", CategoryGroup.OTHER);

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
