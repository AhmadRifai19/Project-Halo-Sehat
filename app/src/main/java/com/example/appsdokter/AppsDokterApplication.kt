package com.example.appsdokter

import android.app.Application

/**
 * Application level init.
 * Menyediakan application context global agar UserProfileRepository
 * (dan repository lain yang butuh Context) dapat dipakai dari Activity/Receiver.
 */
class AppsDokterApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        AppLocalContext.init(this)
    }
}
