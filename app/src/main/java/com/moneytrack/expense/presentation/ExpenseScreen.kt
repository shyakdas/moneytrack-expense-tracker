// Copyright (c) 2026 shyakdas

@file:Suppress(
    "LongMethod",
    "UnusedPrivateMember",
    "LongParameterList",
    "TooManyFunctions",
    "MagicNumber",
)

package com.moneytrack.expense.presentation

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.moneytrack.R
import com.moneytrack.expense.domain.model.ExpenseCategory
import com.moneytrack.expense.domain.model.PaymentMethod
import com.moneytrack.expense.domain.model.RepeatFrequency
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import ui.components.calm.AiBadge
import ui.components.calm.AiIconTile
import ui.components.calm.CalmCard
import ui.components.calm.CalmChip
import ui.components.calm.CalmDivider
import ui.components.calm.CalmListRow
import ui.components.calm.CalmOptionRow
import ui.components.calm.CalmSwitch
import ui.components.calm.CalmTopBar
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.components.calm.ScreenPadding
import ui.components.calm.SectionLabel
import ui.components.card.bottomsheet.SheetBlurHost
import ui.components.navigation.button.LargeButton
import ui.components.surface.MoneyTrackBottomSheet
import ui.motion.HapticKind
import ui.motion.enterUp
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.Dimens
import ui.theme.MoneyTrackTheme
import com.moneytrack.designsystem.R as DsR

private const val SELECTED_ITEM_ALPHA = 0.12f
private const val ATTACHMENT_IMAGE_EXTENSION = ".jpg"
private const val ATTACHMENT_CACHE_DIR = "expense_attachments"
private const val ATTACHMENT_FILE_PREFIX = "receipt_"
private const val DATE_OUTPUT_PATTERN = "dd MMM yyyy"
private const val TIME_PATTERN = "hh:mm a"
private const val END_OF_DAY_HOUR = 23
private const val END_OF_DAY_MINUTE = 59
private const val END_OF_DAY_SECOND = 59
private const val END_OF_DAY_MILLISECOND = 999
private const val DEFAULT_REPEAT_AFTER_MONTHS = 4
private const val MIN_REPEAT_MONTHS = 1
private const val MAX_REPEAT_MONTHS = 12
private const val REPEAT_END_MATCH_TOLERANCE_DAYS = 2L
private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
private const val DESCRIPTION_MAX_LENGTH = 120

