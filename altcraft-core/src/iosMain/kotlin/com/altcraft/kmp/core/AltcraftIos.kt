package com.altcraft.kmp.core

import com.altcraft.kmp.core.bridge.ACCoreBridge
import kotlinx.cinterop.ExperimentalForeignApi

@OptIn(ExperimentalForeignApi::class)
object AltcraftIos {
    private val bridge = ACCoreBridge()

    fun setAppGroup(groupName: String?) {
        bridge.setAppGroupWithGroupName(groupName)
    }
}
