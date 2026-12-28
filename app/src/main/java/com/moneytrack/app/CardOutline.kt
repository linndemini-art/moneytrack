package com.moneytrack.app

import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.SweepGradient
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.animation.LinearInterpolator

object CardOutline {

    fun start(card: View, themeColor: Int) {
        val density = card.resources.displayMetrics.density
        val corner = (card.background as? GradientDrawable)
            ?.cornerRadius?.takeIf { it > 0f } ?: (18f * density)

        // A lighter shade of the theme colour, so it shows on the card
        fun light(channel: Int) = channel + (255 - channel) * 2 / 3
        val color = Color.rgb(
            light(Color.red(themeColor)),
            light(Color.green(themeColor)),
            light(Color.blue(themeColor))
        )

        val outline = Outline(corner, 2.5f * density, color)
        card.foreground = outline

        val animator = ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 8000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                outline.angle = it.animatedValue as Float
                outline.invalidateSelf()
            }
        }

        card.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = animator.start()
            override fun onViewDetachedFromWindow(v: View) = animator.cancel()
        })
        if (card.isAttachedToWindow) animator.start()
    }

    private class Outline(
        private val corner: Float,
        private val width: Float,
        private val color: Int
    ) : Drawable() {
        var angle = 0f
        private val matrix = Matrix()
        private var gradient: SweepGradient? = null
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = width
        }

        override fun draw(canvas: Canvas) {
            val box = RectF(bounds)
            val clear = color and 0x00FFFFFF
            val shader = gradient ?: SweepGradient(
                box.centerX(), box.centerY(),
                intArrayOf(clear, clear, color, clear),
                floatArrayOf(0f, 0.6f, 0.97f, 1f)
            ).also { gradient = it }

            matrix.setRotate(angle, box.centerX(), box.centerY())
            shader.setLocalMatrix(matrix)
            paint.shader = shader

            box.inset(width / 2, width / 2)
            canvas.drawRoundRect(box, corner, corner, paint)
        }

        override fun onBoundsChange(bounds: android.graphics.Rect) {
            gradient = null
        }

        override fun setAlpha(alpha: Int) {}
        override fun setColorFilter(filter: ColorFilter?) {}

        @Deprecated("Deprecated in Java")
        override fun getOpacity() = PixelFormat.TRANSLUCENT
    }
}
