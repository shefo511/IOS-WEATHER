package com.shefo511.iosweather.ui

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.text.SpannableString
import android.text.style.RelativeSizeSpan
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.widget.*

/** Full-screen iOS-style passcode pad with round glass keys. */
class PasscodeView(context: Context, private val onCancel: () -> Unit, private val onPin: (String) -> Unit) : LinearLayout(context) {
    private val digits = StringBuilder()
    private val title = GlassUi.text(context, "", 20f).apply { gravity = Gravity.CENTER }
    private val dots = LinearLayout(context).apply { gravity = Gravity.CENTER }
    private val bottom = GlassUi.text(context, "Cancel", 16f).apply { gravity = Gravity.END }

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        isClickable = true
        background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xF20B1830.toInt(), 0xF2284468.toInt(), 0xF2101A33.toInt()))
        val screen = resources.displayMetrics
        val size = minOf(screen.widthPixels * 21 / 100, screen.heightPixels * 10 / 100)
        addView(title)
        addView(dots, LayoutParams(-1, context.dp(48)))
        val letters = listOf("", "", "ABC", "DEF", "GHI", "JKL", "MNO", "PQRS", "TUV", "WXYZ")
        listOf("123", "456", "789", " 0 ").forEach { row ->
            val line = LinearLayout(context).apply { gravity = Gravity.CENTER }
            row.forEach { c ->
                val key = TextView(context)
                if (c != ' ') {
                    val sub = letters[c - '0']
                    key.text = SpannableString(if (sub.isEmpty()) "$c" else "$c\n$sub").apply {
                        if (sub.isNotEmpty()) setSpan(RelativeSizeSpan(.35f), 1, length, 0)
                    }
                    key.textSize = 30f
                    key.includeFontPadding = false
                    key.gravity = Gravity.CENTER
                    key.setTextColor(GlassUi.TEXT)
                    val glass = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        intArrayOf(0x55FFFFFF, 0x1AFFFFFF, 0x33FFFFFF)).apply {
                        shape = GradientDrawable.OVAL
                        setStroke(context.dp(1), 0x66FFFFFF)
                    }
                    key.background = RippleDrawable(ColorStateList.valueOf(0x88FFFFFF.toInt()), glass, null)
                    key.setOnClickListener { press(c) }
                }
                line.addView(key, LayoutParams(size, size).apply { setMargins(size / 7, size / 12, size / 7, size / 12) })
            }
            addView(line)
        }
        addView(bottom, LayoutParams(size * 3, -2).apply { topMargin = context.dp(14) })
        bottom.setOnClickListener {
            if (digits.isEmpty()) onCancel() else { digits.deleteCharAt(digits.length - 1); update() }
        }
    }

    fun ask(text: String, shake: Boolean = false) {
        title.text = text
        digits.clear()
        update()
        if (shake) ObjectAnimator.ofFloat(dots, "translationX", 0f, 40f, -40f, 24f, -24f, 0f).setDuration(350).start()
    }

    private fun press(c: Char) {
        if (digits.length >= 4) return
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        digits.append(c)
        update()
        if (digits.length == 4) postDelayed({ if (digits.length == 4) onPin(digits.toString()) }, 120)
    }

    private fun update() {
        bottom.text = if (digits.isEmpty()) "Cancel" else "Delete"
        dots.removeAllViews()
        repeat(4) { i ->
            val dot = android.view.View(context)
            dot.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setStroke(context.dp(1), GlassUi.TEXT)
                if (i < digits.length) setColor(GlassUi.TEXT)
            }
            dots.addView(dot, LayoutParams(context.dp(13), context.dp(13)).apply { setMargins(context.dp(11), 0, context.dp(11), 0) })
        }
    }
}
