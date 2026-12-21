package com.altcraft.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.altcraft.kmp.core.Altcraft
import com.altcraft.kmp.core.AltcraftConfig
import com.altcraft.kmp.core.AppInfo
import com.altcraft.kmp.core.CategoryData
import com.altcraft.kmp.core.JsonCodec
import com.altcraft.kmp.core.SdkEvent
import com.altcraft.kmp.inapp.InApp
import com.altcraft.kmp.push.Push
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val STATUS_SUBSCRIBED = "subscribed"
const val STATUS_UNSUBSCRIBED = "unsubscribed"
const val STATUS_SUSPENDED = "suspended"

const val PROVIDER_FCM = "fcm"
const val PROVIDER_HMS = "hms"
const val PROVIDER_RUSTORE = "rustore"
const val PROVIDER_APNS = "apns"

/** Event row rendered on the Logs screen. */
data class UiEvent(
    val function: String,
    val event: String?,
    val message: String,
    val valueJson: String?,
    val isError: Boolean,
    val timestamp: String
)

/** Platform storage used to keep subscription status across app launches. */
internal expect object AppPreferences {
    fun getString(key: String): String?
    fun putString(key: String, value: String?)
}

private const val PUSH_STATUS_KEY = "pushSubscriptionStatus"
private const val IN_APP_STATUS_KEY = "inAppSubscriptionStatus"
private const val CONFIG_KEY = "exampleConfig"
private const val JWT_KEY = "exampleJwt"
private const val SUBSCRIBE_SETTINGS_KEY = "exampleSubscribeSettings"

/**
 * Shared state for the example application.
 *
 * Besides driving Compose UI, this object demonstrates the recommended SDK
 * lifecycle: install a JWT provider, initialize, react to SDK events and keep
 * push/in-app status in sync with native responses.
 */
object AppState {
    private val scope = MainScope()

    val events = mutableStateListOf<UiEvent>()

    var apiUrl by mutableStateOf("")
    var rToken by mutableStateOf("")
    var appId by mutableStateOf("AltcraftMobile")
    var appIid by mutableStateOf("1.0.0")
    var appVer by mutableStateOf("1.0.0")
    var enableLogging by mutableStateOf(true)
    var jwtAnon by mutableStateOf("")
    var jwtReg by mutableStateOf("")
    var providerPriority: List<String> = emptyList()
    var subscribeSync by mutableStateOf(true)
    var subscribeReplace by mutableStateOf(false)
    var subscribeSkipTriggers by mutableStateOf(false)
    val customFields = mutableStateMapOf<String, String>()
    val profileFields = mutableStateMapOf<String, String>()
    val cats = mutableStateListOf<String>()

    private var activeJwt: String? = null

    var initializing by mutableStateOf(false)
    var initialized by mutableStateOf(false)
    var authenticated by mutableStateOf(false)
    private var statusState by mutableStateOf(STATUS_UNSUBSCRIBED)
    private var inAppStatusState by mutableStateOf(STATUS_UNSUBSCRIBED)

    var status: String
        get() = statusState
        set(value) {
            statusState = value
            AppPreferences.putString(PUSH_STATUS_KEY, value)
        }

    var inAppStatus: String
        get() = inAppStatusState
        set(value) {
            inAppStatusState = value
            AppPreferences.putString(IN_APP_STATUS_KEY, value)
        }

    var token by mutableStateOf<String?>(null)
    var provider by mutableStateOf<String?>(null)
    var tokenUpdateTime by mutableStateOf<String?>(null)
    var placementCount by mutableStateOf(0)

    /** Adds an SDK event to the log and updates derived UI state. */
    fun addEvent(event: SdkEvent) {
        scope.launch {
            val item = UiEvent(
                function = event.function,
                event = event.event,
                message = event.message.orEmpty(),
                valueJson = event.valueJson,
                isError = event.isError,
                timestamp = currentTimestamp()
            )
            events.add(item)
            while (events.size > 200) {
                events.removeAt(0)
            }
            handleEvent(item)
        }
    }

    fun log(message: String, isError: Boolean = false) {
        println("AltcraftExample ${if (isError) "error" else "info"}: $message")
    }

    fun clearEvents() {
        scope.launch { events.clear() }
    }

    fun defaultProviderPriority(): List<String> =
        if (isIosPlatform()) listOf(PROVIDER_APNS) else listOf(PROVIDER_FCM)