@Composable
@Suppress("CyclomaticComplexMethod")
fun ExpenseScreen(
    uiState: ExpenseUiState,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    onAmountChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onAttachmentSelected: (String, String, ExpenseAttachmentType) -> Unit,
    onAttachmentRemoved: () -> Unit,
    onRepeatConfigured: (RepeatFrequency, Long) -> Unit,
    onRepeatRemoved: () -> Unit,
    onCategorySelected: (Long) -> Unit,
    onOccurredAtChanged: (Long) -> Unit,
    onPaymentMethodSelected: (PaymentMethod) -> Unit = {},
    onCreateCategory: (String) -> Unit = {},
    onScanReceiptClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showRepeatScreen by remember { mutableStateOf(false) }
    var showDescriptionSheet by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val isAnySheetVisible = showAttachmentSheet ||
        showRepeatScreen ||
        showDescriptionSheet
    val imageFallbackName = stringResource(id = R.string.expense_attachment_image_fallback_name)
    val documentFallbackName = stringResource(id = R.string.expense_attachment_document_fallback_name)

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        context.takePersistableReadPermission(uri)
        onAttachmentSelected(
            uri.toString(),
            context.resolveDisplayName(uri) ?: imageFallbackName,
            ExpenseAttachmentType.IMAGE,
        )
        showAttachmentSheet = false
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        context.takePersistableReadPermission(uri)
        onAttachmentSelected(
            uri.toString(),
            context.resolveDisplayName(uri) ?: documentFallbackName,
            ExpenseAttachmentType.DOCUMENT,
        )
        showAttachmentSheet = false
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { isCaptured ->
        val capturedUri = pendingCameraUri
        if (isCaptured && capturedUri != null) {
            onAttachmentSelected(
                capturedUri.toString(),
                context.resolveDisplayName(capturedUri) ?: imageFallbackName,
                ExpenseAttachmentType.IMAGE,
            )
        }
        pendingCameraUri = null
        showAttachmentSheet = false
    }

    SheetBlurHost(isSheetVisible = isAnySheetVisible) {
        ExpenseContent(
            amountInput = uiState.amountInput,
            amountText = uiState.amountText,
            description = uiState.description,
            isSubmitEnabled = uiState.isSubmitEnabled,
            isEditMode = uiState.isEditMode,
            attachment = uiState.attachment,
            repeatSchedule = uiState.repeatSchedule,
            categories = uiState.categories,
            selectedCategoryId = uiState.selectedCategoryId,
            selectedCategory = uiState.selectedCategory,
            recentCategoryNames = uiState.recentCategoryNames,
            pendingCategoryName = uiState.pendingCategoryName,
            onBackClick = onBackClick,
            onContinueClick = onContinueClick,
            onAmountChanged = onAmountChanged,
            onDescriptionChanged = onDescriptionChanged,
            onDescriptionClick = { showDescriptionSheet = true },
            onAttachmentClick = { showAttachmentSheet = true },
            onAttachmentRemoved = onAttachmentRemoved,
            onRepeatClick = { showRepeatScreen = true },
            onRepeatEnabledChange = { isEnabled ->
                if (isEnabled) {
                    showRepeatScreen = true
                } else {
                    onRepeatRemoved()
                }
            },
            onCategorySelected = onCategorySelected,
            onCreateCategory = onCreateCategory,
            occurredAtEpochMillis = uiState.occurredAtEpochMillis,
            onOccurredAtChanged = onOccurredAtChanged,
            paidWith = PaidWithUi(
                selected = uiState.paymentMethod,
                onSelected = onPaymentMethodSelected,
            ),
        )
    }

    if (showAttachmentSheet) {
        AttachmentPickerBottomSheet(
            onDismiss = { showAttachmentSheet = false },
            onCameraClick = {
                val captureUri = context.createCameraAttachmentUri()
                pendingCameraUri = captureUri
                cameraLauncher.launch(captureUri)
            },
            onImageClick = {
                imagePickerLauncher.launch(arrayOf("image/*"))
            },
            onDocumentClick = {
                documentPickerLauncher.launch(arrayOf("application/pdf", "*/*"))
            },
            onScanReceiptClick = onScanReceiptClick?.let { scan ->
                {
                    showAttachmentSheet = false
                    scan()
                }
            },
        )
    }

    AnimatedVisibility(
        visible = showRepeatScreen,
        enter = slideInHorizontally { it } + fadeIn(),
        exit = slideOutHorizontally { it } + fadeOut(),
    ) {
        RepeatTransactionScreen(
            initialRepeatSchedule = uiState.repeatSchedule,
            initialOccurredAt = uiState.occurredAtEpochMillis,
            onBackClick = { showRepeatScreen = false },
            onDoneClick = { isEnabled, frequency, endAtEpochMillis, startAtEpochMillis ->
                onOccurredAtChanged(startAtEpochMillis)
                if (isEnabled && frequency != null && endAtEpochMillis != null) {
                    onRepeatConfigured(frequency, endAtEpochMillis)
                } else {
                    onRepeatRemoved()
                }
                showRepeatScreen = false
            },
        )
    }

    if (showDescriptionSheet) {
        DescriptionBottomSheet(
            initialDescription = uiState.description,
            onDismiss = { showDescriptionSheet = false },
            onSave = { descriptionText ->
                onDescriptionChanged(descriptionText)
                showDescriptionSheet = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExpenseContent(
    amountInput: String,
    amountText: String,
    description: String,
    isSubmitEnabled: Boolean,
    isEditMode: Boolean,
    attachment: ExpenseAttachmentUiState?,
    repeatSchedule: ExpenseRepeatUiState?,
    categories: List<ExpenseCategory>,
    selectedCategoryId: Long?,
    selectedCategory: ExpenseCategory?,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    onAmountChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onDescriptionClick: () -> Unit,
    onAttachmentClick: () -> Unit,
    onAttachmentRemoved: () -> Unit,
    onRepeatClick: () -> Unit,
    onRepeatEnabledChange: (Boolean) -> Unit,
    onCategorySelected: (Long) -> Unit,
    occurredAtEpochMillis: Long,
    onOccurredAtChanged: (Long) -> Unit,
    paidWith: PaidWithUi? = null,
    recentCategoryNames: List<String> = emptyList(),
    pendingCategoryName: String? = null,
    onCreateCategory: (String) -> Unit = {},
) {
    val dateText = remember(occurredAtEpochMillis) {
        SimpleDateFormat(DATE_OUTPUT_PATTERN, Locale.getDefault()).format(occurredAtEpochMillis)
    }
    val timeText = remember(occurredAtEpochMillis) {
        SimpleDateFormat(TIME_PATTERN, Locale.getDefault()).format(occurredAtEpochMillis)
    }
    val context = LocalContext.current

    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(if (isEditMode) R.string.expense_title_edit else R.string.expense_title_add),
                onBack = onBackClick,
                backContentDescription = stringResource(id = R.string.expense_back_content_desc),
            )
        },
        bottomBar = {
            LargeButton(
                text = stringResource(id = R.string.expense_continue),
                onClick = onContinueClick,
                enabled = isSubmitEnabled,
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = ScreenPadding, vertical = 12.dp),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp)
                    .enterUp(0),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.expense_amount_label),
                    style = AppTheme.typography.labelMedium,
                    color = AppTheme.colors.onSurfaceVariant,
                    // The amount field itself carries this label, so screen readers hear it once, on the field.
                    modifier = Modifier.clearAndSetSemantics { },
                )
                AmountInputField(
                    amountInput = amountInput,
                    amountText = amountText,
                    onAmountChanged = onAmountChanged,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallInfoChip(
                        icon = Icons.Outlined.CalendarToday,
                        text = dateText,
                        onClick = {
                            context.showExpenseDatePicker(occurredAtEpochMillis) { updatedAt ->
                                onOccurredAtChanged(updatedAt)
                            }
                        },
                    )
                    SmallInfoChip(
                        icon = Icons.Outlined.Schedule,
                        text = timeText,
                        onClick = {
                            context.showExpenseTimePicker(occurredAtEpochMillis) { updatedAt ->
                                onOccurredAtChanged(updatedAt)
                            }
                        },
                    )
                }
            }

            if (categories.isNotEmpty() || selectedCategory != null) {
                CategoryPicker(
                    categories = categories,
                    selectedCategory = selectedCategory,
                    selectedCategoryId = selectedCategoryId,
                    recentCategoryNames = recentCategoryNames,
                    pendingCategoryName = pendingCategoryName,
                    onCategorySelected = onCategorySelected,
                    onCreateCategory = onCreateCategory,
                    modifier = Modifier.enterUp(1),
                )
            }

            if (paidWith != null) {
                PaidWithSection(
                    selected = paidWith.selected,
                    onSelected = paidWith.onSelected,
                    modifier = Modifier.enterUp(2),
                )
            }

            SectionLabel(
                text = stringResource(id = R.string.expense_details_label),
                modifier = Modifier.enterUp(3),
            )
            CalmCard(modifier = Modifier.enterUp(4)) {
                CalmListRow(
                    title = stringResource(id = R.string.expense_description_title),
                    subtitle = description.ifBlank { stringResource(id = R.string.expense_description_hint) },
                    icon = Icons.Outlined.EditNote,
                    onClick = onDescriptionClick,
                )
                CalmDivider(inset = 68.dp)
                CalmListRow(
                    title = stringResource(id = R.string.expense_add_attachment),
                    subtitle = attachment?.name ?: stringResource(id = R.string.expense_attachment_hint),
                    icon = Icons.Outlined.AttachFile,
                    onClick = onAttachmentClick,
                    trailing = if (attachment != null) {
                        {
                            RemoveAttachmentButton(onClick = onAttachmentRemoved)
                        }
                    } else {
                        null
                    },
                )
                CalmDivider(inset = 68.dp)
                CalmListRow(
                    title = stringResource(id = R.string.expense_repeat_title),
                    subtitle = repeatSchedule?.let { schedule ->
                        repeatSummary(schedule)
                    } ?: stringResource(id = R.string.expense_repeat_hint),
                    icon = Icons.Outlined.Repeat,
                    onClick = if (repeatSchedule != null) onRepeatClick else null,
                    trailing = {
                        CalmSwitch(
                            checked = repeatSchedule != null,
                            onCheckedChange = onRepeatEnabledChange,
                        )
                    },
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** What the "Paid with" row needs. Null hides the row, which keeps older screenshots unchanged. */
internal data class PaidWithUi(
    val selected: PaymentMethod?,
    val onSelected: (PaymentMethod) -> Unit,
)

@Composable
private fun repeatSummary(schedule: ExpenseRepeatUiState): String {
    val frequency = schedule.frequency.displayName()
    return if (schedule.endAtEpochMillis == Long.MAX_VALUE) {
        frequency
    } else {
        stringResource(id = R.string.expense_repeat_until, frequency, formatDate(schedule.endAtEpochMillis))
    }
}

@Composable
private fun RemoveAttachmentButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .tactileClickable(haptic = HapticKind.Reject, shape = CircleShape, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(id = R.string.expense_attachment_remove),
            tint = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun DescriptionBottomSheet(
    initialDescription: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var draft by remember(initialDescription) {
        mutableStateOf(initialDescription.take(DESCRIPTION_MAX_LENGTH))
    }
    MoneyTrackBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.spacing16)
                .padding(bottom = Dimens.spacing24),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacing16),
        ) {
            Text(
                text = "Description",
                style = AppTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = AppTheme.colors.onSurface,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = Dimens.borderNormal,
                        color = AppTheme.colors.outline,
                        shape = RoundedCornerShape(Dimens.radius12),
                    ),
                shape = RoundedCornerShape(Dimens.radius12),
                color = AppTheme.colors.surface,
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it.take(DESCRIPTION_MAX_LENGTH) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.spacing16),
                    textStyle = AppTheme.typography.bodyMedium.copy(color = AppTheme.colors.onSurface),
                    cursorBrush = SolidColor(AppTheme.colors.primary),
                    decorationBox = { inner ->
                        if (draft.isBlank()) {
                            Text(
                                text = "Add a note",
                                style = AppTheme.typography.bodyMedium,
                                color = AppTheme.colors.onSurfaceVariant,
                            )
                        }
                        inner()
                    },
                )
            }
            LargeButton(
                text = stringResource(id = R.string.expense_continue),
                onClick = { onSave(draft.trim()) },
            )
        }
    }
}

