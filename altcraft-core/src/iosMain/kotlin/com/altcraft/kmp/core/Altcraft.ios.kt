package com.altcraft.kmp.core

import com.altcraft.kmp.core.bridge.ACCoreBridge
import kotlinx.cinterop.ExperimentalForeignApi

/**
 * iOS adapter that forwards calls to [ACCoreBridge], which is implemented in
 * Swift on top of the native Altcraft SDK.
 */
@OptIn(ExperimentalForeignApi::class)
private class IosAltcraftSdk : AltcraftSdk {
    private val bridge = ACCoreBridge()

    override fun initialize(config: AltcraftConfig, completion: (Boolean) -> Unit) {
        val appInfo = config.appInfo
        bridge.setupWithApiUrl(
            apiUrl = config.apiUrl,
            rToken = config.rToken,
            appId = appInfo?.appId,
            appIid = appInfo?.appIid,
            appVer = appInfo?.appVer,
            enableLogging = config.enableLogging ?: false,
            hasEnableLogging = config.enableLogging != null,
            moduleConfigsJson = JsonCodec.encode(config.moduleConfigsMap()),
            pushProviderPriority = config.pushProviderPriority?.map { it.toIosProvider() },
            completion = { success -> completion(success) }
        )
    }

    override fun clear(completion: () -> Unit) {
        bridge.clearWithCompletion { completion() }
    }

    override fun isAuthenticated(completion: (Boolean) -> Unit) {
        bridge.isAuthenticatedWithCompletion { value -> completion(value) }
    }

    override fun authenticate() {
        bridge.authenticate()
    }

    override fun logOut() {
        bridge.logOut()
    }

    override fun setJwtProvider(provider: (() -> String?)?) {
        bridge.setJWTProviderWithProvider(provider)
    }

    override fun setEventHandler(handler: ((SdkEvent) -> Unit)?) {
        if (handler == null) {
            bridge.setEventHandler(null)
        } else {
            bridge.setEventHandler { function, event, message, valueJson, isError ->
                handler(
                    SdkEvent(
                        function = function.orEmpty(),
                        event = event,
                        message = message,
                        valueJson = valueJson,
                        isError = isError
                    )
                )
            }
        }
    }
}

/** Maps public provider aliases to the names expected by the iOS SDK. */
private fun String.toIosProvider(): String = when (this) {
    "apns" -> "ios-apns"
    "fcm" -> "ios-firebase"
    "hms" -> "ios-huawei"
    else -> this
}

internal actual fun platformAltcraftSdk(): AltcraftSdk = IosAltcraftSdk()
