package com.moneytrack.app

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.View
import android.view.ViewGroup

object Frost {

    // Lays an even frost over a view's own background, keeping its text sharp
    fun apply(view: View) {
        val base = view.background ?: return
        val corner = (base as? GradientDrawable)?.cornerRadius?.takeIf { it > 0f }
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
        view.background = LayerDrawable(arrayOf(base, tint, sheen))
        view.setPadding(left, top, right, bottom)
    }

    // Frosts every rounded theme gradient on the screen, once each
    fun applyAll(view: View) {
        val base = view.background as? GradientDrawable
        val solid = base?.colors?.all { Color.alpha(it) == 255 } == true
        if (solid && base != null && base.cornerRadius > 0f) apply(view)

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) applyAll(view.getChildAt(i))
        }
    }
}
