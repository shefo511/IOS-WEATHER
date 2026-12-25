package com.shefo511.iosweather.ui

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class PrivateHomeActivity : GlassActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = screen()
        val widget = glassGroup(30).apply { setPadding(dp(20), dp(14), dp(20), dp(16)) }
        widget.addView(TextClock(this).apply {
            format12Hour = "h:mm"; format24Hour = "HH:mm"
            textSize = 64f; gravity = Gravity.CENTER; setTextColor(GlassUi.TEXT)
        })
        widget.addView(TextClock(this).apply {
            format12Hour = "EEEE, MMMM d"; format24Hour = "EEEE, MMMM d"
            textSize = 15f; gravity = Gravity.CENTER; setTextColor(GlassUi.TEXT)
        })
        GlassUi.add(root, widget, 28)
        val app = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setOnClickListener { startActivity(Intent(context, SettingsActivity::class.java)) }
        }
        val icon = GlassUi.text(this, "⚙\uFE0E", 38f).apply {
            gravity = Gravity.CENTER
            includeFontPadding = false
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xE6AEB6C4.toInt(), 0xE6555E6E.toInt())).apply {
                cornerRadius = dp(17).toFloat()
                setStroke(dp(1), 0x99FFFFFF.toInt())
            }
        }
        app.addView(icon, LinearLayout.LayoutParams(dp(64), dp(64)))
        app.addView(GlassUi.text(this, "Settings", 12f).apply { gravity = Gravity.CENTER })
        root.addView(app, LinearLayout.LayoutParams(dp(78), -2))
        root.addView(GlassUi.button(this, "Browser") { startActivity(Intent(this, BrowserActivity::class.java)) },
            LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(18); gravity = Gravity.CENTER_HORIZONTAL })
    }
}
