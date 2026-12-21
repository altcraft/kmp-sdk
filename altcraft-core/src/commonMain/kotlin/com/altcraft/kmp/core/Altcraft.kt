package com.altcraft.kmp.core

/**
 * Platform-specific implementation behind the common [Altcraft] facade.
 *
 * Android requires a `Context` to be registered through
 * `Altcraft.initialize(context, config)`. iOS forwards these calls to the
 * Objective-C bridge that wraps the native Altcraft SDK.
 */
interface AltcraftSdk {
    /** Initializes the native SDK and reports success through [completion]. */
    fun initialize(config: AltcraftConfig, completion: (Boolean) -> Unit)

    /** Clears SDK data and optionally revokes the current session. */
    fun clear(completion: () -> Unit)

    /** Returns the current authentication state without blocking the caller. */
    fun isAuthenticated(completion: (Boolean) -> Unit)

    /** Starts the native authentication flow. */
    fun authenticate()

    /** Logs the current profile out of the native SDK. */
    fun logOut()

    /**
     * Installs a callback that supplies the current JWT.
     *
     * Passing `null` removes the previously installed provider.
     */
    fun setJwtProvider(provider: (() -> String?)?)

    /**
     * Subscribes to SDK events or unsubscribes when [handler] is `null`.
     */
    fun setEventHandler(handler: ((SdkEvent) -> Unit)?)
}

internal expect fun platformAltcraftSdk(): AltcraftSdk

/**
 * Entry point for the Altcraft KMP SDK.
 *
 * The facade is intentionally small and platform-agnostic. Call [initialize]
 * once, install a JWT provider and an event handler, and then use the module
 * facades such as `Push`, `Target`, `Profile` and `InApp`.
 */
object Altcraft {
    private val sdk: AltcraftSdk by lazy { platformAltcraftSdk() }

    /**
     * Initializes the native SDK.
     *
     * On Android use the `Altcraft.initialize(context, config)` extension
     * instead, because the native SDK needs an application context.
     *
     * @param config connection, app metadata and push settings.
     * @param completion called with `true` when initialization succeeds.
     */
    fun initialize(config: AltcraftConfig, completion: (Boolean) -> Unit = {}) {
        sdk.initialize(config, completion)
    }

    /**
     * Clears SDK state and stored data.
     *
     * @param completion called after the native SDK finishes clearing.
     */
    fun clear(completion: () -> Unit = {}) {
        sdk.clear(completion)
    }

    /** Queries the native SDK for the current authentication state. */
    fun isAuthenticated(completion: (Boolean) -> Unit) {
        sdk.isAuthenticated(completion)
    }

    /** Starts authentication using the JWT returned by the installed provider. */
    fun authenticate() {
        sdk.authenticate()
    }

    /** Logs out the current profile and clears the authenticated session. */
    fun logOut() {
        sdk.logOut()
    }

    /**
     * Installs a JWT provider.
     *
     * The callback may be invoked lazily by the native SDK, so it should return
     * a fresh token whenever possible. Pass `null` to remove the provider.
     */
    fun setJwtProvider(provider: (() -> String?)?) {
        sdk.setJwtProvider(provider)
    }

    /**
     * Installs an SDK event handler.
     *
     * Events expose the native operation name, message, optional JSON payload
     * and an error flag. Pass `null` to stop receiving events.
     */
    fun setEventHandler(handler: ((SdkEvent) -> Unit)?) {
        sdk.setEventHandler(handler)
    }
}
