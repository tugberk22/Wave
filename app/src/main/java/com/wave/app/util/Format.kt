package com.wave.app.util

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wave.app.data.AppCurrency
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import kotlin.math.abs

private val turkishLocale = Locale("tr", "TR")

private val moneyFormat = NumberFormat.getNumberInstance(turkishLocale).apply {
    minimumFractionDigits = 0
    maximumFractionDigits = 2
}

object MoneySettings {
    var currency by mutableStateOf(AppCurrency.TRY)
}

private val monthNames = listOf(
    "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
    "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
)

private val shortDayNames = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")

fun formatNumber(amount: Double): String = moneyFormat.format(amount)

fun formatMoney(amount: Double): String = "${formatNumber(amount)} ${MoneySettings.currency.symbol}"

fun formatSignedMoney(amount: Double): String {
    val sign = if (amount >= 0) "+" else "-"
    return "$sign${formatNumber(abs(amount))} ${MoneySettings.currency.symbol}"
}

fun monthName(month: Int): String = monthNames[month - 1]

fun shortMonthName(month: Int): String = monthNames[month - 1].take(3)

fun YearMonth.displayName(): String = "${monthName(monthValue)} $year"

fun DayOfWeek.shortName(): String = shortDayNames[value - 1]

fun LocalDate.displayName(): String = "$dayOfMonth ${monthName(monthValue)} $year"

fun parseAmount(text: String): Double? {
    val cleaned = text.trim().replace(" ", "").replace("₺", "")
    if (cleaned.isEmpty()) return null
    val normalized = if (cleaned.contains(',')) cleaned.replace(".", "").replace(',', '.') else cleaned
    return normalized.toDoubleOrNull()?.takeIf { it > 0 }
}

fun Double.toInputText(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString().replace('.', ',')
