package com.altcraft.kmp.push

import androidx.annotation.Keep
import com.altcraft.kmp.core.AndroidModuleConfigContributor
import com.altcraft.sdk.config.AltcraftConfiguration
import com.altcraft.sdk.push.config.pushConfig

@Keep
internal class PushAndroidConfigContributor : AndroidModuleConfigContributor {
    override fun contribute(
        builder: AltcraftConfiguration.Builder,
        moduleConfigs: Map<String, Map<String, Any?>>
    ) {
        val config = moduleConfigs["push"] ?: return
        val providers = config["providerPriority"] as? List<*> ?: return
        builder.pushConfig(
            providerPriority = providers
                .mapNotNull { it as? String }
                .map { it.toAndroidProviderName() }
        )
    }

    private fun String.toAndroidProviderName(): String = when (this) {
        "fcm" -> "android-firebase"
        "hms" -> "android-huawei"
        "rustore" -> "android-rustore"
        else -> this
    }
}
