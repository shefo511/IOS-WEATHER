package com.shefo511.iosweather.ui

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class PrivateHomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        val root = GlassUi.page(this)
        GlassUi.add(root, GlassUi.text(this, "Private Space", 30f, GlassUi.TEXT, true), 4)
        GlassUi.add(root, GlassUi.text(this, "Your personal space", 14f, GlassUi.MUTED), 24)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        GlassUi.add(content, GlassUi.button(this, "▧   Wallpapers") {
            startActivity(Intent(this, WallpapersActivity::class.java))
        }, 12)
        GlassUi.add(content, GlassUi.button(this, "⚙   Settings") {
            startActivity(Intent(this, SettingsActivity::class.java))
        }, 12)
        val card = GlassUi.card(this)
        GlassUi.add(card, GlassUi.text(this, "More apps will appear here", 15f, GlassUi.TEXT, true), 4)
        GlassUi.add(card, GlassUi.text(this, "The home screen is modular and ready for future tools.", 13f, GlassUi.MUTED), 0)
        GlassUi.add(content, card, 0); root.addView(content)
        setContentView(root)
    }
}
