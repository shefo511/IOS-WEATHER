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
        root = FrameLayout(this)
        root.addView(android.widget.ImageView(this).apply {
            scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
            setImageBitmap(Walls.publicWall(this@WeatherActivity))
        }, FrameLayout.LayoutParams(-1, -1))
        root.addView(AnimatedWeatherView(this).apply { alpha = .45f }, FrameLayout.LayoutParams(-1, -1))
        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(20), dp(16), dp(110))
        }
        fun card() = GlassUi.glassCard(this, 28)
        fun label(value: String, size: Float, color: Int = 0xFFFFFFFF.toInt()) = GlassUi.text(this, value, size, color)
        val soft = 0xCCE6F0FF.toInt()

        GlassUi.add(content, label("Cairo", 26f), 0)
        GlassUi.add(content, label(java.text.SimpleDateFormat("EEE, d MMMM", java.util.Locale.US).format(java.util.Date()), 14f, soft), 18)
        GlassUi.add(content, label("24°", 110f).apply {
            typeface = android.graphics.Typeface.create("sans-serif-thin", 0); includeFontPadding = false
        }, 4)
        GlassUi.add(content, label("Partly cloudy", 22f), 2)
        GlassUi.add(content, label("28° / 18°   Feels like 26°", 15f, soft), 28)

        val hourly = card()
        val strip = LinearLayout(this)
        listOf("Now ☀ 24", "10 ☁ 25", "11 🌦 26", "12 ☀ 27", "13 ☀ 28", "14 ☀ 28", "15 ☁ 27", "16 ☁ 26", "17 ☀ 24").forEach {
            val (time, icon, temp) = it.split(' ')
            strip.addView(label("$time\n\n$icon\n\n$temp°", 14f).apply { gravity = Gravity.CENTER },
                LinearLayout.LayoutParams(dp(58), -2))
        }
        hourly.addView(android.widget.HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(strip) })
        GlassUi.add(content, hourly, 12)

        val week = card()
        listOf("Today ☀ 18 28", "Sat ☁ 17 26", "Sun 🌦 16 24", "Mon ☀ 17 27", "Tue ☀ 19 29").forEach {
            val (day, icon, low, high) = it.split(' ')
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(9), 0, dp(9)) }
            row.addView(label(day, 15f), LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(label(icon, 17f), LinearLayout.LayoutParams(dp(40), -2))
            row.addView(label("$low°", 15f, soft), LinearLayout.LayoutParams(dp(40), -2))
            row.addView(View(this).apply {
                background = android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf(0xFF64D2FF.toInt(), 0xFFFFC857.toInt())).apply { cornerRadius = dp(3).toFloat() }
            }, LinearLayout.LayoutParams(dp(70), dp(5)).apply { rightMargin = dp(10) })
            row.addView(label("$high°", 15f))
            week.addView(row)
        }
        GlassUi.add(content, week, 12)

        listOf(listOf("UV index" to "Moderate", "Humidity" to "42%"), listOf("Wind" to "12 km/h", "Air quality" to "Good"),
            listOf("Sunrise" to "6:48", "Sunset" to "17:03")).forEach { pair ->
            val row = LinearLayout(this)
            pair.forEachIndexed { index, (name, value) ->
                val tile = card()
                tile.addView(label(name, 13f, soft))
                tile.addView(label(value, 26f).apply { setPadding(0, dp(14), 0, 0) })
                row.addView(tile, LinearLayout.LayoutParams(0, -2, 1f).apply { if (index == 0) rightMargin = dp(12) })
            }
            GlassUi.add(content, row, 12)
        }
        scroll.addView(content)
        root.addView(scroll, FrameLayout.LayoutParams(-1, -1))

        search = label("⌕   Search city", 17f, 0xFFEAF2FF.toInt()).apply {
            setPadding(dp(22), dp(16), dp(22), dp(16))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xB3223049.toInt()); cornerRadius = dp(30).toFloat(); setStroke(1, 0x66FFFFFF)
            }
            setOnClickListener { if (vault.isConfigured()) openSearch() else openKeypad() }
            Ios.press(this)
        }
        val dock = FrameLayout(this)
        dock.addView(search, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply { setMargins(dp(20), 0, dp(20), dp(14)) })
        root.addView(dock, FrameLayout.LayoutParams(-1, -1))
        insets(scroll)
        insets(dock)
        setContentView(root)
        content.post { Motion.stagger(content); Motion.rise(search, 8, 80f) }
    }

    private var overlay: SearchOverlay? = null

    private fun closeSearch() {
        overlay?.let { root.removeView(it) }
        overlay = null
    }

    private fun openSearch() {
        if (overlay != null) return
        val view = SearchOverlay(this, { closeSearch() }) { unlock(it) }
        overlay = view
        root.addView(view, FrameLayout.LayoutParams(-1, -1))
        androidx.core.view.ViewCompat.requestApplyInsets(view)
    }

    private fun unlock(pin: String) {
        val prefs = getSharedPreferences("secure_pin", MODE_PRIVATE)
        kotlin.concurrent.thread {
            val ok = vault.tryPin(prefs, pin)
            runOnUiThread {
                if (ok) {
                    closeSearch()
                    VaultLock.locked = false
                    startActivity(Intent(this, PrivateHomeActivity::class.java))
                } else overlay?.noResults()
            }
        }
    }

    override fun onStop() {
        closeSearch()
        super.onStop()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val open = overlay
        @Suppress("DEPRECATION")
        if (open != null) open.dismiss() else super.onBackPressed()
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
        view.ask("Create Passcode")
        pad = view
        root.addView(view, FrameLayout.LayoutParams(-1, -1))
        androidx.core.view.ViewCompat.requestApplyInsets(view)
    }

    private fun onPin(pin: String) {
        val view = pad ?: return
        when {
            firstPin.isEmpty() -> { firstPin = pin; view.ask("Verify Passcode") }
            firstPin == pin -> { vault.setPin(pin.toCharArray()); closePad() }
            else -> { firstPin = ""; view.ask("Create Passcode", true) }
        }
    }
}