@Composable
internal fun AmountInputField(
    amountInput: String,
    amountText: String,
    onAmountChanged: (String) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val accent = AppTheme.colors.onSurfaceVariant
    val amountLabel = stringResource(id = R.string.expense_amount_label)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .tactileClickable(pressedScale = 1f, haptic = null) {
                focusRequester.requestFocus()
                keyboardController?.show()
            },
        contentAlignment = Alignment.Center,
    ) {
        BasicTextField(
            // The real field is hidden behind the big amount, so a tap can't move its cursor. Keep the cursor
            // at the end, or Backspace does nothing on an amount loaded for editing and new digits go in front.
            value = TextFieldValue(text = amountInput, selection = TextRange(amountInput.length)),
            onValueChange = { value -> onAmountChanged(value.text) },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .semantics { contentDescription = amountLabel },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(color = Color.Transparent),
            cursorBrush = SolidColor(Color.Transparent),
            decorationBox = {
                AnimatedContent(
                    targetState = amountText,
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 4 }) togetherWith fadeOut()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                    label = "amountText",
                ) { text ->
                    Text(
                        text = amountTextWithAccentSymbol(text, accent),
                        style = AppTheme.typography.displayMedium,
                        color = AppTheme.colors.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
        )
    }
}

@Composable
internal fun SmallInfoChip(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .tactileClickable(shape = RoundedCornerShape(12.dp), onClick = onClick)
            .background(AppTheme.colors.surface, RoundedCornerShape(12.dp))
            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = AppTheme.typography.labelLarge,
            color = AppTheme.colors.onSurface,
            maxLines = 1,
        )
    }
}

