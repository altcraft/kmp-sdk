package com.altcraft.kmp.core

import android.content.Context
import androidx.annotation.Keep
import androidx.startup.Initializer

@Keep
class AndroidContextInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        AltcraftAndroid.install(context)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
