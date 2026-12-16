// Copyright (c) 2026 shyakdas

package com.moneytrack.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneytrack.analytics.AnalyticsTracker
import com.moneytrack.analytics.Events
import com.moneytrack.analytics.NoOpAnalyticsTracker
import com.moneytrack.crash.FirebaseCrashReporter
import com.moneytrack.locale.CurrencyFormatter
import com.moneytrack.performance.NoOpPerformanceMonitor
import com.moneytrack.performance.PerformanceMonitor
import com.moneytrack.performance.TraceKey
import com.moneytrack.performance.TraceName
import com.moneytrack.performance.measure
import com.moneytrack.profile.domain.model.ExportDataType
import com.moneytrack.profile.domain.model.ExportDateRange
import com.moneytrack.profile.domain.model.ExportFormat
import com.moneytrack.profile.domain.model.ExportPayload
import com.moneytrack.profile.domain.usecase.BuildTransactionExportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ExportDataViewModel @Inject constructor(
    private val buildTransactionExportUseCase: BuildTransactionExportUseCase,
    private val currencyFormatter: CurrencyFormatter,
    private val performance: PerformanceMonitor = NoOpPerformanceMonitor,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExportDataUiState())
    val uiState: StateFlow<ExportDataUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ExportDataEvent>()
    val events: SharedFlow<ExportDataEvent> = _events.asSharedFlow()

    fun onDataTypeSelected(dataType: ExportDataType) {
        _uiState.update { it.copy(selectedDataType = dataType) }
    }

    fun onDateRangeSelected(dateRange: ExportDateRange) {
        _uiState.update { it.copy(selectedDateRange = dateRange) }
    }

    fun onFormatSelected(format: ExportFormat) {
        _uiState.update { it.copy(selectedFormat = format) }
    }

    fun onExportClick() {
        if (_uiState.value.isExporting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val started = _uiState.value
            analytics.logEvent(
                Events.exportStarted(started.selectedDataType, started.selectedDateRange, started.selectedFormat),
            )
            val dateRange = _uiState.value.selectedDateRange
            val format = _uiState.value.selectedFormat
            runCatching {
                performance.createTrace(TraceName.EXPORT_BUILD).measure { trace ->
                    trace.putAttribute(TraceKey.FORMAT, format.name.lowercase())
                    when (format) {
                        ExportFormat.PDF -> buildTransactionExportUseCase.report(dateRange = dateRange)
                        ExportFormat.CSV -> buildTransactionExportUseCase(dateRange = dateRange)
                    }
                }
            }.onSuccess { payload ->
                _events.emit(ExportDataEvent.RequestDocumentCreation(payload))
            }.onFailure { error ->
                FirebaseCrashReporter.recordNonFatal(error, where = "export_build")
                analytics.logEvent(Events.exportFinished(_uiState.value.selectedFormat, success = false))
                _uiState.update { it.copy(isExporting = false) }
            }
        }
    }

    /** Amounts in the PDF use the same currency and grouping as the rest of the app. */
    fun formatAmount(value: Double): String = currencyFormatter.format(value = value)

    fun onExportDocumentCreated(success: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = false) }
            analytics.logEvent(Events.exportFinished(_uiState.value.selectedFormat, success))
            if (success) {
                _events.emit(ExportDataEvent.Completed)
            }
        }
    }
}

data class ExportDataUiState(
    val selectedDataType: ExportDataType = ExportDataType.ALL,
    val selectedDateRange: ExportDateRange = ExportDateRange.LAST_30_DAYS,
    val selectedFormat: ExportFormat = ExportFormat.PDF,
    val isExporting: Boolean = false,
)

sealed interface ExportDataEvent {
    data class RequestDocumentCreation(val payload: ExportPayload) : ExportDataEvent
    data object Completed : ExportDataEvent
}