private fun amountTextWithAccentSymbol(amountText: String, accent: Color) = buildAnnotatedString {
    val symbolEndIndex = amountText.indexOfFirst { it.isDigit() || it == '-' || it == '.' }
    if (symbolEndIndex <= 0) {
        append(amountText)
        return@buildAnnotatedString
    }

    pushStyle(SpanStyle(color = accent))
    append(amountText.substring(0, symbolEndIndex))
    pop()
    append(amountText.substring(symbolEndIndex))
}

@Composable
private fun AttachmentPickerBottomSheet(
    onDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onImageClick: () -> Unit,
    onDocumentClick: () -> Unit,
    onScanReceiptClick: (() -> Unit)? = null,
) {
    MoneyTrackBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.spacing16)
                .padding(bottom = Dimens.spacing24),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(Dimens.spacing32)
                    .height(Dimens.spacing4)
                    .background(
                        color = AppTheme.colors.primary.copy(alpha = SELECTED_ITEM_ALPHA),
                        shape = RoundedCornerShape(Dimens.radius24),
                    ),
            )
            Spacer(modifier = Modifier.height(Dimens.spacing24))
            if (onScanReceiptClick != null) {
                ScanReceiptCard(onClick = onScanReceiptClick)
                Spacer(modifier = Modifier.height(Dimens.spacing8))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8),
            ) {
                AttachmentOptionCard(
                    modifier = Modifier.weight(1f),
                    iconRes = DsR.drawable.camera,
                    label = stringResource(id = R.string.expense_attachment_camera),
                    onClick = onCameraClick,
                )
                AttachmentOptionCard(
                    modifier = Modifier.weight(1f),
                    iconRes = DsR.drawable.gallery,
                    label = stringResource(id = R.string.expense_attachment_image),
                    onClick = onImageClick,
                )
                AttachmentOptionCard(
                    modifier = Modifier.weight(1f),
                    iconRes = DsR.drawable.document,
                    label = stringResource(id = R.string.expense_attachment_document),
                    onClick = onDocumentClick,
                )
            }
        }
    }
}

