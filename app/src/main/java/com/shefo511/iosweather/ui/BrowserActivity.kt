package com.shefo511.iosweather.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import kotlin.concurrent.thread
import java.net.URL
import com.shefo511.iosweather.download.Downloads
import android.view.WindowManager
import android.view.ViewGroup
import android.graphics.Canvas
import android.graphics.BitmapFactory
import android.content.res.Configuration
import android.content.pm.ActivityInfo
import com.shefo511.iosweather.browser.Address
import com.shefo511.iosweather.browser.VaultStore
import org.json.JSONObject

class BrowserActivity : GlassActivity() {
    private class Tab(var url: String, var title: String, var web: WebView? = null) {
        val media: MutableSet<String> = java.util.Collections.synchronizedSet(LinkedHashSet<String>())
        var shot: Bitmap? = null
    }

    private val tabs = mutableListOf<Tab>()
    private var current = 0
    private var ready = false
    private lateinit var address: EditText
    private lateinit var holder: FrameLayout
    private lateinit var progress: ProgressBar
    private lateinit var content: LinearLayout
    private lateinit var tabButton: TextView
    private lateinit var home: ScrollView
    private var fullscreen: View? = null
    private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null
    private val prefs by lazy { getSharedPreferences("browser", MODE_PRIVATE) }
    private val tab get() = tabs[current]
    private val blocking get() = prefs.getBoolean("blocker", true)
    private val engine get() = prefs.getString("engine", "Google")!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
    }

    override fun onResume() {
        super.onResume()
        if (ready || isFinishing) return
        if (VaultStore.hasAccess(this)) build() else askAccess()
    }

    private fun askAccess() {
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(GlassUi.BG)
        }
        column.addView(GlassUi.button(this, "Allow storage access") {
            VaultLock.external = true
            if (Build.VERSION.SDK_INT >= 30) startActivity(Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:$packageName")))
            else requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
        })
        setContentView(column)
    }

    private fun build() {
        ready = true
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = android.graphics.drawable.BitmapDrawable(resources, Walls.current(context).second)
        }
        address = EditText(this).apply {
            hint = "Search or enter website"
            setSingleLine()
            textSize = 15f
            setTextColor(GlassUi.TEXT)
            setHintTextColor(GlassUi.MUTED)
            setSelectAllOnFocus(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_GO or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
            background = GlassUi.keyBackground(context)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            setOnEditorActionListener { _, _, _ -> go(text.toString()); true }
        }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        address.background = Ios.round(this, Ios.CELL, 14)
        top.addView(address, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(Ios.icon(this, "reload") { tab.web?.reload() }, LinearLayout.LayoutParams(dp(42), dp(42)))
        root.addView(top, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(10), dp(8), dp(6), dp(6)) })
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        root.addView(progress, LinearLayout.LayoutParams(-1, dp(3)))
        holder = FrameLayout(this)
        root.addView(holder, LinearLayout.LayoutParams(-1, 0, 1f))
        val bar = LinearLayout(this).apply { background = GlassDrawable(this, dp(26).toFloat()); gravity = Gravity.CENTER_VERTICAL }
        fun key(name: String, action: () -> Unit) = Ios.icon(this, name, Ios.BLUE, action).also {
            bar.addView(it, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        key("back") { tab.web?.let { if (it.canGoBack()) it.goBack() } }
        key("forward") { tab.web?.let { if (it.canGoForward()) it.goForward() } }
        key("home") { goHome() }
        key("download") { findVideos() }
        tabButton = GlassUi.text(this, "1", 14f, Ios.BLUE, true).apply {
            gravity = Gravity.CENTER
            background = Ios.round(context, 0, 6, Ios.BLUE)
            setOnClickListener { showTabs() }
        }
        bar.addView(FrameLayout(this).apply { addView(tabButton, FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER)) },
            LinearLayout.LayoutParams(0, dp(48), 1f))
        key("more") { menu() }
        root.addView(bar, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(10), dp(4), dp(10), dp(8)) })
        content = root
        home = ScrollView(this).apply { background = android.graphics.drawable.BitmapDrawable(resources, Walls.current(context).second) }
        insets(root)
        setContentView(root)
        androidx.core.view.ViewCompat.requestApplyInsets(root)
        askNotifications()

        VaultStore.list("tabs.dat").forEach { tabs.add(Tab(it.optString("url"), it.optString("title"))) }
        if (tabs.isEmpty()) tabs.add(Tab("", ""))
        show(prefs.getInt("current", 0).coerceIn(0, tabs.size - 1))
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createWeb(t: Tab) = WebView(this).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (request.url.scheme != "http" && request.url.scheme != "https") return true
                // Ad pages that take over the tab usually end in "connection refused".
                return blocking && ADS.containsMatchIn(request.url.host.orEmpty())
            }
            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (!request.isForMainFrame || tabs.getOrNull(current) !== t || isFinishing) return
                val failed = request.url.toString()
                Ios.sheet(this@BrowserActivity, "Cannot open ${request.url.host}: ${error.description}", listOf(
                    Ios.Item("Try again") { view.loadUrl(failed) },
                    Ios.Item("Go back") { if (view.canGoBack()) view.goBack() else goHome() }))
            }
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                val link = request.url.toString()
                if (blocking && !request.isForMainFrame && ADS.containsMatchIn(request.url.host.orEmpty()))
                    return WebResourceResponse("text/plain", "utf-8", java.io.ByteArrayInputStream(ByteArray(0)))
                if (MEDIA.containsMatchIn(link) && !ADS.containsMatchIn(request.url.host.orEmpty()) && t.media.size < 40)
                    t.media.add(link)
                return null
            }
            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                t.media.clear()
                t.url = url
                if (tabs.getOrNull(current) === t) showAddress()
            }
            override fun onPageFinished(view: WebView, url: String) {
                t.url = url
                t.title = view.title.orEmpty()
                record(url, t.title)
                preview(view, url)
            }
        }
        setDownloadListener { url, agent, disposition, mime, _ ->
            confirmDownload(url, URLUtil.guessFileName(url, disposition, mime), mime.orEmpty(), agent)
        }
        setOnLongClickListener {
            val hit = hitTestResult
            val link = hit.extra
            if (link == null || !link.startsWith("http")) false
            else {
                Ios.sheet(this@BrowserActivity, link, listOf(
                    Ios.Item("Open in new tab") { newTab(); go(link) },
                    Ios.Item("Download") { confirmDownload(link, URLUtil.guessFileName(link, null, null), mimeOf(link), settings.userAgentString) },
                    Ios.Item("Add shortcut") { keep("shortcuts.dat", link, link) }))
                true
            }
        }
        webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View, callback: CustomViewCallback) = enterFullscreen(view, callback)
            override fun onHideCustomView() = exitFullscreen()
            override fun onProgressChanged(view: WebView, value: Int) {
                if (tabs.getOrNull(current) !== t) return
                this@BrowserActivity.progress.progress = value
                this@BrowserActivity.progress.visibility = if (value < 100) View.VISIBLE else View.INVISIBLE
            }
        }
    }

    private fun show(index: Int) {
        current = index
        holder.removeAllViews()
        progress.visibility = View.INVISIBLE
        var web = tab.web
        if (web == null) {
            web = createWeb(tab)
            tab.web = web
            if (tab.url.isNotEmpty()) web.loadUrl(tab.url)
        }
        holder.addView(web)
        Motion.rise(web, 0, 18f)
        if (tab.url.isEmpty()) showHome()
        // Keep at most three live pages; others reload from their URL.
        tabs.filter { it.web != null && it !== tab }.dropLast(2).forEach { it.web?.destroy(); it.web = null }
        tabButton.text = "${tabs.size}"
        showAddress()
    }

    private fun showAddress() {
        address.setText(tab.url)
        address.clearFocus()
    }

    private fun go(input: String) {
        if (input.isBlank()) return
        val target = Address.resolve(input, engine)
        target.query?.let { q -> prepend("searches.dat", JSONObject().put("q", q)) }
        (getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager)
            .hideSoftInputFromWindow(address.windowToken, 0)
        address.clearFocus()
        keep("links.dat", target.url, target.query ?: input.trim())
        holder.removeView(home)
        tab.url = target.url
        tab.web?.loadUrl(target.url)
    }

    private fun prepend(file: String, item: JSONObject) {
        val items = VaultStore.list(file)
        items.add(0, item.put("time", System.currentTimeMillis()))
        VaultStore.save(file, items.take(2000))
    }

    private fun record(url: String, title: String) {
        if (!url.startsWith("http")) return
        if (VaultStore.list("history.dat").firstOrNull()?.optString("url") == url) return
        prepend("history.dat", JSONObject().put("url", url).put("title", title))
    }

    private fun addBookmark() {
        if (tab.url.isEmpty()) return
        val items = VaultStore.list("bookmarks.dat").filter { it.optString("url") != tab.url }
        VaultStore.save("bookmarks.dat", items + JSONObject().put("url", tab.url).put("title", tab.title))
        Toast.makeText(this, "Bookmarked", Toast.LENGTH_SHORT).show()
    }


    private fun newTab() {
        tabs.add(Tab("", ""))
        show(tabs.size - 1)
    }

    private fun closeTab(index: Int) {
        tabs.removeAt(index).web?.let { holder.removeView(it); it.destroy() }
        if (tabs.isEmpty()) tabs.add(Tab("", ""))
        show((if (index < current) current - 1 else current).coerceIn(0, tabs.size - 1))
    }

    private fun goHome() {
        tab.url = ""
        tab.title = ""
        tab.web?.destroy()
        tab.web = null
        show(current)
    }

    /** Appends once; an existing entry never moves. */
    private fun keep(file: String, url: String, title: String) {
        val items = VaultStore.list(file)
        if (items.any { it.optString("url") == url }) return
        VaultStore.save(file, items + JSONObject().put("url", url).put("title", title))
    }

    private fun showHome() {
        holder.removeView(home)
        home.removeAllViews()
        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(8), dp(16), dp(24)) }
        section(column, "Shortcuts", "shortcuts.dat")
        section(column, "Bookmarks", "bookmarks.dat")
        section(column, "Saved Links", "links.dat")
        if (column.childCount == 0) column.addView(GlassUi.text(this, "Search or enter a website above", 15f, GlassUi.MUTED))
        home.addView(column)
        holder.addView(home)
        column.post { Motion.stagger(column) }
    }

    private fun section(column: LinearLayout, title: String, file: String) {
        val items = VaultStore.list(file)
        if (items.isEmpty()) return
        GlassUi.add(column, GlassUi.text(this, title, 21f, GlassUi.TEXT, true).apply { setPadding(0, dp(14), 0, 0) }, 8)
        items.forEach { item ->
            val url = item.optString("url")
            val row = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
                background = Ios.round(context, Ios.SURFACE, 16)
                setPadding(dp(10), dp(9), dp(10), dp(9))
                setOnClickListener { go(url) }
                setOnLongClickListener {
                    Ios.sheet(this@BrowserActivity, url, listOf(
                        Ios.Item("Open in new tab") { newTab(); go(url) },
                        Ios.Item("Delete", true) {
                            VaultStore.save(file, VaultStore.list(file).filter { it.optString("url") != url })
                            showHome()
                        }))
                    true
                }
                Ios.press(this)
            }
            val image = VaultStore.thumb(url).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.path) }
            val picture = if (image == null) Ios.icon(this, "globe") else ImageView(this).apply {
                setImageBitmap(image)
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = Ios.round(context, Ios.CELL, 9)
                clipToOutline = true
            }
            row.addView(picture, LinearLayout.LayoutParams(dp(76), dp(50)))
            val text = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
            text.addView(GlassUi.text(this, item.optString("title").ifEmpty { url }, 15f).apply { maxLines = 1 })
            text.addView(GlassUi.text(this, Uri.parse(url).host.orEmpty(), 12f, GlassUi.MUTED).apply { maxLines = 1 })
            row.addView(text, LinearLayout.LayoutParams(0, -2, 1f))
            GlassUi.add(column, row, 8)
        }
    }

    /** Small picture for a link: the page's video poster or share image, else a snapshot. */
    private fun preview(view: WebView, url: String) {
        if (!url.startsWith("http")) return
        val script = "(function(){var v=document.querySelector('video[poster]');if(v)return v.poster;" +
            "var m=document.querySelector('meta[property=\\\"og:image\\\"]');return m?m.content:''})()"
        view.evaluateJavascript(script) { result ->
            val image = result.orEmpty().trim('"').replace("\\/", "/")
            if (image.startsWith("http")) thread {
                runCatching {
                    val conn = URL(image).openConnection()
                    conn.connectTimeout = 10000
                    conn.readTimeout = 10000
                    val bitmap = conn.getInputStream().use { BitmapFactory.decodeStream(it) }!!
                    saveThumb(url, bitmap)
                }
            } else if (view.width > 0 && view.height > 0 && view === tabs.getOrNull(current)?.web) {
                val shot = Bitmap.createBitmap(240, 160, Bitmap.Config.RGB_565)
                val canvas = Canvas(shot)
                canvas.scale(240f / view.width, 240f / view.width)
                canvas.translate(-view.scrollX.toFloat(), -view.scrollY.toFloat())
                view.draw(canvas)
                saveThumb(url, shot)
            }
        }
    }

    private fun saveThumb(url: String, bitmap: Bitmap) {
        val height = maxOf(1, 240 * bitmap.height / bitmap.width)
        val small = Bitmap.createScaledBitmap(bitmap, 240, height, true)
        VaultStore.thumb(url).outputStream().use { small.compress(Bitmap.CompressFormat.JPEG, 80, it) }
    }

    private fun mimeOf(url: String) = MimeTypeMap.getSingleton()
        .getMimeTypeFromExtension(MimeTypeMap.getFileExtensionFromUrl(url).lowercase()).orEmpty()

    private fun confirmDownload(url: String, name: String, mime: String, agent: String) {
        if (!url.startsWith("http")) {
            Toast.makeText(this, "This link cannot be downloaded", Toast.LENGTH_SHORT).show()
            return
        }
        val type = mime.takeIf { it.isNotEmpty() && it != "application/octet-stream" } ?: mimeOf(url)
        Ios.sheet(this, name, listOf(Ios.Item("Download") {
            Downloads.add(applicationContext, url, name, type, agent, tab.url)
            Toast.makeText(this, "Added to Downloads", Toast.LENGTH_SHORT).show()
        }))
    }

    /** Media the page loaded or declares. Protected streams are refused by the picker. */
    private fun findVideos() {
        val web = tab.web ?: return
        val current = tab
        val script = "Array.from(document.querySelectorAll('video,video source,audio,a[href]'))" +
            ".map(function(v){return v.currentSrc||v.src||v.href||''}).filter(function(u){return /^https?:/.test(u)}).join(' ')"
        web.evaluateJavascript(script) { result ->
            val declared = result.orEmpty().trim('"').replace("\\/", "/").split(' ').filter { MEDIA.containsMatchIn(it) }
            val links = (declared + synchronized(current.media) { current.media.toList() }).distinct()
                .filter { it.startsWith("http") && !ADS.containsMatchIn(Uri.parse(it).host.orEmpty()) }
            val poster = VaultStore.thumb(current.url).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.path) }
            MediaPicker(this, web.settings.userAgentString, current.url, current.title, poster).show(links)
        }
    }

    private var panel: Panel? = null

    private fun snapshot(t: Tab) {
        val view = t.web ?: return
        if (view.width == 0 || view.height == 0 || t.url.isEmpty()) return
        val shot = Bitmap.createBitmap(300, 400, Bitmap.Config.RGB_565)
        val canvas = Canvas(shot)
        canvas.scale(300f / view.width, 300f / view.width)
        canvas.translate(-view.scrollX.toFloat(), -view.scrollY.toFloat())
        view.draw(canvas)
        t.shot = shot
    }

    private fun enterFullscreen(view: View, callback: WebChromeClient.CustomViewCallback) {
        exitFullscreen()
        val box = FrameLayout(this).apply { setBackgroundColor(0xFF000000.toInt()) }
        box.addView(view, FrameLayout.LayoutParams(-1, -1))
        box.addView(Ios.icon(this, "rotate", 0xFFFFFFFF.toInt()) {
            val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            requestedOrientation = if (landscape) ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            else ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }, FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP or Gravity.END).apply { setMargins(0, dp(28), dp(10), 0) })
        fullscreen = box
        fullscreenCallback = callback
        (window.decorView as ViewGroup).addView(box, ViewGroup.LayoutParams(-1, -1))
        content.visibility = View.INVISIBLE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun exitFullscreen() {
        val box = fullscreen ?: return
        fullscreen = null
        (window.decorView as ViewGroup).removeView(box)
        content.visibility = View.VISIBLE
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        fullscreenCallback?.onCustomViewHidden()
        fullscreenCallback = null
    }

    private fun showTabs() {
        snapshot(tab)
        val grid = Panel(this, "${tabs.size} Tabs", listOf(
            Ios.Item("Close all", true) {
                tabs.forEach { it.web?.let { w -> holder.removeView(w); w.destroy() } }
                tabs.clear()
                newTab()
            },
            Ios.Item("New tab") { newTab() }))
        panel = grid
        var row = LinearLayout(this)
        tabs.forEachIndexed { i, t ->
            if (i % 2 == 0) { row = LinearLayout(this); GlassUi.add(grid.body, row, 10) }
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = Ios.round(context, Ios.CELL, 16, if (i == current) Ios.BLUE else 0x26FFFFFF)
                setPadding(dp(6), dp(2), dp(6), dp(6))
                setOnClickListener { grid.dismiss(); show(i) }
            }
            val head = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
            head.addView(GlassUi.text(this, t.title.ifEmpty { t.url.ifEmpty { "New Tab" } }, 12f).apply { maxLines = 1 },
                LinearLayout.LayoutParams(0, -2, 1f))
            head.addView(Ios.icon(this, "close", GlassUi.MUTED) { grid.dismiss(); closeTab(i); showTabs() },
                LinearLayout.LayoutParams(dp(34), dp(34)))
            card.addView(head)
            val image = t.shot ?: VaultStore.thumb(t.url).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.path) }
            card.addView(ImageView(this).apply {
                if (image != null) setImageBitmap(image) else setImageDrawable(Ios.Icon("globe", GlassUi.MUTED))
                scaleType = if (image != null) ImageView.ScaleType.CENTER_CROP else ImageView.ScaleType.CENTER_INSIDE
            }, LinearLayout.LayoutParams(-1, dp(190)))
            row.addView(card, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(4), 0, dp(4), 0) })
        }
        if (tabs.size % 2 == 1) row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f).apply { setMargins(dp(4), 0, dp(4), 0) })
        grid.show()
    }

    private fun menu() {
        Ios.sheet(this, "Safari", listOf(
            Ios.Item("Add bookmark") { addBookmark() },
            Ios.Item("Add shortcut") { if (tab.url.isNotEmpty()) keep("shortcuts.dat", tab.url, tab.title) },
            Ios.Item("Downloads") { startActivity(Intent(this, DownloadsActivity::class.java)) },
            Ios.Item("History") { saved("History", "history.dat") },
            Ios.Item("Search history") { saved("Search history", "searches.dat") },
            Ios.Item("Search engine: $engine") {
                Ios.sheet(this, "Search engine", Address.engines.keys.map { name ->
                    Ios.Item(name) { prefs.edit().putString("engine", name).apply() }
                })
            },
            Ios.Item(if (blocking) "Ad blocker: On" else "Ad blocker: Off") {
                prefs.edit().putBoolean("blocker", !blocking).apply()
                tab.web?.reload()
            },
            Ios.Item("Copy link") {
                (getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager)
                    .setPrimaryClip(android.content.ClipData.newPlainText("link", tab.url))
            },
            Ios.Item("Share link") {
                VaultLock.external = true
                startActivity(Intent.createChooser(
                    Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, tab.url), null))
            }))
    }

    /** History and searches: tap to open, long-press to delete. */
    private fun saved(title: String, file: String) {
        val all = VaultStore.list(file)
        val page = Panel(this, title, listOf(Ios.Item("Clear all", true) {
            Ios.sheet(this, "Clear $title?", listOf(Ios.Item("Clear all", true) { VaultStore.save(file, emptyList()) }))
        }))
        panel = page
        if (all.isEmpty()) page.body.addView(GlassUi.text(this, "Nothing here yet", 15f, GlassUi.MUTED))
        all.take(300).forEach { item ->
            val label = item.optString("title").ifEmpty { item.optString("q").ifEmpty { item.optString("url") } }
            val line = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
                background = Ios.round(context, Ios.SURFACE, 14)
                setPadding(dp(14), dp(6), dp(4), dp(6))
                setOnClickListener { page.dismiss(); go(item.optString("q").ifEmpty { item.optString("url") }) }
            }
            line.addView(GlassUi.text(this, label, 15f).apply { maxLines = 2 }, LinearLayout.LayoutParams(0, -2, 1f))
            line.addView(Ios.icon(this, "close", GlassUi.MUTED) {
                all.remove(item)
                VaultStore.save(file, all)
                page.dismiss()
                saved(title, file)
            }, LinearLayout.LayoutParams(dp(38), dp(38)))
            GlassUi.add(page.body, line, 6)
        }
        page.show()
    }

    override fun onStop() {
        panel?.dismiss()
        panel = null
        super.onStop()
    }

    override fun onPause() {
        super.onPause()
        if (!ready) return
        VaultStore.save("tabs.dat", tabs.map { JSONObject().put("url", it.url).put("title", it.title) })
        prefs.edit().putInt("current", current).apply()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (fullscreen != null) { exitFullscreen(); return }
        val web = if (ready && tab.url.isNotEmpty()) tab.web else null
        @Suppress("DEPRECATION")
        if (web?.canGoBack() == true) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        tabs.forEach { it.web?.destroy() }
        super.onDestroy()
    }

    private companion object {
        val MEDIA = Regex("\\.(mp4|m4v|webm|mov|mkv|m3u8|mp3|m4a)(\\?|$)", RegexOption.IGNORE_CASE)
        val ADS = Regex("doubleclick|googlesyndication|googleadservices|popcash|propellerads|onclickads|onclkds|adsterra|hilltopads|clickadu|mgid\\.|taboola|outbrain|adservice|exoclick|adnxs|popads|trafficjunky|juicyads|(^|\\.)ads?\\.")
    }
}
