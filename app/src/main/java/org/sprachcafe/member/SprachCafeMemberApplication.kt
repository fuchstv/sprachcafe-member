package org.sprachcafe.member

import android.app.Application
import io.sentry.android.core.SentryAndroid

class SprachCafeMemberApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val dsn = BuildConfig.SENTRY_DSN
        if (dsn.isBlank()) return

        SentryAndroid.init(this) { options ->
            options.dsn = dsn
            options.environment = if (BuildConfig.DEBUG) "development" else "production"
            options.release = "org.sprachcafe.member@${BuildConfig.VERSION_NAME}+${BuildConfig.VERSION_CODE}"
            options.dataCollection.userInfo = false
            options.isEnableUserInteractionTracing = true
            options.tracesSampleRate = if (BuildConfig.DEBUG) 1.0 else 0.1
            options.sessionReplay.sessionSampleRate = 0.1
            options.sessionReplay.onErrorSampleRate = 1.0
            options.logs.isEnabled = true
            options.isTombstoneEnabled = true
        }
    }
}
