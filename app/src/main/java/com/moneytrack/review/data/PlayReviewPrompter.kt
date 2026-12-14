// Copyright (c) 2026 shyakdas

package com.moneytrack.review.data

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import com.google.android.play.core.review.ReviewManager
import com.moneytrack.review.domain.ReviewPrompter
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Google Play's in-app review sheet. Play decides whether it appears (it has a quota and never shows in debug or
 * sideloaded builds) and never reports what the user did, so the app carries on either way. The sheet needs an
 * Activity, so [MoneyTrackApp][com.moneytrack.MoneyTrackApp] registers this to follow the resumed one.
 */
@Singleton
class PlayReviewPrompter @Inject constructor(private val reviewManager: ReviewManager) :
    ReviewPrompter,
    Application.ActivityLifecycleCallbacks {

    private var activity = WeakReference<Activity>(null)

    override fun requestReview() {
        reviewManager.requestReviewFlow().addOnCompleteListener { request ->
            val host = activity.get()
            if (request.isSuccessful && host != null && !host.isFinishing) {
                reviewManager.launchReviewFlow(host, request.result)
            } else {
                Log.i(LOG_TAG, "Review sheet not shown", request.exception)
            }
        }
    }

    override fun onActivityResumed(activity: Activity) {
        this.activity = WeakReference(activity)
    }

    override fun onActivityPaused(activity: Activity) {
        if (this.activity.get() === activity) this.activity = WeakReference(null)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

    override fun onActivityStarted(activity: Activity) = Unit

    override fun onActivityStopped(activity: Activity) = Unit

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    override fun onActivityDestroyed(activity: Activity) = Unit

    private companion object {
        const val LOG_TAG = "InAppReview"
    }
}
