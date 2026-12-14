// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate.domain

/** The update settings kept in Remote Config, so a broken release can be retired without shipping code. */
interface AppUpdateConfig {
    /** Fetches the newest values. Never throws: on failure the last fetched values stay in use. */
    suspend fun refresh()

    /** Builds below this version code must update. 0 (the default) means every build is supported. */
    fun minSupportedVersionCode(): Long

    /** Where "Update" sends people. Empty means this app's Google Play page. */
    fun storeUrl(): String
}
