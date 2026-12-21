package com.altcraft.kmp.profile

import com.altcraft.kmp.core.JsonCodec
import com.altcraft.kmp.core.bridge.ACProfileBridge
import kotlinx.cinterop.ExperimentalForeignApi

/**
 * iOS profile adapter.
 *
 * Profile fields are serialized to JSON for [ACProfileBridge].
 */
@OptIn(ExperimentalForeignApi::class)
private class IosProfileApi : ProfileApi {
    private val bridge = ACProfileBridge()

    override fun updateProfileFields(
        profileFields: Map<String, Any?>?,
        skipTriggers: Boolean?
    ) {
        bridge.updateProfileFieldsWithProfileFieldsJson(
            profileFieldsJson = JsonCodec.encodeMap(profileFields),
            skipTriggers = skipTriggers ?: false,
            hasSkipTriggers = skipTriggers != null
        )
    }
}

internal actual fun platformProfileApi(): ProfileApi = IosProfileApi()
