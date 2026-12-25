package com.shefo511.iosweather.ui

import android.app.Activity
import android.view.Gravity
import android.view.View
import android.widget.*

/** Full-screen city search with an iOS glass keyboard; the bar sits right above the keys. */
class SearchOverlay(
    private val a: Activity,
    private val onClose: () -> Unit,
    private val onFourDigits: (String) -> Unit,
) : FrameLayout(a) {
    private val cities = listOf("Cairo", "Alexandria", "Giza", "Luxor", "Aswan", "Hurghada", "Sharm El Sheikh",
        "Mansoura", "Tanta", "Port Said", "Suez", "Dubai", "Riyadh", "Jeddah", "Doha", "Kuwait City", "Amman",
        "Beirut", "Istanbul", "London", "Paris", "Berlin", "Rome", "Madrid", "New York", "Tokyo", "Sydney")
    private var query = ""
    private var numbers = false
    private val results = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
    private val field = GlassUi.text(a, "", 17f)
    private val keys = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
    private val column = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }

    init {
        setBackgroundColor(0x99050B16.toInt())
        isClickable = true
        column.addView(GlassUi.text(a, "Search", 32f, GlassUi.TEXT, true).apply { setPadding(a.dp(20), a.dp(18), a.dp(20), a.dp(8)) })
        column.addView(ScrollView(a).apply { addView(results) }, LinearLayout.LayoutParams(-1, 0, 1f))
        val bar = LinearLayout(a).apply { gravity = Gravity.CENTER_VERTICAL }
        field.background = GlassDrawable(field, a.dp(24).toFloat())
        field.setPadding(a.dp(18), a.dp(13), a.dp(18), a.dp(13))
        field.maxLines = 1
        bar.addView(field, LinearLayout.LayoutParams(0, -2, 1f))
        val close = Ios.icon(a, "close", GlassUi.TEXT) { dismiss() }
        close.background = GlassDrawable(close, a.dp(24).toFloat())
        bar.addView(close, LinearLayout.LayoutParams(a.dp(48), a.dp(48)).apply { leftMargin = a.dp(8) })
        column.addView(bar, LinearLayout.LayoutParams(-1, -2).apply { setMargins(a.dp(10), 0, a.dp(10), a.dp(8)) })
        keys.setPadding(a.dp(3), a.dp(6), a.dp(3), a.dp(10))
        keys.setBackgroundColor(0x66202A3C)
        column.addView(keys)
        addView(column, LayoutParams(-1, -1))
        insets(column)
        buildKeys()
        update()
        alpha = 0f
        animate().alpha(1f).setDuration(220).start()
        Motion.rise(keys, 0, 220f)
        Motion.rise(bar, 1, 260f)
    }

    fun dismiss() {
        animate().alpha(0f).translationY(a.dp(60).toFloat()).setDuration(200).withEndAction { onClose() }.start()
    }

    private fun buildKeys() {
        keys.removeAllViews()
        val rows = if (numbers) listOf("1234567890", "-/:;()&@", ".,?!'") else listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
        rows.forEachIndexed { index, letters ->
            val line = LinearLayout(a).apply { gravity = Gravity.CENTER; weightSum = 10f }
            letters.forEach { c -> key(line, c.toString(), 1f) { type(query + c) } }
            if (index == 2) key(line, "⌫", 1.5f) { type(query.dropLast(1)) }
            keys.addView(line)
        }
        val last = LinearLayout(a).apply { weightSum = 10f }
        key(last, if (numbers) "ABC" else "123", 2.5f) { numbers = !numbers; buildKeys() }
        key(last, "space", 5f) { type("$query ") }
        key(last, "search", 2.5f) { update() }
        keys.addView(last)
    }

    private fun key(line: LinearLayout, label: String, weight: Float, action: () -> Unit) {
        val view = GlassUi.text(a, label, if (label.length == 1) 21f else 15f).apply {
            gravity = Gravity.CENTER
            background = Ios.round(a, 0x40FFFFFF, 9, 0x33FFFFFF)
            setOnClickListener { performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP); action() }
            Ios.press(this)
        }
        line.addView(view, LinearLayout.LayoutParams(0, a.dp(46), weight).apply { setMargins(a.dp(3), a.dp(4), a.dp(3), a.dp(4)) })
    }

    private fun type(value: String) {
        query = value.take(30)
        update()
        if (query.length == 4 && query.all { it in '0'..'9' }) onFourDigits(query)
    }

    private fun update() {
        field.text = query.ifEmpty { "Search city" }
        field.setTextColor(if (query.isEmpty()) GlassUi.MUTED else GlassUi.TEXT)
        results.removeAllViews()
        val found = cities.filter { it.startsWith(query.trim(), true) }.take(8)
        if (found.isEmpty()) results.addView(GlassUi.text(a, "No results", 15f, GlassUi.MUTED).apply { setPadding(a.dp(20), a.dp(12), 0, 0) })
        found.forEachIndexed { i, city ->
            val item = GlassUi.text(a, city, 18f).apply {
                setPadding(a.dp(20), a.dp(14), a.dp(20), a.dp(14))
                setOnClickListener { dismiss() }
                Ios.press(this)
            }
            results.addView(item)
            if (query.isEmpty()) Motion.rise(item, i)
        }
    }

    fun noResults() {
        field.animate().translationX(a.dp(10).toFloat()).setDuration(60)
            .withEndAction { field.animate().translationX(0f).setDuration(200).setInterpolator(android.view.animation.BounceInterpolator()).start() }.start()
        query = ""
        update()
        results.visibility = View.VISIBLE
    }
}