/** Scans a paper receipt and fills the amount, shop and date from it, wearing the AI look. */
@Composable
private fun ScanReceiptCard(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .tactileClickable(shape = RoundedCornerShape(Dimens.radius16), onClick = onClick),
        shape = RoundedCornerShape(Dimens.radius16),
        color = AppTheme.colors.primaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Dimens.spacing16, vertical = Dimens.spacing16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12),
        ) {
            AiIconTile(icon = Icons.Outlined.DocumentScanner)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8),
                ) {
                    Text(
                        text = stringResource(id = R.string.expense_scan_receipt),
                        style = AppTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = AppTheme.colors.primary,
                    )
                    AiBadge(
                        label = stringResource(id = R.string.ai_badge),
                        contentDescription = stringResource(id = R.string.ai_badge_desc),
                    )
                }
                Text(
                    text = stringResource(id = R.string.expense_scan_receipt_desc),
                    style = AppTheme.typography.bodySmall,
                    color = AppTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AttachmentOptionCard(
    modifier: Modifier = Modifier,
    iconRes: Int,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.tactileClickable(shape = RoundedCornerShape(Dimens.radius16), onClick = onClick),
        shape = RoundedCornerShape(Dimens.radius16),
        color = AppTheme.colors.primaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.spacing24),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.spacing12),
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(id = iconRes),
                contentDescription = null,
                tint = AppTheme.colors.primary,
                modifier = Modifier.size(Dimens.icon24),
            )
            Text(
                text = label,
                style = AppTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = AppTheme.colors.primary,
            )
        }
    }
}

