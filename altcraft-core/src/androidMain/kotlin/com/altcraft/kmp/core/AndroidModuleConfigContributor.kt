package com.altcraft.kmp.core

import androidx.annotation.Keep
import com.altcraft.sdk.config.AltcraftConfiguration

@Keep
fun interface AndroidModuleConfigContributor {
    fun contribute(
        builder: AltcraftConfiguration.Builder,
        moduleConfigs: Map<String, Map<String, Any?>>
    )
}

@Keep
object AltcraftAndroidModuleRegistry {
    private val lock = Any()
    private val contributors = mutableListOf<AndroidModuleConfigContributor>()

    fun register(contributor: AndroidModuleConfigContributor) {
        synchronized(lock) {
            if (contributors.none { it::class == contributor::class }) {
                contributors.add(contributor)
            }
        }
    }

    fun applyAll(
        builder: AltcraftConfiguration.Builder,
        moduleConfigs: Map<String, Map<String, Any?>>
    ) {
        val snapshot = synchronized(lock) { contributors.toList() }
        snapshot.forEach { contributor ->
            try {
                contributor.contribute(builder, moduleConfigs)
            } catch (_: Exception) {
            }
        }
    }
}
