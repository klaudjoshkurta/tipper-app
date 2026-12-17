package com.klaudjoshkurta.tipper.domain.usecase

import com.klaudjoshkurta.tipper.domain.model.TipCalculation
import com.klaudjoshkurta.tipper.domain.model.TipConstants
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

class CalculateTipUseCase @Inject constructor() {

    operator fun invoke(
        billAmount: Double,
        tipPercent: Double,
        splitCount: Int = TipConstants.MinSplitCount,
        roundUpTip: Boolean = false
    ): TipCalculation {
        val safeBill = billAmount.coerceAtLeast(0.0)
        val safePercent = tipPercent.coerceIn(0.0, 100.0)
        val safeSplit = splitCount.coerceIn(TipConstants.MinSplitCount, TipConstants.MaxSplitCount)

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

        return TipCalculation(
            billAmount = billBd.toDouble(),
            tipPercent = safePercent,
            tipAmount = finalTip.toDouble(),
            totalAmount = totalBd.toDouble(),
            splitCount = safeSplit,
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
                    } else if (fractionalDigits < 2) {
                        builder.append(ch)
                        fractionalDigits++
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
}
