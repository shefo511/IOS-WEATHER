package com.shefo511.iosweather.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

object GlassUi {
    const val BG = 0xFF080B14.toInt()
    const val TEXT = 0xFFF4F6FC.toInt()
    const val MUTED = 0xFF9BA8BD.toInt()
    fun page(c: Context) = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(c, 22), dp(c, 20), dp(c, 22), dp(c, 26))
        setBackgroundColor(BG)
    }
    fun text(c: Context, value: String, size: Float, color: Int = TEXT, bold: Boolean = false) =
        TextView(c).apply { text = value; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, 1) }
    fun card(c: Context, radius: Int = 24) = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(c, 18), dp(c, 16), dp(c, 18), dp(c, 16))
        background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0xD82A3448.toInt(), 0xB8171D2B.toInt())).apply {
            cornerRadius = dp(c, radius).toFloat(); setStroke(dp(c, 1), 0x35FFFFFF)
        }
    }
    fun button(c: Context, label: String, action: () -> Unit) = Button(c).apply {
        text = label; isAllCaps = false; setTextColor(TEXT)
        background = GradientDrawable().apply { setColor(0xFF29364D.toInt()); cornerRadius = dp(c, 18).toFloat() }
        setOnClickListener { action() }
    }
    fun dp(c: Context, n: Int) = (n * c.resources.displayMetrics.density).toInt()
    fun add(parent: LinearLayout, child: View, bottom: Int = 10) {
        parent.addView(child, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(parent.context, bottom) })
    }
}
