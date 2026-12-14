// Copyright (c) 2026 shyakdas

package com.moneytrack.push

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Receives Firebase Cloud Messaging messages. Messages sent while the app is in the background are shown by Firebase
 * itself; this shows the ones that arrive while it is open. MoneyTrack only sends to topics, so a new registration
 * token (which Firebase makes on the first launch after install or update) just sets up the channel and the topic.
 */
class MoneyTrackMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val content = PushMessages.contentOf(
            notificationTitle = message.notification?.title,
            notificationBody = message.notification?.body,
            data = message.data
        ) ?: return
        PushNotificationPublisher(applicationContext).show(content)
    }

    override fun onNewToken(token: String) {
        PushNotificationPublisher(applicationContext).ensureChannel()
        FirebaseMessaging.getInstance().subscribeToTopic(PushMessages.UPDATES_TOPIC).addOnFailureListener { error ->
            Log.w(LOG_TAG, "Could not subscribe to ${PushMessages.UPDATES_TOPIC}", error)
        }
    }

    private companion object {
        const val LOG_TAG = "PushTopics"
    }
}
