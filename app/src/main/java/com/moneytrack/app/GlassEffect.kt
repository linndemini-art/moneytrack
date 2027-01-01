package com.moneytrack.app

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import eightbitlab.com.blurview.BlurView

object GlassEffect {

    // Styles every blurred card, including ones added later
    fun watch(root: View) {
        root.viewTreeObserver.addOnGlobalLayoutListener { style(root) }
root.viewTreeObserver.addOnPreDrawListener {
    Frost.applyAll(root)
    true
}
    }

    // Puts a blur layer behind a card that is already on screen
fun blurBehind(card: View, target: eightbitlab.com.blurview.BlurTarget) {
    val parent = card.parent as ViewGroup
    val index = parent.indexOfChild(card)
    val params = card.layoutParams
    parent.removeView(card)

    val wrapper = FrameLayout(card.context)
    val blur = BlurView(card.context)
    blur.setupWith(target, 4f, false)
    card.stateListAnimator = null

    wrapper.addView(blur, FrameLayout.LayoutParams(-1, -1))
    wrapper.addView(card, FrameLayout.LayoutParams(-1, -2))
    parent.addView(wrapper, index, params)
}

    fun edge(view: View, fill: Boolean) {
    val d = view.resources.displayMetrics.density
    val corner = (view.background as? GradientDrawable)
        ?.cornerRadius?.takeIf { it > 0f } ?: (18f * d)
    if (fill) {
        view.background = GradientDrawable().apply {
            cornerRadius = corner
            setColor(Color.argb(40, 210, 220, 240))
        }
    }
    view.elevation = 0f
    view.foreground = GlassEdge(corner, 1.2f * d)
    }

    private fun style(view: View) {
        if (view !is ViewGroup) return
        val blur = view.getChildAt(0)
        if (view is FrameLayout && blur is BlurView && view.childCount > 1) {
            if (view.foreground !is GlassEdge) apply(view, blur, view.getChildAt(1))
            return
        }
        for (i in 0 until view.childCount) style(view.getChildAt(i))
    }

    private fun apply(wrapper: FrameLayout, blur: BlurView, card: View) {
        val d = wrapper.resources.displayMetrics.density
        val corner = (card.background as? GradientDrawable)
            ?.cornerRadius?.takeIf { it > 0f } ?: (18f * d)

        fun shape(color: Int) = GradientDrawable().apply {
            cornerRadius = corner
            setColor(color)
        }

        card.background = shape(Color.argb(18, 210, 220, 240))
        card.elevation = 0f
        wrapper.background = shape(Color.TRANSPARENT)
        wrapper.elevation = 0f
        wrapper.clipToOutline = true
        blur.setBlurRadius(18f)
        blur.setOverlayColor(Color.TRANSPARENT)
        wrapper.foreground = GlassEdge(corner, 1.2f * d)
    }

    private class GlassEdge(
        private val corner: Float,
        private val width: Float
    ) : Drawable() {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = width
        }

        override fun draw(canvas: Canvas) {
    val outer = RectF(bounds)
    paint.shader = LinearGradient(
        outer.left, outer.top, outer.right, outer.bottom,
        intArrayOf(0xCCFFFFFF.toInt(), 0x22FFFFFF, 0x22FFFFFF, 0x99FFFFFF.toInt()),
        floatArrayOf(0f, 0.3f, 0.7f, 1f),
        Shader.TileMode.CLAMP
    )
    // wide faint layers first, then the sharp edge
    val gradient = paint.shader
    for (step in 12 downTo 1) {
    paint.strokeWidth = width * step * 0.5f
    paint.shader = if (step == 1) gradient else null
    paint.color = Color.WHITE
    paint.alpha = if (step == 1) 150 else 4
    val box = RectF(bounds)
    val half = paint.strokeWidth / 2
    box.inset(half, half)
    canvas.drawRoundRect(box, corner - half, corner - half, paint)
}
        }

        override fun setAlpha(alpha: Int) {}
        override fun setColorFilter(filter: ColorFilter?) {}

        @Deprecated("Deprecated in Java")
        override fun getOpacity() = PixelFormat.TRANSLUCENT
    }
}
