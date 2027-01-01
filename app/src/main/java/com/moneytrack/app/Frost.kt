package com.moneytrack.app

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.View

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

        view.background = LayerDrawable(arrayOf(base, tint, sheen))
    }
}
