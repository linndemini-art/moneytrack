package com.moneytrack.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView

object BottomBar {

    private const val TAG = "bottom_bar"

    fun attach(activity: Activity) {
        val decor = activity.window.decorView as ViewGroup
        decor.findViewWithTag<View>(TAG)?.let { decor.removeView(it) }

        val d = activity.resources.displayMetrics.density
        fun dp(value: Int) = (value * d).toInt()

        val items = listOf<Pair<String, Class<*>>>(
    "Home" to MainActivity::class.java,
    "Analytics" to AnalyticsActivity::class.java,
    "Scheduled" to ScheduledActivity::class.java,
    "Loans" to LoansDebtsActivity::class.java,
    "Fuel" to CarFuelCalculatorActivity::class.java,
    "Theme" to AppearanceActivity::class.java
)

        // Four items fit; slide the bar to reach the rest
        val itemWidth = (activity.resources.displayMetrics.widthPixels - dp(28)) / 4
        val accent = AppearanceManager.getAccentColor(activity)

        val row = LinearLayout(activity)
        for ((name, screen) in items) {
            
            val selected = activity.javaClass == screen

val item = TextView(activity).apply {
    text = name
    textSize = 14f
    gravity = Gravity.CENTER
    setTextColor(Color.WHITE)

    background = if (selected) {
        GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                AppearanceManager.getTheme(activity).startColor,
                AppearanceManager.getTheme(activity).endColor
            )
        ).apply {
            cornerRadius = 24f * d
        }
    } else {
        null
    }

    setOnClickListener {
        if (!selected) {
            activity.startActivity(Intent(activity, screen))
        }
    }
}

row.addView(
    item,
    LinearLayout.LayoutParams(itemWidth, dp(48)).apply {
        setMargins(0, dp(4), 0, dp(4))
    }
)
        }

        val bar = HorizontalScrollView(activity).apply {
            tag = TAG
            isHorizontalScrollBarEnabled = false
            clipToOutline = true
            background = GradientDrawable().apply {
                cornerRadius = 28f * d
                setColor(Color.argb(235, 24, 28, 40))
            }
            addView(row)
        }

        val params = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, dp(56), Gravity.BOTTOM
        ).apply { setMargins(dp(14), 0, dp(14), dp(10)) }
        decor.addView(bar, params)

        // Keep clear of the phone's navigation area and don't cover the screen
        bar.post {
            val inset = decor.rootWindowInsets?.stableInsetBottom ?: 0
            params.bottomMargin = inset + dp(10)
            bar.layoutParams = params
        }
    }
}
