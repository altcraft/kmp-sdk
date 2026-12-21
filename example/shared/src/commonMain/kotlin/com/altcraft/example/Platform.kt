package com.altcraft.example

import com.altcraft.kmp.core.AltcraftConfig
import com.altcraft.kmp.core.SdkEvent

/**
 * Initializes the SDK on the current platform.
 *
 * Android requires [context] to be an application `Context`; iOS ignores it.
 */
expect fun initializePlatform(
    context: Any?,
    config: AltcraftConfig,
    onEvent: (SdkEvent) -> Unit,
    onComplete: (Boolean) -> Unit
)

/** Returns a `yyyy-MM-dd HH:mm:ss` timestamp for the event log. */
expect fun currentTimestamp(): String

/** Returns `true` when the example is running on iOS. */
expect fun isIosPlatform(): Boolean
