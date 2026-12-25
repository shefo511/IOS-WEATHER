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

class WeatherActivity : AppCompatActivity() {
    private lateinit var root: FrameLayout
    private lateinit var search: TextView
    private lateinit var vault: PinVault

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
        GlassUi.add(hero, GlassUi.text(this, "24°", 92f, 0xFFFFFFFF.toInt(), false).apply { typeface = android.graphics.Typeface.create("sans-serif-thin", 0) }, -2)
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
        insets(scroll)
        setContentView(root)
    }

    private var pad: PasscodeView? = null
    private var firstPin = ""

    private fun closePad() {
        pad?.let { root.removeView(it) }
        pad = null
        firstPin = ""
    }

    private fun openKeypad() {
        if (pad != null) return
        val view = PasscodeView(this, { closePad() }) { onPin(it) }
        insets(view)
        view.ask(if (vault.isConfigured()) "Enter Passcode" else "Create Passcode")
        pad = view
        root.addView(view, FrameLayout.LayoutParams(-1, -1))
        androidx.core.view.ViewCompat.requestApplyInsets(view)
    }

    private fun onPin(pin: String) {
        val view = pad ?: return
        when {
            vault.isConfigured() -> {
                closePad()
                val prefs = getSharedPreferences("secure_pin", MODE_PRIVATE)
                kotlin.concurrent.thread {
                    val ok = vault.tryPin(prefs, pin)
                    runOnUiThread {
                        if (ok) {
                            VaultLock.locked = false
                            startActivity(Intent(this, PrivateHomeActivity::class.java))
                        }
                        else Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            firstPin.isEmpty() -> { firstPin = pin; view.ask("Verify Passcode") }
            firstPin == pin -> { vault.setPin(pin.toCharArray()); closePad() }
            else -> { firstPin = ""; view.ask("Create Passcode", true) }
        }
    }
}
