package com.rastacamp.ascension

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.SystemBarStyle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var billingBridge: PlayBillingBridge
    private lateinit var googleAuth: GoogleAuthBridge

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        // Modern edge-to-edge API (replaces the deprecated theme-level
        // android:statusBarColor/navigationBarColor Google Play flagged).
        // Same solid #0a0612 on both bars, so the visual result is unchanged.
        val barColor = Color.parseColor("#0a0612")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(barColor),
            navigationBarStyle = SystemBarStyle.dark(barColor),
        )
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        setContentView(webView)
        // Edge-to-edge lets content draw behind the system bars by default;
        // pad the WebView by the bar insets so the game's card layout isn't
        // obscured, matching the pre-edge-to-edge layout exactly.
        ViewCompat.setOnApplyWindowInsetsListener(webView) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        // Android 16 (targetSdk 36) no longer calls onBackPressed(): use the dispatcher,
        // or Back closes the whole app from any screen.
        onBackPressedDispatcher.addCallback(this) {
            if (webView.canGoBack()) webView.goBack() else finish()
        }

        billingBridge = PlayBillingBridge(this, webView)
        googleAuth = GoogleAuthBridge(this, webView)
        googleAuth.registerLauncher()
        billingBridge.start()

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest,
            ): Boolean = false
        }

        val s = webView.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.allowFileAccess = true
        s.allowContentAccess = true
        @Suppress("DEPRECATION")
        s.allowFileAccessFromFileURLs = true
        @Suppress("DEPRECATION")
        s.allowUniversalAccessFromFileURLs = true
        s.mediaPlaybackRequiresUserGesture = false
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            s.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        }

        webView.attachAscensionBridges(billingBridge, googleAuth)

        // Enables Play-only Pro IAP gate (see index.html ascension_play=1)
        webView.loadUrl("file:///android_asset/index.html?ascension_play=1")
    }
}
