package com.altcraft.kmp.core

/**
 * Application metadata sent to the Altcraft backend.
 *
 * All fields are optional; omitted values are treated as empty by the native
 * SDK implementations.
 */
data class AppInfo(
    val appId: String? = null,
    val appIid: String? = null,
    val appVer: String? = null
)

/**
 * Common SDK configuration.
 *
 * @param apiUrl Altcraft API endpoint.
 * @param rToken optional runtime token used by the native SDK.
 * @param appInfo application metadata used for targeting and analytics.
 * @param enableLogging `null` keeps the platform default; `true`/`false`
 * explicitly enables or disables native logging.
 * @param pushProviderPriority provider order such as `fcm`, `hms`, `apns` or
 * `rustore`; values are translated to platform-specific provider names.
 */
interface AltcraftModuleConfig {
    val moduleId: String
    fun toMap(): Map<String, Any?>
}

data class AltcraftConfig(
    val apiUrl: String,
    val rToken: String? = null,
    val appInfo: AppInfo? = null,
    val enableLogging: Boolean? = null,
    val pushProviderPriority: List<String>? = null,
    val moduleConfigs: List<AltcraftModuleConfig> = emptyList()
) {
    fun moduleConfig(moduleId: String): Map<String, Any?>? =
        moduleConfigs.lastOrNull { it.moduleId == moduleId }?.toMap()

    fun moduleConfigsMap(): Map<String, Map<String, Any?>> =
        moduleConfigs.associate { it.moduleId to it.toMap() }
}

/**
 * Event emitted by the native SDK and forwarded to [Altcraft.setEventHandler].
 *
 * @param function native operation name, for example `initSDK`.
 * @param event optional event name.
 * @param message human-readable operation result or error description.
 * @param valueJson optional JSON-encoded value associated with the event.
 * @param isError `true` when the native SDK reported an error.
 */
data class SdkEvent(
    val function: String,
    val event: String? = null,
    val message: String? = null,
    val valueJson: String? = null,
    val isError: Boolean = false
)

/**
 * Category used when subscribing to push or in-app messages.
 *
 * @param name category name.
 * @param title display title.
 * @param steady whether the category is always active.
 * @param active current category state.
 */
data class CategoryData(
    val name: String?,
    val title: String? = null,
    val steady: Boolean? = null,
    val active: Boolean? = null
)

/**
 * Raw HTTP response returned by subscription status operations.
 *
 * [response] is a decoded JSON object; `null` means the native SDK returned no
 * body or the body could not be decoded.
 */
data class ResponseWithHttpCode(
    val httpCode: Int?,
    val response: Map<String, Any?>? = null
)
