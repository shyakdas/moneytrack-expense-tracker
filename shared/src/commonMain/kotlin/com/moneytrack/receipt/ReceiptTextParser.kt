// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber", "TooManyFunctions")

package com.moneytrack.receipt

import com.moneytrack.voice.parser.localZoneOffsetMillis

/** What a scanned receipt says. Anything the text didn't make clear is null. */
data class ReceiptScan(
    val amount: Double?,
    val merchant: String?,
    val occurredAtEpochMillis: Long?,
)

/**
 * Reads the text that on-device text recognition found on a receipt and picks out the total, the shop's name and
 * the date. It looks for the line that names the total first ("Grand total", "Net amount", "कुल"), and falls back
 * to the largest money amount on the receipt. Everything runs on the phone, with no network.
 */
class ReceiptTextParser(
    private val zoneOffsetMillis: (epochMillis: Long) -> Int = ::localZoneOffsetMillis,
) {
    fun parse(
        text: String,
        nowEpochMillis: Long,
    ): ReceiptScan {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        return ReceiptScan(
            amount = findTotal(lines),
            merchant = findMerchant(lines),
            occurredAtEpochMillis = findDate(lines, nowEpochMillis),
        )
    }

    // region Total

    private fun findTotal(lines: List<String>): Double? {
        for (keyword in TOTAL_KEYWORDS) {
            val index = lines.indexOfFirst { line -> isTotalLine(line.uppercase(), keyword) }
            if (index >= 0) {
                val onLine = amountsIn(lines[index]).lastOrNull()
                val below = lines.drop(index + 1).take(2).firstNotNullOfOrNull { amountsIn(it).lastOrNull() }
                val found = onLine ?: below
                if (found != null) return found
            }
        }
        return lines
            .filterNot { line -> SKIP_FOR_LARGEST.containsMatchIn(line.uppercase()) }
            .flatMap { amountsIn(it, decimalsOnly = true) }
            .maxOrNull()
    }

    private fun isTotalLine(
        upper: String,
        keyword: String,
    ): Boolean = upper.contains(keyword) && NOT_TOTAL.none { upper.contains(it) }

    private fun amountsIn(
        line: String,
        decimalsOnly: Boolean = false,
    ): List<Double> {
        val upper = line.uppercase()
        if (NOT_MONEY.containsMatchIn(upper)) return emptyList()
        val withoutDates = DATE_LIKE.replace(line, " ")
        return AMOUNT
            .findAll(withoutDates)
            .map { it.groupValues[1] }
            .filter { !decimalsOnly || it.contains('.') }
            .mapNotNull { raw -> raw.replace(",", "").replace(" ", "").toDoubleOrNull() }
            .filter { it > 0.0 && it < MAX_AMOUNT }
            .toList()
    }

    // endregion

    // region Merchant

    private fun findMerchant(lines: List<String>): String? =
        lines
            .take(MERCHANT_LINES)
            .firstOrNull { line ->
                val upper = line.uppercase()
                val letters = line.count { it.isLetter() }
                letters >= MIN_MERCHANT_LETTERS &&
                    letters * 2 >= line.count { !it.isWhitespace() } &&
                    !MERCHANT_STOPWORDS.containsMatchIn(upper)
            }?.let(::tidyName)

    private fun tidyName(line: String): String {
        val cleaned = line.replace(Regex("[*#|_]+"), " ").replace(Regex("\\s+"), " ").trim()
        val shouted = cleaned.none { it.isLowerCase() } && cleaned.any { it.isUpperCase() }
        val cased =
            if (shouted) {
                cleaned.lowercase().split(' ').joinToString(" ") { word ->
                    word.replaceFirstChar { it.uppercaseChar() }
                }
            } else {
                cleaned
            }
        return cased.take(MAX_MERCHANT_LENGTH).trim()
    }

    // endregion

    // region Date

    private fun findDate(
        lines: List<String>,
        nowEpochMillis: Long,
    ): Long? =
        lines
            .asSequence()
            .mapNotNull { line -> dateIn(line) }
            .map { (year, month, day) -> localNoon(year, month, day) }
            .firstOrNull { epoch -> epoch <= nowEpochMillis + DAY_MILLIS && epoch >= nowEpochMillis - MAX_AGE_MILLIS }

    private fun dateIn(line: String): Triple<Int, Int, Int>? =
        isoDate(line) ?: numericDate(line) ?: wordDate(line) ?: usWordDate(line)

    private fun isoDate(line: String): Triple<Int, Int, Int>? =
        ISO_DATE.find(line)?.let { match ->
            val (year, month, day) = match.destructured
            valid(year.toInt(), month.toInt(), day.toInt())
        }

    private fun numericDate(line: String): Triple<Int, Int, Int>? =
        NUMERIC_DATE.find(line)?.let { match ->
            val (first, second, year) = match.destructured
            val fullYear = fullYear(year.toInt())
            valid(fullYear, second.toInt(), first.toInt()) ?: valid(fullYear, first.toInt(), second.toInt())
        }

    private fun wordDate(line: String): Triple<Int, Int, Int>? =
        WORD_DATE.find(line)?.let { match ->
            val (day, month, year) = match.destructured
            monthNumber(month)?.let { monthNumber -> valid(fullYear(year.toInt()), monthNumber, day.toInt()) }
        }

    private fun usWordDate(line: String): Triple<Int, Int, Int>? =
        US_WORD_DATE.find(line)?.let { match ->
            val (month, day, year) = match.destructured
            monthNumber(month)?.let { monthNumber -> valid(fullYear(year.toInt()), monthNumber, day.toInt()) }
        }

    private fun monthNumber(word: String): Int? {
        val index = MONTHS.indexOfFirst { word.uppercase().startsWith(it) }
        return if (index >= 0) index + 1 else null
    }

    private fun fullYear(year: Int): Int = if (year < 100) 2000 + year else year

    private fun valid(
        year: Int,
        month: Int,
        day: Int,
    ): Triple<Int, Int, Int>? {
        val isValid = year in MIN_YEAR..MAX_YEAR && month in 1..12 && day in 1..daysIn(year, month)
        return if (isValid) Triple(year, month, day) else null
    }

    private fun daysIn(
        year: Int,
        month: Int,
    ): Int =
        when (month) {
            2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }

    /** Midday on that date on this phone's clock, so the expense lands on the right day in every time zone. */
    private fun localNoon(
        year: Int,
        month: Int,
        day: Int,
    ): Long {
        val utcNoon = daysFromCivil(year, month, day) * DAY_MILLIS + DAY_MILLIS / 2
        return utcNoon - zoneOffsetMillis(utcNoon)
    }

    /** Days since 1970-01-01 for a calendar date, after Howard Hinnant's days_from_civil. */
    private fun daysFromCivil(
        year: Int,
        month: Int,
        day: Int,
    ): Long {
        val y = if (month <= 2) year - 1 else year
        val era = (if (y >= 0) y else y - 399) / 400
        val yearOfEra = y - era * 400
        val monthIndex = if (month > 2) month - 3 else month + 9
        val dayOfYear = (153 * monthIndex + 2) / 5 + day - 1
        val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
        return era.toLong() * 146_097 + dayOfEra - 719_468
    }

    // endregion

    private companion object {
        const val MAX_AMOUNT = 10_000_000.0
        const val MERCHANT_LINES = 5
        const val MIN_MERCHANT_LETTERS = 3
        const val MAX_MERCHANT_LENGTH = 40
        const val MIN_YEAR = 2000
        const val MAX_YEAR = 2100
        const val DAY_MILLIS = 86_400_000L
        const val MAX_AGE_MILLIS = 2 * 366 * DAY_MILLIS

        /** Most specific first, so "Grand total" wins over a plain "Total" on the same receipt. */
        val TOTAL_KEYWORDS =
            listOf(
                "GRAND TOTAL",
                "NET TOTAL",
                "NET AMOUNT",
                "NET PAYABLE",
                "AMOUNT PAYABLE",
                "TOTAL AMOUNT",
                "TOTAL PAYABLE",
                "BILL AMOUNT",
                "AMOUNT DUE",
                "BALANCE DUE",
                "TOTAL DUE",
                "कुल राशि",
                "कुल",
                "TOTAL",
            )

        /** Lines that name a total but aren't the one the shopper paid. */
        val NOT_TOTAL = listOf("SUBTOTAL", "SUB TOTAL", "SUB-TOTAL", "TOTAL QTY", "TOTAL ITEM", "TOTAL TAX", "SAVINGS")

        /** Numbers on these lines are references, not money. */
        val NOT_MONEY =
            words(
                "GSTIN",
                "GST NO",
                "INVOICE NO",
                "BILL NO",
                "RECEIPT NO",
                "ORDER NO",
                "PHONE",
                "MOBILE",
                "TEL",
                "FSSAI",
                "PH",
                "CIN",
                "PAN",
                "TABLE",
                "TOKEN",
                "CARD NO",
                "A/C",
                "ACCOUNT",
            )

        /** Lines whose amounts are never the total: money handed over, change given back and tax lines. */
        val SKIP_FOR_LARGEST =
            words(
                "CASH",
                "TENDERED",
                "TENDER",
                "CHANGE",
                "RETURN",
                "GST",
                "CGST",
                "SGST",
                "IGST",
                "VAT",
                "TAX",
                "DISCOUNT",
                "SAVED",
            )

        val MERCHANT_STOPWORDS =
            words(
                "INVOICE",
                "TAX INVOICE",
                "RECEIPT",
                "BILL",
                "GSTIN",
                "WELCOME",
                "CASH MEMO",
                "ORIGINAL",
                "DUPLICATE",
                "PHONE",
                "TEL",
                "DATE",
                "TIME",
                "ORDER",
                "TABLE",
                "CUSTOMER",
                "THANK",
                "THANKS",
            )

        /** Matches any of [list] as whole words, so "TEL" doesn't match "HOTEL". */
        fun words(vararg list: String): Regex =
            Regex(list.joinToString("|", prefix = "(?<![A-Z])(?:", postfix = ")(?![A-Z])") { Regex.escape(it) })

        val MONTHS = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")

        /** A money amount: Indian ("1,23,456.00") or western ("123,456.00") grouping, an optional currency mark. */
        val AMOUNT =
            Regex(
                "(?:₹|RS\\.?|INR|\\$|€|£)?\\s*(\\d{1,3}(?:,\\d{2,3})+(?:\\.\\d{1,2})?|\\d+(?:\\.\\d{1,2})?)",
            )
        val DATE_LIKE = Regex("\\d{1,4}[/.-]\\d{1,2}[/.-]\\d{2,4}|\\d{1,2}:\\d{2}(?::\\d{2})?")
        val ISO_DATE = Regex("\\b(20\\d{2})[-/.](\\d{1,2})[-/.](\\d{1,2})\\b")
        val NUMERIC_DATE = Regex("\\b(\\d{1,2})[-/.](\\d{1,2})[-/.](\\d{2}|\\d{4})\\b")
        val WORD_DATE = Regex("\\b(\\d{1,2})[\\s-]*([A-Za-z]{3,9})[\\s,-]*(\\d{2}|\\d{4})\\b")
        val US_WORD_DATE = Regex("\\b([A-Za-z]{3,9})\\.?\\s+(\\d{1,2}),?\\s+(\\d{4})\\b")
    }
}
