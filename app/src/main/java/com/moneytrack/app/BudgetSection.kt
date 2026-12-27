package com.moneytrack.app

import android.app.Activity
import android.app.AlertDialog
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

private const val BUDGETS_KEY = "category_budgets"
private const val CATEGORIES_KEY = "category_names_v1"

fun budgetCard(activity: Activity, prefs: SharedPreferences, year: Int, month: Int): View {
    val density = activity.resources.displayMetrics.density
    fun dp(value: Int) = (value * density).toInt()
    val money = NumberFormat.getCurrencyInstance(Locale.GERMANY)

    val card = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        background = GradientDrawable().apply {
            cornerRadius = 18f * density
            setColor(Color.argb(15, 245, 247, 255))
            setStroke(dp(1), Color.argb(110, 220, 225, 235))
        }
    }

    val dialogTheme = android.R.style.Theme_Material_Dialog_Alert

    fun showRounded(dialog: AlertDialog) {
        dialog.show()
        val shape = GradientDrawable().apply {
            cornerRadius = 20f * density
            setColor(Color.rgb(28, 31, 40))
        }
        dialog.window?.setBackgroundDrawable(
            android.graphics.drawable.InsetDrawable(shape, dp(16))
        )
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(Color.WHITE)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(Color.WHITE)
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.setTextColor(Color.WHITE)
    }

    fun label(value: String, size: Float, color: Int = Color.WHITE) =
        TextView(activity).apply {
            text = value
            textSize = size
            setTextColor(color)
        }

    fun budgets() = try {
        JSONObject(prefs.getString(BUDGETS_KEY, "{}") ?: "{}")
    } catch (_: Exception) {
        JSONObject()
    }

    fun spent(category: String): Double = try {
        val key = String.format(Locale.US, "expenses_%04d-%02d", year, month + 1)
        val array = JSONArray(prefs.getString(key, "[]"))
        (0 until array.length())
            .map { array.getJSONObject(it) }
            .filter { it.optString("category") == category }
            .sumOf { it.optDouble("amount", 0.0) }
    } catch (_: Exception) {
        0.0
    }

    fun categories(): List<String> = try {
        val array = JSONArray(prefs.getString(CATEGORIES_KEY, "[]"))
        (0 until array.length()).map { array.getString(it) }
    } catch (_: Exception) {
        emptyList()
    }

    fun draw() {
        fun save(all: JSONObject) {
            prefs.edit().putString(BUDGETS_KEY, all.toString()).apply()
            draw()
        }

        fun editLimit(category: String) {
            val current = budgets().optDouble(category, 0.0)
            val input = EditText(activity).apply {
                hint = "Monthly limit in €"
                setTextColor(Color.WHITE)
                setHintTextColor(Color.rgb(168, 174, 187))
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                keyListener = android.text.method.DigitsKeyListener.getInstance("0123456789.,")
                if (current > 0) setText(current.toString())
            }
            val dialog = AlertDialog.Builder(activity, dialogTheme)
                .setTitle(category)
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save") { _, _ ->
                    val limit = input.text.toString().replace(',', '.').toDoubleOrNull()
                    if (limit != null && limit > 0) save(budgets().put(category, limit))
                }
            if (current > 0) {
                dialog.setNeutralButton("Remove") { _, _ ->
                    save(budgets().apply { remove(category) })
                }
            }
            showRounded(dialog.create())
        }

        card.removeAllViews()
        card.addView(label("Monthly Budgets", 18f))

        val all = budgets()
        for (category in all.keys().asSequence().toList().sorted()) {
            val limit = all.optDouble(category, 0.0)
            if (limit <= 0) continue
            val used = spent(category)
            val percent = (used / limit * 100).toInt()
            val color = when {
                used > limit -> Color.rgb(230, 85, 85)
                percent >= 80 -> Color.rgb(255, 166, 52)
                else -> Color.rgb(72, 190, 110)
            }
            val status =
                if (used > limit) "${money.format(used - limit)} over"
                else "${money.format(limit - used)} left"

            val row = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(14), 0, 0)
                setOnClickListener { editLimit(category) }
            }
            row.addView(label(category, 16f))
            row.addView(label(status, 14f, color))
            row.addView(
                label(
                    "${money.format(used)} of ${money.format(limit)} • $percent%",
                    12f,
                    Color.rgb(168, 174, 187)
                )
            )
            row.addView(
                ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).apply {
                    max = 100
                    progress = percent.coerceAtMost(100)
                    progressTintList = ColorStateList.valueOf(color)
                }
            )
            card.addView(row)
        }

        card.addView(label("+ Add budget", 16f, Color.rgb(74, 145, 255)).apply {
            setPadding(0, dp(16), 0, dp(4))
            setOnClickListener {
                val free = categories().filter { !budgets().has(it) }.toTypedArray()
                AlertDialog.Builder(activity, dialogTheme)
                    .setTitle("Choose a category")
                    .setItems(free) { _, index -> editLimit(free[index]) }
                    .create()
                    .let { showRounded(it) }
            }
        })
    }

    draw()
    GlassEffect.edge(card, true)
    return card
}

fun renameBudget(prefs: SharedPreferences, oldName: String, newName: String) {
    try {
        val budgets = JSONObject(prefs.getString(BUDGETS_KEY, "{}") ?: "{}")
        if (!budgets.has(oldName)) return
        val limit = budgets.getDouble(oldName)
        budgets.remove(oldName)
        budgets.put(newName, limit)
        prefs.edit().putString(BUDGETS_KEY, budgets.toString()).apply()
    } catch (_: Exception) {
    }
}
