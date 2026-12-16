// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneytrack.analytics.AnalyticsTracker
import com.moneytrack.analytics.Events
import com.moneytrack.analytics.NoOpAnalyticsTracker
import com.moneytrack.expense.domain.model.ExpenseCategory
import com.moneytrack.expense.domain.model.ExpenseSubmissionResult
import com.moneytrack.expense.domain.model.PaymentMethod
import com.moneytrack.expense.domain.model.RepeatFrequency
import com.moneytrack.expense.domain.model.RepeatSchedule
import com.moneytrack.expense.domain.model.SubmitExpenseRequest
import com.moneytrack.expense.domain.usecase.AddCategoryUseCase
import com.moneytrack.expense.domain.usecase.EnsureDefaultCategoriesUseCase
import com.moneytrack.expense.domain.usecase.ObserveCategoriesUseCase
import com.moneytrack.expense.domain.usecase.SubmitExpenseUseCase
import com.moneytrack.insights.data.PaymentDraftRepository
import com.moneytrack.locale.CurrencyFormatter
import com.moneytrack.receipt.ReceiptScan
import com.moneytrack.review.domain.NoReviewMoments
import com.moneytrack.review.domain.ReviewMoments
import com.moneytrack.settings.domain.usecase.ObserveAppCurrencyCodeUseCase
import com.moneytrack.transaction.domain.model.TransactionRecord
import com.moneytrack.transaction.domain.model.TransactionRecordType
import com.moneytrack.transaction.domain.repository.TransactionRepository
import com.moneytrack.voice.parser.VoiceExpenseParser
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlin.math.roundToLong
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
@Suppress("TooManyFunctions", "LongParameterList")
class ExpenseViewModel @Inject constructor(
    private val observeCategoriesUseCase: ObserveCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val ensureDefaultCategoriesUseCase: EnsureDefaultCategoriesUseCase,
    private val submitExpenseUseCase: SubmitExpenseUseCase,
    observeAppCurrencyCodeUseCase: ObserveAppCurrencyCodeUseCase,
    private val currencyFormatter: CurrencyFormatter,
    private val transactionRepository: TransactionRepository,
    private val paymentDraftRepository: PaymentDraftRepository,
    private val reviewMoments: ReviewMoments = NoReviewMoments,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ExpenseUiState(
            amountText = currencyFormatter.format(DEFAULT_AMOUNT_VALUE),
            isSubmitEnabled = false,
        ),
    )
    private val selectedCurrencyCode = MutableStateFlow(currencyFormatter.currentCurrencyCode())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()
    private val _events = Channel<ExpenseEvent>(capacity = Channel.BUFFERED)
    val events = _events.receiveAsFlow()
    private val voiceParser = VoiceExpenseParser()

    init {
        viewModelScope.launch {
            ensureDefaultCategoriesUseCase()
        }

        viewModelScope.launch {
            observeCategoriesUseCase().collect { categories ->
                _uiState.update { state ->
                    val pendingCategoryId = if (state.selectedCategoryId == null && state.pendingCategoryName != null) {
                        categories.firstOrNull { category ->
                            category.name.equals(state.pendingCategoryName, ignoreCase = true)
                        }?.id
                    } else {
                        null
                    }
                    val selectedCategoryId = when {
                        state.selectedCategoryId == null -> null
                        categories.any { it.id == state.selectedCategoryId } -> state.selectedCategoryId
                        else -> null
                    }
                    val resolvedCategoryId = pendingCategoryId ?: selectedCategoryId
                    state.copy(
                        categories = categories,
                        selectedCategoryId = resolvedCategoryId,
                        selectedCategory = categories.firstOrNull { category ->
                            category.id == resolvedCategoryId
                        },
                        pendingCategoryName = if (resolvedCategoryId != null) null else state.pendingCategoryName,
                    )
                }
            }
        }

        viewModelScope.launch {
            transactionRepository.observeRecentTransactions(RECENT_TRANSACTIONS_FOR_QUICK_PICKS).collect { recent ->
                _uiState.update { state -> state.copy(recentCategoryNames = recent.mostUsedExpenseCategories()) }
            }
        }

        viewModelScope.launch {
            observeAppCurrencyCodeUseCase().collect { currencyCode ->
                selectedCurrencyCode.update { currencyCode }
                _uiState.update { state ->
                    val amountValue = state.amountInput.toDoubleOrNull() ?: DEFAULT_AMOUNT_VALUE
                    state.copy(
                        amountText = currencyFormatter.format(
                            value = amountValue,
                            currencyCode = currencyCode,
                        ),
                    )
                }
            }
        }
    }

    fun onCategorySelected(categoryId: Long) {
        _uiState.update { state ->
            state.copy(
                selectedCategoryId = categoryId,
                selectedCategory = state.categories.firstOrNull { category ->
                    category.id == categoryId
                },
                pendingCategoryName = null,
            )
        }
    }

    fun onPaymentMethodSelected(paymentMethod: PaymentMethod?) {
        _uiState.update { state ->
            state.copy(
                paymentMethod = if (state.paymentMethod == paymentMethod) null else paymentMethod,
            )
        }
    }

    /**
     * Picks the category typed in the category search, adding it first when it's new. The new one is selected
     * once it shows up in the observed list, through pendingCategoryName, the same way voice does it.
     */
    fun onCreateCategory(name: String) {
        val trimmed = name.trim().take(CATEGORY_NAME_MAX_LENGTH)
        if (trimmed.isBlank()) return
        val existing = _uiState.value.categories.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
        if (existing != null) {
            onCategorySelected(existing.id)
            return
        }
        _uiState.update { state ->
            state.copy(selectedCategoryId = null, selectedCategory = null, pendingCategoryName = trimmed)
        }
        viewModelScope.launch { addCategoryUseCase(trimmed) }
        analytics.logEvent(Events.categoryCreated(source = "manual"))
    }

    /** Fills the form from a spoken sentence. Fields the sentence doesn't mention keep what was already there. */
    fun onVoiceTranscript(transcript: String) {
        val draft = voiceParser.parse(
            transcript = transcript,
            categoryNames = _uiState.value.categories.map(ExpenseCategory::name),
            nowEpochMillis = System.currentTimeMillis(),
        )
        if (draft.note.isBlank()) return
        analytics.logEvent(Events.voiceEntryUsed(filledAmount = draft.amount != null))
        draft.amount?.let { amount -> onAmountChanged(amount.roundToLong().toString()) }
        val newCategoryName = draft.newCategoryName
            ?.takeIf { name -> _uiState.value.categories.none { it.name.equals(name, ignoreCase = true) } }
        _uiState.update { state ->
            val category = (draft.categoryName ?: draft.newCategoryName)?.let { name ->
                state.categories.firstOrNull { it.name.equals(name, ignoreCase = true) }
            }
            state.copy(
                selectedCategoryId = category?.id ?: state.selectedCategoryId.takeIf { newCategoryName == null },
                selectedCategory = category ?: state.selectedCategory.takeIf { newCategoryName == null },
                pendingCategoryName = when {
                    category != null -> null
                    newCategoryName != null -> newCategoryName
                    else -> state.pendingCategoryName
                },
                paymentMethod = draft.paymentMethod ?: state.paymentMethod,
                occurredAtEpochMillis = if (draft.dateWasSpoken) {
                    draft.occurredAtEpochMillis
                } else {
                    state.occurredAtEpochMillis
                },
                description = draft.note.take(VOICE_NOTE_MAX_LENGTH),
            )
        }
        // The new category is selected once it shows up in the observed list, through pendingCategoryName.
        if (newCategoryName != null) {
            viewModelScope.launch { addCategoryUseCase(newCategoryName) }
            analytics.logEvent(Events.categoryCreated(source = "voice"))
        }
    }

    /** Fills the form from a payment alert the user chose to add. The draft is removed once the expense is saved. */
    fun initializeFromDraft(draftId: String?) {
        if (draftId == null || _uiState.value.draftId == draftId) return
        viewModelScope.launch {
            val draft = paymentDraftRepository.get(draftId) ?: return@launch
            onAmountChanged(draft.amount.roundToLong().toString())
            _uiState.update { state ->
                state.copy(
                    draftId = draft.id,
                    description = draft.merchant.orEmpty().take(VOICE_NOTE_MAX_LENGTH),
                    paymentMethod = draft.paymentMethod ?: state.paymentMethod,
                    occurredAtEpochMillis = draft.postedAtEpochMillis,
                )
            }
        }
    }

    /**
     * Fills the form from a scanned receipt and attaches its photo. The total, shop name and date are filled only
     * when the receipt showed them, and a note already typed is kept.
     */
    fun onReceiptScanned(
        scan: ReceiptScan,
        imageUriString: String,
        imageName: String,
    ) {
        analytics.logEvent(Events.receiptScanned(foundAmount = scan.amount != null))
        scan.amount?.let { amount -> onAmountChanged(amount.roundToLong().toString()) }
        _uiState.update { state ->
            state.copy(
                description = state.description.ifBlank { scan.merchant.orEmpty().take(VOICE_NOTE_MAX_LENGTH) },
                occurredAtEpochMillis = scan.occurredAtEpochMillis ?: state.occurredAtEpochMillis,
                attachment = ExpenseAttachmentUiState(
                    uriString = imageUriString,
                    name = imageName,
                    type = ExpenseAttachmentType.IMAGE,
                ),
            )
        }
    }

    fun initializeEdit(expenseId: Long?) {
        if (expenseId == null) return

        viewModelScope.launch {
            val transaction = transactionRepository.getTransactionById(expenseId) ?: return@launch
            if (transaction.type != TransactionRecordType.EXPENSE) return@launch

            val amountInput = normalizeAmountInput(transaction.amount)
            val repeatSchedule = transactionRepository.getRepeatScheduleForTransaction(expenseId)
            val amountValue = amountInput.toDoubleOrNull() ?: DEFAULT_AMOUNT_VALUE
            val savedCategoryCandidates = listOf(transaction.category, transaction.title)
                .map(String::trim)
                .filter(String::isNotBlank)

            _uiState.update { state ->
                val matchedCategory = state.categories.firstOrNull { category ->
                    savedCategoryCandidates.any { savedName ->
                        category.name.equals(savedName, ignoreCase = true)
                    }
                }
                state.copy(
                    editingExpenseId = transaction.id,
                    isEditMode = true,
                    pendingCategoryName = transaction.category,
                    selectedCategoryId = matchedCategory?.id,
                    selectedCategory = matchedCategory,
                    description = transaction.note.orEmpty(),
                    attachment = transaction.toAttachmentUiState(),
                    amountInput = amountInput,
                    amountText = currencyFormatter.format(
                        value = amountValue,
                        currencyCode = selectedCurrencyCode.value,
                    ),
                    isSubmitEnabled = amountValue > DEFAULT_AMOUNT_VALUE,
                    occurredAtEpochMillis = transaction.occurredAtEpochMillis,
                    repeatSchedule = repeatSchedule?.toUi(),
                    paymentMethod = transaction.paymentMethod,
                )
            }
        }
    }

    fun onDescriptionChanged(input: String) {
        _uiState.update { state ->
            state.copy(description = input)
        }
    }

    fun onAttachmentSelected(
        uriString: String,
        name: String,
        type: ExpenseAttachmentType,
    ) {
        analytics.logEvent(Events.attachmentAdded(type))
        _uiState.update { state ->
            state.copy(
                attachment = ExpenseAttachmentUiState(
                    uriString = uriString,
                    name = name,
                    type = type,
                ),
            )
        }
    }

    fun onAttachmentRemoved() {
        analytics.logEvent(Events.attachmentRemoved)
        _uiState.update { state ->
            state.copy(attachment = null)
        }
    }

    fun onRepeatConfigured(
        frequency: RepeatFrequency,
        endAtEpochMillis: Long,
    ) {
        analytics.logEvent(Events.repeatSet(frequency))
        _uiState.update { state ->
            state.copy(
                repeatSchedule = ExpenseRepeatUiState(
                    frequency = frequency,
                    endAtEpochMillis = endAtEpochMillis,
                ),
            )
        }
    }

    fun onRepeatRemoved() {
        analytics.logEvent(Events.repeatRemoved)
        _uiState.update { state ->
            state.copy(repeatSchedule = null)
        }
    }

    fun onAmountChanged(input: String) {
        val digitsOnly = input.filter(Char::isDigit).take(MAX_AMOUNT_LENGTH)
        val amountValue = digitsOnly.toDoubleOrNull() ?: DEFAULT_AMOUNT_VALUE
        _uiState.update { state ->
            state.copy(
                amountInput = digitsOnly,
                amountText = currencyFormatter.format(
                    value = amountValue,
                    currencyCode = selectedCurrencyCode.value,
                ),
                isSubmitEnabled = amountValue > DEFAULT_AMOUNT_VALUE,
            )
        }
    }

    fun submitExpense() {
        val editExpenseId = _uiState.value.editingExpenseId
        if (editExpenseId != null) {
            submitExpenseEdit(editExpenseId)
            return
        }

        val request = _uiState.value.toSubmitExpenseRequest() ?: return

        val draftId = _uiState.value.draftId
        val savedEvent = _uiState.value.savedEvent(isEdit = false)
        viewModelScope.launch {
            val result = submitExpenseUseCase(request)
            draftId?.let { paymentDraftRepository.remove(it) }
            analytics.logEvent(savedEvent)
            _events.send(ExpenseEvent.Saved(result))
            reviewMoments.onExpenseSaved()
        }
    }

    private fun submitExpenseEdit(expenseId: Long) {
        val state = _uiState.value
        val amount = state.amountInput.toDoubleOrNull() ?: return
        if (amount <= DEFAULT_AMOUNT_VALUE) return
        val categoryName = state.resolvedCategoryName()

        viewModelScope.launch {
            val result = transactionRepository.updateExpenseTransaction(
                id = expenseId,
                amount = amount,
                note = state.description,
                category = categoryName,
                attachmentUri = state.attachment?.uriString,
                attachmentName = state.attachment?.name,
                attachmentType = state.attachment?.type?.name,
                occurredAtEpochMillis = state.occurredAtEpochMillis,
                repeatSchedule = state.repeatSchedule?.toDomain(),
                paymentMethod = state.paymentMethod,
            )
            analytics.logEvent(state.savedEvent(isEdit = true))
            _events.send(ExpenseEvent.Saved(result))
        }
    }

    fun onOccurredAtChanged(occurredAtEpochMillis: Long) {
        _uiState.update { state ->
            state.copy(occurredAtEpochMillis = occurredAtEpochMillis)
        }
    }
}

