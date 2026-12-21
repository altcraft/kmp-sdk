package com.altcraft.example

import com.altcraft.kmp.core.AltcraftConfig
import com.altcraft.kmp.core.SdkEvent
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSUserDefaults

actual fun initializePlatform(
    context: Any?,
    config: AltcraftConfig,
    onEvent: (SdkEvent) -> Unit,
    onComplete: (Boolean) -> Unit
) {
    ExampleSdk.initialize(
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

actual fun currentTimestamp(): String {
    val formatter = NSDateFormatter().apply {
        dateFormat = "yyyy-MM-dd HH:mm:ss"
    }
    return formatter.stringFromDate(NSDate())
}

actual fun isIosPlatform(): Boolean = true

actual object AppPreferences {
    actual fun getString(key: String): String? =
        NSUserDefaults.standardUserDefaults.stringForKey(key)

    actual fun putString(key: String, value: String?) {
        val defaults = NSUserDefaults.standardUserDefaults
        if (value == null) {
            defaults.removeObjectForKey(key)
        } else {
            defaults.setObject(value, forKey = key)
        }
    }
}
