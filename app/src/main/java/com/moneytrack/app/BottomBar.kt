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
        decor.setBackgroundColor(Color.BLACK)
        decor.findViewWithTag<View>(TAG)?.let { decor.removeView(it) }

        val d = activity.resources.displayMetrics.density
        fun dp(value: Int) = (value * d).toInt()

        val items = listOf<Pair<String, Class<*>?>>(
            "Home" to null,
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
            val item = TextView(activity).apply {
                text = name
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(if (screen == null) accent else Color.WHITE)
                setOnClickListener {
                    if (screen != null) {
                        activity.startActivity(Intent(activity, screen))
                    }
                }
            }
            row.addView(item, LinearLayout.LayoutParams(itemWidth, dp(56)))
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
        GlassEffect.edge(bar, false)

        val params = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, dp(56), Gravity.BOTTOM
        ).apply { setMargins(dp(14), 0, dp(14), dp(10)) }
        decor.addView(bar, params)

        // Keep clear of the phone's navigation area and don't cover the screen
        bar.post {
            val inset = decor.rootWindowInsets?.stableInsetBottom ?: 0
            params.bottomMargin = inset + dp(10)
            bar.layoutParams = params

            val content = activity.findViewById<View>(android.R.id.content)
            val behindSystem = (content.bottom - (decor.height - inset)).coerceAtLeast(0)
            content.setPadding(0, 0, 0, dp(76) + behindSystem)
        }
    }
}
