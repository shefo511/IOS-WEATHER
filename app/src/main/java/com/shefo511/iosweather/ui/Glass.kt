package com.shefo511.iosweather.ui

import android.app.Activity
import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File

/** Original iOS-style wallpapers plus the user's own photo. */
object Walls {
    val presets = listOf(
        "Aurora" to intArrayOf(0xFF0B1E4A.toInt(), 0xFF2A6FDB.toInt(), 0xFF7BE0D6.toInt()),
        "Sunset" to intArrayOf(0xFF2B1055.toInt(), 0xFFD6457A.toInt(), 0xFFFFB45C.toInt()),
        "Ocean" to intArrayOf(0xFF031B34.toInt(), 0xFF0A6C8F.toInt(), 0xFF5CD6C0.toInt()),
        "Violet" to intArrayOf(0xFF120A2E.toInt(), 0xFF5B34C9.toInt(), 0xFFE58BE0.toInt()),
        "Ember" to intArrayOf(0xFF1A0705.toInt(), 0xFFB83218.toInt(), 0xFFFFA23A.toInt()),
        "Graphite" to intArrayOf(0xFF07090D.toInt(), 0xFF2B313D.toInt(), 0xFF7A879C.toInt()))
    private var cache: Pair<Bitmap, Bitmap>? = null

    fun file(c: Context) = File(c.filesDir, "wallpaper.jpg")
    private fun prefs(c: Context) = c.getSharedPreferences("appearance", Context.MODE_PRIVATE)

    fun render(colors: IntArray, w: Int, h: Int): Bitmap {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(b)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, w * .4f, h.toFloat(), colors[0], colors[1], Shader.TileMode.CLAMP)
        canvas.drawPaint(p)
        fun glow(x: Float, y: Float, r: Float, color: Int) {
            p.shader = RadialGradient(x * w, y * h, r * w, color, color and 0x00FFFFFF, Shader.TileMode.CLAMP)
            canvas.drawCircle(x * w, y * h, r * w, p)
        }
        glow(.95f, .25f, .9f, colors[2])
        glow(.05f, .62f, .8f, colors[1])
        glow(.7f, .95f, .9f, colors[2])
        return b
    }

    /** Sharp wallpaper and its frosted copy. */
    fun current(c: Context): Pair<Bitmap, Bitmap> = cache ?: run {
        val custom = if (file(c).exists()) BitmapFactory.decodeFile(file(c).path) else null
        val name = prefs(c).getString("wallpaper_preset", null)
        val sharp = custom ?: render((presets.firstOrNull { it.first == name } ?: presets[0]).second, 540, 1170)
        val soft = blur(Bitmap.createScaledBitmap(sharp, 108, 234, true), 7)
        (sharp to soft).also { cache = it }
    }

    private fun blur(source: Bitmap, radius: Int): Bitmap {
        val w = source.width
        val h = source.height
        var input = IntArray(w * h).also { source.getPixels(it, 0, w, 0, 0, w, h) }
        var output = IntArray(w * h)
        repeat(6) { pass ->
            val across = pass % 2 == 0
            for (y in 0 until h) for (x in 0 until w) {
                var r = 0; var g = 0; var b = 0
                for (k in -radius..radius) {
                    val p = if (across) input[y * w + (x + k).coerceIn(0, w - 1)] else input[(y + k).coerceIn(0, h - 1) * w + x]
                    r += p shr 16 and 255; g += p shr 8 and 255; b += p and 255
                }
                val n = radius * 2 + 1
                output[y * w + x] = Color.rgb(r / n, g / n, b / n)
            }
            input = output.also { output = input }
        }
        return Bitmap.createBitmap(input, w, h, Bitmap.Config.ARGB_8888)
    }

    /** Theme for screens outside the vault: the chosen preset, never the user's own photo. */
    fun publicWall(c: Context) = render(
        (presets.firstOrNull { it.first == prefs(c).getString("wallpaper_preset", null) } ?: presets[0]).second, 540, 1170)

    fun select(c: Context, name: String) {
        file(c).delete()
        prefs(c).edit().putString("wallpaper_preset", name).apply()
        cache = null
    }

    fun import(c: Context, uri: Uri) {
        val source = ImageDecoder.createSource(c.contentResolver, uri)
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val longest = maxOf(info.size.width, info.size.height)
            decoder.setTargetSampleSize(maxOf(1, longest / 2000))
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
        file(c).outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        cache = null
    }
}

