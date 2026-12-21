package com.altcraft.kmp.inapp

import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewPropertyAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.Interpolator
import android.view.animation.LinearInterpolator
import com.altcraft.kmp.core.AltcraftAndroid
import com.altcraft.kmp.core.CategoryData
import com.altcraft.sdk.data.models.CoreModels.ProfileModel.CategoryData as AndroidCategoryData
import com.altcraft.sdk.inapp.InApp as AndroidInApp

/** Android adapter for subscriptions, placements and native view animations. */
private class AndroidInAppApi : InAppApi {
    private val context get() = AltcraftAndroid.requireContext()

    override fun inAppSubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    ) {
        AndroidInApp.subscription.subscribe(
            context = context,
            sync = sync,
            profileFields = profileFields,
            customFields = customFields,
            cats = cats?.map(::toAndroidCategory),
            replace = replace,
            skipTriggers = skipTriggers
        )
    }

    override fun inAppUnsubscribe(
        sync: Boolean,
        profileFields: Map<String, Any?>?,
        customFields: Map<String, Any?>?,
        cats: List<CategoryData>?,
        replace: Boolean?,
        skipTriggers: Boolean?
    ) {
        AndroidInApp.subscription.unsubscribe(
            context = context,
            sync = sync,
            profileFields = profileFields,
            customFields = customFields,
            cats = cats?.map(::toAndroidCategory),
            replace = replace,
            skipTriggers = skipTriggers
        )
    }

    override fun setScreen(screen: String) {
        AndroidInApp.setScreen(context, screen)
    }

    override fun trigger(name: String) {
        AndroidInApp.trigger(context, name)
    }

    override fun getPlacements() {
        AndroidInApp.getPlacements(context)
    }

    override fun setAnimations(animations: List<InAppAnimation>) {
        val density = context.resources.displayMetrics.density
        AndroidInApp.animation {
            // Prefer a company-specific spec and fall back to the global one.
            val spec = animations.firstOrNull {
                it.companyId != null && it.companyId == companyId
            } ?: animations.firstOrNull { it.companyId == null } ?: return@animation
            if (!spec.hasAnimatedProperties()) {
                return@animation
            }

            prepare {
                spec.prepare(this, density)
            }
            animate {
                spec.animate(this, density)
            }
        }
    }

    override fun subscribeJsonContent(handler: (String) -> Unit) {
        val mainHandler = Handler(Looper.getMainLooper())
        AndroidInApp.jsonContent.subscribe { json ->
            mainHandler.post { handler(json) }
        }
    }

    override fun unsubscribeJsonContent() {
        AndroidInApp.jsonContent.unsubscribe()
    }
}

/** Returns `true` when the spec changes at least one visual property. */
private fun InAppAnimation.hasAnimatedProperties(): Boolean =
    alphaFrom != null || alphaTo != null || hasTransform()

/** Returns `true` when any translation, scale or rotation value is present. */
private fun InAppAnimation.hasTransform(): Boolean =
    translateXFrom != null || translateXTo != null ||
        translateYFrom != null || translateYTo != null ||
        scaleXFrom != null || scaleXTo != null ||
        scaleYFrom != null || scaleYTo != null ||
        rotationFrom != null || rotationTo != null

/** Applies the initial animation state before the native animation starts. */
private fun InAppAnimation.prepare(view: View, density: Float) {
    if (alphaFrom != null || alphaTo != null) {
        view.alpha = (alphaFrom ?: 1.0).toFloat()
    }
    if (hasTransform()) {
        view.translationX = (translateXFrom ?: 0.0).toFloat() * density
        view.translationY = (translateYFrom ?: 0.0).toFloat() * density
        view.scaleX = (scaleXFrom ?: 1.0).toFloat()
        view.scaleY = (scaleYFrom ?: 1.0).toFloat()
        view.rotation = (rotationFrom ?: 0.0).toFloat()
    }
}

/** Configures the target animation state on the native view animator. */
private fun InAppAnimation.animate(animator: ViewPropertyAnimator, density: Float) {
    animator.duration = duration.inWholeMilliseconds
    animator.startDelay = delay.inWholeMilliseconds
    animator.interpolator = easing.interpolator()
    if (alphaFrom != null || alphaTo != null) {
        animator.alpha((alphaTo ?: 1.0).toFloat())
    }
    if (hasTransform()) {
        animator.translationX((translateXTo ?: 0.0).toFloat() * density)
        animator.translationY((translateYTo ?: 0.0).toFloat() * density)
        animator.scaleX((scaleXTo ?: 1.0).toFloat())
        animator.scaleY((scaleYTo ?: 1.0).toFloat())
        animator.rotation((rotationTo ?: 0.0).toFloat())
    }
}

/** Maps the shared easing enum to an Android interpolator. */
private fun InAppAnimationEasing.interpolator(): Interpolator = when (this) {
    InAppAnimationEasing.Linear -> LinearInterpolator()
    InAppAnimationEasing.EaseIn -> AccelerateInterpolator()
    InAppAnimationEasing.EaseInOut -> AccelerateDecelerateInterpolator()
    InAppAnimationEasing.EaseOut -> DecelerateInterpolator()
}

private fun toAndroidCategory(category: CategoryData) = AndroidCategoryData(
    name = category.name,
    title = category.title,
    steady = category.steady,
    active = category.active
)

internal actual fun platformInAppApi(): InAppApi = AndroidInAppApi()
