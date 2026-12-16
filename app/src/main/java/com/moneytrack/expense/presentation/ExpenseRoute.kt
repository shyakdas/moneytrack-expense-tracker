// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.presentation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.moneytrack.R
import com.moneytrack.crash.FirebaseCrashReporter
import com.moneytrack.expense.scheduler.RecurringExpenseScheduler
import com.moneytrack.insights.receipt.ReceiptScanner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun ExpenseRoute(
    onBackClick: () -> Unit,
    expenseId: Long? = null,
    draftId: String? = null,
) {
    val viewModel: ExpenseViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val context = LocalContext.current

    LaunchedEffect(viewModel, context) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is ExpenseEvent.Saved -> {
                    val recurringExpenseId = event.result.recurringExpenseId
                    val nextRunAtEpochMillis = event.result.nextRunAtEpochMillis
                    if (recurringExpenseId != null && nextRunAtEpochMillis != null) {
                        RecurringExpenseScheduler.schedule(
                            context = context,
                            recurringExpenseId = recurringExpenseId,
                            triggerAtMillis = nextRunAtEpochMillis,
                        )
                    }
                    onBackClick()
                }
            }
        }
    }

    LaunchedEffect(expenseId, viewModel) {
        viewModel.initializeEdit(expenseId)
    }

    LaunchedEffect(draftId, viewModel) {
        viewModel.initializeFromDraft(draftId)
    }

    val onScanReceiptClick = rememberReceiptScan(viewModel)

    ExpenseScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onContinueClick = viewModel::submitExpense,
        onAmountChanged = viewModel::onAmountChanged,
        onDescriptionChanged = viewModel::onDescriptionChanged,
        onAttachmentSelected = viewModel::onAttachmentSelected,
        onAttachmentRemoved = viewModel::onAttachmentRemoved,
        onRepeatConfigured = viewModel::onRepeatConfigured,
        onRepeatRemoved = viewModel::onRepeatRemoved,
        onCategorySelected = viewModel::onCategorySelected,
        onOccurredAtChanged = viewModel::onOccurredAtChanged,
        onPaymentMethodSelected = viewModel::onPaymentMethodSelected,
        onCreateCategory = viewModel::onCreateCategory,
        onScanReceiptClick = onScanReceiptClick,
    )
}

@Composable
private fun rememberReceiptScan(viewModel: ExpenseViewModel): (() -> Unit)? {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scanLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        val page = GmsDocumentScanningResult.fromActivityResultIntent(it.data)?.pages?.firstOrNull()?.imageUri
        if (it.resultCode != Activity.RESULT_OK || page == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val receipt = ReceiptScanner.read(context, page)
                viewModel.onReceiptScanned(receipt.scan, receipt.imageUri.toString(), receipt.imageName)
                if (receipt.scan.amount == null) {
                    Toast.makeText(context, R.string.receipt_scan_no_total, Toast.LENGTH_LONG).show()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (@Suppress("TooGenericExceptionCaught") error: Exception) {
                Log.w(RECEIPT_SCAN_TAG, "Receipt scan failed", error)
                FirebaseCrashReporter.recordNonFatal(error, where = "receipt_scan")
                Toast.makeText(context, R.string.receipt_scan_failed, Toast.LENGTH_LONG).show()
            }
        }
    }
    val host = context.findActivity() ?: return null
    return {
        ReceiptScanner.scannerClient()
            .getStartScanIntent(host)
            .addOnSuccessListener { sender -> scanLauncher.launch(IntentSenderRequest.Builder(sender).build()) }
            .addOnFailureListener {
                Toast.makeText(context, R.string.receipt_scan_unavailable, Toast.LENGTH_LONG).show()
            }
    }
}

private const val RECEIPT_SCAN_TAG = "ReceiptScan"

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
