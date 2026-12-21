package com.altcraft.kmp.inapp

import com.altcraft.kmp.core.CategoryData
import com.altcraft.kmp.core.JsonCodec
import com.altcraft.kmp.core.bridge.ACInAppBridge
import kotlinx.cinterop.ExperimentalForeignApi

/**
 * iOS in-app adapter.
 *
 * Lists and maps are serialized to JSON for [ACInAppBridge]; the Swift side
 * restores native models and applies UIKit animations.
 */
@OptIn(ExperimentalForeignApi::class)
private class IosInAppApi : InAppApi {
    private val bridge = ACInAppBridge()

    override fun inAppSubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    ) {
        bridge.inAppSubscribeWithSync(
            sync = sync,
            profileFieldsJson = JsonCodec.encodeMap(profileFields),
            customFieldsJson = JsonCodec.encodeMap(customFields),
            catsJson = cats?.let { JsonCodec.encode(it.map(::categoryToMap)) },
            replace = replace ?: false,
            hasReplace = replace != null,
            skipTriggers = skipTriggers ?: false,
            hasSkipTriggers = skipTriggers != null
        )
    }

    override fun inAppUnsubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    ) {
        bridge.inAppUnsubscribeWithSync(
            sync = sync,
            profileFieldsJson = JsonCodec.encodeMap(profileFields),
            customFieldsJson = JsonCodec.encodeMap(customFields),
            catsJson = cats?.let { JsonCodec.encode(it.map(::categoryToMap)) },
            replace = replace ?: false,
            hasReplace = replace != null,
            skipTriggers = skipTriggers ?: false,
            hasSkipTriggers = skipTriggers != null
        )
    }

    override fun setScreen(screen: String) {
        bridge.setScreenWithScreen(screen)
    }

    override fun trigger(name: String) {
        bridge.triggerWithName(name)
    }

    override fun getPlacements() {
        bridge.getPlacements()
    }

    override fun setAnimations(animations: List<InAppAnimation>) {
        bridge.setAnimationsJson(JsonCodec.encode(animations.map { it.toMap() }))
    }

    override fun subscribeJsonContent(handler: (String) -> Unit) {
        bridge.subscribeJsonContentWithHandler { json -> json?.let(handler) }
    }

    override fun unsubscribeJsonContent() {
        bridge.unsubscribeJsonContent()
    }
}

/** Converts a category to the JSON object expected by the Swift bridge. */
private fun categoryToMap(category: CategoryData): Map<String, Any?> = buildMap {
    category.name?.let { put("name", it) }
    category.title?.let { put("title", it) }
    category.steady?.let { put("steady", it) }
    category.active?.let { put("active", it) }
}

internal actual fun platformInAppApi(): InAppApi = IosInAppApi()