    /** Loads the configuration, JWTs and subscribe settings saved in the UI. */
    fun loadSettings() {
        val config = JsonCodec.decodeObjectOrNull(AppPreferences.getString(CONFIG_KEY))
        apiUrl = config?.get("apiUrl") as? String ?: ""
        rToken = config?.get("rToken") as? String ?: ""
        providerPriority = (config?.get("providerPriority") as? List<*>)
            ?.filterIsInstance<String>()
            ?: emptyList()

        val jwt = JsonCodec.decodeObjectOrNull(AppPreferences.getString(JWT_KEY))
        jwtAnon = jwt?.get("anon") as? String ?: ""
        jwtReg = jwt?.get("reg") as? String ?: ""

        val subscribe = JsonCodec.decodeObjectOrNull(
            AppPreferences.getString(SUBSCRIBE_SETTINGS_KEY)
        )
        subscribeSync = subscribe?.get("sync") as? Boolean ?: true
        subscribeReplace = subscribe?.get("replace") as? Boolean ?: false
        subscribeSkipTriggers = subscribe?.get("skipTriggers") as? Boolean ?: false
        customFields.clear()
        customFields.putAll(subscribe?.get("customFields").asStringMap())
        profileFields.clear()
        profileFields.putAll(subscribe?.get("profileFields").asStringMap())
        cats.clear()
        cats.addAll((subscribe?.get("cats") as? List<*>)?.filterIsInstance<String>() ?: emptyList())

        restoreStatuses()
    }

    fun persistConfig() {
        AppPreferences.putString(
            CONFIG_KEY,
            JsonCodec.encode(
                mapOf(
                    "apiUrl" to apiUrl,
                    "rToken" to rToken,
                    "providerPriority" to providerPriority
                )
            )
        )
    }

    fun clearConfig() {
        apiUrl = ""
        rToken = ""
        providerPriority = emptyList()
        AppPreferences.putString(CONFIG_KEY, null)
    }

    fun updateApiUrl(value: String) {
        apiUrl = value
    }

    fun updateRToken(value: String) {
        rToken = value
    }

    fun persistJwt() {
        AppPreferences.putString(
            JWT_KEY,
            JsonCodec.encode(mapOf("anon" to jwtAnon, "reg" to jwtReg))
        )
    }

    fun updateJwtAnon(value: String) {
        jwtAnon = value
    }

    fun updateJwtReg(value: String) {
        jwtReg = value
    }

    fun persistSubscribeSettings() {
        AppPreferences.putString(
            SUBSCRIBE_SETTINGS_KEY,
            JsonCodec.encode(
                mapOf(
                    "sync" to subscribeSync,
                    "replace" to subscribeReplace,
                    "skipTriggers" to subscribeSkipTriggers,
                    "customFields" to customFields.toMap(),
                    "profileFields" to profileFields.toMap(),
                    "cats" to cats.toList()
                )
            )
        )
    }

    fun resetSubscribeSettings() {
        subscribeSync = true
        subscribeReplace = false
        subscribeSkipTriggers = false
        customFields.clear()
        profileFields.clear()
        cats.clear()
        AppPreferences.putString(SUBSCRIBE_SETTINGS_KEY, null)
    }

    /**
     * Initializes the SDK with the current configuration.
     *
     * The JWT provider is installed before initialization so the native SDK
     * can request a token as soon as authentication starts.
     */
    fun initialize(context: Any?) {
        if (apiUrl.isBlank()) {
            log("API URL is empty", isError = true)
            return
        }
        if (initializing) {
            log("Initialization is already running")
            return
        }

        initializing = true
        initialized = false
        activeJwt = selectJwt(authenticated)
        Altcraft.setJwtProvider { currentJwt() }

        initializePlatform(
            context = context,
            config = AltcraftConfig(
                apiUrl = apiUrl.trim(),
                rToken = rToken.trim().ifBlank { null },
                appInfo = AppInfo(
                    appId = appId.trim().ifBlank { null },
                    appIid = appIid.trim().ifBlank { null },
                    appVer = appVer.trim().ifBlank { null }
                ),
                enableLogging = enableLogging,
                pushProviderPriority = providerPriority.ifEmpty { defaultProviderPriority() }
            ),
            onEvent = ::addEvent,
            onComplete = { success ->
                scope.launch {
                    initializing = false
                    initialized = success
                    if (success) {
                        Push.changePushProviderPriorityList(
                            providerPriority.ifEmpty { defaultProviderPriority() }
                        ) {
                            refreshToken()
                        }
                        refreshAuth()
                    }
                }
            }
        )

        restoreStatuses()
    }

    private fun restoreStatuses() {
        status = AppPreferences.getString(PUSH_STATUS_KEY) ?: STATUS_UNSUBSCRIBED
        inAppStatus = AppPreferences.getString(IN_APP_STATUS_KEY) ?: STATUS_UNSUBSCRIBED
    }

