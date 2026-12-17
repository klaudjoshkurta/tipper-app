package com.klaudjoshkurta.tipper.core.ui.format

import java.text.NumberFormat
import java.util.Locale

fun formatCurrency(amount: Double, locale: Locale = Locale.US): String {
    return NumberFormat.getCurrencyInstance(locale).format(amount)
}

fun formatTipPercent(percent: Double): String {
    return if (percent % 1.0 == 0.0) {
        "${percent.toInt()}%"
    } else {
        String.format(Locale.US, "%.1f%%", percent)
    }
}
