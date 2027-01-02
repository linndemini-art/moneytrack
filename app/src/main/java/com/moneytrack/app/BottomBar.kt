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
import eightbitlab.com.blurview.BlurTarget
import eightbitlab.com.blurview.BlurView

object BottomBar {

    private const val TAG = "bottom_bar"

    fun attach(activity: Activity) {
        val decor = activity.window.decorView as ViewGroup
        decor.findViewWithTag<View>(TAG)?.let { decor.removeView(it) }

        val d = activity.resources.displayMetrics.density
        fun dp(value: Int) = (value * d).toInt()
        val content = activity.findViewById<FrameLayout>(android.R.id.content)

val target = content.getChildAt(0) as? BlurTarget ?: run {
    val screen = content.getChildAt(0)
    val screenParams = screen.layoutParams
    content.removeView(screen)

    BlurTarget(activity).apply {
        addView(
            screen,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        content.addView(this, screenParams)
    }
}

        val items = listOf<Pair<String, Class<*>>>(
    "Home" to MainActivity::class.java,
    "Analytics" to AnalyticsActivity::class.java,
    "Scheduled" to ScheduledActivity::class.java,
    "Loans" to LoansDebtsActivity::class.java,
    "Fuel" to CarFuelCalculatorActivity::class.java,
    "Theme" to AppearanceActivity::class.java
)

        // Four items fit; slide the bar to reach the rest
        val itemWidth = ((activity.resources.displayMetrics.widthPixels - dp(28)) / 4.5f).toInt()
        val accent = AppearanceManager.getAccentColor(activity)

        val row = LinearLayout(activity)
        for ((name, screen) in items) {
            
            val selected = activity.javaClass == screen

val item = TextView(activity).apply {
    text = name
    textSize = 12f
setPadding(0, dp(5), 0, dp(3))
setCompoundDrawables(
    null,
    NavIcon(name, dp(22)).apply { setBounds(0, 0, dp(22), dp(22)) },
    null, null
)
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
            cornerRadius = 23f * d
        }
    } else {
        null
    }

    setOnClickListener {
        if (!selected) {
            activity.startActivity(
    Intent(activity, screen)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
)
            activity.overridePendingTransition(
    android.R.anim.fade_in, android.R.anim.fade_out
)
        }
    }
}

row.addView(
    item,
    LinearLayout.LayoutParams(itemWidth - dp(8), dp(48)).apply {
    setMargins(dp(4), dp(4), dp(4), 0)
    }
)
        }

        val scroll = HorizontalScrollView(activity).apply {
    isHorizontalScrollBarEnabled = false
            isHorizontalFadingEdgeEnabled = true
setFadingEdgeLength(dp(48))
    background = null
    addView(row)
}
        scroll.post {
    val current = items.indexOfFirst { it.second == activity.javaClass }
    scroll.scrollTo((current - 2).coerceAtLeast(0) * itemWidth, 0)
        }

val bar = BlurView(activity).apply {
    tag = TAG

    setupWith(target, 4f, false)
        .setBlurRadius(18f)
        .setOverlayColor(Color.argb(145, 24, 28, 40))

    background = GradientDrawable().apply {
        cornerRadius = 28f * d
    }

    clipToOutline = true

    addView(
        scroll,
        FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
    )
}
        val params = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, dp(56), Gravity.BOTTOM
        ).apply { setMargins(dp(14), 0, dp(14), dp(10)) }
        decor.addView(bar, params)
        fun addSpace(view: View) {
    if (view is android.widget.ScrollView) {
        view.clipToPadding = false
        view.setPadding(
            view.paddingLeft, view.paddingTop,
            view.paddingRight, dp(180)
        )
    } else if (view is ViewGroup) {
        for (i in 0 until view.childCount) addSpace(view.getChildAt(i))
    }
}
addSpace(activity.findViewById(android.R.id.content))

        // Keep clear of the phone's navigation area and don't cover the screen
        bar.post {
            val inset = decor.rootWindowInsets?.stableInsetBottom ?: 0
            params.bottomMargin = inset + dp(10)
            bar.layoutParams = params
        }
    }
}
