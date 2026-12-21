package com.altcraft.example

import com.altcraft.kmp.core.Altcraft
import com.altcraft.kmp.core.AltcraftConfig
import com.altcraft.kmp.core.AltcraftModuleConfig
import com.altcraft.kmp.core.AppInfo
import com.altcraft.kmp.core.CategoryData
import com.altcraft.kmp.core.SdkEvent
import com.altcraft.kmp.inapp.InApp
import com.altcraft.kmp.inapp.InAppAnimation
import com.altcraft.kmp.inapp.JsonContentApi
import com.altcraft.kmp.profile.Profile
import com.altcraft.kmp.push.Push
import com.altcraft.kmp.target.Target
import com.altcraft.kmp.target.TargetSubscription
import com.altcraft.kmp.target.UTM

/**
 * Thin demonstration facade used by the example applications.
 *
 * It shows how to call the public KMP modules without exposing platform
 * specific types, except for the Android initialization entry point.
 */
object ExampleSdk {
    /** Configures the event handler and initializes the SDK. */
    fun initialize(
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
            AltcraftConfig(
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
            onComplete
        )
    }

    /** Clears native SDK state. */
    fun clear() {
        Altcraft.clear()
    }

    /** Starts authentication with the installed JWT provider. */
    fun authenticate() {
        Altcraft.authenticate()
    }

    /** Logs out the current profile. */
    fun logOut() {
        Altcraft.logOut()
    }

    /** Reports the current authentication state. */
    fun isAuthenticated(completion: (Boolean) -> Unit) {
        Altcraft.isAuthenticated(completion)
    }

    /** Subscribes to push notifications. */
    fun pushSubscribe(
        sync: Boolean = true,
        profileFields: Map<String, Any?>? = null,
        customFields: Map<String, Any?>? = null,
        cats: List<CategoryData>? = null
    ) {
        Push.pushSubscribe(sync, profileFields, customFields, cats)
    }

    /** Removes the push subscription. */
    fun pushUnsubscribe(sync: Boolean = true) {
        Push.pushUnSubscribe(sync)
    }

    /** Returns only the push token string. */
    fun pushToken(completion: (String?) -> Unit) {
        Push.getPushToken { completion(it?.token) }
    }

    /** Sends a target event. */
    fun sendTarget(
        sid: String,
        eventName: String,
        payload: Map<String, Any?>? = null,
        matching: Map<String, Any?>? = null,
        matchingType: String? = null,
        profileFields: Map<String, Any?>? = null,
        subscription: TargetSubscription? = null,
        utm: UTM? = null
    ) {
        Target.sendTarget(
            sid = sid,
            eventName = eventName,
            payload = payload,
            matching = matching,
            matchingType = matchingType,
            profileFields = profileFields,
            subscription = subscription,
            utm = utm
        )
    }

    /** Updates profile fields. */
    fun updateProfileFields(
        profileFields: Map<String, Any?>?,
        skipTriggers: Boolean? = null
    ) {
        Profile.updateProfileFields(profileFields, skipTriggers)
    }

    /** Subscribes to in-app messages. */
    fun inAppSubscribe(sync: Boolean = true) {
        InApp.inAppSubscribe(sync = sync)
    }

    /** Removes the in-app subscription. */
    fun inAppUnsubscribe(sync: Boolean = true) {
        InApp.inAppUnsubscribe(sync = sync)
    }

    /** Reports the current screen to the in-app module. */
    fun inAppSetScreen(screen: String) {
        InApp.setScreen(screen)
    }

    /** Fires an in-app trigger. */
    fun inAppTrigger(name: String) {
        InApp.trigger(name)
    }

    /** Requests fresh in-app placements. */
    fun inAppGetPlacements() {
        InApp.getPlacements()
    }

    /** Installs custom in-app animations. */
    fun inAppSetAnimations(animations: List<InAppAnimation>) {
        InApp.setAnimations(animations)
    }

    /** Subscribes to raw in-app JSON content. */
    fun inAppSubscribeJsonContent(handler: (String) -> Unit) {
        JsonContentApi.subscribe(handler)
    }

    /** Stops listening for in-app JSON content. */
    fun inAppUnsubscribeJsonContent() {
        JsonContentApi.unsubscribe()
    }
}
