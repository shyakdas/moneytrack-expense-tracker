// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.presentation

import com.moneytrack.analytics.FakeAnalyticsTracker
import com.moneytrack.expense.domain.model.ExpenseCategory
import com.moneytrack.expense.domain.model.ExpenseSubmissionResult
import com.moneytrack.expense.domain.model.PaymentMethod
import com.moneytrack.expense.domain.model.RecurringExpenseSchedule
import com.moneytrack.expense.domain.model.RepeatFrequency
import com.moneytrack.expense.domain.model.RepeatSchedule
import com.moneytrack.expense.domain.model.SubmitExpenseRequest
import com.moneytrack.expense.domain.repository.CategoryRepository
import com.moneytrack.expense.domain.repository.ExpenseRepository
import com.moneytrack.expense.domain.usecase.AddCategoryUseCase
import com.moneytrack.expense.domain.usecase.EnsureDefaultCategoriesUseCase
import com.moneytrack.expense.domain.usecase.ObserveCategoriesUseCase
import com.moneytrack.expense.domain.usecase.SubmitExpenseUseCase
import com.moneytrack.insights.data.PaymentDraftRepository
import com.moneytrack.locale.AppCurrencyManager
import com.moneytrack.locale.CountryProvider
import com.moneytrack.locale.CurrencyCatalog
import com.moneytrack.locale.CurrencyFormatter
import com.moneytrack.payment.PaymentAlert
import com.moneytrack.payment.PaymentDraft
import com.moneytrack.receipt.ReceiptScan
import com.moneytrack.review.domain.ReviewMoments
import com.moneytrack.settings.domain.repository.CurrencyPreferenceRepository
import com.moneytrack.settings.domain.usecase.ObserveAppCurrencyCodeUseCase
import com.moneytrack.settings.domain.usecase.ObserveSelectedCurrencyCodeUseCase
import com.moneytrack.settings.domain.usecase.SaveSelectedCurrencyCodeUseCase
import com.moneytrack.testutil.MainDispatcherRule
import com.moneytrack.transaction.domain.model.TransactionRecord
import com.moneytrack.transaction.domain.model.TransactionRecordType
import com.moneytrack.transaction.domain.repository.TransactionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun submitExpense_withoutCategory_usesDefaultExpenseCategory() = runTest {
        val expenseRepository = FakeExpenseRepository()
        val viewModel = createViewModel(expenseRepository = expenseRepository)

        viewModel.onAmountChanged("2500")
        advanceUntilIdle()
        viewModel.submitExpense()
        advanceUntilIdle()

        val request = expenseRepository.lastRequest
        assertNotNull(request)
        assertEquals(2500.0, request?.amount ?: 0.0, 0.0)
        assertEquals("Expense", request?.category)
        assertTrue(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun paymentDraft_fillsTheFormAndIsRemovedOnceSaved() = runTest {
        val expenseRepository = FakeExpenseRepository()
        val drafts = FakePaymentDraftRepository(
            PaymentDraft("d1", 249.6, "Swiggy", PaymentMethod.UPI, 1_797_087_600_000L),
        )
        val viewModel = createViewModel(expenseRepository = expenseRepository, paymentDraftRepository = drafts)

        viewModel.initializeFromDraft("d1")
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals("250", state.amountInput)
        assertEquals("Swiggy", state.description)
        assertEquals(PaymentMethod.UPI, state.paymentMethod)
        assertEquals(1_797_087_600_000L, state.occurredAtEpochMillis)

        viewModel.submitExpense()
        advanceUntilIdle()
        assertEquals(250.0, expenseRepository.lastRequest?.amount ?: 0.0, 0.0)
        assertTrue(drafts.removed.contains("d1"))
    }

    @Test
    fun receiptScan_fillsAmountShopAndDate_andKeepsATypedNote() = runTest {
        val viewModel = createViewModel(expenseRepository = FakeExpenseRepository())

        viewModel.onDescriptionChanged("Team lunch")
        viewModel.onReceiptScanned(
            scan = ReceiptScan(amount = 1180.0, merchant = "Cafe Mocha", occurredAtEpochMillis = 1_796_000_000_000L),
            imageUriString = "content://receipt",
            imageName = "receipt.jpg",
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("1180", state.amountInput)
        assertEquals("Team lunch", state.description)
        assertEquals(1_796_000_000_000L, state.occurredAtEpochMillis)
        assertEquals(ExpenseAttachmentType.IMAGE, state.attachment?.type)
        assertEquals("content://receipt", state.attachment?.uriString)
    }

    @Test
    fun submitExpense_withSelectedCategoryAndRepeat_includesOptionalFields() = runTest {
        val expenseRepository = FakeExpenseRepository()
        val categoryRepository = FakeCategoryRepository()
        val viewModel = createViewModel(
            expenseRepository = expenseRepository,
            categoryRepository = categoryRepository,
        )
        val category = ExpenseCategory(
            id = 4L,
            name = "Food",
            colorHex = "#FD3C4A",
            sortOrder = 0,
            isDefault = true,
        )

        categoryRepository.emitCategories(listOf(category))
        advanceUntilIdle()
        viewModel.onCategorySelected(category.id)
        viewModel.onDescriptionChanged("Dinner")
        viewModel.onRepeatConfigured(
            frequency = RepeatFrequency.MONTHLY,
            endAtEpochMillis = 1_767_132_799_999L,
        )
        viewModel.onAmountChanged("3400")
        advanceUntilIdle()
        viewModel.submitExpense()
        advanceUntilIdle()

        val request = expenseRepository.lastRequest
        assertNotNull(request)
        assertEquals("Food", request?.category)
        assertEquals("Dinner", request?.description)
        assertEquals(RepeatFrequency.MONTHLY, request?.repeatSchedule?.frequency)
    }

    @Test
    fun submitExpense_withZeroAmount_doesNotSaveExpense() = runTest {
        val expenseRepository = FakeExpenseRepository()
        val viewModel = createViewModel(expenseRepository = expenseRepository)

        viewModel.onAmountChanged("0")
        advanceUntilIdle()
        viewModel.submitExpense()
        advanceUntilIdle()

        assertEquals(null, expenseRepository.lastRequest)
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun onAmountChanged_updatesFormattedAmountAndSubmitState() = runTest {
        val viewModel = createViewModel(expenseRepository = FakeExpenseRepository())

        viewModel.onAmountChanged("250000")
        advanceUntilIdle()

        assertEquals("$250,000", viewModel.uiState.value.amountText)
        assertTrue(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun onAttachmentSelectedAndRemoved_updatesUiState() = runTest {
        val viewModel = createViewModel(expenseRepository = FakeExpenseRepository())

        viewModel.onAttachmentSelected(
            uriString = "content://receipt",
            name = "receipt.pdf",
            type = ExpenseAttachmentType.DOCUMENT,
        )
        advanceUntilIdle()
        assertEquals("receipt.pdf", viewModel.uiState.value.attachment?.name)

        viewModel.onAttachmentRemoved()
        advanceUntilIdle()
        assertEquals(null, viewModel.uiState.value.attachment)
    }

    @Test
    fun onRepeatRemoved_clearsConfiguredRepeatState() = runTest {
        val viewModel = createViewModel(expenseRepository = FakeExpenseRepository())

        viewModel.onRepeatConfigured(
            frequency = RepeatFrequency.WEEKLY,
            endAtEpochMillis = 1_767_132_799_999L,
        )
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.repeatSchedule)

        viewModel.onRepeatRemoved()
        advanceUntilIdle()
        assertEquals(null, viewModel.uiState.value.repeatSchedule)
    }

    @Test
    fun submitExpense_emitsSavedEvent() = runTest {
        val expenseRepository = FakeExpenseRepository()
        val viewModel = createViewModel(expenseRepository = expenseRepository)
        val eventDeferred = async { viewModel.events.first() }

        viewModel.onAmountChanged("1800")
        advanceUntilIdle()
        viewModel.submitExpense()
        advanceUntilIdle()

        val event = eventDeferred.await()
        assertTrue(event is ExpenseEvent.Saved)
    }

    @Test
    fun onVoiceTranscript_fillsAmountCategoryPaymentAndNote() = runTest {
        val expenseRepository = FakeExpenseRepository()
        val categoryRepository = FakeCategoryRepository()
        val viewModel = createViewModel(
            expenseRepository = expenseRepository,
            categoryRepository = categoryRepository,
        )
        val food = ExpenseCategory(id = 4L, name = "Food", colorHex = "#FD3C4A", sortOrder = 0, isDefault = true)
        categoryRepository.emitCategories(listOf(food))
        advanceUntilIdle()

        viewModel.onVoiceTranscript("Spent 250 on lunch with GPay")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("250", state.amountInput)
        assertEquals(food.id, state.selectedCategoryId)
        assertEquals(PaymentMethod.GPAY, state.paymentMethod)
        assertEquals("Spent 250 on lunch with GPay", state.description)

        viewModel.submitExpense()
        advanceUntilIdle()
        assertEquals(PaymentMethod.GPAY, expenseRepository.lastRequest?.paymentMethod)
    }

    @Test
    fun onVoiceTranscript_withUnknownCategory_createsAndSelectsIt() = runTest {
        val categoryRepository = FakeCategoryRepository()
        val viewModel = createViewModel(
            expenseRepository = FakeExpenseRepository(),
            categoryRepository = categoryRepository,
        )
        val food = ExpenseCategory(id = 4L, name = "Food", colorHex = "#FD3C4A", sortOrder = 0, isDefault = true)
        categoryRepository.emitCategories(listOf(food))
        advanceUntilIdle()

        viewModel.onVoiceTranscript("spent 50 on cigarettes by cash")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf("Cigarettes"), categoryRepository.addedNames)
        assertEquals("Cigarettes", state.selectedCategory?.name)
        assertEquals("50", state.amountInput)
        assertEquals(PaymentMethod.CASH, state.paymentMethod)
    }

    @Test
    fun onVoiceTranscript_withCategoryThatAlreadyExists_doesNotCreateAnother() = runTest {
        val categoryRepository = FakeCategoryRepository()
        val viewModel = createViewModel(
            expenseRepository = FakeExpenseRepository(),
            categoryRepository = categoryRepository,
        )
        val pets = ExpenseCategory(id = 9L, name = "Pets", colorHex = "#7F3DFF", sortOrder = 0, isDefault = false)
        categoryRepository.emitCategories(listOf(pets))
        advanceUntilIdle()

        viewModel.onVoiceTranscript("300 for pets")
        advanceUntilIdle()

        assertTrue(categoryRepository.addedNames.isEmpty())
        assertEquals(pets.id, viewModel.uiState.value.selectedCategoryId)
    }

    @Test
    fun onVoiceTranscript_withoutAmount_doesNotCreateCategory() = runTest {
        val categoryRepository = FakeCategoryRepository()
        val viewModel = createViewModel(
            expenseRepository = FakeExpenseRepository(),
            categoryRepository = categoryRepository,
        )
        advanceUntilIdle()

        viewModel.onVoiceTranscript("bought something nice")
        advanceUntilIdle()

        assertTrue(categoryRepository.addedNames.isEmpty())
        assertEquals(null, viewModel.uiState.value.selectedCategoryId)
    }

    @Test
    fun paymentMethod_selectingAgainClearsIt() = runTest {
        val viewModel = createViewModel(expenseRepository = FakeExpenseRepository())
        advanceUntilIdle()

        viewModel.onPaymentMethodSelected(PaymentMethod.CASH)
        assertEquals(PaymentMethod.CASH, viewModel.uiState.value.paymentMethod)

        viewModel.onPaymentMethodSelected(PaymentMethod.CASH)
        assertEquals(null, viewModel.uiState.value.paymentMethod)
    }

    @Test
    fun onCreateCategory_addsANewOne_andSelectsItOnceListed() = runTest {
        val categoryRepository = FakeCategoryRepository()
        val viewModel = createViewModel(FakeExpenseRepository(), categoryRepository)
        val food = ExpenseCategory(id = 4L, name = "Food", colorHex = "#FD3C4A", sortOrder = 0, isDefault = true)
        categoryRepository.emitCategories(listOf(food))
        advanceUntilIdle()

        viewModel.onCreateCategory("  Bike Repair ")
        advanceUntilIdle()

        assertEquals(listOf("Bike Repair"), categoryRepository.addedNames)
        assertEquals("Bike Repair", viewModel.uiState.value.selectedCategory?.name)
    }

    @Test
    fun onCreateCategory_withAnExistingName_selectsItWithoutAddingAnother() = runTest {
        val categoryRepository = FakeCategoryRepository()
        val viewModel = createViewModel(FakeExpenseRepository(), categoryRepository)
        val food = ExpenseCategory(id = 4L, name = "Food", colorHex = "#FD3C4A", sortOrder = 0, isDefault = true)
        categoryRepository.emitCategories(listOf(food))
        advanceUntilIdle()

        viewModel.onCreateCategory("food")
        advanceUntilIdle()

        assertTrue(categoryRepository.addedNames.isEmpty())
        assertEquals(food.id, viewModel.uiState.value.selectedCategoryId)
    }

    @Test
    fun recentCategoryNames_listTheMostUsedExpenseCategoriesFirst() = runTest {
        val rows = listOf(
            savedExpense().copy(id = 1L, category = "Food", occurredAtEpochMillis = 1L),
            savedExpense().copy(id = 2L, category = "Charger", occurredAtEpochMillis = 5L),
            savedExpense().copy(id = 3L, category = "food", occurredAtEpochMillis = 3L),
            savedExpense().copy(id = 4L, category = "Rent", occurredAtEpochMillis = 9L),
            savedExpense().copy(id = 5L, category = "Salary", type = TransactionRecordType.INCOME),
        )
        val viewModel = createViewModel(
            expenseRepository = FakeExpenseRepository(),
            transactionRepository = FakeTransactionRepository(rows),
        )
        advanceUntilIdle()

        assertEquals(listOf("food", "Rent", "Charger"), viewModel.uiState.value.recentCategoryNames)
    }

    @Test
    fun voiceNewCategory_savedBeforeItIsListed_staysInThatCategory() = runTest {
        val categoryRepository = FakeCategoryRepository().apply { holdNewCategories = true }
        val expenseRepository = FakeExpenseRepository()
        val viewModel = createViewModel(expenseRepository, categoryRepository)
        val food = ExpenseCategory(id = 4L, name = "Food", colorHex = "#FD3C4A", sortOrder = 0, isDefault = true)
        categoryRepository.emitCategories(listOf(food))
        advanceUntilIdle()

        viewModel.onVoiceTranscript("cigarette pe 40 rupees")
        advanceUntilIdle()
        viewModel.submitExpense()
        advanceUntilIdle()

        assertEquals(listOf("Cigarette"), categoryRepository.addedNames)
        assertEquals("Cigarette", expenseRepository.lastRequest?.category)
        assertEquals(40.0, expenseRepository.lastRequest?.amount ?: 0.0, 0.0)
    }

    @Test
    fun voiceThenPickingAnotherCategory_usesThePickedOne() = runTest {
        val categoryRepository = FakeCategoryRepository().apply { holdNewCategories = true }
        val expenseRepository = FakeExpenseRepository()
        val viewModel = createViewModel(expenseRepository, categoryRepository)
        val food = ExpenseCategory(id = 4L, name = "Food", colorHex = "#FD3C4A", sortOrder = 0, isDefault = true)
        categoryRepository.emitCategories(listOf(food))
        advanceUntilIdle()

        viewModel.onVoiceTranscript("cigarette pe 40 rupees")
        viewModel.onCategorySelected(food.id)
        viewModel.submitExpense()
        advanceUntilIdle()

        assertEquals("Food", expenseRepository.lastRequest?.category)
    }

    @Test
    fun editingAnExpense_loadsItsFields() = runTest {
        val food = ExpenseCategory(id = 4L, name = "Food", colorHex = "#FD3C4A", sortOrder = 0, isDefault = true)
        val categoryRepository = FakeCategoryRepository().apply { emitCategories(listOf(food)) }
        val repeat = RepeatSchedule(RepeatFrequency.MONTHLY, endAtEpochMillis = 9_000_000L)
        val viewModel = createViewModel(
            expenseRepository = FakeExpenseRepository(),
            categoryRepository = categoryRepository,
            transactionRepository = FakeTransactionRepository(listOf(savedExpense()), savedRepeat = repeat),
        )
        advanceUntilIdle()

        viewModel.initializeEdit(expenseId = 11L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isEditMode)
        assertEquals("480", state.amountInput)
        assertEquals(food.id, state.selectedCategoryId)
        assertEquals("Dinner", state.description)
        assertEquals(PaymentMethod.CARD, state.paymentMethod)
        assertEquals("bill.pdf", state.attachment?.name)
        assertEquals(ExpenseAttachmentType.DOCUMENT, state.attachment?.type)
        assertEquals(RepeatFrequency.MONTHLY, state.repeatSchedule?.frequency)
        assertTrue(state.isSubmitEnabled)
    }

    @Test
    fun savingAnEdit_updatesTheSameExpense_andHandsBackTheRepeatForItsAlarm() = runTest {
        val expenseRepository = FakeExpenseRepository()
        val transactionRepository = FakeTransactionRepository(listOf(savedExpense()))
        val viewModel = createViewModel(expenseRepository, transactionRepository = transactionRepository)
        advanceUntilIdle()
        viewModel.initializeEdit(expenseId = 11L)
        advanceUntilIdle()
        val saved = async { viewModel.events.first() }

        viewModel.onAmountChanged("520")
        viewModel.onRepeatConfigured(RepeatFrequency.WEEKLY, endAtEpochMillis = 9_000_000L)
        viewModel.submitExpense()
        advanceUntilIdle()

        val update = transactionRepository.lastUpdate
        assertEquals(11L, update?.id)
        assertEquals(520.0, update?.amount ?: 0.0, 0.0)
        assertEquals("Food", update?.category)
        assertEquals(RepeatFrequency.WEEKLY, update?.repeatSchedule?.frequency)
        assertEquals(null, expenseRepository.lastRequest)
        assertEquals(77L, (saved.await() as ExpenseEvent.Saved).result.recurringExpenseId)
    }

    @Test
    fun editingWithNoAmount_isNotSaved() = runTest {
        val transactionRepository = FakeTransactionRepository(listOf(savedExpense()))
        val viewModel = createViewModel(FakeExpenseRepository(), transactionRepository = transactionRepository)
        advanceUntilIdle()
        viewModel.initializeEdit(expenseId = 11L)
        advanceUntilIdle()

        viewModel.onAmountChanged("")
        viewModel.submitExpense()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSubmitEnabled)
        assertEquals(null, transactionRepository.lastUpdate)
    }

    @Test
    fun incomeAndMissingRows_doNotOpenInTheExpenseEditor() = runTest {
        val income = savedExpense().copy(id = 12L, type = TransactionRecordType.INCOME)
        val viewModel = createViewModel(
            FakeExpenseRepository(),
            transactionRepository = FakeTransactionRepository(listOf(income)),
        )
        advanceUntilIdle()

        viewModel.initializeEdit(expenseId = 12L)
        viewModel.initializeEdit(expenseId = 404L)
        viewModel.initializeEdit(expenseId = null)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isEditMode)
        assertEquals("", viewModel.uiState.value.amountInput)
    }

    @Test
    fun amount_keepsDigitsOnly_andAtMostNineOfThem() = runTest {
        val viewModel = createViewModel(FakeExpenseRepository())
        advanceUntilIdle()

        viewModel.onAmountChanged("1,23a4.5")
        assertEquals("12345", viewModel.uiState.value.amountInput)

        viewModel.onAmountChanged("12345678901")
        assertEquals("123456789", viewModel.uiState.value.amountInput)

        viewModel.onAmountChanged("000")
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun submitExpense_newExpense_reportsAReviewMoment() = runTest {
        var moments = 0
        val viewModel = createViewModel(
            expenseRepository = FakeExpenseRepository(),
            reviewMoments = ReviewMoments { moments++ },
        )

        viewModel.onAmountChanged("120")
        viewModel.submitExpense()
        advanceUntilIdle()

        assertEquals(1, moments)
    }

    @Test
    fun submitExpense_editingAnExpense_doesNotReportAReviewMoment() = runTest {
        var moments = 0
        val viewModel = createViewModel(
            expenseRepository = FakeExpenseRepository(),
            transactionRepository = FakeTransactionRepository(saved = listOf(savedExpense())),
            reviewMoments = ReviewMoments { moments++ },
        )
        advanceUntilIdle()

        viewModel.initializeEdit(expenseId = 11L)
        advanceUntilIdle()
        viewModel.submitExpense()
        advanceUntilIdle()

        assertEquals(0, moments)
    }

    @Test
    fun submitExpense_logsExpenseSavedWithoutTheUsersText() = runTest {
        val analytics = FakeAnalyticsTracker()
        val viewModel = createViewModel(expenseRepository = FakeExpenseRepository(), analytics = analytics)

        viewModel.onAmountChanged("120")
        viewModel.onDescriptionChanged("Dinner with Asha")
        viewModel.onPaymentMethodSelected(PaymentMethod.CARD)
        viewModel.submitExpense()
        advanceUntilIdle()

        val saved = analytics.events.single { it.name == "expense_saved" }
        assertEquals("new", saved.params["source"])
        assertEquals("card", saved.params["payment_method"])
        assertEquals("false", saved.params["has_attachment"])
        assertFalse(saved.params.values.any { it.contains("Dinner") || it.contains("120") })
    }

    @Test
    fun submitExpense_editingAnExpense_logsAnEdit() = runTest {
        val analytics = FakeAnalyticsTracker()
        val viewModel = createViewModel(
            expenseRepository = FakeExpenseRepository(),
            transactionRepository = FakeTransactionRepository(saved = listOf(savedExpense())),
            analytics = analytics,
        )
        advanceUntilIdle()

        viewModel.initializeEdit(expenseId = 11L)
        advanceUntilIdle()
        viewModel.submitExpense()
        advanceUntilIdle()

        val saved = analytics.events.single { it.name == "expense_saved" }
        assertEquals("edit", saved.params["source"])
        assertEquals("true", saved.params["has_attachment"])
    }

    private fun savedExpense() = TransactionRecord(
        id = 11L,
        title = "Food",
        note = "Dinner",
        amount = 480.0,
        type = TransactionRecordType.EXPENSE,
        category = "Food",
        attachmentUri = "content://bill",
        attachmentName = "bill.pdf",
        attachmentType = "DOCUMENT",
        occurredAtEpochMillis = 1_700_000_000_000L,
        paymentMethod = PaymentMethod.CARD,
    )

    @Suppress("LongParameterList")
    private fun createViewModel(
        expenseRepository: FakeExpenseRepository,
        categoryRepository: FakeCategoryRepository = FakeCategoryRepository(),
        transactionRepository: FakeTransactionRepository = FakeTransactionRepository(),
        paymentDraftRepository: FakePaymentDraftRepository = FakePaymentDraftRepository(),
        reviewMoments: ReviewMoments = ReviewMoments {},
        analytics: FakeAnalyticsTracker = FakeAnalyticsTracker(),
    ): ExpenseViewModel {
        val countryProvider = FakeCountryProvider()
        val currencyCatalog = CurrencyCatalog()
        val currencyPreferenceRepository = FakeCurrencyPreferenceRepository()
        val appCurrencyManager = AppCurrencyManager(
            observeSelectedCurrencyCodeUseCase = ObserveSelectedCurrencyCodeUseCase(
                currencyPreferenceRepository = currencyPreferenceRepository,
            ),
            saveSelectedCurrencyCodeUseCase = SaveSelectedCurrencyCodeUseCase(
                currencyPreferenceRepository = currencyPreferenceRepository,
            ),
            countryProvider = countryProvider,
            currencyCatalog = currencyCatalog,
        )
        return ExpenseViewModel(
            observeCategoriesUseCase = ObserveCategoriesUseCase(categoryRepository),
            addCategoryUseCase = AddCategoryUseCase(categoryRepository),
            ensureDefaultCategoriesUseCase = EnsureDefaultCategoriesUseCase(categoryRepository),
            submitExpenseUseCase = SubmitExpenseUseCase(expenseRepository),
            observeAppCurrencyCodeUseCase = ObserveAppCurrencyCodeUseCase(appCurrencyManager),
            currencyFormatter = CurrencyFormatter(
                appCurrencyManager = appCurrencyManager,
                currencyCatalog = currencyCatalog,
            ),
            transactionRepository = transactionRepository,
            paymentDraftRepository = paymentDraftRepository,
            reviewMoments = reviewMoments,
            analytics = analytics,
        )
    }

    private class FakeCategoryRepository : CategoryRepository {
        private val categories = MutableStateFlow<List<ExpenseCategory>>(emptyList())

        override fun observeCategories(): Flow<List<ExpenseCategory>> = categories.asStateFlow()

        override suspend fun ensureDefaultCategories() = Unit

        val addedNames = mutableListOf<String>()

        /** When true, a new category is recorded but not listed yet, like a slow database write. */
        var holdNewCategories = false

        override suspend fun addCategory(name: String) {
            addedNames += name
            if (holdNewCategories) return
            val next = categories.value.size + 100L
            categories.value = categories.value + ExpenseCategory(
                id = next,
                name = name,
                colorHex = "#7F3DFF",
                sortOrder = next.toInt(),
                isDefault = false,
            )
        }

        override suspend fun moveCategoryUp(categoryId: Long) = Unit

        override suspend fun moveCategoryDown(categoryId: Long) = Unit

        override suspend fun reorderCategories(categoryIds: List<Long>) = Unit

        fun emitCategories(items: List<ExpenseCategory>) {
            categories.value = items
        }
    }

    private class FakeExpenseRepository : ExpenseRepository {
        var lastRequest: SubmitExpenseRequest? = null

        override suspend fun submitExpense(request: SubmitExpenseRequest): ExpenseSubmissionResult {
            lastRequest = request
            return ExpenseSubmissionResult()
        }

        override suspend fun processRecurringExpense(
            recurringExpenseId: Long,
        ): RecurringExpenseSchedule? = null

        override suspend fun getActiveRecurringSchedules(): List<RecurringExpenseSchedule> = emptyList()
    }

    private class FakeCountryProvider : CountryProvider {
        override fun getCountryCode(): String = "US"

        override fun getCurrencySymbol(): String = "$"
    }

    private class FakeTransactionRepository(
        private val saved: List<TransactionRecord> = emptyList(),
        private val savedRepeat: RepeatSchedule? = null,
    ) : TransactionRepository {
        var lastUpdate: TransactionUpdate? = null

        override fun observeTransactions() = MutableStateFlow(saved).asStateFlow()
        override fun observeRecentTransactions(
            limit: Int,
        ) = MutableStateFlow(saved).asStateFlow()
        override suspend fun getTransactionsFrom(fromEpochMillis: Long): List<TransactionRecord> = saved
        override suspend fun getTransactionById(id: Long): TransactionRecord? = saved.firstOrNull { it.id == id }
        override suspend fun getRepeatScheduleForTransaction(id: Long): RepeatSchedule? = savedRepeat
        override suspend fun updateExpenseTransaction(
            id: Long,
            amount: Double,
            note: String?,
            category: String,
            attachmentUri: String?,
            attachmentName: String?,
            attachmentType: String?,
            occurredAtEpochMillis: Long,
            repeatSchedule: RepeatSchedule?,
            paymentMethod: PaymentMethod?,
        ): ExpenseSubmissionResult {
            lastUpdate = TransactionUpdate(id, amount, note, category, occurredAtEpochMillis, repeatSchedule)
            return if (repeatSchedule != null) {
                ExpenseSubmissionResult(recurringExpenseId = 77L, nextRunAtEpochMillis = occurredAtEpochMillis + 1)
            } else {
                ExpenseSubmissionResult()
            }
        }
    }

    private data class TransactionUpdate(
        val id: Long,
        val amount: Double,
        val note: String?,
        val category: String,
        val occurredAtEpochMillis: Long,
        val repeatSchedule: RepeatSchedule?,
    )

    private class FakeCurrencyPreferenceRepository : CurrencyPreferenceRepository {
        private val selectedCurrencyCode = MutableStateFlow<String?>(null)

        override fun observeSelectedCurrencyCode(): Flow<String?> = selectedCurrencyCode.asStateFlow()

        override suspend fun saveSelectedCurrencyCode(currencyCode: String) {
            selectedCurrencyCode.value = currencyCode
        }
    }

    private class FakePaymentDraftRepository(vararg initial: PaymentDraft) : PaymentDraftRepository {
        private val state = MutableStateFlow(initial.toList())
        val removed = mutableListOf<String>()

        override val drafts: Flow<List<PaymentDraft>> = state.asStateFlow()

        override suspend fun add(alert: PaymentAlert, postedAtEpochMillis: Long): Boolean = false

        override suspend fun get(id: String): PaymentDraft? = state.value.firstOrNull { it.id == id }

        override suspend fun remove(id: String) {
            removed += id
            state.value = state.value.filterNot { it.id == id }
        }
    }
}
