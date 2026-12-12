// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber", "TooManyFunctions")

package com.moneytrack.profile.presentation

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.TextPaint
import android.text.TextUtils
import android.text.format.DateFormat
import com.moneytrack.R
import com.moneytrack.profile.domain.model.ExportCategoryTotal
import com.moneytrack.profile.domain.model.ExportReport
import com.moneytrack.transaction.domain.model.TransactionRecord
import com.moneytrack.transaction.domain.model.TransactionRecordType
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Writes [report] as an A4 PDF: a header with the period, three totals, where the money went by category, then
 * every transaction in a table that carries on over as many pages as it needs.
 */
internal fun writePdfReportToUri(
    context: Context,
    uri: Uri,
    report: ExportReport,
    formatAmount: (Double) -> String,
): Boolean {
    return runCatching {
        val document = PdfReportRenderer(context = context, report = report, formatAmount = formatAmount).render()
        try {
            context.contentResolver.openOutputStream(uri, "wt")?.use { stream ->
                document.writeTo(stream)
            } ?: throw IOException("Unable to open export destination.")
        } finally {
            document.close()
        }
    }.isSuccess
}

/**
 * What a monthly statement adds to the export layout: its own title, three totals that compare the month, a chart of
 * spending by day and plain-language notes on where the user could save.
 */
internal data class StatementPdfContent(
    val title: String,
    val changeText: String,
    val budgetUsedText: String,
    val dailyTotals: List<Double>,
    val savingNotes: List<String>,
)

/** Writes a monthly statement to [file]: the charts and notes first, then every transaction of the month. */
internal fun writeStatementPdf(
    context: Context,
    file: File,
    report: ExportReport,
    statement: StatementPdfContent,
    formatAmount: (Double) -> String,
): Boolean {
    return runCatching {
        file.parentFile?.mkdirs()
        val partial = File(file.parentFile, file.name + ".part")
        val document = PdfReportRenderer(context, report, formatAmount, statement).render()
        try {
            partial.outputStream().use { stream -> document.writeTo(stream) }
        } finally {
            document.close()
        }
        // Renamed only when complete, so a half-written file never shows in the list.
        if (!partial.renameTo(file)) throw IOException("Unable to save the statement.")
    }.isSuccess
}

