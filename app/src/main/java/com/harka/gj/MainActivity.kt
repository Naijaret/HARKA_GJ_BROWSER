package com.harka.gj

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import android.app.AlertDialog
import java.net.URLEncoder

class MainActivity : Activity() {

    private data class BrowserTab(
        val webView: WebView,
        var title: String = "New Tab"
    )

    private val tabs = mutableListOf<BrowserTab>()
    private var activeIndex = 0

    private lateinit var addressBar: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var pageTitle: TextView
    private lateinit var tabCount: TextView
    private lateinit var webContainer: FrameLayout

    private val homeUrl = "https://www.google.com"

    private val activeWebView: WebView?
        get() = tabs.getOrNull(activeIndex)?.webView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(16, 24, 32)
        window.navigationBarColor = Color.rgb(16, 24, 32)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(16, 24, 32))
        }

        val header = TextView(this).apply {
            text = "HARKA GJ Browser"
            textSize = 21f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 14, 16, 14)
        }

        addressBar = EditText(this).apply {
            hint = "Search or enter website address"
            textSize = 15f
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(14, 10, 14, 10)
            setBackgroundColor(Color.WHITE)
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
        }

        val addressRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(8, 4, 8, 4)
            addView(addressBar, LinearLayout.LayoutParams(0, 52, 1f))
            addView(makeButton("GO") { loadAddress() })
        }

        val tabControls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(makeButton("+ TAB") { createTab(homeUrl) })
            addView(makeButton("TABS") { showTabs() })
            addView(makeButton("CLOSE") { closeCurrentTab() })
        }

        tabCount = TextView(this).apply {
            text = "Tabs: 0"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(12, 5, 12, 5)
        }

        progressBar = ProgressBar(
            this, null, android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            visibility = View.GONE
        }

        pageTitle = TextView(this).apply {
            text = "Ready"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(12, 5, 12, 5)
            maxLines = 1
        }

        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER

            addView(makeButton("BACK") {
                activeWebView?.let {
                    if (it.canGoBack()) it.goBack()
                }
            })

            addView(makeButton("NEXT") {
                activeWebView?.let {
                    if (it.canGoForward()) it.goForward()
                }
            })

            addView(makeButton("RELOAD") {
                activeWebView?.reload()
            })

            addView(makeButton("HOME") {
                activeWebView?.loadUrl(homeUrl)
            })
        }

        webContainer = FrameLayout(this)

        root.addView(header)
        root.addView(addressRow)
        root.addView(tabControls)
        root.addView(tabCount)
        root.addView(progressBar)
        root.addView(pageTitle)
        root.addView(navigation)

        root.addView(
            webContainer,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)

        addressBar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadAddress()
                true
            } else {
                false
            }
        }

        createTab(homeUrl)
    }

    private fun makeButton(
        label: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            textSize = 10f
            setOnClickListener { action() }
        }
    }

    private fun createTab(url: String = "about:blank") {
        val browser = WebView(this)

        browser.settings.javaScriptEnabled = true
        browser.settings.domStorageEnabled = true
        browser.settings.loadsImagesAutomatically = true
        browser.settings.javaScriptCanOpenWindowsAutomatically = false
        browser.settings.setSupportMultipleWindows(false)

        browser.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val index = tabs.indexOfFirst {
                    it.webView === view
                }

                if (index >= 0) {
                    tabs[index].title =
                        view.title?.takeIf { it.isNotBlank() } ?: url
                }

                if (view === activeWebView) {
                    addressBar.setText(url)
                    pageTitle.text = view.title ?: url
                    updateTabCount()
                }
            }
        }

        browser.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(
                view: WebView,
                newProgress: Int
            ) {
                if (view === activeWebView) {
                    progressBar.progress = newProgress
                    progressBar.visibility =
                        if (newProgress < 100) View.VISIBLE
                        else View.GONE
                }
            }

            override fun onReceivedTitle(
                view: WebView,
                title: String
            ) {
                val index = tabs.indexOfFirst {
                    it.webView === view
                }

                if (index >= 0) {
                    tabs[index].title = title
                }

                if (view === activeWebView) {
                    pageTitle.text = title
                }
            }
        }

        browser.setBackgroundColor(Color.WHITE)

        tabs.add(BrowserTab(browser))
        webContainer.addView(
            browser,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        switchTab(tabs.lastIndex)

        if (url != "about:blank") {
            browser.loadUrl(url)
        }

        updateTabCount()
    }

    private fun switchTab(index: Int) {
        if (index !in tabs.indices) return

        activeIndex = index

        tabs.forEachIndexed { i, tab ->
            tab.webView.visibility =
                if (i == activeIndex) View.VISIBLE else View.GONE
        }

        val current = tabs[activeIndex].webView

        addressBar.setText(
            if (current.url == "about:blank") ""
            else current.url ?: ""
        )

        pageTitle.text =
            current.title ?: "New Tab"

        progressBar.visibility = View.GONE

        updateTabCount()
    }

    private fun showTabs() {
        if (tabs.isEmpty()) return

        val labels = tabs.mapIndexed { index, tab ->
            val title = tab.title.take(35)
            "${index + 1}. $title"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Open Tabs (${tabs.size})")
            .setItems(labels) { _, which ->
                switchTab(which)
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun closeCurrentTab() {
        if (tabs.isEmpty()) return

        val removed = tabs.removeAt(activeIndex)

        webContainer.removeView(removed.webView)
        removed.webView.stopLoading()
        removed.webView.destroy()

        if (tabs.isEmpty()) {
            activeIndex = 0
            createTab(homeUrl)
            return
        }

        if (activeIndex >= tabs.size) {
            activeIndex = tabs.lastIndex
        }

        switchTab(activeIndex)
        updateTabCount()
    }

    private fun updateTabCount() {
        if (::tabCount.isInitialized) {
            tabCount.text = "Tabs: ${tabs.size}"
        }
    }

    private fun loadAddress() {
        val input = addressBar.text.toString().trim()
        if (input.isEmpty()) return

        val url = when {
            input.startsWith("https://") ||
                input.startsWith("http://") -> input

            input.contains(" ") ||
                !input.contains(".") ->
                "https://www.google.com/search?q=" +
                    URLEncoder.encode(input, "UTF-8")

            else -> "https://$input"
        }

        activeWebView?.loadUrl(url)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        val browser = activeWebView

        if (browser != null && browser.canGoBack()) {
            browser.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        tabs.forEach {
            it.webView.stopLoading()
            it.webView.destroy()
        }

        tabs.clear()
        super.onDestroy()
    }
}
