// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate.domain

import javax.inject.Inject

/**
 * Decides whether this build is too old to use. Raise `min_supported_version_code_android` in Remote Config above a
 * broken build's version code and that build shows a blocking "Update needed" screen on its next launch. The default,
 * 0, never blocks.
 */
class CheckForceUpdateUseCase @Inject constructor(
    private val config: AppUpdateConfig,
    private val installedApp: InstalledApp
) {
    /** The update this build needs, or null while it is still supported. */
    operator fun invoke(): RequiredUpdate? {
        if (installedApp.versionCode >= config.minSupportedVersionCode()) return null
        val storeUrl = config.storeUrl().trim().ifEmpty { installedApp.playStoreUrl }
        return RequiredUpdate(storeUrl = storeUrl)
    }
}

/** This build must be updated from [storeUrl] before the app can be used. */
data class RequiredUpdate(val storeUrl: String)

/** The build that is running: its version code and the package Google Play knows it by. */
data class InstalledApp(val versionCode: Long, val packageName: String) {
    val playStoreUrl: String get() = "https://play.google.com/store/apps/details?id=$packageName"
}