/** Frosted glass: blurred wallpaper behind the view, tint and a light rim. */
class GlassDrawable(private val view: View, private val radius: Float) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    override fun draw(canvas: Canvas) {
        val box = RectF(bounds)
        val soft = Walls.current(view.context).second
        val at = IntArray(2).also { view.getLocationInWindow(it) }
        val screen = view.rootView
        val scale = maxOf(screen.width / soft.width.toFloat(), screen.height / soft.height.toFloat())
        val shader = BitmapShader(soft, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        shader.setLocalMatrix(Matrix().apply {
            setScale(scale, scale)
            postTranslate((screen.width - soft.width * scale) / 2 - at[0], (screen.height - soft.height * scale) / 2 - at[1])
        })
        paint.style = Paint.Style.FILL
        paint.shader = shader
        canvas.drawRoundRect(box, radius, radius, paint)
        paint.shader = LinearGradient(0f, 0f, 0f, box.height(), 0x4DFFFFFF, 0x1AFFFFFF, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(box, radius, radius, paint)
        box.inset(1.5f, 1.5f)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f
        paint.shader = LinearGradient(0f, 0f, box.width(), box.height(),
            intArrayOf(0xCCFFFFFF.toInt(), 0x22FFFFFF, 0x77FFFFFF), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(box, radius, radius, paint)
    }
    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(filter: ColorFilter?) {}
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/** Vault re-locks whenever the app leaves the screen, and starts locked after process death. */
object VaultLock {
    var locked = true
    var started = 0
    /** Set before opening a system screen we expect to return from. */
    var external = false
}

/** Base for every vault screen: wallpaper, safe insets, screenshot protection. */
open class GlassActivity : AppCompatActivity() {
    private lateinit var wall: ImageView

    override fun onStart() {
        super.onStart()
        VaultLock.started++
        VaultLock.external = false
        if (VaultLock.locked) {
            startActivity(android.content.Intent(this, WeatherActivity::class.java)
                .addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP))
            finish()
        }
    }

    override fun onStop() {
        super.onStop()
        VaultLock.started--
        if (VaultLock.started == 0 && !isChangingConfigurations && !VaultLock.external) VaultLock.locked = true
    }

    fun screen(): LinearLayout {
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        val root = FrameLayout(this)
        wall = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
        root.addView(wall, FrameLayout.LayoutParams(-1, -1))
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(20))
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(column) }
        scroll.viewTreeObserver.addOnScrollChangedListener { redraw(column) }
        root.addView(scroll, FrameLayout.LayoutParams(-1, -1))
        insets(scroll)
        setContentView(root)
        column.post { Motion.stagger(column) }
        return column
    }

    override fun onResume() {
        super.onResume()
        if (::wall.isInitialized) {
            wall.setImageBitmap(Walls.current(this).first)
            redraw(window.decorView)
        }
    }

    private fun redraw(v: View) {
        v.invalidate()
        if (v is ViewGroup) for (i in 0 until v.childCount) redraw(v.getChildAt(i))
    }
}

fun Context.dp(n: Int) = GlassUi.dp(this, n)

fun Activity.askNotifications() {
    if (android.os.Build.VERSION.SDK_INT >= 33 &&
        checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
        VaultLock.external = true
        requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 2)
    }
}

fun insets(view: View) = ViewCompat.setOnApplyWindowInsetsListener(view) { v, i ->
    val bars = i.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
    v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
    i
}

fun Activity.glassGroup(radius: Int = 26) = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    background = GlassDrawable(this, dp(radius).toFloat())
    setPadding(dp(18), dp(6), dp(18), dp(6))
}

fun Activity.row(label: String, action: () -> Unit) = GlassUi.text(this, label + "    ›", 17f).apply {
    setPadding(0, dp(15), 0, dp(15))
    setOnClickListener { action() }
    Ios.press(this)
}
