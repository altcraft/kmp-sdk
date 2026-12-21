package com.altcraft.kmp.target

import com.altcraft.kmp.core.AltcraftAndroid
import com.altcraft.kmp.core.JsonCodec
import com.altcraft.sdk.target.Target as AndroidTarget
import com.altcraft.sdk.target.data.models.TargetModels.SubscriptionModel.CcDataSubscription
import com.altcraft.sdk.target.data.models.TargetModels.SubscriptionModel.EmailSubscription
import com.altcraft.sdk.target.data.models.TargetModels.SubscriptionModel.PushSubscription
import com.altcraft.sdk.target.data.models.TargetModels.SubscriptionModel.SmsSubscription
import com.altcraft.sdk.target.data.models.TargetModels.SubscriptionModel.Subscription
import com.altcraft.sdk.target.data.models.TargetModels.UTM as AndroidUTM
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/** Android adapter over the native target module. */
private class AndroidTargetApi : TargetApi {
    override fun sendTarget(
        sid: String,
        eventName: String,
        sendMessageId: String?,
        payload: Map<String, Any?>?,
        matching: Map<String, Any?>?,
        matchingType: String?,
        profileFields: Map<String, Any?>?,
        subscription: TargetSubscription?,
        utm: UTM?
    ) {
        AndroidTarget.sendTarget(
            context = AltcraftAndroid.requireContext(),
            sid = sid,
            eventName = eventName,
            sendMessageId = sendMessageId,
            payload = payload,
            matching = matching,
            matchingType = matchingType,
            profileFields = profileFields,
            subscription = subscription?.toAndroidSubscription(),
            utm = utm?.toAndroidUTM()
        )
    }
}

/**
 * Converts the common subscription model to the native Android sealed model.
 * Returns `null` when required fields for the selected type are missing.
 */
private fun TargetSubscription.toAndroidSubscription(): Subscription? {
    return when (type) {
        "email" -> {
            val value = email ?: return null
            EmailSubscription(
                resourceId = resourceId,
                email = value,
                status = status,
                priority = priority,
                customFields = customFields,
                cats = cats
            )
        }
        "sms" -> {
            val value = phone ?: return null
            SmsSubscription(
                resourceId = resourceId,
                phone = value,
                status = status,
                priority = priority,
                customFields = customFields,
                cats = cats
            )
        }
        "push" -> {
            val providerValue = provider ?: return null
            val subscriptionIdValue = subscriptionId ?: return null
            PushSubscription(
                resourceId = resourceId,
                provider = providerValue,
                subscriptionId = subscriptionIdValue,
                status = status,
                priority = priority,
                customFields = customFields,
                cats = cats
            )
        }
        "cc_data" -> CcDataSubscription(
            resourceId = resourceId,
            channel = ccChannel ?: type,
            ccData = ccData.toJsonObject(),
            status = status,
            priority = priority,
            customFields = customFields,
            cats = cats
        )
        else -> null
    }
}

/** Converts common UTM parameters to the native Android model. */
private fun UTM.toAndroidUTM(): AndroidUTM = AndroidUTM(
    campaign = campaign,
    content = content,
    keyword = keyword,
    medium = medium,
    source = source,
    temp = temp
)

/** Encodes custom-channel data to the JSON object expected by the Android SDK. */
private fun Map<String, Any?>?.toJsonObject(): JsonObject =
    this?.let { Json.parseToJsonElement(JsonCodec.encode(it)) as? JsonObject } ?: JsonObject(emptyMap())

internal actual fun platformTargetApi(): TargetApi = AndroidTargetApi()
