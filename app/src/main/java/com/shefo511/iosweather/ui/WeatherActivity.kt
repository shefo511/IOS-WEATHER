package com.shefo511.iosweather.ui

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.shefo511.iosweather.security.PinVault
import com.shefo511.iosweather.security.Throttle

class WeatherActivity : AppCompatActivity() {
    private lateinit var root: FrameLayout
    private lateinit var search: TextView
    private lateinit var keypad: LinearLayout
    private lateinit var dots: TextView
    private lateinit var heading: TextView
    private lateinit var subtitle: TextView
    private lateinit var vault: PinVault
    private val digits = StringBuilder()
    private var stage = 0
    private var firstPin = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.rgb(13, 24, 43)
        window.decorView.systemUiVisibility = 0
        vault = PinVault(getSharedPreferences("secure_pin", MODE_PRIVATE))
        buildWeather()
    }

    private fun buildWeather() {
        root = FrameLayout(this).apply { setBackgroundColor(0xFF152B49.toInt()) }
        val sky = AnimatedWeatherView(this)
        root.addView(sky, FrameLayout.LayoutParams(-1, -1))
        val scroll = ScrollView(this).apply {
            clipToPadding = false
            isFillViewport = true
            setPadding(0, GlassUi.dp(this@WeatherActivity, 14), 0, GlassUi.dp(this@WeatherActivity, 28))
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(GlassUi.dp(this@WeatherActivity, 22), 0, GlassUi.dp(this@WeatherActivity, 22), 0)
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val cityBlock = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        GlassUi.add(cityBlock, GlassUi.text(this, java.text.SimpleDateFormat("EEEE, MMMM d", java.util.Locale.US).format(java.util.Date()).uppercase(), 10f, 0xFFD7E5F8.toInt(), true), 2)
        GlassUi.add(cityBlock, GlassUi.text(this, "Cairo", 30f, 0xFFFFFFFF.toInt(), true), 0)
        top.addView(cityBlock)
        val location = GlassUi.glassText(this, "⌖  EGYPT", 10f, 0xFFEAF3FF.toInt(), true).apply {
            setPadding(GlassUi.dp(this@WeatherActivity, 13), GlassUi.dp(this@WeatherActivity, 9), GlassUi.dp(this@WeatherActivity, 13), GlassUi.dp(this@WeatherActivity, 9))
        }
        top.addView(location)
        GlassUi.add(content, top, 10)

        val hero = GlassUi.glassCard(this, 30).apply {
            gravity = Gravity.CENTER
            setPadding(GlassUi.dp(this@WeatherActivity, 22), GlassUi.dp(this@WeatherActivity, 16), GlassUi.dp(this@WeatherActivity, 22), GlassUi.dp(this@WeatherActivity, 18))
        }
        GlassUi.add(hero, GlassUi.text(this, "PARTLY CLOUDY", 11f, 0xFFE0ECFC.toInt(), true), 0)
        GlassUi.add(hero, GlassUi.text(this, "24°", 76f, 0xFFFFFFFF.toInt(), false), -2)
        GlassUi.add(hero, GlassUi.text(this, "Feels like 26°   ·   H:28°  L:18°", 13f, 0xFFE2ECF8.toInt()), 0)
        GlassUi.add(content, hero, 12)

        val details = GlassUi.glassCard(this, 22)
        val metrics = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(Triple("☀", "UV INDEX", "Moderate"), Triple("⌁", "WIND", "12 km/h"), Triple("◌", "HUMIDITY", "42%")).forEach { item ->
            val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
            GlassUi.add(column, GlassUi.text(this, item.first, 22f, 0xFFFFD99A.toInt()), 3)
            GlassUi.add(column, GlassUi.text(this, item.second, 9f, 0xFFB7C9E1.toInt(), true), 3)
            GlassUi.add(column, GlassUi.text(this, item.third, 12f, 0xFFFFFFFF.toInt(), true), 0)
            metrics.addView(column)
        }
        details.addView(metrics)
        GlassUi.add(content, details, 12)

        val searchCard = GlassUi.glassCard(this, 24)
        search = GlassUi.glassText(this, "⌕    Search city", 16f, 0xFFEAF2FF.toInt()).apply {
            setPadding(GlassUi.dp(this@WeatherActivity, 5), GlassUi.dp(this@WeatherActivity, 9), 0, GlassUi.dp(this@WeatherActivity, 9))
            setOnClickListener { openKeypad() }
        }
        searchCard.addView(search)
        GlassUi.add(content, searchCard, 12)

        val forecast = GlassUi.glassCard(this, 24)
        GlassUi.add(forecast, GlassUi.text(this, "HOURLY FORECAST", 10f, 0xFFB9CBE3.toInt(), true), 12)
        val hours = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(Triple("NOW", "☀", "24°"), Triple("10 AM", "☁", "25°"), Triple("11 AM", "🌦", "26°"), Triple("12 PM", "☀", "27°"), Triple("1 PM", "☀", "28°")).forEach { item ->
            val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
            GlassUi.add(col, GlassUi.text(this, item.first, 9f, 0xFFB7C9E1.toInt(), true), 8)
            GlassUi.add(col, GlassUi.text(this, item.second, 19f, 0xFFFFD99A.toInt()), 7)
            GlassUi.add(col, GlassUi.text(this, item.third, 12f, 0xFFFFFFFF.toInt(), true), 0)
            hours.addView(col)
        }
        forecast.addView(hours)
        GlassUi.add(content, forecast, 20)
        scroll.addView(content)
        root.addView(scroll, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun openKeypad() {
        digits.clear()
        stage = if (vault.isConfigured()) 2 else 0
        if (::keypad.isInitialized) root.removeView(keypad)
        renderKeypad()
    }

    private fun renderKeypad() {
        if (::keypad.isInitialized && keypad.parent != null) root.removeView(keypad)
        keypad = GlassUi.glassCard(this, 30).apply {
            setPadding(GlassUi.dp(this@WeatherActivity, 22), GlassUi.dp(this@WeatherActivity, 15), GlassUi.dp(this@WeatherActivity, 22), GlassUi.dp(this@WeatherActivity, 16))
            alpha = 0f
            translationY = GlassUi.dp(this@WeatherActivity, 36).toFloat()
        }
        heading = GlassUi.text(this, "", 17f, 0xFFFFFFFF.toInt(), true).apply { gravity = Gravity.CENTER }
        GlassUi.add(keypad, heading, 5)
        subtitle = GlassUi.text(this, "Enter your 4-digit passcode", 11f, 0xFFC2D1E5.toInt()).apply { gravity = Gravity.CENTER }
        GlassUi.add(keypad, subtitle, 9)
        dots = GlassUi.text(this, "○     ○     ○     ○", 19f, 0xFFF4F8FF.toInt()).apply { gravity = Gravity.CENTER }
        GlassUi.add(keypad, dots, 9)
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val keys = listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("","0","⌫"))
        keys.forEach { row ->
            val line = LinearLayout(this).apply { gravity = Gravity.CENTER }
            row.forEach { key ->
                val cell = TextView(this).apply {
                    text = key
                    textSize = if (key == "⌫") 19f else 23f
                    gravity = Gravity.CENTER
                    setTextColor(0xFFFFFFFF.toInt())
                    if (key.isNotEmpty()) {
                        background = GlassUi.keyBackground(this@WeatherActivity)
                        setOnClickListener { onKey(key) }
                        isClickable = true
                        isFocusable = true
                    }
                }
                line.addView(cell, LinearLayout.LayoutParams(0, GlassUi.dp(this, 47), 1f).apply {
                    setMargins(GlassUi.dp(this@WeatherActivity, 5), GlassUi.dp(this@WeatherActivity, 3), GlassUi.dp(this@WeatherActivity, 5), GlassUi.dp(this@WeatherActivity, 3))
                })
            }
            grid.addView(line, LinearLayout.LayoutParams(-1, -2))
        }
        keypad.addView(grid)
        val cancel = GlassUi.text(this, "Cancel", 12f, 0xFFB9CBE3.toInt()).apply {
            gravity = Gravity.CENTER
            setPadding(0, GlassUi.dp(this@WeatherActivity, 7), 0, 0)
            setOnClickListener { root.removeView(keypad) }
        }
        GlassUi.add(keypad, cancel, 0)
        val lp = FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
            setMargins(GlassUi.dp(this@WeatherActivity, 12), 0, GlassUi.dp(this@WeatherActivity, 12), GlassUi.dp(this@WeatherActivity, 20))
        }
        root.addView(keypad, lp)
        keypad.animate().alpha(1f).translationY(0f).setDuration(280).setInterpolator(DecelerateInterpolator()).start()
        updateKeypadText()
    }

    private fun updateKeypadText() {
        if (stage == 2) {
            // Looks like ordinary search input: nothing hints at a passcode.
            heading.text = "⌕   $digits"
            dots.visibility = View.GONE
            subtitle.visibility = View.GONE
            return
        }
        heading.text = if (stage == 0) "Create Passcode" else "Confirm Passcode"
        dots.text = (0 until 4).joinToString("     ") { if (it < digits.length) "●" else "○" }
    }

    private fun onKey(key: String) {
        if (key == "⌫") {
            if (digits.isNotEmpty()) digits.deleteCharAt(digits.length - 1)
            updateKeypadText()
            return
        }
        if (keypad.parent == null || key.isEmpty() || digits.length >= 4) return
        digits.append(key)
        updateKeypadText()
        if (digits.length == 4) {
            keypad.postDelayed({ completePasscode() }, 130)
        }
    }

    private fun completePasscode() {
        when (stage) {
            0 -> {
                firstPin = digits.toString()
                digits.clear()
                stage = 1
                renderKeypad()
            }
            1 -> {
                if (digits.toString() == firstPin) {
                    vault.setPin(firstPin.toCharArray())
                    firstPin = ""
                    root.removeView(keypad)
                    search.text = "⌕    Search city"
                    Toast.makeText(this, "Passcode created", Toast.LENGTH_SHORT).show()
                } else {
                    firstPin = ""
                    digits.clear()
                    stage = 0
                    renderKeypad()
                    Toast.makeText(this, "Passcodes don't match. Try again.", Toast.LENGTH_SHORT).show()
                }
            }
            else -> {
                val candidate = digits.toString().toCharArray()
                digits.clear()
                root.removeView(keypad)
                unlock(candidate)
            }
        }
    }

    private fun unlock(candidate: CharArray) {
        val prefs = getSharedPreferences("secure_pin", MODE_PRIVATE)
        fun noResults() = Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show()
        // Locked out: answer exactly like a failed city search.
        if (System.currentTimeMillis() < prefs.getLong("until", 0)) return noResults()
        kotlin.concurrent.thread {
            val ok = vault.verify(candidate)
            val fails = if (ok) 0 else prefs.getInt("fails", 0) + 1
            prefs.edit().putInt("fails", fails)
                .putLong("until", System.currentTimeMillis() + Throttle.delayMs(fails)).apply()
            runOnUiThread {
                if (ok) startActivity(Intent(this, PrivateHomeActivity::class.java)) else noResults()
            }
        }
    }
}
