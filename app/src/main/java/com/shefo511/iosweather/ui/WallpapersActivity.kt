package com.shefo511.iosweather.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class WallpapersActivity : AppCompatActivity() {
    private val prefs by lazy { getSharedPreferences("appearance", MODE_PRIVATE) }
    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            prefs.edit().putString("wallpaper_uri", it.toString()).apply()
            android.widget.Toast.makeText(this, "Wallpaper imported and selected", 0).show()
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = GlassUi.page(this)
        GlassUi.add(root, GlassUi.text(this, "Wallpapers", 30f, GlassUi.TEXT, true), 6)
        GlassUi.add(root, GlassUi.text(this, "Original abstract presets. Imported images stay on your device.", 13f, GlassUi.MUTED), 20)
        listOf("Midnight blue" to 0xFF182B50.toInt(), "Violet horizon" to 0xFF392A55.toInt(),
            "Ocean glass" to 0xFF123F4C.toInt(), "Graphite" to 0xFF292D38.toInt()).forEach { pair ->
            val item = GlassUi.card(this, 20)
            item.setBackgroundColor(pair.second)
            item.addView(GlassUi.text(this, pair.first, 16f, GlassUi.TEXT, true))
            item.setOnClickListener {
                prefs.edit().putString("wallpaper_preset", pair.first).remove("wallpaper_uri").apply()
                android.widget.Toast.makeText(this, "Wallpaper selected", 0).show()
            }
            GlassUi.add(root, item, 12)
        }
        GlassUi.add(root, GlassUi.button(this, "＋   Import from device") { picker.launch(arrayOf("image/*")) }, 8)
        setContentView(root)
    }
}