data class ExpenseUiState(
    val categories: List<ExpenseCategory> = emptyList(),
    val selectedCategoryId: Long? = null,
    val selectedCategory: ExpenseCategory? = null,
    val description: String = "",
    val amountInput: String = "",
    val amountText: String = "",
    val isSubmitEnabled: Boolean = false,
    val attachment: ExpenseAttachmentUiState? = null,
    val repeatSchedule: ExpenseRepeatUiState? = null,
    val occurredAtEpochMillis: Long = Calendar.getInstance().timeInMillis,
    val isEditMode: Boolean = false,
    val editingExpenseId: Long? = null,
    val pendingCategoryName: String? = null,
    val paymentMethod: PaymentMethod? = null,
    /** Category names from recent expenses, most used first, so the quick picks show what's actually used. */
    val recentCategoryNames: List<String> = emptyList(),
    /** The payment alert this expense came from, removed from the review list once saved. */
    val draftId: String? = null,
)

private const val DEFAULT_AMOUNT_VALUE = 0.0
private const val MAX_AMOUNT_LENGTH = 9
private const val DEFAULT_EXPENSE_CATEGORY = "Expense"
private const val DEFAULT_ATTACHMENT_NAME = "Attachment"
private const val VOICE_NOTE_MAX_LENGTH = 120
private const val CATEGORY_NAME_MAX_LENGTH = 40
private const val RECENT_TRANSACTIONS_FOR_QUICK_PICKS = 200

