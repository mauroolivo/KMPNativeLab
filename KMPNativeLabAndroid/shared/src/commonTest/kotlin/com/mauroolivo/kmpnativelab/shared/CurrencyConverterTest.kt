package com.mauroolivo.kmpnativelab.shared

import kotlin.test.Test
import kotlin.test.assertEquals

class CurrencyConverterTest {
    @Test
    fun convertsEurToUsdUsingFixtureRate() {
        assertEquals(
            ConversionResult.Success(10_850),
            CurrencyConverter.convert("100.00", Currency.EUR, Currency.USD)
        )
    }

    @Test
    fun acceptsZeroAndCanonicalAmountFormats() {
        val amounts = mapOf("0" to 0L, "0.00" to 0L, "1" to 100L, "1." to 100L, "1.2" to 120L, "001.23" to 123L)
        amounts.forEach { (input, expected) ->
            assertEquals(ConversionResult.Success(expected), CurrencyConverter.convert(input, Currency.EUR, Currency.EUR), input)
        }
        assertEquals(ConversionResult.Success(0), CurrencyConverter.convert("0", Currency.EUR, Currency.USD))
    }

    @Test
    fun sameCurrencyDoesNotRequireRateAndAcceptsMaximumAmount() {
        assertEquals(
            ConversionResult.Success(Long.MAX_VALUE),
            CurrencyConverter.convert("92233720368547758.07", Currency.USD, Currency.USD)
        )
    }

    @Test
    fun missingReverseRateIsAnErrorEvenForZero() {
        for (amount in listOf("0", "100.00")) {
            assertEquals(ConversionResult.MissingRate, CurrencyConverter.convert(amount, Currency.USD, Currency.EUR), amount)
        }
    }

    @Test
    fun roundsBelowAtAndAboveHalfCentUp() {
        val amounts = mapOf("0.99" to 107L, "1.00" to 109L, "1.01" to 110L)
        amounts.forEach { (input, expected) ->
            assertEquals(ConversionResult.Success(expected), CurrencyConverter.convert(input, Currency.EUR, Currency.USD), input)
        }
    }

    @Test
    fun rejectsInvalidOrOutOfRangeAmounts() {
        val invalidAmounts = listOf(
            "", " ", ".5", "-1", "-0", "+1", "1,000", "1,23", "1.234",
            "1e2", "NaN", "Infinity", "-Infinity", "92233720368547758.08"
        )
        invalidAmounts.forEach { input ->
            assertEquals(ConversionResult.InvalidAmount, CurrencyConverter.convert(input, Currency.EUR, Currency.EUR), input)
        }
    }

    @Test
    fun rejectsMultiplicationOverflowWithoutWrapping() {
        assertEquals(
            ConversionResult.Success(9_223_372_036_854),
            CurrencyConverter.convert("85008037206.03", Currency.EUR, Currency.USD)
        )
        assertEquals(
            ConversionResult.Overflow,
            CurrencyConverter.convert("85008037206.04", Currency.EUR, Currency.USD)
        )
    }
}
