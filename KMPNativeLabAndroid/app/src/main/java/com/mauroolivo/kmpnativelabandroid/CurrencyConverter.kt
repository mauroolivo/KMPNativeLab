package com.mauroolivo.kmpnativelabandroid

enum class Currency { EUR, USD }

sealed interface ConversionResult {
    data class Success(val minorUnits: Long) : ConversionResult
    data object InvalidAmount : ConversionResult
    data object MissingRate : ConversionResult
    data object Overflow : ConversionResult
}

object CurrencyConverter {
    private const val RATE_SCALE = 1_000_000L
    private const val EUR_TO_USD_RATE = 1_085_000L
    private val amountPattern = Regex("[0-9]+(?:\\.[0-9]{0,2})?")

    fun convert(amount: String, source: Currency, destination: Currency): ConversionResult {
        val minorUnits = parseMinorUnits(amount) ?: return ConversionResult.InvalidAmount
        if (source == destination) return ConversionResult.Success(minorUnits)

        val rate = when (source to destination) {
            Currency.EUR to Currency.USD -> EUR_TO_USD_RATE
            else -> return ConversionResult.MissingRate
        }
        if (minorUnits > Long.MAX_VALUE / rate) return ConversionResult.Overflow
        val product = minorUnits * rate
        val rounded = product / RATE_SCALE + if (product % RATE_SCALE >= RATE_SCALE / 2) 1 else 0
        return ConversionResult.Success(rounded)
    }

    private fun parseMinorUnits(amount: String): Long? {
        if (!amountPattern.matches(amount)) return null
        val parts = amount.split('.')
        val minorDigits = (parts[0] + parts.getOrElse(1) { "" }.padEnd(2, '0')).trimStart('0')
        return if (minorDigits.isEmpty()) 0 else minorDigits.toLongOrNull()
    }
}

fun formatMinorUnits(minorUnits: Long): String =
    "${minorUnits / 100}.${(minorUnits % 100).toString().padStart(2, '0')}"