/** Expense categories by how often they appear, ties broken by which was used most recently. */
internal fun List<TransactionRecord>.mostUsedExpenseCategories(): List<String> {
    val expenses = filter { it.type == TransactionRecordType.EXPENSE && it.category.isNotBlank() }
    val lastUsed = mutableMapOf<String, Long>()
    val counts = mutableMapOf<String, Int>()
    val displayNames = mutableMapOf<String, String>()
    expenses.forEach { record ->
        val key = record.category.trim().lowercase()
        counts[key] = (counts[key] ?: 0) + 1
        if (record.occurredAtEpochMillis >= (lastUsed[key] ?: Long.MIN_VALUE)) {
            lastUsed[key] = record.occurredAtEpochMillis
            displayNames[key] = record.category.trim()
        }
    }
    return counts.keys
        .sortedWith(compareByDescending<String> { counts.getValue(it) }.thenByDescending { lastUsed.getValue(it) })
        .map(displayNames::getValue)
}

private fun normalizeAmountInput(value: Double): String {
    val normalized = if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        value.toString().replace(".", "")
    }
    return normalized.take(MAX_AMOUNT_LENGTH)
}

data class ExpenseAttachmentUiState(
    val uriString: String,
    val name: String,
    val type: ExpenseAttachmentType,
)

