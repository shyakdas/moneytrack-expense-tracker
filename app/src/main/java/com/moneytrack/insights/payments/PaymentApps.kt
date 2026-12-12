// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.payments

import com.moneytrack.expense.domain.model.PaymentMethod

/** An app whose notifications can carry a payment alert, and the "Paid with" it stands for, if any. */
data class PaymentApp(
    val packageName: String,
    val method: PaymentMethod?,
)

/**
 * The payments, bank and SMS apps whose notifications are read for payment alerts. Notifications from any other
 * app are ignored without being read.
 */
object PaymentApps {
    val all: List<PaymentApp> = listOf(
        PaymentApp("com.google.android.apps.nbu.paisa.user", PaymentMethod.GPAY),
        PaymentApp("com.phonepe.app", PaymentMethod.PHONEPE),
        PaymentApp("net.one97.paytm", PaymentMethod.PAYTM),
        PaymentApp("in.org.npci.upiapp", PaymentMethod.UPI),
        PaymentApp("com.dreamplug.androidapp", null),
        PaymentApp("in.amazon.mShop.android.shopping", null),
        PaymentApp("com.sbi.lotusintouch", null),
        PaymentApp("com.csam.icici.bank.imobile", null),
        PaymentApp("com.snapwork.hdfc", null),
        PaymentApp("com.axis.mobile", null),
        PaymentApp("com.msf.kbank.mobile", null),
        PaymentApp("com.bankofbaroda.mconnect", null),
        PaymentApp("com.google.android.apps.messaging", null),
        PaymentApp("com.samsung.android.messaging", null),
    )

    private val byPackage = all.associateBy { it.packageName }

    fun find(packageName: String): PaymentApp? = byPackage[packageName]
}
