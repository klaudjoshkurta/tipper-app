package com.klaudjoshkurta.tipper

import com.klaudjoshkurta.tipper.calculator.TipCalculatorState
import com.klaudjoshkurta.tipper.calculator.calculateTip
import com.klaudjoshkurta.tipper.calculator.formatCurrency
import com.klaudjoshkurta.tipper.calculator.formatTipPercent
import com.klaudjoshkurta.tipper.calculator.sanitizeBillInput
import com.klaudjoshkurta.tipper.calculator.sanitizeTipPercentInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class TipCalculatorTest {

    @Test
    fun calculateTip_standardPercentage_computesExactTipAndTotal() {
        val result = calculateTip(billAmount = 100.0, tipPercent = 15.0)
        assertEquals(100.0, result.billAmount, 0.001)
        assertEquals(15.0, result.tipAmount, 0.001)
        assertEquals(115.0, result.totalAmount, 0.001)
        assertEquals(15.0, result.tipPerPerson, 0.001)
        assertEquals(115.0, result.totalPerPerson, 0.001)
        assertFalse(result.wasRoundedUp)
    }

    @Test
    fun calculateTip_roundUpEnabled_roundsTipUpToNextDollar() {
        val result = calculateTip(billAmount = 85.50, tipPercent = 18.0, roundUpTip = true)
        // Raw tip = 15.39 -> rounds up to 16.00
        assertEquals(16.0, result.tipAmount, 0.001)
        assertEquals(101.50, result.totalAmount, 0.001)
        assertTrue(result.wasRoundedUp)
    }

    @Test
    fun calculateTip_roundUpEnabledOnExactDollarTip_marksNotRoundedUp() {
        val result = calculateTip(billAmount = 100.0, tipPercent = 20.0, roundUpTip = true)
        assertEquals(20.0, result.tipAmount, 0.001)
        assertFalse(result.wasRoundedUp)
    }

    @Test
    fun calculateTip_splitBetweenPeople_dividesTipAndTotal() {
        val result = calculateTip(billAmount = 120.0, tipPercent = 20.0, splitCount = 4)
        // Tip = 24.00, Total = 144.00 -> Per person: tip = 6.00, total = 36.00
        assertEquals(24.0, result.tipAmount, 0.001)
        assertEquals(144.0, result.totalAmount, 0.001)
        assertEquals(6.0, result.tipPerPerson, 0.001)
        assertEquals(36.0, result.totalPerPerson, 0.001)
    }

    @Test
    fun calculateTip_zeroBill_returnsZerosAndNoRoundUp() {
        val result = calculateTip(billAmount = 0.0, tipPercent = 20.0, splitCount = 3, roundUpTip = true)
        assertEquals(0.0, result.tipAmount, 0.001)
        assertEquals(0.0, result.totalAmount, 0.001)
        assertEquals(0.0, result.totalPerPerson, 0.001)
        assertFalse(result.wasRoundedUp)
    }

    @Test
    fun sanitizeBillInput_handlesDecimalsCommasAndInvalidChars() {
        assertEquals("123.45", sanitizeBillInput("123.456"))
        assertEquals("45.5", sanitizeBillInput("45,5"))
        assertEquals("0.5", sanitizeBillInput(".5"))
        assertEquals("5", sanitizeBillInput("005"))
        assertEquals("12.34", sanitizeBillInput("$12a.3b4"))
        assertEquals("", sanitizeBillInput(""))
    }

    @Test
    fun sanitizeTipPercentInput_capsAt100AndOneDecimalPlace() {
        assertEquals("18.5", sanitizeTipPercentInput("18.59"))
        assertEquals("100", sanitizeTipPercentInput("150"))
        assertEquals("0.5", sanitizeTipPercentInput(",5"))
        assertEquals("25", sanitizeTipPercentInput("025"))
    }

    @Test
    fun tipCalculatorState_customTipOverridesPreset() {
        val state = TipCalculatorState(
            billInput = "50.00",
            selectedPresetPercent = 15,
            isCustomTipSelected = true,
            customTipInput = "22.5"
        )
        assertEquals(22.5, state.activeTipPercent, 0.001)
        assertEquals(11.25, state.calculation.tipAmount, 0.001)
        assertTrue(state.canReset)
    }

    @Test
    fun formatHelpers_formatCurrencyAndPercentCleanly() {
        assertEquals("$128.45", formatCurrency(128.45, Locale.US))
        assertEquals("15%", formatTipPercent(15.0))
        assertEquals("17.5%", formatTipPercent(17.5))
    }
}
