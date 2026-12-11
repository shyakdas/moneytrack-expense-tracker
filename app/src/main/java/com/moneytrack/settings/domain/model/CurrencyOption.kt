// Copyright (c) 2026 shyakdas

package com.moneytrack.settings.domain.model

data class CurrencyOption(
    val countryName: String,
    val code: String,
    val symbol: String,
    /** ISO region (for example IN or DE), used to show a flag. "EU" for the euro. */
    val countryCode: String = "",
) {
    /** Flag emoji built from [countryCode], or empty when there is none. */
    val flag: String
        get() = if (countryCode.length == 2 && countryCode.all { it in 'A'..'Z' }) {
            countryCode.map { char -> String(Character.toChars(REGIONAL_INDICATOR_A + (char - 'A'))) }.joinToString("")
        } else {
            ""
        }
}

private const val REGIONAL_INDICATOR_A = 0x1F1E6
