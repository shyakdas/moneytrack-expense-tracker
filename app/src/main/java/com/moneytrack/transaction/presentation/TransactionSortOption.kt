// Copyright (c) 2026 shyakdas

package com.moneytrack.transaction.presentation

import androidx.annotation.StringRes
import com.moneytrack.R

enum class TransactionSortOption(val label: String, @StringRes val labelRes: Int) {
    NEWEST("Newest", R.string.transaction_sort_newest),
    HIGHEST("Highest", R.string.transaction_sort_highest),
    LOWEST("Lowest", R.string.transaction_sort_lowest),
}

const val ALL_CATEGORIES_FILTER = "All"
