// Copyright (c) 2026 shyakdas

package com.moneytrack.receipt

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReceiptTextParserTest {
    // 12 December 2026, 15:00 UTC, read in UTC so dates are easy to check.
    private val now = 1_797_087_600_000L
    private val parser = ReceiptTextParser(zoneOffsetMillis = { 0 })

    @Test
    fun grandTotal_winsOverSubtotalAndTax() {
        val scan =
            parser.parse(
                """
                HOTEL SAI PALACE
                TAX INVOICE
                GSTIN 27AAAPL1234C1ZV
                Date: 10/12/2026  Time: 13:42
                Paneer Tikka        2 x 180.00   360.00
                Butter Naan         4 x 45.00    180.00
                Sub Total                        540.00
                CGST 2.5%                         13.50
                SGST 2.5%                         13.50
                Grand Total                      567.00
                Cash                             600.00
                Change                            33.00
                """.trimIndent(),
                now,
            )
        assertEquals(567.0, scan.amount)
        assertEquals("Hotel Sai Palace", scan.merchant)
        assertEquals(utcNoon(2026, 12, 10), scan.occurredAtEpochMillis)
    }

    @Test
    fun totalOnTheNextLine_isRead() {
        val scan =
            parser.parse(
                """
                Blue Tokai Coffee
                Order #4521
                TOTAL
                ₹ 1,240.00
                """.trimIndent(),
                now,
            )
        assertEquals(1240.0, scan.amount)
        assertEquals("Blue Tokai Coffee", scan.merchant)
    }

    @Test
    fun indianGrouping_isRead() {
        val scan = parser.parse("Croma\nNet Amount Rs. 1,23,456.00", now)
        assertEquals(123_456.0, scan.amount)
    }

    @Test
    fun noTotalLine_fallsBackToLargestAmountButNotCashGiven() {
        val scan =
            parser.parse(
                """
                FRESH MART
                Milk 1L        62.00
                Bread          45.00
                Eggs          120.00
                227.00
                CASH TENDERED 500.00
                """.trimIndent(),
                now,
            )
        assertEquals(227.0, scan.amount)
    }

    @Test
    fun hindiTotal_isRead() {
        val scan = parser.parse("शर्मा किराना\nकुल राशि 350", now)
        assertEquals(350.0, scan.amount)
    }

    @Test
    fun phoneAndInvoiceNumbers_areNotTheTotal() {
        val scan =
            parser.parse(
                """
                Phone: 9876543210
                Invoice No 20261212
                Coffee 150.00
                """.trimIndent(),
                now,
            )
        assertEquals(150.0, scan.amount)
    }

    @Test
    fun wordAndIsoDates_areRead() {
        assertEquals(utcNoon(2026, 12, 5), parser.parse("05 Dec 2026", now).occurredAtEpochMillis)
        assertEquals(utcNoon(2026, 11, 30), parser.parse("2026-11-30", now).occurredAtEpochMillis)
        assertEquals(utcNoon(2026, 12, 1), parser.parse("Dec 1, 2026", now).occurredAtEpochMillis)
        assertEquals(utcNoon(2026, 12, 7), parser.parse("07-12-26", now).occurredAtEpochMillis)
    }

    @Test
    fun futureOrImpossibleDates_areIgnored() {
        assertNull(parser.parse("Date 25/12/2027", now).occurredAtEpochMillis)
        assertNull(parser.parse("Date 31/02/2026", now).occurredAtEpochMillis)
    }

    @Test
    fun emptyText_findsNothing() {
        val scan = parser.parse("", now)
        assertNull(scan.amount)
        assertNull(scan.merchant)
        assertNull(scan.occurredAtEpochMillis)
    }

    private fun utcNoon(
        year: Int,
        month: Int,
        day: Int,
    ): Long {
        // Days from 1970-01-01 to the 1st of each month of 2026, then the day.
        val daysTo2026 = 20_454L
        val monthStarts = listOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        require(year == 2026)
        return (daysTo2026 + monthStarts[month - 1] + day - 1) * 86_400_000L + 43_200_000L
    }
}
