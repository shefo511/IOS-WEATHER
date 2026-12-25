package com.shefo511.iosweather.ui

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.shefo511.iosweather.security.PinVault

class WeatherActivity : AppCompatActivity() {
    private lateinit var root: LinearLayout
    private lateinit var search: TextView
    private lateinit var keypad: LinearLayout
    private lateinit var vault: PinVault
    private val digits = StringBuilder()
    private var stage = 0
    private var firstPin = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = GlassUi.BG; window.navigationBarColor = GlassUi.BG
        vault = PinVault(getSharedPreferences("secure_pin", MODE_PRIVATE))
        showWeather()
        if (!vault.isConfigured()) root.post { openKeypad() }
    }

    private fun showWeather() {
        root = GlassUi.page(this).apply { gravity = Gravity.CENTER_HORIZONTAL }
        GlassUi.add(root, GlassUi.text(this, "FRIDAY  ·  CAIRO", 12f, GlassUi.MUTED, true), 3)
        GlassUi.add(root, GlassUi.text(this, "Cairo", 34f, GlassUi.TEXT, true), 2)
        GlassUi.add(root, GlassUi.text(this, "Mostly clear", 16f, GlassUi.MUTED), 16)
        val hero = GlassUi.card(this, 30).apply { gravity = Gravity.CENTER }
        GlassUi.add(hero, GlassUi.text(this, "☀", 64f, 0xFFFFD58A.toInt()), 0)
        GlassUi.add(hero, GlassUi.text(this, "24°", 64f), 0)
        GlassUi.add(hero, GlassUi.text(this, "Feels like 26°   ·   H:28°  L:18°", 13f, GlassUi.MUTED), 0)
        GlassUi.add(root, hero, 16)
        val searchCard = GlassUi.card(this, 22)
        search = GlassUi.text(this, "⌕   Search city", 16f, GlassUi.MUTED).apply {
            setPadding(4, GlassUi.dp(this@WeatherActivity, 8), 4, GlassUi.dp(this@WeatherActivity, 8))
            setOnClickListener { openKeypad() }
        }
        searchCard.addView(search); GlassUi.add(root, searchCard, 16)
        val forecast = GlassUi.card(this)
        GlassUi.add(forecast, GlassUi.text(this, "HOURLY FORECAST", 11f, GlassUi.MUTED, true), 8)
        GlassUi.add(forecast, GlassUi.text(this, "Now       10 AM      11 AM      12 PM      1 PM", 12f), 8)
        GlassUi.add(forecast, GlassUi.text(this, "☀ 24°       ☀ 25°       ☀ 26°       ☀ 27°       ☀ 28°", 12f, 0xFFFFD58A.toInt()), 0)
        GlassUi.add(root, forecast, 12)
        val details = GlassUi.card(this)
        GlassUi.add(details, GlassUi.text(this, "AIR QUALITY       WIND       HUMIDITY", 10f, GlassUi.MUTED, true), 8)
        GlassUi.add(details, GlassUi.text(this, "Good                   12 km/h       42%", 13f), 0)
        GlassUi.add(root, details, 0)
        setContentView(root)
    }

    private fun openKeypad() {
        digits.clear(); stage = if (vault.isConfigured()) 2 else 0
        renderKeypad()
    }

    private fun renderKeypad() {
        if (::keypad.isInitialized) root.removeView(keypad)
        keypad = GlassUi.card(this, 26).apply { gravity = Gravity.CENTER }
        val heading = when (stage) { 0 -> "Create a 4–8 digit PIN"; 1 -> "Confirm your PIN"; else -> "Search" }
        GlassUi.add(keypad, GlassUi.text(this, heading, 17f, GlassUi.TEXT, true), 8)
        val dots = GlassUi.text(this, "○  ○  ○  ○", 22f).apply { gravity = Gravity.CENTER }
        GlassUi.add(keypad, dots, 10)
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("⌫","0","✓")).forEach { row ->
            val line = LinearLayout(this).apply { gravity = Gravity.CENTER }
            row.forEach { key ->
                val cell = TextView(this).apply {
                    text = key; textSize = 22f; gravity = Gravity.CENTER; setTextColor(GlassUi.TEXT)
                    background = GlassUi.card(this@WeatherActivity, 40).background
                    setOnClickListener { onKey(key, dots) }
                }
                line.addView(cell, LinearLayout.LayoutParams(0, GlassUi.dp(this, 50), 1f).apply { setMargins(5, 4, 5, 4) })
            }
            grid.addView(line)
        }
        keypad.addView(grid)
        keypad.addView(GlassUi.text(this, "Cancel", 14f, GlassUi.MUTED).apply {
            gravity = Gravity.CENTER; setPadding(0, GlassUi.dp(this@WeatherActivity, 12), 0, 0)
            setOnClickListener { root.removeView(keypad) }
        })
        root.addView(keypad, LinearLayout.LayoutParams(-1, -2))
    }

    private fun onKey(key: String, dots: TextView) {
        if (key == "⌫") {
            if (digits.isNotEmpty()) digits.deleteCharAt(digits.length - 1)
            dots.text = if (digits.isEmpty()) "○  ○  ○  ○" else "●  ".repeat(digits.length).trim()
            return
        }
        if (key == "✓") {
            if (digits.length < 4) return
            when (stage) {
                0 -> { firstPin = digits.toString(); digits.clear(); stage = 1; renderKeypad() }
                1 -> if (digits.toString() == firstPin) {
                    vault.setPin(firstPin.toCharArray()); root.removeView(keypad); search.text = "⌕   Search city"
                } else {
                    firstPin = ""; digits.clear(); stage = 0; renderKeypad()
                    android.widget.Toast.makeText(this, "PINs did not match. Try again.", 0).show()
                }
                else -> {
                    val candidate = digits.toString(); root.removeView(keypad)
                    if (vault.verify(candidate.toCharArray())) startActivity(Intent(this, PrivateHomeActivity::class.java))
                    else {
                        search.text = "⌕   Search: $candidate"
                        android.widget.Toast.makeText(this, "No results found", 0).show()
                        search.postDelayed({ search.text = "⌕   Search city" }, 1800)
                    }
                }
            }
            return
        }
        if (digits.length < 8) { digits.append(key); dots.text = "●  ".repeat(digits.length).trim() }
    }
}