    /** Returns `false` and logs an error when the SDK is not initialized yet. */
    fun ensureInitialized(): Boolean {
        if (!initialized) {
            log("Initialize the SDK first", isError = true)
            return false
        }
        return true
    }

    /** Re-reads authentication state and switches the active JWT. */
    fun refreshAuth() {
        if (!initialized) return
        Altcraft.isAuthenticated { value ->
            scope.launch {
                authenticated = value
                activeJwt = selectJwt(value)
            }
        }
    }

    /** Switches to the registered JWT and starts authentication. */
    fun authenticate() {
        if (!ensureInitialized()) return
        activeJwt = selectJwt(true)
        Altcraft.authenticate()
        log("authenticate() called")
        scope.launch {
            delay(700)
            refreshAuth()
        }
    }

    /** Switches back to the anonymous JWT and logs the profile out. */
    fun logOut() {
        if (!ensureInitialized()) return
        activeJwt = selectJwt(false)
        Altcraft.logOut()
        log("logOut() called")
        scope.launch {
            delay(700)
            refreshAuth()
        }
    }

    /** Returns the JWT for the current authentication mode. */
    fun currentJwt(): String? = activeJwt?.takeIf { it.isNotBlank() }

    private fun selectJwt(useRegistered: Boolean): String? {
        val preferred = if (useRegistered) jwtReg else jwtAnon
        val fallback = if (useRegistered) jwtAnon else jwtReg
        return listOf(preferred, fallback)
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() && isValidJwt(it) }
    }

    private fun isValidJwt(token: String): Boolean {
        val parts = token.split('.')
        if (parts.size != 3 || parts.any { it.isEmpty() }) return false
        val base64Url = Regex("^[A-Za-z0-9_-]+$")
        return parts.all { base64Url.matches(it) && it.length % 4 != 1 }
    }

    /** Applies the JWT currently shown in settings. */
    fun saveJwt() {
        if (jwtAnon.isBlank() && jwtReg.isBlank()) {
            log("At least one JWT must be set", isError = true)
            return
        }
        if (jwtAnon.isNotBlank() && !isValidJwt(jwtAnon.trim())) {
            log("Anon.JWT is invalid: expected a complete JWT", isError = true)
            return
        }
        if (jwtReg.isNotBlank() && !isValidJwt(jwtReg.trim())) {
            log("Reg.JWT is invalid: expected a complete JWT", isError = true)
            return
        }
        activeJwt = selectJwt(authenticated)
        persistJwt()
        log("JWT saved")
    }

    /** Removes both JWTs from the UI state. */
    fun clearJwt() {
        jwtAnon = ""
        jwtReg = ""
        activeJwt = null
        AppPreferences.putString(JWT_KEY, null)
        log("JWT cleared")
    }

    /** Subscribes to push using the saved Subscribe settings. */
    fun pushSubscribe() {
        Push.pushSubscribe(
            sync = subscribeSync,
            profileFields = profileFields.takeIf { it.isNotEmpty() }?.toMap(),
            customFields = customFields.takeIf { it.isNotEmpty() }?.toMap(),
            cats = cats.takeIf { it.isNotEmpty() }?.map { CategoryData(name = it) },
            replace = subscribeReplace,
            skipTriggers = subscribeSkipTriggers
        )
    }

    /** Unsubscribes from push using the saved Subscribe settings. */
    fun pushUnsubscribe() {
        Push.pushUnSubscribe(
            sync = subscribeSync,
            profileFields = profileFields.takeIf { it.isNotEmpty() }?.toMap(),
            customFields = customFields.takeIf { it.isNotEmpty() }?.toMap(),
            cats = cats.takeIf { it.isNotEmpty() }?.map { CategoryData(name = it) },
            replace = subscribeReplace,
            skipTriggers = subscribeSkipTriggers
        )
    }

    /** Subscribes to in-app messages using the saved Subscribe settings. */
    fun inAppSubscribe() {
        InApp.inAppSubscribe(
            sync = subscribeSync,
            profileFields = profileFields.takeIf { it.isNotEmpty() }?.toMap(),
            customFields = customFields.takeIf { it.isNotEmpty() }?.toMap(),
            cats = cats.takeIf { it.isNotEmpty() }?.map { CategoryData(name = it) },
            replace = subscribeReplace,
            skipTriggers = subscribeSkipTriggers
        )
    }

    /** Unsubscribes from in-app messages using the saved Subscribe settings. */
    fun inAppUnsubscribe() {
        InApp.inAppUnsubscribe(
            sync = subscribeSync,
            profileFields = profileFields.takeIf { it.isNotEmpty() }?.toMap(),
            customFields = customFields.takeIf { it.isNotEmpty() }?.toMap(),
            cats = cats.takeIf { it.isNotEmpty() }?.map { CategoryData(name = it) },
            replace = subscribeReplace,
            skipTriggers = subscribeSkipTriggers
        )
    }

    /** Clears native SDK data and resets the example session state. */
    fun clearSdk() {
        if (!initialized) {
            resetSessionState()
            log("SDK is not initialized")
            return
        }
        Altcraft.clear {
            scope.launch {
                initialized = false
                resetSessionState()
                log("SDK cleared")
            }
        }
    }

    /** Stores the latest push token and its provider. */
    fun updateToken(value: String?, providerName: String?) {
        scope.launch {
            token = value
            provider = providerName
            if (value != null) {
                tokenUpdateTime = currentTimestamp()
            }
            log("Push token: ${value ?: "null"}")
        }
    }

    /** Asks the SDK for the current push token. */
    fun refreshToken() {
        if (!initialized) return
        Push.getPushToken { data ->
            if (data != null) {
                updateToken(data.token, data.provider)
            }
        }
    }

    private fun resetSessionState() {
        authenticated = false
        activeJwt = selectJwt(false)
        status = STATUS_UNSUBSCRIBED
        inAppStatus = STATUS_UNSUBSCRIBED
        token = null
        provider = null
        tokenUpdateTime = null
        placementCount = 0
    }

    /**
     * Maps native event strings to UI state.
     *
     * The example supports both direct event names and messages that start
     * with the operation name because the native SDKs report both formats.
     */
    private fun handleEvent(event: UiEvent) {
        val name = event.event ?: event.message
        val message = event.message
        val value = JsonCodec.decodeObjectOrNull(event.valueJson)

        fun matches(eventName: String): Boolean =
            name == eventName || message.startsWith(eventName)

        when {
            matches("successful request: push/subscribe") -> {
                status = subscriptionStatus(value) ?: STATUS_SUBSCRIBED
            }

            matches("successful request: push/suspend") ||
                matches("successful request: push/status") -> {
                status = subscriptionStatus(value) ?: STATUS_UNSUBSCRIBED
            }

            matches("successful request: push/unsubscribe") -> {
                status = STATUS_UNSUBSCRIBED
            }

            matches("failed request: push/status") -> {
                status = STATUS_UNSUBSCRIBED
            }

            matches("successful request: push/update") -> {
                val subscription = subscriptionFrom(value)
                val nextToken = subscription?.get("subscription_id")?.toString()
                val nextProvider = subscription?.get("provider")?.toString()
                if (nextToken != null && nextProvider != null) {
                    token = nextToken
                    provider = nextProvider
                }
                tokenUpdateTime = event.timestamp
            }

            name.startsWith("push provider set") -> {
                tokenUpdateTime = event.timestamp
                refreshToken()
            }

            message == "SDK configuration is installed" -> {
                refreshToken()
                refreshAuth()
            }

            message == "SDK data has been cleared" -> {
                resetSessionState()
            }

            matches("successful request: profile/authenticate") -> {
                authenticated = true
            }

            message.contains("User logged out") ||
                message.contains("User is not authenticated") -> {
                authenticated = false
            }

            matches("successful request: inapp/subscribe") -> {
                inAppStatus = STATUS_SUBSCRIBED
            }

            matches("successful request: inapp/unsubscribe") -> {
                inAppStatus = STATUS_UNSUBSCRIBED
            }

            matches("successful request: inapp/status") -> {
                inAppStatus = subscriptionStatus(value) ?: STATUS_UNSUBSCRIBED
            }

            matches("successful request: inapp/placements") -> {
                val allSmid = value?.get("all_smid")
                placementCount = if (allSmid is List<*>) allSmid.size else 0
            }
        }
    }

    /** Extracts the nested `profile.subscription` object from a response. */
    private fun subscriptionFrom(value: Map<String, Any?>?): Map<String, Any?>? {
        val profile = value?.get("profile") as? Map<*, *> ?: return null
        val subscription = profile["subscription"] as? Map<*, *> ?: return null
        return subscription.entries.associate { it.key.toString() to it.value }
    }

    private fun subscriptionStatus(value: Map<String, Any?>?): String? =
        subscriptionFrom(value)?.get("status")?.toString()
}

private fun Any?.asStringMap(): Map<String, String> =
    (this as? Map<*, *>)?.entries?.mapNotNull { (key, value) ->
        val k = key as? String ?: return@mapNotNull null
        val v = value as? String ?: return@mapNotNull null
        k to v
    }?.toMap() ?: emptyMap()
