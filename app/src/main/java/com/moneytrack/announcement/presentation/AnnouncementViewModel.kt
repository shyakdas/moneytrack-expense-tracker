// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneytrack.announcement.domain.Announcement
import com.moneytrack.announcement.domain.AnnouncementConfig
import com.moneytrack.announcement.domain.DismissedAnnouncementRepository
import com.moneytrack.announcement.domain.ReadAnnouncementUseCase
import com.moneytrack.crash.FirebaseCrashReporter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Drives the announcement banner: shows what Remote Config holds (first the values already on the device, then
 * fresh ones), unless the user closed that announcement before.
 */
@HiltViewModel
class AnnouncementViewModel @Inject constructor(
    private val readAnnouncement: ReadAnnouncementUseCase,
    private val config: AnnouncementConfig,
    private val repository: DismissedAnnouncementRepository
) : ViewModel() {

    private val current = MutableStateFlow(readAnnouncement())

    val announcement: StateFlow<Announcement?> =
        combine(current, repository.dismissedId) { announcement, dismissedId ->
            announcement?.takeIf { it.id != dismissedId }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    init {
        viewModelScope.launch {
            config.refresh()
            current.value = readAnnouncement()
        }
    }

    @Suppress("TooGenericExceptionCaught")
    fun onDismiss(announcement: Announcement) {
        viewModelScope.launch {
            try {
                repository.dismiss(announcement.id)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w(LOG_TAG, "Could not save the closed announcement", exception)
                FirebaseCrashReporter.recordNonFatal(exception, where = "announcement_dismiss")
            }
        }
    }

    private companion object {
        const val LOG_TAG = "Announcement"
    }
}