private enum class RepeatEndOption {
    NEVER,
    ON_DATE,
    AFTER_MONTHS,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepeatTransactionScreen(
    initialRepeatSchedule: ExpenseRepeatUiState?,
    initialOccurredAt: Long,
    onBackClick: () -> Unit,
    onDoneClick: (Boolean, RepeatFrequency?, Long?, Long) -> Unit,
) {
    val context = LocalContext.current
    var selectedFrequency by remember(initialRepeatSchedule) {
        mutableStateOf(initialRepeatSchedule?.frequency ?: RepeatFrequency.MONTHLY)
    }
    var startAt by remember(initialOccurredAt) { mutableLongStateOf(initialOccurredAt) }
    val initialRepeatEndState = remember(initialRepeatSchedule, initialOccurredAt) {
        deriveInitialRepeatEndState(
            initialRepeatSchedule = initialRepeatSchedule,
            initialOccurredAt = initialOccurredAt,
        )
    }
    var selectedEndOption by remember(initialRepeatSchedule, initialOccurredAt) {
        mutableStateOf(initialRepeatEndState.option)
    }
    var onDateEndAt by remember(initialRepeatSchedule, initialOccurredAt) {
        mutableLongStateOf(initialRepeatEndState.endAtEpochMillis)
    }
    val afterMonths by remember(initialRepeatSchedule, initialOccurredAt) {
        mutableIntStateOf(initialRepeatEndState.afterMonths)
    }

    val onDone = {
        val resolvedEndAt = when {
            selectedEndOption == RepeatEndOption.NEVER -> Long.MAX_VALUE
            selectedEndOption == RepeatEndOption.ON_DATE -> onDateEndAt
            else -> Calendar.getInstance().apply {
                timeInMillis = startAt
                add(Calendar.MONTH, afterMonths.coerceAtLeast(MIN_REPEAT_MONTHS))
            }.timeInMillis
        }
        onDoneClick(true, selectedFrequency, resolvedEndAt, startAt)
    }
    val afterEndAt = remember(startAt, afterMonths) {
        Calendar.getInstance().apply {
            timeInMillis = startAt
            add(Calendar.MONTH, afterMonths.coerceAtLeast(MIN_REPEAT_MONTHS))
        }.timeInMillis
    }

    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.expense_repeat_title),
                onBack = onBackClick,
                backContentDescription = stringResource(id = R.string.expense_back_content_desc),
            )
        },
        bottomBar = {
            LargeButton(
                text = stringResource(id = R.string.expense_repeat_done),
                onClick = onDone,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = ScreenPadding, vertical = 12.dp),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionLabel(
                text = stringResource(id = R.string.expense_repeat_frequency_label),
                modifier = Modifier.enterUp(0),
            )
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .enterUp(1),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RepeatFrequency.entries.forEach { frequency ->
                    CalmChip(
                        label = frequency.displayName(),
                        selected = selectedFrequency == frequency,
                        onClick = { selectedFrequency = frequency },
                    )
                }
            }
            SectionLabel(
                text = stringResource(id = R.string.expense_repeat_starts_label),
                modifier = Modifier.enterUp(2),
            )
            CalmCard(modifier = Modifier.enterUp(3)) {
                CalmListRow(
                    title = formatDate(startAt),
                    icon = Icons.Outlined.CalendarToday,
                    value = stringResource(id = R.string.expense_repeat_edit),
                    onClick = {
                        context.showExpenseDatePicker(startAt) { updated -> startAt = updated }
                    },
                )
            }
            SectionLabel(
                text = stringResource(id = R.string.expense_repeat_end_after_label),
                modifier = Modifier.enterUp(4),
            )
            CalmCard(modifier = Modifier.enterUp(5)) {
                CalmOptionRow(
                    title = stringResource(id = R.string.expense_repeat_end_never),
                    selected = selectedEndOption == RepeatEndOption.NEVER,
                    onClick = { selectedEndOption = RepeatEndOption.NEVER },
                )
                CalmDivider(inset = 16.dp)
                CalmOptionRow(
                    title = stringResource(id = R.string.expense_repeat_end_on_date),
                    subtitle = if (selectedEndOption == RepeatEndOption.ON_DATE) formatDate(onDateEndAt) else null,
                    selected = selectedEndOption == RepeatEndOption.ON_DATE,
                    onClick = {
                        if (selectedEndOption == RepeatEndOption.ON_DATE) {
                            context.showExpenseDatePicker(onDateEndAt) { updated -> onDateEndAt = updated }
                        }
                        selectedEndOption = RepeatEndOption.ON_DATE
                    },
                )
                CalmDivider(inset = 16.dp)
                CalmOptionRow(
                    title = pluralStringResource(R.plurals.expense_repeat_end_after_months, afterMonths, afterMonths),
                    subtitle = if (selectedEndOption == RepeatEndOption.AFTER_MONTHS) formatDate(afterEndAt) else null,
                    selected = selectedEndOption == RepeatEndOption.AFTER_MONTHS,
                    onClick = { selectedEndOption = RepeatEndOption.AFTER_MONTHS },
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun Context.createCameraAttachmentUri(): Uri {
    val attachmentDirectory = File(cacheDir, ATTACHMENT_CACHE_DIR).apply {
        mkdirs()
    }
    val file = File.createTempFile(
        ATTACHMENT_FILE_PREFIX,
        ATTACHMENT_IMAGE_EXTENSION,
        attachmentDirectory,
    )
    return FileProvider.getUriForFile(
        this,
        "$packageName.fileprovider",
        file,
    )
}

private fun Context.resolveDisplayName(uri: Uri): String? {
    val cursor = contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null,
    ) ?: return null
    cursor.use {
        val hasRow = it.moveToFirst()
        val columnIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        return if (hasRow && columnIndex != -1) {
            it.getString(columnIndex)
        } else {
            null
        }
    }
}

private fun Context.takePersistableReadPermission(uri: Uri) {
    runCatching {
        contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
    }
}

private fun RepeatFrequency.displayName(): String = when (this) {
    RepeatFrequency.DAILY -> "Daily"
    RepeatFrequency.WEEKLY -> "Weekly"
    RepeatFrequency.MONTHLY -> "Monthly"
    RepeatFrequency.YEARLY -> "Yearly"
}

private data class InitialRepeatEndState(
    val option: RepeatEndOption,
    val endAtEpochMillis: Long,
    val afterMonths: Int,
)

private fun deriveInitialRepeatEndState(
    initialRepeatSchedule: ExpenseRepeatUiState?,
    initialOccurredAt: Long,
): InitialRepeatEndState {
    val repeatSchedule = initialRepeatSchedule
    val defaultState = InitialRepeatEndState(
        option = RepeatEndOption.NEVER,
        endAtEpochMillis = initialOccurredAt,
        afterMonths = DEFAULT_REPEAT_AFTER_MONTHS,
    )
    val endAtEpochMillis = repeatSchedule?.endAtEpochMillis ?: Long.MAX_VALUE
    val inferredAfterMonths = if (endAtEpochMillis == Long.MAX_VALUE) {
        null
    } else {
        inferAfterMonths(
            startAtEpochMillis = initialOccurredAt,
            endAtEpochMillis = endAtEpochMillis,
        )
    }
    return when {
        repeatSchedule == null || endAtEpochMillis == Long.MAX_VALUE -> defaultState
        inferredAfterMonths != null -> InitialRepeatEndState(
            option = RepeatEndOption.AFTER_MONTHS,
            endAtEpochMillis = endAtEpochMillis,
            afterMonths = inferredAfterMonths,
        )
        else -> InitialRepeatEndState(
            option = RepeatEndOption.ON_DATE,
            endAtEpochMillis = endAtEpochMillis,
            afterMonths = DEFAULT_REPEAT_AFTER_MONTHS,
        )
    }
}

private fun inferAfterMonths(
    startAtEpochMillis: Long,
    endAtEpochMillis: Long,
): Int? {
    val startCalendar = Calendar.getInstance().apply { timeInMillis = startAtEpochMillis }
    val endCalendar = Calendar.getInstance().apply { timeInMillis = endAtEpochMillis }
    val rawMonths = (endCalendar.get(Calendar.YEAR) - startCalendar.get(Calendar.YEAR)) * 12 +
        (endCalendar.get(Calendar.MONTH) - startCalendar.get(Calendar.MONTH))
    if (rawMonths < MIN_REPEAT_MONTHS || rawMonths > MAX_REPEAT_MONTHS) return null

    val recalculatedCalendar = Calendar.getInstance().apply {
        timeInMillis = startAtEpochMillis
        add(Calendar.MONTH, rawMonths)
    }
    val dayDelta = kotlin.math.abs(recalculatedCalendar.timeInMillis - endAtEpochMillis) / MILLIS_PER_DAY
    return if (dayDelta <= REPEAT_END_MATCH_TOLERANCE_DAYS) rawMonths else null
}

private fun formatDate(epochMillis: Long): String =
    SimpleDateFormat(DATE_OUTPUT_PATTERN, Locale.getDefault()).format(epochMillis)

private fun Context.showRepeatEndDatePicker(
    initialDateMillis: Long,
    onDateSelected: (Long) -> Unit,
) {
    val initialCalendar = Calendar.getInstance().apply {
        timeInMillis = if (initialDateMillis > 0L) {
            initialDateMillis
        } else {
            System.currentTimeMillis()
        }
    }
    DatePickerDialog(
        this,
        { _, year, month, dayOfMonth ->
            val endCalendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
                set(Calendar.HOUR_OF_DAY, END_OF_DAY_HOUR)
                set(Calendar.MINUTE, END_OF_DAY_MINUTE)
                set(Calendar.SECOND, END_OF_DAY_SECOND)
                set(Calendar.MILLISECOND, END_OF_DAY_MILLISECOND)
            }
            onDateSelected(endCalendar.timeInMillis)
        },
        initialCalendar.get(Calendar.YEAR),
        initialCalendar.get(Calendar.MONTH),
        initialCalendar.get(Calendar.DAY_OF_MONTH),
    ).show()
}

