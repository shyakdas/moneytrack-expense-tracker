// Copyright (c) 2026 shyakdas

package com.moneytrack.payment

import com.moneytrack.expense.domain.model.PaymentMethod
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PaymentAlertParserTest {
    @Test
    fun upiDebit_readsAmountPayeeAndMethod() {
        val alert =
            PaymentAlertParser.parse(
                title = "Transaction alert",
                text = "Rs.250.00 debited from A/c XX1234 on 12-12-26 to swiggy.stores@axisbank. UPI Ref 334455667788",
            )
        assertEquals(PaymentAlert(250.0, "Swiggy Stores", PaymentMethod.UPI), alert)
    }

    @Test
    fun cardSpend_readsMerchantAfterAt() {
        val alert =
            PaymentAlertParser.parse(
                title = null,
                text = "INR 1,499.00 spent on HDFC Bank Card xx4321 at AMAZON on 2026-12-12. Avl Limit: INR 50,000",
            )
        assertEquals(1499.0, alert?.amount)
        assertEquals("AMAZON", alert?.merchant)
        assertEquals(PaymentMethod.CARD, alert?.paymentMethod)
    }

    @Test
    fun paymentsApp_usesTheAppAsTheMethod() {
        val alert =
            PaymentAlertParser.parse(
                title = "₹120 paid to Chai Point",
                text = "Payment successful",
                sourceMethod = PaymentMethod.GPAY,
            )
        assertEquals(120.0, alert?.amount)
        assertEquals("Chai Point", alert?.merchant)
        assertEquals(PaymentMethod.GPAY, alert?.paymentMethod)
    }

    @Test
    fun moneyIn_codesRequestsAndFailures_areNotPayments() {
        assertNull(PaymentAlertParser.parse(null, "Rs 5,000 credited to your A/c XX1234 by NEFT"))
        assertNull(PaymentAlertParser.parse(null, "123456 is your OTP for a payment of Rs 499 at Myntra"))
        assertNull(PaymentAlertParser.parse(null, "Ravi has requested Rs 300 from you on UPI"))
        assertNull(PaymentAlertParser.parse(null, "Payment of Rs 899 failed. Money will be refunded"))
        assertNull(PaymentAlertParser.parse(null, "Rs 2,000 will be debited on 15 Dec for your SIP"))
        assertNull(PaymentAlertParser.parse(null, "Your card bill of Rs 12,345 is due on 20 Dec"))
    }

    @Test
    fun textWithoutCurrency_isNotRead() {
        assertNull(PaymentAlertParser.parse(null, "Paid 3 bills this month"))
        assertNull(PaymentAlertParser.parse(null, ""))
    }

    @Test
    fun draft_roundTripsThroughStorage() {
        val draft = PaymentDraft("a1", 250.5, "Swiggy\u001FStores", PaymentMethod.UPI, 1_797_087_600_000L)
        val decoded = PaymentDraft.decode(draft.encode())
        assertEquals(draft.copy(merchant = "Swiggy Stores"), decoded)
        val bare = draft.copy(merchant = null, paymentMethod = null)
        assertEquals(bare, PaymentDraft.decode(bare.encode()))
        assertNull(PaymentDraft.decode("broken"))
    }

    @Test
    fun repeats_areFoundWithinFiveMinutes() {
        val drafts = listOf(PaymentDraft("a", 250.0, null, null, 1_000_000L))
        assertTrue(drafts.hasRepeatOf(250.0, 1_000_000L + 4 * 60_000L))
        assertFalse(drafts.hasRepeatOf(250.0, 1_000_000L + 6 * 60_000L))
        assertFalse(drafts.hasRepeatOf(251.0, 1_000_000L))
    }
}
