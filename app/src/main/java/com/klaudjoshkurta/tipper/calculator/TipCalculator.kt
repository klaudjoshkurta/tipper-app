package com.klaudjoshkurta.tipper.calculator

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

val PresetTipPercentages: List<Int> = listOf(10, 15, 18, 20, 25)
const val DefaultTipPercent: Int = 15
const val MinSplitCount: Int = 1
const val MaxSplitCount: Int = 99

@Immutable
data class TipCalculatorState(
    val billInput: String = "",
    val selectedPresetPercent: Int = DefaultTipPercent,
    val isCustomTipSelected: Boolean = false,
    val customTipInput: String = "",
    val splitCount: Int = MinSplitCount,
    val roundUpTip: Boolean = false
) {
    val activeTipPercent: Double
        get() = if (isCustomTipSelected) {
            customTipInput.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
        } else {
            selectedPresetPercent.toDouble()
        }

    val calculation: TipCalculationResult
        get() = calculateTip(
            billAmount = billInput.toDoubleOrNull() ?: 0.0,
            tipPercent = activeTipPercent,
            splitCount = splitCount,
            roundUpTip = roundUpTip
        )

    val canReset: Boolean
        get() = billInput.isNotEmpty() ||
            selectedPresetPercent != DefaultTipPercent ||
            isCustomTipSelected ||
            customTipInput.isNotEmpty() ||
            splitCount != MinSplitCount ||
            roundUpTip

    companion object {
        val Saver: Saver<TipCalculatorState, Any> = listSaver(
            save = { state ->
                listOf(
                    state.billInput,
                    state.selectedPresetPercent,
                    state.isCustomTipSelected,
                    state.customTipInput,
                    state.splitCount,
                    state.roundUpTip
                )
            },
            restore = { saved ->
                TipCalculatorState(
                    billInput = saved[0] as String,
                    selectedPresetPercent = saved[1] as Int,
                    isCustomTipSelected = saved[2] as Boolean,
                    customTipInput = saved[3] as String,
                    splitCount = saved[4] as Int,
                    roundUpTip = saved[5] as Boolean
                )
            }
        )
    }
}

@Immutable
data class TipCalculationResult(
    val billAmount: Double,
    val tipPercent: Double,
    val tipAmount: Double,
    val totalAmount: Double,
    val tipPerPerson: Double,
    val totalPerPerson: Double,
    val wasRoundedUp: Boolean
)

fun calculateTip(
    billAmount: Double,
    tipPercent: Double,
    splitCount: Int = MinSplitCount,
    roundUpTip: Boolean = false
): TipCalculationResult {
    val safeBill = billAmount.coerceAtLeast(0.0)
    val safePercent = tipPercent.coerceIn(0.0, 100.0)
    val safeSplit = splitCount.coerceIn(MinSplitCount, MaxSplitCount)

    val billBd = BigDecimal.valueOf(safeBill).setScale(2, RoundingMode.HALF_UP)
    val percentBd = BigDecimal.valueOf(safePercent)
    val hundred = BigDecimal(100)

    val rawTip = billBd
        .multiply(percentBd)
        .divide(hundred, 6, RoundingMode.HALF_UP)

    val exactRoundedTip = rawTip.setScale(2, RoundingMode.HALF_UP)
    val finalTip = if (roundUpTip && rawTip > BigDecimal.ZERO) {
        rawTip.setScale(0, RoundingMode.CEILING).setScale(2, RoundingMode.UNNECESSARY)
    } else {
        exactRoundedTip
    }

    val wasRoundedUp = roundUpTip && finalTip > exactRoundedTip
    val totalBd = billBd.add(finalTip)
    val splitBd = BigDecimal(safeSplit)

    val tipPerPersonBd = finalTip.divide(splitBd, 2, RoundingMode.HALF_UP)
    val totalPerPersonBd = totalBd.divide(splitBd, 2, RoundingMode.HALF_UP)

    return TipCalculationResult(
        billAmount = billBd.toDouble(),
        tipPercent = safePercent,
        tipAmount = finalTip.toDouble(),
        totalAmount = totalBd.toDouble(),
        tipPerPerson = tipPerPersonBd.toDouble(),
        totalPerPerson = totalPerPersonBd.toDouble(),
        wasRoundedUp = wasRoundedUp
    )
}

fun sanitizeBillInput(raw: String): String {
    if (raw.isEmpty()) return ""

    val normalized = raw.replace(',', '.')
    val builder = StringBuilder()
    var hasDot = false
    var integerDigits = 0
    var fractionalDigits = 0

    for (ch in normalized) {
        when {
            ch.isDigit() -> {
                if (!hasDot) {
                    if (integerDigits < 7) {
                        builder.append(ch)
                        integerDigits++
                    }
                } else {
                    if (fractionalDigits < 2) {
                        builder.append(ch)
                        fractionalDigits++
                    }
                }
            }

            ch == '.' && !hasDot -> {
                if (builder.isEmpty()) {
                    builder.append('0')
                    integerDigits = 1
                }
                builder.append('.')
                hasDot = true
            }
        }
    }

    val result = builder.toString()
    if (result.length > 1 && result.startsWith('0') && !result.startsWith("0.")) {
        val trimmed = result.trimStart('0')
        return trimmed.ifEmpty { "0" }
    }
    return result
}

fun sanitizeTipPercentInput(raw: String): String {
    if (raw.isEmpty()) return ""

    val normalized = raw.replace(',', '.')
    val builder = StringBuilder()
    var hasDot = false
    var fractionalDigits = 0

    for (ch in normalized) {
        when {
            ch.isDigit() -> {
                if (!hasDot) {
                    builder.append(ch)
                } else if (fractionalDigits < 1) {
                    builder.append(ch)
                    fractionalDigits++
                }
            }

            ch == '.' && !hasDot -> {
                if (builder.isEmpty()) {
                    builder.append('0')
                }
                builder.append('.')
                hasDot = true
            }
        }
    }

    var result = builder.toString()
    if (result.length > 1 && result.startsWith('0') && !result.startsWith("0.")) {
        result = result.trimStart('0').ifEmpty { "0" }
    }

    val numeric = result.toDoubleOrNull()
    if (numeric != null && numeric > 100.0) {
        return "100"
    }
    return result
}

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
