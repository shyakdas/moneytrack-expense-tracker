// Copyright (c) 2026 shyakdas

package com.moneytrack.profile.domain.model

import com.moneytrack.transaction.domain.model.TransactionRecord

enum class ExportDataType {
    ALL,
}

enum class ExportDateRange(val days: Long) {
    LAST_30_DAYS(LAST_30_DAYS_VALUE),
    LAST_60_DAYS(LAST_60_DAYS_VALUE),
    LAST_90_DAYS(LAST_90_DAYS_VALUE),
    LAST_120_DAYS(LAST_120_DAYS_VALUE),
}

/** PDF comes first: a report people can read. CSV stays for anyone who wants a spreadsheet. */
enum class ExportFormat(val mimeType: String) {
    PDF("application/pdf"),
    CSV("text/csv"),
}

sealed interface ExportPayload {
    val fileName: String
}

data class CsvExportPayload(
    override val fileName: String,
    val content: String,
) : ExportPayload

data class PdfExportPayload(
    override val fileName: String,
    val report: ExportReport,
) : ExportPayload

/** Everything a PDF report shows. Built so a monthly statement can reuse it later. */
data class ExportReport(
    val fromEpochMillis: Long,
    val toEpochMillis: Long,
    val totalSpent: Double,
    val totalIncome: Double,
    val categories: List<ExportCategoryTotal>,
    /** Oldest first, the way a statement reads. */
    val transactions: List<TransactionRecord>,
)

data class ExportCategoryTotal(
    val name: String,
    val amount: Double,
    val count: Int,
)

private const val LAST_30_DAYS_VALUE = 30L
private const val LAST_60_DAYS_VALUE = 60L
private const val LAST_90_DAYS_VALUE = 90L
private const val LAST_120_DAYS_VALUE = 120L
