package com.shefo511.iosweather.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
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
import com.shefo511.iosweather.browser.Address
import com.shefo511.iosweather.browser.VaultStore
import org.json.JSONObject

class BrowserActivity : GlassActivity() {
    private class Tab(var url: String, var title: String, var web: WebView? = null)

    private val tabs = mutableListOf<Tab>()
    private var current = 0
    private var ready = false
    private lateinit var address: EditText
    private lateinit var holder: FrameLayout
    private lateinit var progress: ProgressBar
    private lateinit var tabButton: TextView
    private val prefs by lazy { getSharedPreferences("browser", MODE_PRIVATE) }
    private val tab get() = tabs[current]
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
            setBackgroundColor(GlassUi.BG)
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
        root.addView(address, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(10), dp(8), dp(10), dp(6)) })
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        root.addView(progress, LinearLayout.LayoutParams(-1, dp(3)))
        holder = FrameLayout(this)
        root.addView(holder, LinearLayout.LayoutParams(-1, 0, 1f))
        val bar = LinearLayout(this)
        fun key(label: String, action: () -> Unit) = GlassUi.text(this, label, 22f).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(10))
            setOnClickListener { action() }
            bar.addView(this, LinearLayout.LayoutParams(0, -2, 1f))
        }
        key("‹") { tab.web?.let { if (it.canGoBack()) it.goBack() } }
        key("›") { tab.web?.let { if (it.canGoForward()) it.goForward() } }
        key("↻") { tab.web?.reload() }
        key("☆") { addBookmark() }
        tabButton = key("1") { showTabs() }
        key("⋯") { menu() }
        root.addView(bar)
        insets(root)
        setContentView(root)
        androidx.core.view.ViewCompat.requestApplyInsets(root)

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
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) =
                request.url.scheme != "http" && request.url.scheme != "https"
            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                t.url = url
                if (tabs.getOrNull(current) === t) showAddress()
            }
            override fun onPageFinished(view: WebView, url: String) {
                t.url = url
                t.title = view.title.orEmpty()
                record(url, t.title)
            }
        }
        webChromeClient = object : WebChromeClient() {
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
        // Keep at most three live pages; others reload from their URL.
        tabs.filter { it.web != null && it !== tab }.dropLast(2).forEach { it.web?.destroy(); it.web = null }
        tabButton.text = "▢ ${tabs.size}"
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

    private fun dialog(title: String) = AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle(title)

    private fun choose(title: String, labels: List<String>, pick: (Int) -> Unit) {
        dialog(title).setItems(labels.toTypedArray()) { _, i -> pick(i) }.show()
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

    private fun showTabs() {
        val labels = tabs.map { it.title.ifEmpty { it.url.ifEmpty { "New Tab" } } }
        dialog("Tabs").setItems(labels.toTypedArray()) { _, i -> show(i) }
            .setPositiveButton("New tab") { _, _ -> newTab() }
            .setNeutralButton("Close current") { _, _ -> closeTab(current) }
            .setNegativeButton("Close all") { _, _ ->
                tabs.forEach { it.web?.destroy() }
                tabs.clear()
                newTab()
            }.show()
    }

    private fun menu() {
        choose("Menu", listOf("Home", "Bookmarks", "History", "Search history", "Search engine", "Copy link", "Share link")) {
            when (it) {
                0 -> { tab.url = ""; tab.title = ""; tab.web?.destroy(); tab.web = null; show(current) }
                1 -> saved("Bookmarks", "bookmarks.dat")
                2 -> saved("History", "history.dat")
                3 -> saved("Search history", "searches.dat")
                4 -> choose("Search engine", Address.engines.keys.toList()) { i ->
                    prefs.edit().putString("engine", Address.engines.keys.elementAt(i)).apply()
                }
                5 -> (getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager)
                    .setPrimaryClip(android.content.ClipData.newPlainText("link", tab.url))
                6 -> {
                    VaultLock.external = true
                    startActivity(Intent.createChooser(
                        Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, tab.url), null))
                }
            }
        }
    }

    /** Bookmarks, history and searches: tap to open, long-press to delete. */
    private fun saved(title: String, file: String, filter: String = "") {
        val all = VaultStore.list(file)
        val items = all.filter { it.toString().contains(filter, true) }
        val labels = items.map { it.optString("title").ifEmpty { it.optString("q").ifEmpty { it.optString("url") } } }
        val box = dialog(title).setItems(labels.toTypedArray()) { _, i ->
            go(items[i].optString("q").ifEmpty { items[i].optString("url") })
        }.setPositiveButton("Close", null)
            .setNeutralButton("Search") { _, _ ->
                val input = EditText(this)
                dialog(title).setView(input)
                    .setPositiveButton("OK") { _, _ -> saved(title, file, input.text.toString()) }.show()
            }
            .setNegativeButton("Clear all") { _, _ ->
                dialog("Clear $title?").setPositiveButton("Clear") { _, _ -> VaultStore.save(file, emptyList()) }
                    .setNegativeButton("Cancel", null).show()
            }.create()
        box.show()
        box.listView.setOnItemLongClickListener { _, _, i, _ ->
            all.remove(items[i])
            VaultStore.save(file, all)
            box.dismiss()
            saved(title, file, filter)
            true
        }
    }

    override fun onPause() {
        super.onPause()
        if (!ready) return
        VaultStore.save("tabs.dat", tabs.map { JSONObject().put("url", it.url).put("title", it.title) })
        prefs.edit().putInt("current", current).apply()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val web = if (ready) tab.web else null
        @Suppress("DEPRECATION")
        if (web?.canGoBack() == true) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        tabs.forEach { it.web?.destroy() }
        super.onDestroy()
    }
}
