package com.shefo511.iosweather.ui

import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts

class WallpapersActivity : GlassActivity() {
    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            val ok = runCatching { Walls.import(this, it) }.isSuccess
            done(if (ok) "Wallpaper set" else "Could not open this image")
        }
    }

    private fun done(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        onResume()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = screen()
        GlassUi.add(root, GlassUi.text(this, "Wallpaper", 32f, GlassUi.TEXT, true), 16)
        Walls.presets.chunked(3).forEach { group ->
            val line = LinearLayout(this)
            group.forEach { (name, colors) ->
                val tile = GlassUi.text(this, name, 12f, GlassUi.TEXT, true).apply {
                    gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                    setPadding(0, 0, 0, dp(10))
                    background = BitmapDrawable(resources, Walls.render(colors, 180, 320))
                    clipToOutline = true
                    setOnClickListener { Walls.select(context, name); done("Wallpaper set") }
                }
                line.addView(tile, LinearLayout.LayoutParams(0, dp(170), 1f).apply { setMargins(dp(4), 0, dp(4), 0) })
            }
            GlassUi.add(root, line, 10)
        }
        val more = glassGroup()
        more.addView(row("Choose from your photos") { VaultLock.external = true; picker.launch(arrayOf("image/*")) })
        GlassUi.add(root, more, 0)
    }
}
