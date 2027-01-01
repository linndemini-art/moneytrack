package com.moneytrack.app

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.View
import android.view.ViewGroup

object Frost {

    // Marks a background that already has frost on it
    private class Frosted(layers: Array<Drawable>) : LayerDrawable(layers)

    // Finds the theme gradient, even when it is wrapped in another layer
    private fun gradientIn(drawable: Drawable?): GradientDrawable? = when (drawable) {
        is GradientDrawable -> drawable
        is LayerDrawable ->
            if (drawable.numberOfLayers > 0) gradientIn(drawable.getDrawable(0))
            else null
        else -> null
    }

    // Lays an even frost over a view's own background, keeping its text sharp
    fun apply(view: View) {
        val base = view.background ?: return
        if (base is Frosted) return
        val corner = gradientIn(base)?.cornerRadius?.takeIf { it > 0f }
            ?: (18f * view.resources.displayMetrics.density)

        val tint = GradientDrawable().apply {
            cornerRadius = corner
            setColor(Color.argb(51, 225, 242, 255))
        }
        val sheen = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.argb(70, 255, 255, 255),
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        ).apply { cornerRadius = corner }

        val left = view.paddingLeft
        val top = view.paddingTop
        val right = view.paddingRight
        val bottom = view.paddingBottom
        view.background = Frosted(arrayOf(base, tint, sheen))
        view.setPadding(left, top, right, bottom)
    }

    // Frosts every rounded theme gradient on the screen, once each
    fun applyAll(view: View) {
        if (view.background !is Frosted) {
            val gradient = gradientIn(view.background)
            val isTheme = gradient?.colors?.all { Color.alpha(it) >= 150 } == true
            if (isTheme && gradient != null && gradient.cornerRadius > 0f) apply(view)
        }

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) applyAll(view.getChildAt(i))
        }
    }
}