enum class ExpenseAttachmentType {
    IMAGE,
    DOCUMENT,
}

data class ExpenseRepeatUiState(
    val frequency: RepeatFrequency,
    val endAtEpochMillis: Long,
)

sealed interface ExpenseEvent {
    data class Saved(
        val result: ExpenseSubmissionResult,
    ) : ExpenseEvent
}

private fun ExpenseRepeatUiState.toDomain(): RepeatSchedule = RepeatSchedule(
    frequency = frequency,
    endAtEpochMillis = endAtEpochMillis,
)

private fun RepeatSchedule.toUi(): ExpenseRepeatUiState = ExpenseRepeatUiState(
    frequency = frequency,
    endAtEpochMillis = endAtEpochMillis,
)

/**
 * The chosen category, or one that voice named and is still being added (like "Cigarette" from "cigarette 50"),
 * so a quick Save doesn't file the expense under the default category.
 */
private fun ExpenseUiState.savedEvent(isEdit: Boolean) = Events.expenseSaved(
    isEdit = isEdit,
    paymentMethod = paymentMethod,
    hasAttachment = attachment != null,
    repeats = repeatSchedule != null,
    fromPaymentAlert = draftId != null,
)

private fun ExpenseUiState.resolvedCategoryName(): String =
    selectedCategory?.name ?: pendingCategoryName?.takeIf(String::isNotBlank) ?: DEFAULT_EXPENSE_CATEGORY

private fun ExpenseUiState.toSubmitExpenseRequest(): SubmitExpenseRequest? {
    val amount = amountInput.toDoubleOrNull()
    val categoryName = resolvedCategoryName()
    return if (amount != null && amount > DEFAULT_AMOUNT_VALUE) {
        SubmitExpenseRequest(
            amount = amount,
            description = description,
            category = categoryName,
            occurredAtEpochMillis = occurredAtEpochMillis,
            attachmentUri = attachment?.uriString,
            attachmentName = attachment?.name,
            attachmentType = attachment?.type?.name,
            repeatSchedule = repeatSchedule?.toDomain(),
            paymentMethod = paymentMethod,
        )
    } else {
        null
    }
}

private fun com.moneytrack.transaction.domain.model.TransactionRecord.toAttachmentUiState():
    ExpenseAttachmentUiState? {
    val uri = attachmentUri ?: return null
    val type = attachmentType?.let { raw ->
        runCatching { ExpenseAttachmentType.valueOf(raw) }.getOrNull()
    } ?: ExpenseAttachmentType.IMAGE
    val name = attachmentName ?: DEFAULT_ATTACHMENT_NAME
    return ExpenseAttachmentUiState(
        uriString = uri,
        name = name,
        type = type,
    )
}
