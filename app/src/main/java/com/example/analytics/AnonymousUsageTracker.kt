package com.example.analytics

import android.content.Context
import com.aptabase.Aptabase
import com.example.BuildConfig
import com.example.data.BrowserPreferences
import java.util.concurrent.TimeUnit

internal class AnonymousUsageTracker(
    context: Context,
    private val preferences: BrowserPreferences = BrowserPreferences(context),
    private val initializeSdk: () -> Unit = {
        Aptabase.instance.initialize(context, BuildConfig.APTABASE_APP_KEY)
    },
    private val eventSender: (String) -> Unit = {
        Aptabase.instance.trackEvent(it)
    },
    private val nowMillis: () -> Long = System::currentTimeMillis
) {
    @Volatile
    private var enabled = false

    private var initialized = false

    fun start() {
        setEnabled(preferences.isAnonymousUsageStatsEnabled())
    }

    fun setEnabled(enabled: Boolean) {
        preferences.setAnonymousUsageStatsEnabled(enabled)
        this.enabled = enabled

        if (!enabled) return

        initializeSdkIfNeeded()
        trackAppActiveIfDue()
    }

    private fun initializeSdkIfNeeded() {
        if (initialized) return
        initializeSdk()
        initialized = true
    }

    private fun trackAppActiveIfDue() {
        synchronized(this) {
            if (!enabled) return

            val now = nowMillis()
            val lastSent = preferences.getAnonymousUsageLastSentMillis()
            if (now - lastSent < MINIMUM_INTERVAL_MILLIS) return

            preferences.setAnonymousUsageLastSentMillis(now)
            eventSender(APP_ACTIVE_EVENT)
        }
    }

    private companion object {
        const val APP_ACTIVE_EVENT = "app_active"
        val MINIMUM_INTERVAL_MILLIS = TimeUnit.HOURS.toMillis(24)
    }
}
