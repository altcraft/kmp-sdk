package com.altcraft.kmp.profile

/** Platform-specific profile implementation behind [Profile]. */
internal interface ProfileApi {
    /** Sends the supplied profile fields to the backend. */
    fun updateProfileFields(
        profileFields: Map<String, Any?>?,
        skipTriggers: Boolean?
    )
}

internal expect fun platformProfileApi(): ProfileApi

/** Profile facade for updating the current user's attributes. */
object Profile {
    private val api: ProfileApi by lazy { platformProfileApi() }

    /**
     * Updates profile fields on the backend.
     *
     * @param profileFields map of field names to values.
     * @param skipTriggers when `true`, company triggers are not evaluated for
     * this update; `null` keeps the native SDK default.
     */
    fun updateProfileFields(
        profileFields: Map<String, Any?>? = null,
        skipTriggers: Boolean? = null
    ) {
        api.updateProfileFields(profileFields, skipTriggers)
    }
}
