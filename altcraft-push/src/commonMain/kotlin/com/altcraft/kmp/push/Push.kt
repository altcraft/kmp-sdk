package com.altcraft.kmp.push

import com.altcraft.kmp.core.AltcraftModuleConfig
import com.altcraft.kmp.core.CategoryData
import com.altcraft.kmp.core.ResponseWithHttpCode

/**
 * Push token together with the provider that issued it.
 *
 * [provider] uses the public aliases `fcm`, `hms`, `rustore` or `apns`.
 */
data class TokenData(
    val provider: String,
    val token: String
)

/** Push configuration that can be passed to the native SDK setup. */
data class PushConfig(
    val providerPriority: List<String>? = null
) : AltcraftModuleConfig {
    override val moduleId: String = "push"

    override fun toMap(): Map<String, Any?> = buildMap {
        providerPriority?.let { put("providerPriority", it) }
    }
}

/** Platform-specific push implementation behind [Push]. */
internal interface PushApi {
    fun pushSubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    )

    fun pushSuspend(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    )

    fun pushUnSubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    )

    fun unSuspendPushSubscription(completion: (ResponseWithHttpCode?) -> Unit)
    fun getStatusOfLatestSubscription(completion: (ResponseWithHttpCode?) -> Unit)
    fun getStatusForCurrentSubscription(completion: (ResponseWithHttpCode?) -> Unit)

    fun getStatusOfLatestSubscriptionForProvider(
        provider: String?,
        completion: (ResponseWithHttpCode?) -> Unit
    )

    fun getPushToken(completion: (TokenData?) -> Unit)
    fun setPushToken(provider: String, token: String?)
    fun forcedTokenUpdate(completion: () -> Unit)
    fun deleteDeviceToken(provider: String, completion: () -> Unit)
    fun changePushProviderPriorityList(priorityList: List<String>, completion: () -> Unit)
    fun takePush(message: Map<String, String>)
    fun isAltcraftPush(message: Map<String, String>): Boolean
    fun deliveryEvent(message: Map<String, String>?, messageUID: String?)
    fun openEvent(message: Map<String, String>?, messageUID: String?)
}

internal expect fun platformPushApi(): PushApi

/**
 * Push notification facade.
 *
 * Subscription methods mirror the native SDK API. `sync = true` asks the
 * backend to return a synchronous response; optional profile/custom fields,
 * categories, `replace` and `skipTriggers` are forwarded unchanged to the
 * platform implementation.
 */
object Push {
    private val api: PushApi by lazy { platformPushApi() }

    /** Subscribes the current profile to push notifications. */
    fun pushSubscribe(
        sync: Boolean = true,
        profileFields: Map<String, Any?>? = null,
        customFields: Map<String, Any?>? = null,
        cats: List<CategoryData>? = null,
        replace: Boolean? = null,
        skipTriggers: Boolean? = null
    ) {
        api.pushSubscribe(sync, profileFields, customFields, cats, replace, skipTriggers)
    }

    /** Suspends an existing push subscription without deleting it. */
    fun pushSuspend(
        sync: Boolean = true,
        profileFields: Map<String, Any?>? = null,
        customFields: Map<String, Any?>? = null,
        cats: List<CategoryData>? = null,
        replace: Boolean? = null,
        skipTriggers: Boolean? = null
    ) {
        api.pushSuspend(sync, profileFields, customFields, cats, replace, skipTriggers)
    }

    /** Removes the current push subscription. */
    fun pushUnSubscribe(
        sync: Boolean = true,
        profileFields: Map<String, Any?>? = null,
        customFields: Map<String, Any?>? = null,
        cats: List<CategoryData>? = null,
        replace: Boolean? = null,
        skipTriggers: Boolean? = null
    ) {
        api.pushUnSubscribe(sync, profileFields, customFields, cats, replace, skipTriggers)
    }

    /** Restores a previously suspended push subscription. */
    fun unSuspendPushSubscription(completion: (ResponseWithHttpCode?) -> Unit) {
        api.unSuspendPushSubscription(completion)
    }

    /** Returns the latest subscription status for the current profile. */
    fun getStatusOfLatestSubscription(completion: (ResponseWithHttpCode?) -> Unit) {
        api.getStatusOfLatestSubscription(completion)
    }

    /** Returns the status of the subscription active on this device. */
    fun getStatusForCurrentSubscription(completion: (ResponseWithHttpCode?) -> Unit) {
        api.getStatusForCurrentSubscription(completion)
    }

    /** Returns the latest subscription status for [provider], or for all providers. */
    fun getStatusOfLatestSubscriptionForProvider(
        provider: String? = null,
        completion: (ResponseWithHttpCode?) -> Unit
    ) {
        api.getStatusOfLatestSubscriptionForProvider(provider, completion)
    }

    /** Returns the current push token and its provider. */
    fun getPushToken(completion: (TokenData?) -> Unit) {
        api.getPushToken(completion)
    }

    /**
     * Supplies a push token obtained outside the SDK.
     *
     * Pass `null` as [token] to remove the token for [provider].
     */
    fun setPushToken(provider: String, token: String?) {
        api.setPushToken(provider, token)
    }

    /** Forces the native SDK to refresh and upload the push token. */
    fun forcedTokenUpdate(completion: () -> Unit = {}) {
        api.forcedTokenUpdate(completion)
    }

    /** Deletes the device token for [provider]. */
    fun deleteDeviceToken(provider: String, completion: () -> Unit = {}) {
        api.deleteDeviceToken(provider, completion)
    }

    /** Changes the order in which push providers are selected. */
    fun changePushProviderPriorityList(
        priorityList: List<String>,
        completion: () -> Unit = {}
    ) {
        api.changePushProviderPriorityList(priorityList, completion)
    }

    /**
     * Handles a remote push payload received by the host application.
     *
     * Call this from the platform push service before processing the message.
     */
    fun takePush(message: Map<String, String>) {
        api.takePush(message)
    }

    /** Checks whether [message] was produced by Altcraft. */
    fun isAltcraftPush(message: Map<String, String>): Boolean =
        api.isAltcraftPush(message)

    /**
     * Reports that a push was delivered.
     *
     * Either the original [message] or its [messageUID] must be provided.
     * iOS handles delivery tracking natively, so this is a no-op there.
     */
    fun deliveryEvent(message: Map<String, String>? = null, messageUID: String? = null) {
        api.deliveryEvent(message, messageUID)
    }

    /**
     * Reports that a push was opened.
     *
     * Either the original [message] or its [messageUID] must be provided.
     * iOS handles open tracking natively, so this is a no-op there.
     */
    fun openEvent(message: Map<String, String>? = null, messageUID: String? = null) {
        api.openEvent(message, messageUID)
    }
}
