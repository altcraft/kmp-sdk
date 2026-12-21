package com.altcraft.kmp.core

import android.content.Context
import com.altcraft.sdk.AltcraftSDK
import com.altcraft.sdk.config.AltcraftConfiguration
import com.altcraft.sdk.data.models.CoreModels
import com.altcraft.sdk.events.SDKEvents
import com.altcraft.sdk.platform.authenticate.AuthAPI
import com.altcraft.sdk.platform.authenticate.external.jwt.JWTInterface
import com.altcraft.sdk.push.config.pushConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/**
 * Holds the application context between the public initialization call and
 * later module calls. Only the application context is stored to avoid leaking
 * an Activity.
 */
private object AndroidContextHolder {
    var applicationContext: Context? = null
}

/** Helpers shared by Android implementations of the KMP modules. */
object AltcraftAndroid {
    fun install(context: Context) {
        AndroidContextHolder.applicationContext = context.applicationContext
    }

    /**
     * Returns the context captured during initialization.
     *
     * Throws when the SDK was used before `Altcraft.initialize(context, ...)`.
     */
    fun requireContext(): Context = AndroidContextHolder.applicationContext
        ?: error(
            "Call Altcraft.initialize(context, config) on Android before using the SDK"
        )
}

/**
 * Android-specific initialization entry point.
 *
 * Registers the application context and then delegates to the common
 * [Altcraft.initialize] method.
 */
fun Altcraft.initialize(
    context: Context,
    config: AltcraftConfig,
    completion: (Boolean) -> Unit = {}
) {
    AltcraftAndroid.install(context)
    initialize(config, completion)
}

/** Android adapter over the native Altcraft SDK. */
private class AndroidAltcraftSdk : AltcraftSdk {
    private val context: Context
        get() = AndroidContextHolder.applicationContext
            ?: error(
                "Call Altcraft.initialize(context, config) on Android before using the SDK"
            )

    override fun initialize(config: AltcraftConfig, completion: (Boolean) -> Unit) {
        val targetContext = context
        val appInfo = CoreModels.PropertyModel.AppInfo(
            appID = config.appInfo?.appId.orEmpty(),
            appIID = config.appInfo?.appIid.orEmpty(),
            appVer = config.appInfo?.appVer.orEmpty()
        )
        val builder = AltcraftConfiguration.Builder(
            apiUrl = config.apiUrl,
            rToken = config.rToken,
            appInfo = appInfo,
            enableLogging = config.enableLogging
        )
        config.pushProviderPriority?.let { priority ->
            builder.pushConfig(providerPriority = priority.map { it.toAndroidProvider() })
        }
        AltcraftAndroidModuleRegistry.applyAll(builder, config.moduleConfigsMap())
        val configuration = builder.build()

        AltcraftSDK.initialization(targetContext, configuration) { result ->
            completion(result.isSuccess)
        }
    }

    override fun clear(completion: () -> Unit) {
        AltcraftSDK.clear(context, completion)
    }

    override fun isAuthenticated(completion: (Boolean) -> Unit) {
        val targetContext = context
        CoroutineScope(Dispatchers.Main).launch {
            completion(AuthAPI.isAuthenticated(targetContext))
        }
    }

    override fun authenticate() {
        AltcraftSDK.auth.authenticate(context)
    }

    override fun logOut() {
        AltcraftSDK.auth.logOut(context)
    }

    override fun setJwtProvider(provider: (() -> String?)?) {
        AltcraftSDK.auth.setJWTProvider(
            provider?.let { tokenProvider ->
                object : JWTInterface {
                    override fun getJWT(): String? = tokenProvider()
                }
            }
        )
    }

    override fun setEventHandler(handler: ((SdkEvent) -> Unit)?) {
        if (handler == null) {
            SDKEvents.subscription.unsubscribe()
        } else {
            // Convert the native event model into the platform-independent
            // representation used by the KMP facade.
            SDKEvents.subscription.subscribe { event ->
                handler(
                    SdkEvent(
                        function = event.function,
                        event = event.event?.message,
                        message = event.eventMessage,
                        valueJson = event.eventValue.toJsonOrNull(),
                        isError = event is CoreModels.SDKEventModel.Error
                    )
                )
            }
        }
    }
}

/** Maps public provider aliases to the names expected by the Android SDK. */
private fun String.toAndroidProvider(): String = when (this) {
    "fcm" -> "android-firebase"
    "hms" -> "android-huawei"
    "rustore" -> "android-rustore"
    else -> this
}

/** Serializes native event values, including SDK model objects, to JSON. */
private fun Map<String, Any?>?.toJsonOrNull(): String? =
    JsonCodec.encodeMap(
        this?.mapValues { (_, value) -> value.toJsonCompatible() }
    )

/**
 * Recursively prepares native SDK models for [JsonCodec].
 *
 * The native event payload may contain serializable SDK models that the
 * generic map encoder cannot handle directly.
 */
private fun Any?.toJsonCompatible(): Any? = when (this) {
    is Map<*, *> -> entries.associate { (key, value) ->
        key.toString() to value.toJsonCompatible()
    }
    is Iterable<*> -> map { it.toJsonCompatible() }
    is Array<*> -> map { it.toJsonCompatible() }
    is JsonElement -> this
    is CoreModels.ProfileModel.ProfileData ->
        Json.encodeToJsonElement(CoreModels.ProfileModel.ProfileData.serializer(), this)
    is CoreModels.ProfileModel.SubscriptionData ->
        Json.encodeToJsonElement(CoreModels.ProfileModel.SubscriptionData.serializer(), this)
    is CoreModels.ProfileModel.CategoryData ->
        Json.encodeToJsonElement(CoreModels.ProfileModel.CategoryData.serializer(), this)
    else -> this
}

internal actual fun platformAltcraftSdk(): AltcraftSdk = AndroidAltcraftSdk()
