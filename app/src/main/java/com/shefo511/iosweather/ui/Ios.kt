package com.shefo511.iosweather.ui

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.*
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*

/** Shared iOS-style building blocks: line icons, press feedback, bottom sheets. */
object Ios {
    const val BLUE = 0xFF0A84FF.toInt()
    const val RED = 0xFFFF453A.toInt()
    const val SURFACE = 0xF21C1C1E.toInt()
    const val CELL = 0xFF2C2C2E.toInt()

    fun round(c: Context, color: Int, radius: Int, stroke: Int = 0x26FFFFFF) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = c.dp(radius).toFloat()
        setStroke(1, stroke)
    }

    @Suppress("ClickableViewAccessibility")
    fun press(v: View) {
        v.setOnTouchListener { view, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> view.animate().scaleX(.95f).scaleY(.95f).alpha(.7f).setDuration(80).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> Motion.spring(view)
            }
            false
        }
    }

    fun icon(c: Context, name: String, color: Int = BLUE, action: (() -> Unit)? = null) = ImageView(c).apply {
        setImageDrawable(Icon(name, color))
        setPadding(c.dp(9), c.dp(9), c.dp(9), c.dp(9))
        if (action != null) { setOnClickListener { action() }; press(this) }
    }

    class Icon(private val name: String, private val color: Int) : Drawable() {
        override fun draw(canvas: Canvas) {
            val s = minOf(bounds.width(), bounds.height()) / 24f
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = this@Icon.color; style = Paint.Style.STROKE; strokeWidth = 2f
                strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
            }
            canvas.save()
            canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())
            canvas.scale(s, s)
            fun line(vararg v: Float) {
                val path = Path().apply { moveTo(v[0], v[1]); for (i in 2 until v.size step 2) lineTo(v[i], v[i + 1]) }
                canvas.drawPath(path, p)
            }
            when (name) {
                "back" -> line(15f, 4f, 7f, 12f, 15f, 20f)
                "forward" -> line(9f, 4f, 17f, 12f, 9f, 20f)
                "reload" -> { canvas.drawArc(4f, 4f, 20f, 20f, -40f, 290f, false, p); line(18f, 2f, 18f, 7f, 13f, 7f) }
                "home" -> { line(3f, 11f, 12f, 3f, 21f, 11f); line(6f, 10f, 6f, 20f, 18f, 20f, 18f, 10f) }
                "star" -> line(12f, 3f, 14.6f, 9f, 21f, 9.5f, 16f, 14f, 17.5f, 20.5f, 12f, 17f, 6.5f, 20.5f, 8f, 14f, 3f, 9.5f, 9.4f, 9f, 12f, 3f)
                "tabs" -> { canvas.drawRoundRect(3f, 8f, 16f, 21f, 3f, 3f, p); line(8f, 4f, 20f, 4f, 20f, 16f) }
                "more" -> { p.style = Paint.Style.FILL; listOf(5f, 12f, 19f).forEach { canvas.drawCircle(it, 12f, 1.8f, p) } }
                "download" -> { line(12f, 3f, 12f, 15f); line(7f, 10f, 12f, 15f, 17f, 10f); line(4f, 20f, 20f, 20f) }
                "rotate" -> { canvas.drawRoundRect(7f, 7f, 17f, 21f, 2f, 2f, p); canvas.drawArc(3f, 1f, 21f, 17f, 205f, 130f, false, p) }
                "close" -> { line(6f, 6f, 18f, 18f); line(18f, 6f, 6f, 18f) }
                "plus" -> { line(12f, 5f, 12f, 19f); line(5f, 12f, 19f, 12f) }
                "play" -> { p.style = Paint.Style.FILL_AND_STROKE; line(8f, 5f, 19f, 12f, 8f, 19f, 8f, 5f) }
                "globe" -> { canvas.drawCircle(12f, 12f, 9f, p); canvas.drawOval(8f, 3f, 16f, 21f, p); line(3f, 12f, 21f, 12f) }
                "gear" -> { canvas.drawCircle(12f, 12f, 3f, p); canvas.drawCircle(12f, 12f, 7f, p)
                    for (i in 0..7) { canvas.save(); canvas.rotate(i * 45f, 12f, 12f); line(12f, 2.5f, 12f, 5f); canvas.restore() } }
            }
            canvas.restore()
        }
        override fun setAlpha(alpha: Int) {}
        override fun setColorFilter(filter: ColorFilter?) {}
        @Deprecated("Deprecated in Java")
        override fun getOpacity() = PixelFormat.TRANSLUCENT
    }

    /** Rounded app tile used on the vault home screen. */
    fun appTile(c: Context, label: String, glyph: String, from: Int, to: Int, action: () -> Unit) = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        val image = icon(c, glyph, Color.WHITE).apply {
            setPadding(c.dp(14), c.dp(14), c.dp(14), c.dp(14))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(from, to)).apply {
                cornerRadius = c.dp(16).toFloat(); setStroke(c.dp(1), 0x55FFFFFF)
            }
        }
        addView(image, LinearLayout.LayoutParams(c.dp(62), c.dp(62)))
        addView(GlassUi.text(c, label, 12f).apply { gravity = Gravity.CENTER; setPadding(0, c.dp(6), 0, 0) })
        setOnClickListener { action() }
        press(this)
    }

    class Item(val label: String, val destructive: Boolean = false, val action: () -> Unit)

    /** iOS action sheet. */
    fun sheet(a: Activity, title: String, items: List<Item>) {
        val dialog = Dialog(a)
        val list = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        list.addView(GlassUi.text(a, title, 13f, GlassUi.MUTED).apply {
            gravity = Gravity.CENTER; setPadding(a.dp(16), a.dp(14), a.dp(16), a.dp(10))
        })
        items.forEach { item ->
            list.addView(View(a).apply { setBackgroundColor(0x22FFFFFF) }, LinearLayout.LayoutParams(-1, 1))
            list.addView(GlassUi.text(a, item.label, 17f, if (item.destructive) RED else BLUE).apply {
                gravity = Gravity.CENTER; maxLines = 2; setPadding(a.dp(16), a.dp(15), a.dp(16), a.dp(15))
                setOnClickListener { dialog.dismiss(); item.action() }
                press(this)
            })
        }
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(ScrollView(a).apply { background = round(a, SURFACE, 22); addView(list) })
        dialog.window?.apply {
            addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            setBackgroundDrawable(ColorDrawable(0))
            setGravity(Gravity.BOTTOM)
            setLayout(a.resources.displayMetrics.widthPixels - a.dp(16), -2)
            attributes = attributes.apply { y = a.dp(12) }
        }
        Motion.blurBehind(dialog)
        dialog.show()
        Motion.rise(dialog.window!!.decorView, 0, 160f)
    }
}
