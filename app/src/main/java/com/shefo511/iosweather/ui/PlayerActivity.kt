package com.shefo511.iosweather.ui

import android.content.pm.ActivityInfo
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.*
import com.shefo511.iosweather.browser.VaultStore

/** Full-screen viewer for downloaded video, audio and images. */
class PlayerActivity : GlassActivity() {
    private var video: VideoView? = null
    private var position = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val file = VaultStore.media(intent.getStringExtra("id").orEmpty())
        val root = FrameLayout(this).apply { setBackgroundColor(0xFF000000.toInt()) }
        if (intent.getStringExtra("mime").orEmpty().startsWith("image")) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            val options = BitmapFactory.Options().apply { inSampleSize = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / 2048) }
            root.addView(ImageView(this).apply { setImageBitmap(BitmapFactory.decodeFile(file.path, options)) },
                FrameLayout.LayoutParams(-1, -1))
        } else {
            val view = VideoView(this)
            video = view
            view.setVideoPath(file.path)
            view.setMediaController(MediaController(this).also { it.setAnchorView(view) })
            view.setOnPreparedListener { view.seekTo(position); view.start() }
            root.addView(view, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
        }
        root.addView(Ios.icon(this, "rotate", 0xFFFFFFFF.toInt()) { rotate() },
            FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP or Gravity.END).apply { setMargins(0, dp(32), dp(12), 0) })
        setContentView(root)
    }

    private fun rotate() {
        val landscape = resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        requestedOrientation = if (landscape) ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
        else ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }

    override fun onPause() { position = video?.currentPosition ?: 0; video?.pause(); super.onPause() }
}
