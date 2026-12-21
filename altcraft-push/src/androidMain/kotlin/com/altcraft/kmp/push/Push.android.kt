package com.altcraft.kmp.push

import com.altcraft.kmp.core.AltcraftAndroid
import com.altcraft.kmp.core.CategoryData
import com.altcraft.kmp.core.JsonCodec
import com.altcraft.kmp.core.ResponseWithHttpCode as KmpResponseWithHttpCode
import com.altcraft.sdk.AltcraftSDK
import com.altcraft.sdk.push.push
import com.altcraft.sdk.data.models.CoreModels.ProfileModel.CategoryData as AndroidCategoryData
import com.altcraft.sdk.data.models.CoreModels.ResponseModel.ResponseWithHttpCode
import com.altcraft.sdk.data.models.CoreModels.ResponseModel.ResponseWithProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Android push adapter.
 *
 * Operations that return data or completion callbacks are launched on the main
 * dispatcher because the native Android SDK expects to be called from the main
 * thread.
 */
private class AndroidPushApi : PushApi {
    private val context get() = AltcraftAndroid.requireContext()
    private val scope = CoroutineScope(Dispatchers.Main)

    override fun pushSubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    ) {
        AltcraftSDK.push.subscription.subscribe(
            context = context,
            sync = sync,
            profileFields = profileFields,
            customFields = customFields,
            cats = cats?.map(::toAndroidCategory),
            replace = replace,
            skipTriggers = skipTriggers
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
        AltcraftSDK.push.subscription.suspend(
            context = context,
            sync = sync,
            profileFields = profileFields,
            customFields = customFields,
            cats = cats?.map(::toAndroidCategory),
            replace = replace,
            skipTriggers = skipTriggers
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
        AltcraftSDK.push.subscription.unsubscribe(
            context = context,
            sync = sync,
            profileFields = profileFields,
            customFields = customFields,
            cats = cats?.map(::toAndroidCategory),
            replace = replace,
            skipTriggers = skipTriggers
        )
    }

    override fun unSuspendPushSubscription(completion: (KmpResponseWithHttpCode?) -> Unit) {
        scope.launch {
            completion(AltcraftSDK.push.subscription.unSuspend(context)?.toKmp())
        }
    }

    override fun getStatusOfLatestSubscription(completion: (KmpResponseWithHttpCode?) -> Unit) {
        scope.launch {
            completion(AltcraftSDK.push.subscription.status.latest(context)?.toKmp())
        }
    }

    override fun getStatusForCurrentSubscription(completion: (KmpResponseWithHttpCode?) -> Unit) {
        scope.launch {
            completion(AltcraftSDK.push.subscription.status.current(context)?.toKmp())
        }
    }

    override fun getStatusOfLatestSubscriptionForProvider(
        provider: String?,
        completion: (KmpResponseWithHttpCode?) -> Unit
    ) {
        scope.launch {
            completion(
                AltcraftSDK.push.subscription.status.latestForProvider(context, provider)?.toKmp()
            )
        }
    }

    override fun getPushToken(completion: (TokenData?) -> Unit) {
        scope.launch {
            val token = AltcraftSDK.push.token.getToken(context)
            completion(token?.let { TokenData(it.provider.toKmpProvider(), it.token) })
        }
    }

    override fun setPushToken(provider: String, token: String?) {
        scope.launch {
            AltcraftSDK.push.token.setToken(context, provider.toAndroidProvider(), token)
        }
    }

    override fun forcedTokenUpdate(completion: () -> Unit) {
        scope.launch {
            AltcraftSDK.push.token.forcedTokenUpdate(context)
            completion()
        }
    }

    override fun deleteDeviceToken(provider: String, completion: () -> Unit) {
        scope.launch {
            AltcraftSDK.push.token.deleteToken(context, provider.toAndroidProvider())
            completion()
        }
    }

    override fun changePushProviderPriorityList(
        priorityList: List<String>,
        completion: () -> Unit
    ) {
        scope.launch {
            AltcraftSDK.push.token.changeProviderPriority(
                context,
                priorityList.map { it.toAndroidProvider() }
            )
            completion()
        }
    }

    override fun takePush(message: Map<String, String>) {
        AltcraftSDK.push.receiver.takePush(context, message)
    }

    override fun isAltcraftPush(message: Map<String, String>): Boolean =
        AltcraftSDK.push.receiver.isAltcraftPush(message)

    override fun deliveryEvent(message: Map<String, String>?, messageUID: String?) {
        scope.launch {
            AltcraftSDK.push.pushEvents.deliveryEvent(context, message, messageUID)
        }
    }

    override fun openEvent(message: Map<String, String>?, messageUID: String?) {
        scope.launch {
            AltcraftSDK.push.pushEvents.openEvent(context, message, messageUID)
        }
    }
}

/** Maps public provider aliases to native Android provider names. */
private fun String.toAndroidProvider(): String = when (this) {
    "fcm" -> "android-firebase"
    "hms" -> "android-huawei"
    "rustore" -> "android-rustore"
    else -> this
}

/** Maps native Android provider names back to public aliases. */
private fun String.toKmpProvider(): String = when (this) {
    "android-firebase" -> "fcm"
    "android-huawei" -> "hms"
    "android-rustore" -> "rustore"
    else -> this
}

/** Converts the common category model to the Android SDK model. */
private fun toAndroidCategory(category: CategoryData) = AndroidCategoryData(
    name = category.name,
    title = category.title,
    steady = category.steady,
    active = category.active
)

/**
 * Re-encodes a typed native response so the common layer can expose it as an
 * untyped JSON map.
 */
private fun ResponseWithHttpCode<ResponseWithProfile>.toKmp(): KmpResponseWithHttpCode {
    val body = response?.let {
        Json.encodeToString(ResponseWithProfile.serializer(), it)
    }
    return KmpResponseWithHttpCode(
        httpCode = httpCode,
        response = JsonCodec.decodeObjectOrNull(body)
    )
}

internal actual fun platformPushApi(): PushApi = AndroidPushApi()
