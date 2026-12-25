package com.shefo511.iosweather.ui

import android.content.Intent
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
        val apps = LinearLayout(this).apply { gravity = Gravity.CENTER }
        fun tile(label: String, glyph: String, from: Long, to: Long, target: Class<*>) =
            apps.addView(Ios.appTile(this, label, glyph, from.toInt(), to.toInt()) { startActivity(Intent(this, target)) },
                LinearLayout.LayoutParams(0, -2, 1f))
        tile("Safari", "globe", 0xFF3BC7FF, 0xFF0A63E0, BrowserActivity::class.java)
        tile("Downloads", "download", 0xFF4CE07A, 0xFF129E45, DownloadsActivity::class.java)
        tile("Settings", "gear", 0xFFAEB6C4, 0xFF4B5362, SettingsActivity::class.java)
        root.addView(apps, LinearLayout.LayoutParams(-1, -2))
    }
}
