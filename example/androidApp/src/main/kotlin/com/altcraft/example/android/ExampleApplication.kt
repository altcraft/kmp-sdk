package com.altcraft.example.android

import android.app.Application
import com.altcraft.kmp.core.AltcraftAndroid
import com.altcraft.sdk.AltcraftSDK
import com.altcraft.sdk.push.push

/**
 * Registers the FCM token provider before any activity is created.
 *
 * The native push module uses this provider to obtain a fresh Firebase token.
 */
class ExampleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AltcraftAndroid.install(this)
        AltcraftSDK.push.token.setFCMTokenProvider(FCMProvider())
    }
}
