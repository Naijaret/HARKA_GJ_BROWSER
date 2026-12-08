package com.harka.gj

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var addressBar: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var pageTitle: TextView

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
            textSize = 20f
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
            setPadding(10, 4, 10, 4)
            addView(addressBar, LinearLayout.LayoutParams(0, 52, 1f))
            addView(makeButton("GO") { loadAddress() })
        }

        progressBar = ProgressBar(this, null,
            android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            visibility = View.GONE
        }

        pageTitle = TextView(this).apply {
            text = "Ready"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(12, 5, 12, 5)
        }

        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(makeButton("BACK") {
                if (webView.canGoBack()) webView.goBack()
            })
            addView(makeButton("NEXT") {
                if (webView.canGoForward()) webView.goForward()
            })
            addView(makeButton("RELOAD") { webView.reload() })
            addView(makeButton("HOME") {
                webView.loadUrl("https://www.google.com")
            })
        }

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    addressBar.setText(url)
                    pageTitle.text = view.title ?: url
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    progressBar.progress = newProgress
                    progressBar.visibility =
                        if (newProgress < 100) View.VISIBLE else View.GONE
                }

                override fun onReceivedTitle(view: WebView, title: String) {
                    pageTitle.text = title
                }
            }
        }

        addressBar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadAddress()
                true
            } else false
        }

        root.addView(header)
        root.addView(addressRow)
        root.addView(progressBar)
        root.addView(pageTitle)
        root.addView(navigation)
        root.addView(webView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)

        webView.loadUrl("https://www.google.com")
    }

    private fun makeButton(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 11f
            setOnClickListener { action() }
        }
    }

    private fun loadAddress() {
        var input = addressBar.text.toString().trim()
        if (input.isEmpty()) return

        val url = when {
            input.startsWith("https://") || input.startsWith("http://") -> input
            input.contains(" ") -> "https://www.google.com/search?q=" +
                java.net.URLEncoder.encode(input, "UTF-8")
            input.contains(".") -> "https://$input"
            else -> "https://www.google.com/search?q=" +
                java.net.URLEncoder.encode(input, "UTF-8")
        }

        webView.loadUrl(url)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
