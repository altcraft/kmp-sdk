package com.altcraft.example

import android.content.Context
import com.altcraft.kmp.core.AltcraftConfig
import com.altcraft.kmp.core.SdkEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun initializePlatform(
    context: Any?,
    config: AltcraftConfig,
    onEvent: (SdkEvent) -> Unit,
    onComplete: (Boolean) -> Unit
) {
    require(context is Context) {
        "Android initialization requires a Context"
    }
    ExampleSdk.initializeAndroid(
        context = context,
        apiUrl = config.apiUrl,
        rToken = config.rToken,
        appId = config.appInfo?.appId,
        appIid = config.appInfo?.appIid,
        appVer = config.appInfo?.appVer,
        enableLogging = config.enableLogging ?: true,
        pushProviderPriority = config.pushProviderPriority,
        moduleConfigs = config.moduleConfigs,
        onEvent = onEvent,
        onComplete = onComplete
    )
}

actual fun currentTimestamp(): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

actual fun isIosPlatform(): Boolean = false

actual object AppPreferences {
    private const val PREFERENCES_NAME = "altcraft_example_ui"

    private fun preferences() =
        com.altcraft.kmp.core.AltcraftAndroid.requireContext()
            .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    actual fun getString(key: String): String? =
        preferences().getString(key, null)

    actual fun putString(key: String, value: String?) {
        preferences().edit().apply {
            if (value == null) remove(key) else putString(key, value)
        }.commit()
    }
}