private class PdfReportRenderer(
    private val context: Context,
    private val report: ExportReport,
    private val formatAmount: (Double) -> String,
    private val statement: StatementPdfContent? = null,
) {
    private val document = PdfDocument()
    private var page: PdfDocument.Page? = null
    private var pageNumber = 0
    private var y = 0f
    private val documentTitle: String = statement?.title ?: context.getString(R.string.export_pdf_title)

    private val locale: Locale = Locale.getDefault()
    private val longDate = SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "dMMMyyyy"), locale)
    private val shortDate = SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "dMMM"), locale)
    private val time = SimpleDateFormat(
        DateFormat.getBestDateTimePattern(locale, if (DateFormat.is24HourFormat(context)) "Hm" else "hma"),
        locale,
    )

    private val canvas: Canvas
        get() = requireNotNull(page).canvas

    fun render(): PdfDocument {
        startPage(first = true)
        if (statement != null) drawStatementSummary(statement) else drawSummary()
        drawCategories()
        if (statement != null) {
            drawDailyChart(statement.dailyTotals)
            drawSavingNotes(statement.savingNotes)
        }
        drawTransactions()
        finishPage()
        return document
    }

    // region Pages

    private fun startPage(first: Boolean) {
        pageNumber += 1
        page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        if (first) drawHeader() else drawRunningHeader()
    }

    private fun finishPage() {
        val current = page ?: return
        val footerY = PAGE_HEIGHT - 28f
        canvas.drawLine(MARGIN, footerY - 14f, RIGHT, footerY - 14f, linePaint)
        canvas.drawText(context.getString(R.string.app_name), MARGIN, footerY, text(9f, MUTED))
        canvas.drawText(
            context.getString(R.string.export_pdf_page, pageNumber),
            RIGHT,
            footerY,
            text(9f, MUTED, align = Paint.Align.RIGHT),
        )
        document.finishPage(current)
        page = null
    }

    /** Starts a new page when [height] more points won't fit above the footer. */
    private fun ensureRoom(height: Float, onNewPage: () -> Unit = {}) {
        if (y + height <= PAGE_HEIGHT - FOOTER_SPACE) return
        finishPage()
        startPage(first = false)
        onNewPage()
    }

    // endregion

    // region Header and totals

    private fun drawHeader() {
        val band = RectF(0f, 0f, PAGE_WIDTH.toFloat(), HEADER_HEIGHT)
        val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, band.right, 0f, BRAND_START, BRAND_END, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(band, bandPaint)
        canvas.drawText(context.getString(R.string.app_name), MARGIN, 48f, text(22f, WHITE, bold = true))
        canvas.drawText(documentTitle, MARGIN, 72f, text(14f, WHITE))
        canvas.drawText(
            context.getString(
                R.string.export_pdf_period,
                longDate.format(Date(report.fromEpochMillis)),
                longDate.format(Date(report.toEpochMillis)),
            ),
            MARGIN,
            92f,
            text(11f, WHITE_SOFT),
        )
        canvas.drawText(
            context.getString(R.string.export_pdf_generated, longDate.format(Date(report.toEpochMillis))),
            RIGHT,
            48f,
            text(10f, WHITE_SOFT, align = Paint.Align.RIGHT),
        )
        y = HEADER_HEIGHT + 28f
    }

    private fun drawRunningHeader() {
        canvas.drawText(
            "${context.getString(R.string.app_name)} · $documentTitle",
            MARGIN,
            40f,
            text(10f, MUTED, bold = true),
        )
        y = 64f
    }

    private fun drawSummary() {
        val gap = 12f
        val width = (CONTENT_WIDTH - gap * 2) / 3
        val cards = listOf(
            Triple(R.string.export_pdf_spent, formatAmount(report.totalSpent), EXPENSE),
            Triple(R.string.export_pdf_income, formatAmount(report.totalIncome), INCOME),
            Triple(R.string.export_pdf_count, report.transactions.size.toString(), INK),
        )
        cards.forEachIndexed { index, (label, value, color) ->
            val left = MARGIN + index * (width + gap)
            canvas.drawRoundRect(RectF(left, y, left + width, y + 64f), 12f, 12f, fill(SURFACE))
            canvas.drawText(context.getString(label), left + 14f, y + 24f, text(10f, MUTED))
            val valuePaint = text(18f, color, bold = true)
            canvas.drawText(fit(value, valuePaint, width - 28f), left + 14f, y + 49f, valuePaint)
        }
        y += 64f + 32f
    }

    private fun drawStatementSummary(statement: StatementPdfContent) {
        val gap = 12f
        val width = (CONTENT_WIDTH - gap * 2) / 3
        val cards = listOf(
            Triple(R.string.export_pdf_spent, formatAmount(report.totalSpent), EXPENSE),
            Triple(R.string.statement_pdf_vs_last_month, statement.changeText, INK),
            Triple(R.string.statement_pdf_budget_used, statement.budgetUsedText, INK),
        )
        cards.forEachIndexed { index, (label, value, color) ->
            val left = MARGIN + index * (width + gap)
            canvas.drawRoundRect(RectF(left, y, left + width, y + 64f), 12f, 12f, fill(SURFACE))
            canvas.drawText(context.getString(label), left + 14f, y + 24f, text(10f, MUTED))
            val valuePaint = text(18f, color, bold = true)
            canvas.drawText(fit(value, valuePaint, width - 28f), left + 14f, y + 49f, valuePaint)
        }
        y += 64f + 32f
    }

    // endregion

    // region Statement charts and notes

    /** One bar for each day of the month, so busy days stand out. */
    private fun drawDailyChart(dailyTotals: List<Double>) {
        if (dailyTotals.isEmpty()) return
        ensureRoom(SECTION_TITLE_HEIGHT + DAILY_CHART_HEIGHT + 40f)
        drawSectionTitle(context.getString(R.string.statement_pdf_by_day))
        val largest = dailyTotals.maxOrNull()?.takeIf { it > 0.0 } ?: 1.0
        val slot = CONTENT_WIDTH / dailyTotals.size
        val barWidth = (slot * 0.6f).coerceAtLeast(2f)
        val bottom = y + DAILY_CHART_HEIGHT
        canvas.drawLine(MARGIN, bottom, RIGHT, bottom, linePaint)
        dailyTotals.forEachIndexed { index, amount ->
            val left = MARGIN + index * slot + (slot - barWidth) / 2
            val height = (DAILY_CHART_HEIGHT * (amount / largest)).toFloat()
            if (amount > 0.0) {
                canvas.drawRoundRect(
                    RectF(left, bottom - height.coerceAtLeast(2f), left + barWidth, bottom),
                    2f,
                    2f,
                    fill(BRAND_START),
                )
            }
            val day = index + 1
            if (day == 1 || day % 5 == 0) {
                canvas.drawText(
                    day.toString(),
                    left + barWidth / 2,
                    bottom + 12f,
                    text(8f, MUTED, align = Paint.Align.CENTER),
                )
            }
        }
        y = bottom + 36f
    }

    /** Short notes on where the user could save, each wrapped over as many lines as it needs. */
    private fun drawSavingNotes(notes: List<String>) {
        if (notes.isEmpty()) return
        drawSectionTitle(context.getString(R.string.statement_pdf_where_to_save))
        val paint = text(11f, INK)
        notes.forEach { note ->
            val lines = wrap(note, paint, CONTENT_WIDTH - 16f)
            ensureRoom(lines.size * NOTE_LINE_HEIGHT + 8f)
            canvas.drawCircle(MARGIN + 3f, y + 10f, 2.5f, fill(BRAND_END))
            lines.forEachIndexed { index, line ->
                canvas.drawText(line, MARGIN + 14f, y + 14f + index * NOTE_LINE_HEIGHT, paint)
            }
            y += lines.size * NOTE_LINE_HEIGHT + 8f
        }
        y += 20f
    }

    private fun wrap(
        value: String,
        paint: TextPaint,
        width: Float,
    ): List<String> {
        val lines = mutableListOf<String>()
        var current = ""
        value.split(" ").forEach { word ->
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= width || current.isEmpty()) {
                current = candidate
            } else {
                lines += current
                current = word
            }
        }
        if (current.isNotEmpty()) lines += current
        return lines
    }

    // endregion

    // region Categories

    private fun drawCategories() {
        drawSectionTitle(context.getString(R.string.export_pdf_by_category))
        val rows = report.categories.topWithRest()
        if (rows.isEmpty()) {
            drawEmptyLine(context.getString(R.string.export_pdf_no_spending))
            return
        }
        val largest = rows.maxOf { it.amount }.coerceAtLeast(1.0)
        rows.forEach { category ->
            ensureRoom(CATEGORY_ROW_HEIGHT)
            val baseline = y + 16f
            val namePaint = text(11f, INK)
            canvas.drawText(fit(category.name, namePaint, 150f), MARGIN, baseline, namePaint)

            val barLeft = MARGIN + 160f
            val barWidth = 200f
            val barTop = baseline - 8f
            canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + barWidth, barTop + 8f), 4f, 4f, fill(TRACK))
            val filled = (barWidth * (category.amount / largest)).toFloat().coerceAtLeast(6f)
            canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + filled, barTop + 8f), 4f, 4f, fill(BRAND_START))

            val share = if (report.totalSpent > 0) category.amount / report.totalSpent * 100 else 0.0
            canvas.drawText(
                String.format(locale, "%.0f%%", share),
                RIGHT - 100f,
                baseline,
                text(10f, MUTED, align = Paint.Align.RIGHT),
            )
            canvas.drawText(
                formatAmount(category.amount),
                RIGHT,
                baseline,
                text(11f, INK, bold = true, align = Paint.Align.RIGHT),
            )
            y += CATEGORY_ROW_HEIGHT
        }
        y += 24f
    }

    /** Keeps the chart readable when there are hundreds of categories: the top ones, then one row for the rest. */
    private fun List<ExportCategoryTotal>.topWithRest(): List<ExportCategoryTotal> {
        if (size <= MAX_CATEGORY_ROWS) return this
        val top = take(MAX_CATEGORY_ROWS - 1)
        val rest = drop(MAX_CATEGORY_ROWS - 1)
        return top + ExportCategoryTotal(
            name = context.getString(R.string.export_pdf_everything_else),
            amount = rest.sumOf { it.amount },
            count = rest.sumOf { it.count },
        )
    }

    // endregion

    // region Transactions

    private fun drawTransactions() {
        ensureRoom(SECTION_TITLE_HEIGHT + TABLE_HEADER_HEIGHT + TRANSACTION_ROW_HEIGHT)
        drawSectionTitle(context.getString(R.string.export_data_scope_all))
        if (report.transactions.isEmpty()) {
            drawEmptyLine(context.getString(R.string.export_pdf_empty))
            return
        }
        drawTableHeader()
        report.transactions.forEach { transaction ->
            ensureRoom(TRANSACTION_ROW_HEIGHT) { drawTableHeader() }
            drawTransactionRow(transaction)
        }
    }

    private fun drawTableHeader() {
        val paint = text(9f, MUTED, bold = true)
        val baseline = y + 12f
        canvas.drawText(context.getString(R.string.export_pdf_col_date), COL_DATE, baseline, paint)
        canvas.drawText(context.getString(R.string.expense_details_label), COL_DETAILS, baseline, paint)
        canvas.drawText(context.getString(R.string.paid_with_label), COL_PAID_WITH, baseline, paint)
        canvas.drawText(
            context.getString(R.string.expense_amount_label),
            RIGHT,
            baseline,
            text(9f, MUTED, bold = true, align = Paint.Align.RIGHT),
        )
        y += TABLE_HEADER_HEIGHT
        canvas.drawLine(MARGIN, y - 4f, RIGHT, y - 4f, linePaint)
    }

    private fun drawTransactionRow(transaction: TransactionRecord) {
        val date = Date(transaction.occurredAtEpochMillis)
        val first = y + 14f
        val second = y + 28f

        canvas.drawText(shortDate.format(date), COL_DATE, first, text(10f, INK))
        canvas.drawText(time.format(date), COL_DATE, second, text(9f, MUTED))

        val titlePaint = text(11f, INK, bold = true)
        val detailsWidth = COL_PAID_WITH - COL_DETAILS - 12f
        canvas.drawText(fit(transaction.title, titlePaint, detailsWidth), COL_DETAILS, first, titlePaint)
        val subtitle = listOfNotNull(
            transaction.category.takeIf { it.isNotBlank() },
            transaction.note?.takeIf { it.isNotBlank() },
        ).joinToString(" · ")
        val subtitlePaint = text(9f, MUTED)
        canvas.drawText(fit(subtitle, subtitlePaint, detailsWidth), COL_DETAILS, second, subtitlePaint)

        val paidWithPaint = text(10f, INK)
        val paidWith = transaction.paymentMethod?.label.orEmpty().ifBlank { "–" }
        canvas.drawText(fit(paidWith, paidWithPaint, AMOUNT_LEFT - COL_PAID_WITH), COL_PAID_WITH, first, paidWithPaint)

        val isIncome = transaction.type == TransactionRecordType.INCOME
        canvas.drawText(
            (if (isIncome) "+" else "-") + formatAmount(transaction.amount),
            RIGHT,
            first,
            text(11f, if (isIncome) INCOME else EXPENSE, bold = true, align = Paint.Align.RIGHT),
        )

        y += TRANSACTION_ROW_HEIGHT
        canvas.drawLine(MARGIN, y - 4f, RIGHT, y - 4f, linePaint)
    }

    // endregion

    // region Drawing helpers

    private fun drawSectionTitle(title: String) {
        ensureRoom(SECTION_TITLE_HEIGHT + CATEGORY_ROW_HEIGHT)
        canvas.drawText(title, MARGIN, y + 14f, text(13f, INK, bold = true))
        y += SECTION_TITLE_HEIGHT
    }

    private fun drawEmptyLine(message: String) {
        canvas.drawText(message, MARGIN, y + 14f, text(11f, MUTED))
        y += 24f + 24f
    }

    private fun text(
        size: Float,
        color: Int,
        bold: Boolean = false,
        align: Paint.Align = Paint.Align.LEFT,
    ): TextPaint {
        return TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            textAlign = align
        }
    }

    private fun fill(color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = LINE
        strokeWidth = 0.6f
    }

    private fun fit(value: String, paint: TextPaint, width: Float): String {
        return TextUtils.ellipsize(value, paint, width, TextUtils.TruncateAt.END).toString()
    }

    // endregion

    private companion object {
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
        const val MARGIN = 40f
        const val RIGHT = PAGE_WIDTH - MARGIN
        const val CONTENT_WIDTH = RIGHT - MARGIN
        const val HEADER_HEIGHT = 112f
        const val FOOTER_SPACE = 56f
        const val SECTION_TITLE_HEIGHT = 28f
        const val CATEGORY_ROW_HEIGHT = 26f
        const val TABLE_HEADER_HEIGHT = 22f
        const val TRANSACTION_ROW_HEIGHT = 38f
        const val MAX_CATEGORY_ROWS = 12
        const val DAILY_CHART_HEIGHT = 90f
        const val NOTE_LINE_HEIGHT = 15f

        const val COL_DATE = MARGIN
        const val COL_DETAILS = MARGIN + 72f
        const val COL_PAID_WITH = MARGIN + 330f
        const val AMOUNT_LEFT = RIGHT - 80f

        const val INK = 0xFF1D3557.toInt()
        const val MUTED = 0xFF667085.toInt()
        const val LINE = 0xFFD9E0DA.toInt()
        const val TRACK = 0xFFEEF1ED.toInt()
        const val SURFACE = 0xFFF2F7FC.toInt()
        const val WHITE = 0xFFFFFFFF.toInt()
        const val WHITE_SOFT = 0xE6FFFFFF.toInt()
        const val BRAND_START = 0xFF3B5BDB.toInt()
        const val BRAND_END = 0xFF7B4FE0.toInt()
        const val EXPENSE = 0xFFB9443A.toInt()
        const val INCOME = 0xFF1F7A57.toInt()
    }
}
