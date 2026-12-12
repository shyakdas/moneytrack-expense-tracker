// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.moneytrack.data.local.appDataStore
import com.moneytrack.payment.PaymentAlert
import com.moneytrack.payment.PaymentDraft
import com.moneytrack.payment.hasRepeatOf
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Payments read from bank and payments app notifications, waiting for the user to add or dismiss them. */
interface PaymentDraftRepository {
    /** Newest first. */
    val drafts: Flow<List<PaymentDraft>>

    /** Saves [alert] as a draft unless the same payment is already waiting. Returns true when it was added. */
    suspend fun add(
        alert: PaymentAlert,
        postedAtEpochMillis: Long,
    ): Boolean

    suspend fun get(id: String): PaymentDraft?

    suspend fun remove(id: String)
}

@Singleton
class PaymentDraftStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : PaymentDraftRepository {

    override val drafts: Flow<List<PaymentDraft>> = context.appDataStore.data.map { preferences ->
        preferences[DRAFTS].orEmpty().mapNotNull(PaymentDraft::decode).sortedByDescending { it.postedAtEpochMillis }
    }

    override suspend fun add(
        alert: PaymentAlert,
        postedAtEpochMillis: Long,
    ): Boolean {
        var added = false
        context.appDataStore.edit { preferences ->
            val current = preferences[DRAFTS].orEmpty().mapNotNull(PaymentDraft::decode)
            if (current.hasRepeatOf(alert.amount, postedAtEpochMillis)) return@edit
            val draft = PaymentDraft(
                id = UUID.randomUUID().toString(),
                amount = alert.amount,
                merchant = alert.merchant,
                paymentMethod = alert.paymentMethod,
                postedAtEpochMillis = postedAtEpochMillis,
            )
            val oldest = postedAtEpochMillis - MAX_AGE_MILLIS
            preferences[DRAFTS] = (current + draft)
                .filter { it.postedAtEpochMillis >= oldest }
                .sortedByDescending { it.postedAtEpochMillis }
                .take(MAX_DRAFTS)
                .map(PaymentDraft::encode)
                .toSet()
            added = true
        }
        return added
    }

    override suspend fun get(id: String): PaymentDraft? = drafts.first().firstOrNull { it.id == id }

    override suspend fun remove(id: String) {
        context.appDataStore.edit { preferences ->
            preferences[DRAFTS] = preferences[DRAFTS].orEmpty()
                .filterNot { encoded -> PaymentDraft.decode(encoded)?.id == id }
                .toSet()
        }
    }

    private companion object {
        val DRAFTS = stringSetPreferencesKey("payment_drafts")
        const val MAX_DRAFTS = 50
        const val MAX_AGE_MILLIS = 30L * 24 * 60 * 60 * 1000
    }
}
