package com.altcraft.kmp.inapp

import androidx.annotation.Keep
import com.altcraft.kmp.core.AndroidModuleConfigContributor
import com.altcraft.sdk.config.AltcraftConfiguration
import com.altcraft.sdk.inapp.config.inAppConfig
import kotlin.time.Duration.Companion.milliseconds

@Keep
internal class InAppAndroidConfigContributor : AndroidModuleConfigContributor {
    override fun contribute(
        builder: AltcraftConfiguration.Builder,
        moduleConfigs: Map<String, Map<String, Any?>>
    ) {
        val config = moduleConfigs["inapp"] ?: return
        val intervalMs = (config["placementsRequestIntervalMs"] as? Number)
            ?.toLong()
            ?: DEFAULT_INAPP_INTERVAL_MS
        val maxPlacements = (config["maxPlacements"] as? Number)
            ?.toInt()
            ?: DEFAULT_INAPP_MAX_PLACEMENTS
        builder.inAppConfig(
            inAppAutoRequest = config["inAppAutoRequest"] as? Boolean ?: true,
            placementsRequestInterval = intervalMs.milliseconds,
            maxPlacements = maxPlacements
        )
    }

    private companion object {
        const val DEFAULT_INAPP_INTERVAL_MS = 30L * 60L * 1000L
        const val DEFAULT_INAPP_MAX_PLACEMENTS = 500
    }
}
