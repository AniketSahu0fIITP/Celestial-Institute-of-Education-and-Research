package com.example.ui.common

import android.graphics.Color
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun FormulaRenderer(
    text: String,
    modifier: Modifier = Modifier,
    isDark: Boolean = true
) {
    // Elegant fallback string if WebView is loading or fails
    val formattedFallback = remember(text) {
        text.replace("\\(", "")
            .replace("\\)", "")
            .replace("\\[", "")
            .replace("\\]", "")
            .replace("\\text", "")
            .replace("\\sin", "sin")
            .replace("\\theta", "θ")
            .replace("\\pi", "π")
            .replace("\\varepsilon_0", "ε₀")
            .replace("\\frac", "")
            .replace("{", "")
            .replace("}", " ")
            .replace("\\nu_0", "v₀")
            .replace("\\Phi", "Φ")
            .replace("\\dot", "·")
            .replace("\\times", "×")
            .replace("^", "") // simplified superscript helper
    }

    Box(modifier = modifier.fillMaxWidth()) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    setBackgroundColor(Color.TRANSPARENT)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                        }
                    }
                }
            },
            update = { webView ->
                val themeClass = if (isDark) "dark-theme" else "light-theme"
                val bodyColor = if (isDark) "#F1F5F9" else "#1E293B" // Slate 100 vs Slate 800
                val accentColor = if (isDark) "#38BDF8" else "#0284C7" // light blue

                // Construct an elegant HTML wrap utilizing the KaTeX auto-renderer
                val html = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/KaTeX/0.16.8/katex.min.css">
                        <script defer src="https://cdnjs.cloudflare.com/ajax/libs/KaTeX/0.16.8/katex.min.js"></script>
                        <script defer src="https://cdnjs.cloudflare.com/ajax/libs/KaTeX/0.16.8/contrib/auto-render.min.js" 
                                onload="renderMathInElement(document.body, {
                                    delimiters: [
                                        {left: '$$$', right: '$$$', display: true},
                                        {left: '\\(', right: '\\)', display: false},
                                        {left: '\\[', right: '\\]', display: true}
                                    ]
                                });"></script>
                        <style>
                            body {
                                background-color: transparent !important;
                                color: $bodyColor !important;
                                font-family: 'Roboto', 'Helvetica Neue', sans-serif;
                                font-size: 15px;
                                line-height: 1.5;
                                margin: 0;
                                padding: 0px;
                                -webkit-user-select: none;
                            }
                            .katex {
                                font-size: 1.05em !important;
                                color: $accentColor !important;
                            }
                        </style>
                    </head>
                    <body>
                        $text
                    </body>
                    </html>
                """.trimIndent()
                
                webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
