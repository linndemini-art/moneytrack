package com.moneytrack.app

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable

// Simple line icons, drawn on a 24 x 24 grid
class NavIcon(private val name: String, private val size: Int) : Drawable() {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 1.8f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun getIntrinsicWidth() = size
    override fun getIntrinsicHeight() = size

    override fun draw(canvas: Canvas) {
        canvas.save()
        canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())
        canvas.scale(bounds.width() / 24f, bounds.height() / 24f)

        fun line(vararg p: Float) {
            val path = Path()
            path.moveTo(p[0], p[1])
            for (i in 2 until p.size step 2) path.lineTo(p[i], p[i + 1])
            canvas.drawPath(path, paint)
        }
        fun box(l: Float, t: Float, r: Float, b: Float) =
            canvas.drawRoundRect(l, t, r, b, 2f, 2f, paint)
        fun ring(x: Float, y: Float, r: Float) = canvas.drawCircle(x, y, r, paint)

        when (name) {
            "Home" -> {
                line(4f, 10f, 12f, 3f, 20f, 10f, 20f, 21f, 4f, 21f, 4f, 10f)
                line(9f, 21f, 9f, 14f, 15f, 14f, 15f, 21f)
            }
            "Analytics" -> {
                line(3f, 13f, 9f, 8f, 13f, 11f, 21f, 3f)
                line(5f, 17f, 5f, 21f)
                line(10f, 14f, 10f, 21f)
                line(15f, 15f, 15f, 21f)
                line(20f, 10f, 20f, 21f)
            }
            "Scheduled" -> {
                line(10f, 21f, 3f, 21f, 3f, 5f, 19f, 5f, 19f, 9f)
                line(7f, 2f, 7f, 7f)
                line(15f, 2f, 15f, 7f)
                ring(16.5f, 16.5f, 5.5f)
                line(16.5f, 14f, 16.5f, 16.5f, 18.5f, 17.5f)
            }
            "Loans" -> {
                ring(7f, 5f, 3f)
                ring(16f, 9f, 3f)
                line(2f, 17f, 7f, 22f)
                line(4f, 16f, 8f, 13f, 14f, 13f, 14f, 16f, 10f, 16f)
                line(14f, 16f, 20f, 13f, 22f, 15f, 14f, 21f, 7f, 20f)
            }
            "Fuel" -> {
                box(4f, 3f, 14f, 21f)
                line(3f, 21f, 15f, 21f)
                line(4f, 10f, 14f, 10f)
                line(14f, 13f, 17f, 13f, 17f, 18f, 20f, 18f, 20f, 9f, 16f, 5f)
            }
            "Theme" -> {
                val path = Path()
                path.addArc(2f, 2f, 22f, 22f, 90f, 270f)
                path.quadTo(23f, 16f, 17f, 15f)
                path.quadTo(12f, 15f, 14f, 19f)
                path.quadTo(15f, 22f, 12f, 22f)
                canvas.drawPath(path, paint)
                ring(7f, 12f, 0.8f)
                ring(9f, 7.5f, 0.8f)
                ring(15f, 7.5f, 0.8f)
            }
        }
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(filter: ColorFilter?) {}

    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
