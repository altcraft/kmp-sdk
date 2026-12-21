package com.altcraft.example.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.altcraft.example.App
import com.altcraft.sdk.AltcraftSDK
import com.altcraft.sdk.push.push

/** Hosts the shared Compose UI and requests the notification runtime permission. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AltcraftSDK.push.requestNotificationPermission(this, this)
        setContent {
            App(platformContext = applicationContext)
        }
    }
}
