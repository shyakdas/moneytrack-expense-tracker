// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.payments

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.moneytrack.R
import com.moneytrack.insights.data.InsightsSettingsRepository
import com.moneytrack.insights.data.PaymentDraftRepository
import com.moneytrack.insights.notification.InsightNotifications
import com.moneytrack.locale.CurrencyFormatter
import com.moneytrack.payment.PaymentAlert
import com.moneytrack.payment.PaymentAlertParser
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Reads notifications from the payments, bank and SMS apps in [PaymentApps] once the user turns on payment alerts
 * and allows notification access. A payment that went out is saved on the phone as a draft expense for the user to
 * add or dismiss. Nothing is sent anywhere, and notifications that aren't payments are dropped without being kept.
 */
@AndroidEntryPoint
class PaymentAlertListenerService : NotificationListenerService() {

    @Inject
    lateinit var draftRepository: PaymentDraftRepository

    @Inject
    lateinit var settingsRepository: InsightsSettingsRepository

    @Inject
    lateinit var currencyFormatter: CurrencyFormatter

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(notification: StatusBarNotification?) {
        val posted = notification?.takeUnless { it.isOngoing } ?: return
        val alert = posted.readPaymentAlert() ?: return
        scope.launch {
            if (!settingsRepository.settings.first().paymentAlerts) return@launch
            if (draftRepository.add(alert, posted.postTime)) announce(alert)
        }
    }

    private fun StatusBarNotification.readPaymentAlert(): PaymentAlert? {
        val app = PaymentApps.find(packageName) ?: return null
        val extras = notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = (
            extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                ?: extras.getCharSequence(Notification.EXTRA_TEXT)
            )?.toString()
        return PaymentAlertParser.parse(title, text, app.method)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun announce(alert: PaymentAlert) {
        val amount = currencyFormatter.format(alert.amount)
        val body = alert.merchant
            ?.let { getString(R.string.payment_draft_notification_body_to, amount, it) }
            ?: getString(R.string.payment_draft_notification_body, amount)
        InsightNotifications.showDrafts(this, getString(R.string.payment_draft_notification_title), body)
    }
}
