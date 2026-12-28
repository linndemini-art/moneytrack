package com.moneytrack.app

import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.animation.LinearInterpolator

object CardShine {

    fun start(card: View) {
        val density = card.resources.displayMetrics.density
        val corner = (card.background as? GradientDrawable)
            ?.cornerRadius?.takeIf { it > 0f } ?: (18f * density)

        val shine = Shine(corner)
        card.foreground = shine

        // 4 seconds per round: the sweep takes 1.4 s, then it rests
        val animator = ValueAnimator.ofFloat(0f, 4f / 1.4f).apply {
            duration = 4000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                val value = (it.animatedValue as Float).coerceAtMost(1f)
                if (value != shine.progress) {
                    shine.progress = value
                    shine.invalidateSelf()
                }
            }
        }

        card.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = animator.start()
            override fun onViewDetachedFromWindow(v: View) = animator.cancel()
        })
        if (card.isAttachedToWindow) animator.start()
    }

    private class Shine(private val corner: Float) : Drawable() {
        var progress = 0f
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun draw(canvas: Canvas) {
            val box = RectF(bounds)
            val band = box.width() * 0.35f
            val x = box.left - band * 2 + (box.width() + band * 3) * progress
            paint.shader = LinearGradient(
                x, box.top, x + band, box.top + band * 0.6f,
                intArrayOf(0x00FFFFFF, 0x38FFFFFF, 0x00FFFFFF),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(box, corner, corner, paint)
        }

        override fun setAlpha(alpha: Int) {}
        override fun setColorFilter(filter: ColorFilter?) {}

        @Deprecated("Deprecated in Java")
        override fun getOpacity() = PixelFormat.TRANSLUCENT
    }
}
