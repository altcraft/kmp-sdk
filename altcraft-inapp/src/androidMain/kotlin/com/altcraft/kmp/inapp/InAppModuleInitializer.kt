package com.altcraft.kmp.inapp

import android.content.Context
import androidx.annotation.Keep
import androidx.startup.Initializer
import com.altcraft.kmp.core.AltcraftAndroidModuleRegistry

@Keep
class InAppModuleInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        AltcraftAndroidModuleRegistry.register(InAppAndroidConfigContributor())
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
