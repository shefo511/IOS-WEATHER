package com.shefo511.iosweather.ui

import android.app.Activity
import android.app.Dialog
import android.view.Gravity
import android.view.WindowManager
import android.widget.*

/** Full-screen iOS style page: title, scrolling content, bottom buttons. */
class Panel(a: Activity, title: String, buttons: List<Ios.Item>) {
    private val dialog = Dialog(a, android.R.style.Theme_Black_NoTitleBar)
    val body = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(a.dp(12), 0, a.dp(12), a.dp(12)) }

    init {
        val root = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; background = android.graphics.drawable.BitmapDrawable(a.resources, Walls.current(a).second) }
        root.addView(GlassUi.text(a, title, 28f, GlassUi.TEXT, true).apply { setPadding(a.dp(16), a.dp(14), a.dp(16), a.dp(10)) })
        root.addView(ScrollView(a).apply { addView(body) }, LinearLayout.LayoutParams(-1, 0, 1f))
        val bar = LinearLayout(a).apply { setBackgroundColor(Ios.SURFACE) }
        (buttons + Ios.Item("Done") {}).forEach { item ->
            bar.addView(GlassUi.text(a, item.label, 16f, if (item.destructive) Ios.RED else Ios.BLUE, true).apply {
                gravity = Gravity.CENTER
                setPadding(0, a.dp(15), 0, a.dp(15))
                setOnClickListener { dialog.dismiss(); item.action() }
                Ios.press(this)
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(bar)
        root.fitsSystemWindows = true
        dialog.setContentView(root)
        dialog.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        dialog.window?.setLayout(-1, -1)
    }

    fun show() = apply { dialog.show(); body.post { Motion.stagger(body) } }
    fun dismiss() = dialog.dismiss()
}
