package com.altcraft.kmp.push

import com.altcraft.kmp.core.CategoryData
import com.altcraft.kmp.core.JsonCodec
import com.altcraft.kmp.core.ResponseWithHttpCode
import com.altcraft.kmp.core.bridge.ACPushBridge
import kotlinx.cinterop.ExperimentalForeignApi

/**
 * iOS push adapter.
 *
 * Complex subscription arguments are serialized to JSON and restored by
 * [ACPushBridge] on the Swift side.
 */
@OptIn(ExperimentalForeignApi::class)
private class IosPushApi : PushApi {
    private val bridge = ACPushBridge()

    override fun pushSubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    ) {
        bridge.pushSubscribeWithSync(
            sync = sync,
            profileFieldsJson = JsonCodec.encodeMap(profileFields),
            customFieldsJson = JsonCodec.encodeMap(customFields),
            catsJson = cats?.let { JsonCodec.encode(it.map(::categoryToMap)) },
            replace = replace ?: false,
            hasReplace = replace != null,
            skipTriggers = skipTriggers ?: false,
            hasSkipTriggers = skipTriggers != null
        )
    }

    override fun pushSuspend(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    ) {
        bridge.pushSuspendWithSync(
            sync = sync,
            profileFieldsJson = JsonCodec.encodeMap(profileFields),
            customFieldsJson = JsonCodec.encodeMap(customFields),
            catsJson = cats?.let { JsonCodec.encode(it.map(::categoryToMap)) },
            replace = replace ?: false,
            hasReplace = replace != null,
            skipTriggers = skipTriggers ?: false,
            hasSkipTriggers = skipTriggers != null
        )
    }

    override fun pushUnSubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    ) {
        bridge.pushUnsubscribeWithSync(
            sync = sync,
            profileFieldsJson = JsonCodec.encodeMap(profileFields),
            customFieldsJson = JsonCodec.encodeMap(customFields),
            catsJson = cats?.let { JsonCodec.encode(it.map(::categoryToMap)) },
            replace = replace ?: false,
            hasReplace = replace != null,
            skipTriggers = skipTriggers ?: false,
            hasSkipTriggers = skipTriggers != null
        )
    }

    override fun unSuspendPushSubscription(completion: (ResponseWithHttpCode?) -> Unit) {
        bridge.unSuspendWithCompletion { httpCode, bodyJson ->
            completion(httpCode.toKmpResponse(bodyJson))
        }
    }

    override fun getStatusOfLatestSubscription(completion: (ResponseWithHttpCode?) -> Unit) {
        bridge.latestWithCompletion { httpCode, bodyJson ->
            completion(httpCode.toKmpResponse(bodyJson))
        }
    }

    override fun getStatusForCurrentSubscription(completion: (ResponseWithHttpCode?) -> Unit) {
        bridge.currentWithCompletion { httpCode, bodyJson ->
            completion(httpCode.toKmpResponse(bodyJson))
        }
    }

    override fun getStatusOfLatestSubscriptionForProvider(
        provider: String?,
        completion: (ResponseWithHttpCode?) -> Unit
    ) {
        bridge.latestForProviderWithProvider(provider, completion = { httpCode, bodyJson ->
            completion(httpCode.toKmpResponse(bodyJson))
        })
    }

    override fun getPushToken(completion: (TokenData?) -> Unit) {
        bridge.getTokenWithCompletion { provider, token ->
            completion(
                if (provider != null && token != null) {
                    TokenData(provider.toKmpProvider(), token)
                } else {
                    null
                }
            )
        }
    }

    override fun setPushToken(provider: String, token: String?) {
        bridge.setTokenWithProvider(provider.toIosProvider(), token)
    }

    override fun forcedTokenUpdate(completion: () -> Unit) {
        bridge.forcedTokenUpdateWithCompletion { completion() }
    }

    override fun deleteDeviceToken(provider: String, completion: () -> Unit) {
        bridge.deleteTokenWithProvider(provider.toIosProvider(), completion = { completion() })
    }

    override fun changePushProviderPriorityList(
        priorityList: List<String>,
        completion: () -> Unit
    ) {
        bridge.changeProviderPriorityWithList(priorityList.map { it.toIosProvider() })
        completion()
    }

    // iOS receives push payloads through UNUserNotificationCenter and tracks
    // delivery/open events natively, so these receiver APIs are Android-only.
    override fun takePush(message: Map<String, String>) = Unit

    override fun isAltcraftPush(message: Map<String, String>): Boolean = false

    override fun deliveryEvent(message: Map<String, String>?, messageUID: String?) = Unit

    override fun openEvent(message: Map<String, String>?, messageUID: String?) = Unit
}

/** Maps public provider aliases to native iOS provider names. */
private fun String.toIosProvider(): String = when (this) {
    "apns" -> "ios-apns"
    "fcm" -> "ios-firebase"
    "hms" -> "ios-huawei"
    else -> this
}

/** Maps native iOS provider names back to public aliases. */
private fun String.toKmpProvider(): String = when (this) {
    "ios-apns" -> "apns"
    "ios-firebase" -> "fcm"
    "ios-huawei" -> "hms"
    else -> this
}

/** Converts a category to the JSON object expected by the Swift bridge. */
private fun categoryToMap(category: CategoryData): Map<String, Any?> = buildMap {
    category.name?.let { put("name", it) }
    category.title?.let { put("title", it) }
    category.steady?.let { put("steady", it) }
    category.active?.let { put("active", it) }
}

/**
 * Converts the bridge's numeric status code to the common response model.
 * A non-positive code means the bridge did not receive an HTTP response.
 */
private fun Long.toKmpResponse(bodyJson: String?): ResponseWithHttpCode = ResponseWithHttpCode(
    httpCode = takeIf { it > 0 }?.toInt(),
    response = JsonCodec.decodeObjectOrNull(bodyJson)
)

internal actual fun platformPushApi(): PushApi = IosPushApi()
