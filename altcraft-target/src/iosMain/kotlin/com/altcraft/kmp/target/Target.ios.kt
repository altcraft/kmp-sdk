package com.altcraft.kmp.target

import com.altcraft.kmp.core.JsonCodec
import com.altcraft.kmp.core.bridge.ACTargetBridge
import kotlinx.cinterop.ExperimentalForeignApi

/**
 * iOS target adapter.
 *
 * Nested payloads are encoded as JSON and decoded again by [ACTargetBridge].
 */
@OptIn(ExperimentalForeignApi::class)
private class IosTargetApi : TargetApi {
    private val bridge = ACTargetBridge()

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
        bridge.sendTargetWithSid(
            sid = sid,
            altcraftClientId = "",
            eventName = eventName,
            sendMessageId = sendMessageId,
            payloadJson = JsonCodec.encodeMap(payload),
            matchingJson = JsonCodec.encodeMap(matching),
            matchingType = matchingType,
            profileFieldsJson = JsonCodec.encodeMap(profileFields),
            subscriptionJson = subscription?.let { JsonCodec.encode(it.toMap()) },
            utmCampaign = utm?.campaign,
            utmContent = utm?.content,
            utmKeyword = utm?.keyword,
            utmMedium = utm?.medium,
            utmSource = utm?.source,
            utmTemp = utm?.temp
        )
    }
}

internal actual fun platformTargetApi(): TargetApi = IosTargetApi()
