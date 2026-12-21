package com.altcraft.example

import android.content.Context
import com.altcraft.kmp.core.Altcraft
import com.altcraft.kmp.core.AltcraftConfig
import com.altcraft.kmp.core.AltcraftModuleConfig
import com.altcraft.kmp.core.AppInfo
import com.altcraft.kmp.core.SdkEvent
import com.altcraft.kmp.core.initialize

fun ExampleSdk.initializeAndroid(
    context: Context,
    apiUrl: String,
    rToken: String?,
    appId: String?,
    appIid: String?,
    appVer: String?,
    enableLogging: Boolean,
    pushProviderPriority: List<String>? = null,
    moduleConfigs: List<AltcraftModuleConfig> = emptyList(),
    onEvent: (SdkEvent) -> Unit,
    onComplete: (Boolean) -> Unit
) {
    Altcraft.setEventHandler(onEvent)
    Altcraft.initialize(
        context = context,
        config = AltcraftConfig(
            apiUrl = apiUrl,
            rToken = rToken,
            appInfo = AppInfo(
                appId = appId,
                appIid = appIid,
                appVer = appVer
            ),
            enableLogging = enableLogging,
            pushProviderPriority = pushProviderPriority,
            moduleConfigs = moduleConfigs
        ),
        completion = onComplete
    )
}
