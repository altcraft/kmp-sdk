package com.altcraft.kmp.target

/**
 * Subscription attached to a target event.
 *
 * [type] selects which identifier is required: `email`, `sms`, `push` or
 * `cc_data`. The [email], [phone], [provider] + [subscriptionId], or
 * [ccData] + [ccChannel] fields are used respectively.
 */
data class TargetSubscription(
    val type: String,
    val resourceId: Int,
    val status: String? = null,
    val priority: Int? = null,
    val email: String? = null,
    val phone: String? = null,
    val provider: String? = null,
    val subscriptionId: String? = null,
    val customFields: Map<String, Any?>? = null,
    val cats: List<String>? = null,
    val ccData: Map<String, Any?>? = null,
    val ccChannel: String? = null
) {
    /** Converts the subscription to the camel/snake-case wire object. */
    fun toMap(): Map<String, Any?> = buildMap {
        put("type", type)
        put("channel", if (type == "cc_data") ccChannel ?: type else type)
        put("resource_id", resourceId)
        status?.let { put("status", it) }
        priority?.let { put("priority", it) }
        email?.let { put("email", it) }
        phone?.let { put("phone", it) }
        provider?.let { put("provider", it) }
        subscriptionId?.let { put("subscription_id", it) }
        customFields?.let { put("custom_fields", it) }
        cats?.let { put("cats", it) }
        ccData?.let { put("cc_data", it) }
        ccChannel?.let { put("cc_channel", it) }
    }

    companion object {
        /** Creates an email subscription. */
        fun email(
            resourceId: Int,
            email: String,
            status: String? = null,
            priority: Int? = null,
            customFields: Map<String, Any?>? = null,
            cats: List<String>? = null
        ) = TargetSubscription(
            type = "email",
            resourceId = resourceId,
            email = email,
            status = status,
            priority = priority,
            customFields = customFields,
            cats = cats
        )

        /** Creates an SMS subscription. */
        fun sms(
            resourceId: Int,
            phone: String,
            status: String? = null,
            priority: Int? = null,
            customFields: Map<String, Any?>? = null,
            cats: List<String>? = null
        ) = TargetSubscription(
            type = "sms",
            resourceId = resourceId,
            phone = phone,
            status = status,
            priority = priority,
            customFields = customFields,
            cats = cats
        )

        /** Creates a push subscription. */
        fun push(
            resourceId: Int,
            provider: String,
            subscriptionId: String,
            status: String? = null,
            priority: Int? = null,
            customFields: Map<String, Any?>? = null,
            cats: List<String>? = null
        ) = TargetSubscription(
            type = "push",
            resourceId = resourceId,
            provider = provider,
            subscriptionId = subscriptionId,
            status = status,
            priority = priority,
            customFields = customFields,
            cats = cats
        )

        /** Creates a custom-channel subscription with arbitrary channel data. */
        fun ccData(
            resourceId: Int,
            channel: String,
            ccData: Map<String, Any?>,
            status: String? = null,
            priority: Int? = null,
            customFields: Map<String, Any?>? = null,
            cats: List<String>? = null
        ) = TargetSubscription(
            type = "cc_data",
            resourceId = resourceId,
            ccData = ccData,
            ccChannel = channel,
            status = status,
            priority = priority,
            customFields = customFields,
            cats = cats
        )
    }
}

/** UTM parameters attached to a target event. */
data class UTM(
    val campaign: String? = null,
    val content: String? = null,
    val keyword: String? = null,
    val medium: String? = null,
    val source: String? = null,
    val temp: String? = null
) {
    /** Converts non-null UTM parameters to the wire representation. */
    fun toMap(): Map<String, Any?> = buildMap {
        campaign?.let { put("campaign", it) }
        content?.let { put("content", it) }
        keyword?.let { put("keyword", it) }
        medium?.let { put("medium", it) }
        source?.let { put("source", it) }
        temp?.let { put("temp", it) }
    }
}

internal interface TargetApi {
    fun sendTarget(
        sid: String,
        eventName: String,
        sendMessageId: String?,
        payload: Map<String, Any?>?,
        matching: Map<String, Any?>?,
        matchingType: String?,
        profileFields: Map<String, Any?>?,
        subscription: TargetSubscription?,
        utm: UTM?
    )
}

internal expect fun platformTargetApi(): TargetApi

/**
 * Target event facade.
 *
 * Use [sendTarget] to send a custom event, optionally with matching/profile
 * data, a subscription update and UTM parameters.
 */
object Target {
    private val api: TargetApi by lazy { platformTargetApi() }

    /**
     * Sends a target event to the backend.
     *
     * @param sid target resource identifier.
     * @param eventName event name configured in Altcraft.
     * @param sendMessageId optional message identifier for attribution.
     * @param payload arbitrary event payload.
     * @param matching matching data used to identify the profile.
     * @param matchingType matching type understood by the backend.
     * @param profileFields profile fields to update together with the event.
     * @param subscription optional subscription change.
     * @param utm optional UTM attribution.
     */
    fun sendTarget(
        sid: String,
        eventName: String,
        sendMessageId: String? = null,
        payload: Map<String, Any?>? = null,
        matching: Map<String, Any?>? = null,
        matchingType: String? = null,
        profileFields: Map<String, Any?>? = null,
        subscription: TargetSubscription? = null,
        utm: UTM? = null
    ) {
        api.sendTarget(
            sid = sid,
            eventName = eventName,
            sendMessageId = sendMessageId,
            payload = payload,
            matching = matching,
            matchingType = matchingType,
            profileFields = profileFields,
            subscription = subscription,
            utm = utm
        )
    }
}
