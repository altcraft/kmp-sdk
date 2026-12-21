package com.altcraft.kmp.push

import android.content.Context
import androidx.annotation.Keep
import androidx.startup.Initializer
import com.altcraft.kmp.core.AltcraftAndroidModuleRegistry

@Keep
class PushModuleInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        AltcraftAndroidModuleRegistry.register(PushAndroidConfigContributor())
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
