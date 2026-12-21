package com.altcraft.kmp.profile

import com.altcraft.kmp.core.AltcraftAndroid
import com.altcraft.sdk.profile.Profile as AndroidProfile

/** Android adapter over the native profile module. */
private class AndroidProfileApi : ProfileApi {
    override fun updateProfileFields(
        profileFields: Map<String, Any?>?,
        skipTriggers: Boolean?
    ) {
        AndroidProfile.updateProfileFields(
            context = AltcraftAndroid.requireContext(),
            profileFields = profileFields,
            skipTriggers = skipTriggers
        )
    }
}

internal actual fun platformProfileApi(): ProfileApi = AndroidProfileApi()
