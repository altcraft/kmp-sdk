package com.altcraft.kmp.inapp

import com.altcraft.kmp.core.AltcraftModuleConfig
import com.altcraft.kmp.core.CategoryData
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

/** Easing curve used by in-app animations. [wireName] is sent to the bridge. */
enum class InAppAnimationEasing(val wireName: String) {
    Linear("linear"),
    EaseIn("easeIn"),
    EaseOut("easeOut"),
    EaseInOut("easeInOut")
}

/**
 * Animation specification for in-app messages.
 *
 * [companyId] optionally limits the spec to a company. `null` means the spec
 * is a fallback for any company. Translation is expressed in dp on Android and
 * points on iOS; rotation is in degrees.
 */
data class InAppAnimation(
    val companyId: Int? = null,
    val alphaFrom: Double? = null,
    val alphaTo: Double? = null,
    val translateXFrom: Double? = null,
    val translateXTo: Double? = null,
    val translateYFrom: Double? = null,
    val translateYTo: Double? = null,
    val scaleXFrom: Double? = null,
    val scaleXTo: Double? = null,
    val scaleYFrom: Double? = null,
    val scaleYTo: Double? = null,
    val rotationFrom: Double? = null,
    val rotationTo: Double? = null,
    val duration: Duration = 350.milliseconds,
    val delay: Duration = Duration.ZERO,
    val easing: InAppAnimationEasing = InAppAnimationEasing.EaseInOut
) {
    /** Converts the animation to the bridge payload; durations use milliseconds. */
    fun toMap(): Map<String, Any?> = buildMap {
        companyId?.let { put("companyId", it) }
        alphaFrom?.let { put("alphaFrom", it) }
        alphaTo?.let { put("alphaTo", it) }
        translateXFrom?.let { put("translateXFrom", it) }
        translateXTo?.let { put("translateXTo", it) }
        translateYFrom?.let { put("translateYFrom", it) }
        translateYTo?.let { put("translateYTo", it) }
        scaleXFrom?.let { put("scaleXFrom", it) }
        scaleXTo?.let { put("scaleXTo", it) }
        scaleYFrom?.let { put("scaleYFrom", it) }
        scaleYTo?.let { put("scaleYTo", it) }
        rotationFrom?.let { put("rotationFrom", it) }
        rotationTo?.let { put("rotationTo", it) }
        put("durationMs", duration.inWholeMilliseconds)
        put("delayMs", delay.inWholeMilliseconds)
        put("easing", easing.wireName)
    }
}

/**
 * In-app loading configuration.
 *
 * @param inAppAutoRequest request placements automatically after initialization.
 * @param placementsRequestInterval minimum interval between placement requests.
 * @param maxPlacements maximum number of cached placements.
 */
data class InAppConfig(
    val inAppAutoRequest: Boolean = true,
    val placementsRequestInterval: Duration = 30.minutes,
    val maxPlacements: Int = 500
) : AltcraftModuleConfig {
    override val moduleId: String = "inapp"

    override fun toMap(): Map<String, Any?> = mapOf(
        "inAppAutoRequest" to inAppAutoRequest,
        "placementsRequestIntervalMs" to placementsRequestInterval.inWholeMilliseconds,
        "maxPlacements" to maxPlacements
    )
}

/** Platform-specific in-app implementation behind [InApp]. */
internal interface InAppApi {
    fun inAppSubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    )

    fun inAppUnsubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    )

    fun setScreen(screen: String)
    fun trigger(name: String)
    fun getPlacements()
    fun setAnimations(animations: List<InAppAnimation>)
    fun subscribeJsonContent(handler: (String) -> Unit)
    fun unsubscribeJsonContent()
}

internal expect fun platformInAppApi(): InAppApi

/**
 * In-app message facade.
 *
 * In addition to subscription methods, the host app should call [setScreen]
 * whenever the visible screen changes so screen-based placements can trigger.
 */
object InApp {
    private val api: InAppApi by lazy { platformInAppApi() }

    /** Access to the raw JSON content stream. */
    val jsonContent: JsonContentApi get() = JsonContentApi

    /** Subscribes the current profile to in-app messages. */
    fun inAppSubscribe(
        sync: Boolean = true,
        profileFields: Map<String, Any?>? = null,
        customFields: Map<String, Any?>? = null,
        cats: List<CategoryData>? = null,
        replace: Boolean? = null,
        skipTriggers: Boolean? = null
    ) {
        api.inAppSubscribe(sync, profileFields, customFields, cats, replace, skipTriggers)
    }

    /** Removes the current in-app subscription. */
    fun inAppUnsubscribe(
        sync: Boolean = true,
        profileFields: Map<String, Any?>? = null,
        customFields: Map<String, Any?>? = null,
        cats: List<CategoryData>? = null,
        replace: Boolean? = null,
        skipTriggers: Boolean? = null
    ) {
        api.inAppUnsubscribe(sync, profileFields, customFields, cats, replace, skipTriggers)
    }

    /**
     * Sets the current application screen.
     *
     * Placements configured for this screen can be shown immediately.
     */
    fun setScreen(screen: String) {
        api.setScreen(screen)
    }

    /** Fires a named in-app trigger. */
    fun trigger(name: String) {
        api.trigger(name)
    }

    /** Requests fresh placements from the backend. */
    fun getPlacements() {
        api.getPlacements()
    }

    /**
     * Installs animation specifications.
     *
     * A spec with a matching `companyId` takes precedence; a spec without a
     * company ID is used as the fallback.
     */
    fun setAnimations(animations: List<InAppAnimation>) {
        api.setAnimations(animations)
    }

    internal fun subscribeJsonContent(handler: (String) -> Unit) {
        api.subscribeJsonContent(handler)
    }

    internal fun unsubscribeJsonContent() {
        api.unsubscribeJsonContent()
    }
}

/**
 * Raw JSON content stream emitted by the native in-app renderer.
 *
 * Callbacks are invoked on the main thread by the platform adapters.
 */
object JsonContentApi {
    /** Starts listening for JSON content. */
    fun subscribe(handler: (String) -> Unit) {
        InApp.subscribeJsonContent(handler)
    }

    /** Stops listening for JSON content. */
    fun unsubscribe() {
        InApp.unsubscribeJsonContent()
    }
}
