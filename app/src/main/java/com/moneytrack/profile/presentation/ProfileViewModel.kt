// Copyright (c) 2026 shyakdas

package com.moneytrack.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneytrack.analytics.AnalyticsTracker
import com.moneytrack.analytics.Events
import com.moneytrack.analytics.NoOpAnalyticsTracker
import com.moneytrack.profile.domain.repository.ProfilePhoto
import com.moneytrack.profile.domain.repository.ProfilePhotoRepository
import com.moneytrack.profile.domain.usecase.ClearLocalDataUseCase
import com.moneytrack.profile.domain.usecase.ObserveProfileDisplayNameUseCase
import com.moneytrack.profile.domain.usecase.SaveProfileDisplayNameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
@Suppress("TooManyFunctions")
class ProfileViewModel @Inject constructor(
    observeProfileDisplayNameUseCase: ObserveProfileDisplayNameUseCase,
    private val saveProfileDisplayNameUseCase: SaveProfileDisplayNameUseCase,
    private val clearLocalDataUseCase: ClearLocalDataUseCase,
    private val profilePhotoRepository: ProfilePhotoRepository,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {

    private val _draftName = MutableStateFlow("")
    private val _isEditSheetVisible = MutableStateFlow(false)
    private val _isClearDataSheetVisible = MutableStateFlow(false)
    private val _clearDataCompleted = MutableStateFlow(false)
    private val _photoState = MutableStateFlow(PhotoState())

    private val baseState = combine(
        observeProfileDisplayNameUseCase(),
        _draftName,
        _isEditSheetVisible,
        _isClearDataSheetVisible,
        _clearDataCompleted,
    ) { displayName, draftName, isEditSheetVisible, isClearDataSheetVisible, clearDataCompleted ->
        val resolvedName = displayName.ifBlank { DEFAULT_PROFILE_NAME }
        val resolvedDraft = if (isEditSheetVisible) draftName else resolvedName
        ProfileUiState(
            name = resolvedName,
            editName = resolvedDraft,
            isEditSheetVisible = isEditSheetVisible,
            isClearDataSheetVisible = isClearDataSheetVisible,
            clearDataCompleted = clearDataCompleted,
            isSaveEnabled = resolvedDraft.trim().isNotEmpty(),
        )
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        baseState,
        profilePhotoRepository.observePhoto(),
        _photoState,
    ) { state, photo, photoState ->
        state.copy(
            photo = photo,
            isPhotoSheetVisible = photoState.isSheetVisible,
            isPhotoSaving = photoState.isSaving,
            photoFailed = photoState.failed,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(WHILE_SUBSCRIBED_TIMEOUT_MS),
        initialValue = ProfileUiState(
            name = DEFAULT_PROFILE_NAME,
            editName = "",
            isEditSheetVisible = false,
            isClearDataSheetVisible = false,
            clearDataCompleted = false,
            isSaveEnabled = false,
        ),
    )

    fun showEditSheet() {
        analytics.logEvent(Events.sheetOpened("edit_profile"))
        _draftName.update { uiState.value.name }
        _isEditSheetVisible.update { true }
    }

    fun hideEditSheet() {
        _isEditSheetVisible.update { false }
        _draftName.update { "" }
    }

    fun onNameChanged(name: String) {
        _draftName.update { name.take(MAX_NAME_LENGTH) }
    }

    fun showClearDataSheet() {
        analytics.logEvent(Events.sheetOpened("clear_data"))
        _isClearDataSheetVisible.update { true }
    }

    fun hideClearDataSheet() {
        _isClearDataSheetVisible.update { false }
    }

    fun clearLocalData() {
        viewModelScope.launch {
            clearLocalDataUseCase()
            analytics.logEvent(Events.localDataCleared)
            _isClearDataSheetVisible.update { false }
            _clearDataCompleted.update { true }
        }
    }

    fun onClearDataHandled() {
        _clearDataCompleted.update { false }
    }

    fun showPhotoSheet() {
        analytics.logEvent(Events.sheetOpened("profile_photo"))
        _photoState.update { it.copy(isSheetVisible = true) }
    }

    fun hidePhotoSheet() {
        _photoState.update { it.copy(isSheetVisible = false) }
    }

    /** Saves a picture the user took or picked. A null [uri] means they backed out, so nothing changes. */
    fun onPhotoPicked(uri: String?) {
        _photoState.update { it.copy(isSheetVisible = false) }
        if (uri == null) return
        viewModelScope.launch {
            _photoState.update { it.copy(isSaving = true, failed = false) }
            val saved = profilePhotoRepository.savePhoto(uri)
            if (saved) analytics.logEvent(Events.profilePhotoChanged)
            _photoState.update { it.copy(isSaving = false, failed = !saved) }
        }
    }

    fun removePhoto() {
        _photoState.update { it.copy(isSheetVisible = false) }
        viewModelScope.launch { profilePhotoRepository.removePhoto() }
        analytics.logEvent(Events.profilePhotoRemoved)
    }

    fun onPhotoFailureShown() {
        _photoState.update { it.copy(failed = false) }
    }

    fun saveName() {
        val trimmedName = _draftName.value.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch {
            saveProfileDisplayNameUseCase(displayName = trimmedName)
            analytics.logEvent(Events.profileNameSaved)
            _isEditSheetVisible.update { false }
            _draftName.update { "" }
        }
    }

    private companion object {
        private const val DEFAULT_PROFILE_NAME = "Saver"
        private const val MAX_NAME_LENGTH = 24
        private const val WHILE_SUBSCRIBED_TIMEOUT_MS = 5_000L
    }
}

data class ProfileUiState(
    val name: String,
    val editName: String,
    val isEditSheetVisible: Boolean,
    val isClearDataSheetVisible: Boolean,
    val clearDataCompleted: Boolean,
    val isSaveEnabled: Boolean,
    val photo: ProfilePhoto? = null,
    val isPhotoSheetVisible: Boolean = false,
    val isPhotoSaving: Boolean = false,
    val photoFailed: Boolean = false,
)

private data class PhotoState(
    val isSheetVisible: Boolean = false,
    val isSaving: Boolean = false,
    val failed: Boolean = false,
)
