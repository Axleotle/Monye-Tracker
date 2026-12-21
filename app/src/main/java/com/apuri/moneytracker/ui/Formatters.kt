package com.apuri.moneytracker.ui

import java.text.NumberFormat
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatCurrency(amount: Double): String {
    return NumberFormat.getCurrencyInstance(Locale.getDefault()).format(amount)
}

fun formatPercent(value: Double): String {
    return String.format(Locale.getDefault(), "%.1f%%", value)
}

fun formatMonth(ym: YearMonth): String {
    return ym.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
}

fun formatShortMonth(ym: YearMonth): String {
    return ym.format(DateTimeFormatter.ofPattern("MMM yy"))
}

fun formatDate(timestamp: Long): String {
    val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
    return date.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
}
