package com.shefo511.iosweather.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import android.view.animation.LinearInterpolator
import android.graphics.drawable.GradientDrawable
import android.widget.LinearLayout
import android.widget.TextView

object GlassUi {
    const val BG = 0xFF10233E.toInt()
    const val TEXT = 0xFFF7FAFF.toInt()
    const val MUTED = 0xFFB9C9DF.toInt()

    fun page(c: Context) = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(c, 22), dp(c, 20), dp(c, 22), dp(c, 26))
        setBackgroundColor(BG)
    }
    fun text(c: Context, value: String, size: Float, color: Int = TEXT, bold: Boolean = false) =
        TextView(c).apply { text = value; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, 1) }
    fun glassText(c: Context, value: String, size: Float, color: Int = TEXT, bold: Boolean = false) =
        text(c, value, size, color, bold)
    fun glassCard(c: Context, radius: Int = 24) = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(c, 18), dp(c, 15), dp(c, 18), dp(c, 15))
        background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0x66FFFFFF, 0x26D9E9FF, 0x38172D4C)).apply {
            cornerRadius = dp(c, radius).toFloat()
            setStroke(dp(c, 1), 0x70FFFFFF)
        }
        elevation = dp(c, 5).toFloat()
    }
    fun card(c: Context, radius: Int = 24) = glassCard(c, radius)
    fun keyBackground(c: Context) = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(0x48FFFFFF, 0x20FFFFFF)).apply {
        cornerRadius = dp(c, 28).toFloat()
        setStroke(dp(c, 1), 0x55FFFFFF)
    }
    fun button(c: Context, label: String, action: () -> Unit) = android.widget.Button(c).apply {
        text = label; isAllCaps = false; setTextColor(TEXT)
        background = GradientDrawable().apply { setColor(0xFF29364D.toInt()); cornerRadius = dp(c, 18).toFloat() }
        setOnClickListener { action() }
    }
    fun dp(c: Context, n: Int) = (n * c.resources.displayMetrics.density).toInt()
    fun add(parent: LinearLayout, child: View, bottom: Int = 10) {
        parent.addView(child, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(parent.context, bottom.coerceAtLeast(0)) })
    }
}

class AnimatedWeatherView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f
    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 12000L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { phase = it.animatedValue as Float; invalidate() }
    }
    init { setLayerType(LAYER_TYPE_HARDWARE, null); animator.start() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        paint.shader = LinearGradient(0f, 0f, w, h, intArrayOf(0xFF10223E.toInt(), 0xFF355B80.toInt(), 0xFF172D4B.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint); paint.shader = null
        val sunX = w * .79f; val sunY = h * .18f; val sunR = w * .105f
        paint.shader = RadialGradient(sunX, sunY, sunR * 2.5f, intArrayOf(0x55FFE4A5, 0x00FFE4A5), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(sunX, sunY, sunR * 2.5f, paint); paint.shader = null
        paint.color = 0xFFFFD994.toInt()
        canvas.drawCircle(sunX, sunY, sunR, paint)
        paint.color = 0x66FFF0C9
        paint.strokeWidth = dp(2).toFloat()
        for (i in 0..7) {
            val a = Math.PI * i / 4.0
            val x1 = sunX + kotlin.math.cos(a).toFloat() * sunR * 1.25f
            val y1 = sunY + kotlin.math.sin(a).toFloat() * sunR * 1.25f
            val x2 = sunX + kotlin.math.cos(a).toFloat() * sunR * 1.48f
            val y2 = sunY + kotlin.math.sin(a).toFloat() * sunR * 1.48f
            canvas.drawLine(x1, y1, x2, y2, paint)
        }
        drawCloud(canvas, w * .24f + phase * w * .08f, h * .22f, w * .24f, 0xEAF2FAFF.toInt())
        drawCloud(canvas, w * .67f - phase * w * .06f, h * .36f, w * .31f, 0xDDE7F3FF.toInt())
        paint.color = 0x99D6E8FA.toInt(); paint.strokeWidth = dp(1.5f)
        for (i in 0..18) {
            val x = ((i * 53f + phase * w * 1.4f) % (w + 30f)) - 15f
            val y = (h * .43f + ((i * 37f) % (h * .34f)) + phase * h * .18f) % h
            canvas.drawLine(x, y, x - dp(5f), y + dp(11f), paint)
        }
        paint.color = 0x183C5572
        canvas.drawRect(0f, h * .55f, w, h, paint)
    }

    private fun drawCloud(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int) {
        paint.color = color
        paint.setShadowLayer(dp(10f), 0f, dp(5f), 0x44334D6B)
        val p = Path().apply {
            moveTo(cx - size * .48f, cy + size * .16f)
            cubicTo(cx - size * .62f, cy - size * .02f, cx - size * .42f, cy - size * .28f, cx - size * .19f, cy - size * .20f)
            cubicTo(cx - size * .08f, cy - size * .55f, cx + size * .39f, cy - size * .48f, cx + size * .42f, cy - size * .12f)
            cubicTo(cx + size * .72f, cy - size * .15f, cx + size * .73f, cy + size * .22f, cx + size * .47f, cy + size * .25f)
            close()
        }
        canvas.drawPath(p, paint)
        paint.clearShadowLayer()
    }
    private fun dp(v: Float) = v * resources.displayMetrics.density
    override fun onDetachedFromWindow() { animator.cancel(); super.onDetachedFromWindow() }
}