internal fun Context.showExpenseDatePicker(
    currentEpochMillis: Long,
    onDateSelected: (Long) -> Unit,
) {
    val initialCalendar = Calendar.getInstance().apply {
        timeInMillis = currentEpochMillis
    }
    DatePickerDialog(
        this,
        { _, year, month, dayOfMonth ->
            val updated = Calendar.getInstance().apply {
                timeInMillis = currentEpochMillis
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
            }
            onDateSelected(updated.timeInMillis)
        },
        initialCalendar.get(Calendar.YEAR),
        initialCalendar.get(Calendar.MONTH),
        initialCalendar.get(Calendar.DAY_OF_MONTH),
    ).show()
}

private fun Context.showExpenseTimePicker(
    currentEpochMillis: Long,
    onTimeSelected: (Long) -> Unit,
) {
    val initialCalendar = Calendar.getInstance().apply {
        timeInMillis = currentEpochMillis
    }
    TimePickerDialog(
        this,
        { _, hourOfDay, minute ->
            val updated = Calendar.getInstance().apply {
                timeInMillis = currentEpochMillis
                set(Calendar.HOUR_OF_DAY, hourOfDay)
                set(Calendar.MINUTE, minute)
            }
            onTimeSelected(updated.timeInMillis)
        },
        initialCalendar.get(Calendar.HOUR_OF_DAY),
        initialCalendar.get(Calendar.MINUTE),
        false,
    ).show()
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun ExpenseScreenPreview() {
    MoneyTrackTheme(darkTheme = false) {
        ExpenseScreen(
            uiState = ExpenseUiState(
                amountInput = "",
                amountText = "$0",
                attachment = ExpenseAttachmentUiState(
                    uriString = "",
                    name = "Receipt.jpg",
                    type = ExpenseAttachmentType.DOCUMENT,
                ),
                repeatSchedule = ExpenseRepeatUiState(
                    frequency = RepeatFrequency.MONTHLY,
                    endAtEpochMillis = System.currentTimeMillis(),
                ),
                categories = listOf(
                    ExpenseCategory(
                        id = 1L,
                        name = "Subscription",
                        colorHex = "#2AB784",
                        sortOrder = 0,
                        isDefault = true,
                    ),
                    ExpenseCategory(
                        id = 2L,
                        name = "Food",
                        colorHex = "#FD3C4A",
                        sortOrder = 1,
                        isDefault = true,
                    ),
                ),
                selectedCategoryId = 1L,
                selectedCategory = ExpenseCategory(
                    id = 1L,
                    name = "Subscription",
                    colorHex = "#2AB784",
                    sortOrder = 0,
                    isDefault = true,
                ),
            ),
            onBackClick = {},
            onContinueClick = {},
            onAmountChanged = {},
            onDescriptionChanged = {},
            onAttachmentSelected = { _, _, _ -> },
            onAttachmentRemoved = {},
            onRepeatConfigured = { _, _ -> },
            onRepeatRemoved = {},
            onCategorySelected = {},
            onOccurredAtChanged = {},
        )
    }
}
