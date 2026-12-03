package com.example

import android.app.Application
import com.example.data.remote.RevenueCatSubscriptionManager

/**
 * Custom Application class initializing RevenueCat SDK cleanly on startup
 * using the BuildConfig key injected via AI Studio Secrets / Secrets Gradle Plugin.
 * Note: Firebase App Check remains intentionally initialized in MainActivity.onCreate(intent).
 */
class SudanCertApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        RevenueCatSubscriptionManager.initialize(this)
    }
}
