package com.example.ui.components

import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.Track

/**
 * Finds the first YouTube result for the current song and opens its embedded player
 * directly in this in-app WebView. The search page is never presented as a user screen.
 */
@Composable
fun OnlineMusicVideoDialog(
    track: Track,
    onDismiss: () -> Unit
) {
    var pageProgress by remember(track.id) { mutableIntStateOf(0) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var videoStarted by remember(track.id) { mutableStateOf(false) }
    var loadError by remember(track.id) { mutableStateOf(false) }

    val query = "${track.title} ${track.artist} official music video".trim()
    val searchUrl = "https://m.youtube.com/results?search_query=${Uri.encode(query)}"

    BackHandler(enabled = webView?.canGoBack() == true) {
        if (videoStarted) onDismiss() else webView?.goBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            webView?.apply {
                stopLoading()
                webChromeClient = null
                webViewClient = WebViewClient()
                destroy()
            }
            webView = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black,
            shape = RoundedCornerShape(0.dp)
        ) {
            Column(Modifier.fillMaxSize().background(Color.Black)) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "NOW PLAYING VIDEO",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            track.title,
                            color = Color.White.copy(alpha = 0.68f),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close video", tint = Color.White)
                    }
                }

                if (pageProgress < 100 && !loadError) {
                    LinearProgressIndicator(
                        progress = { pageProgress.coerceIn(0, 100) / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.White
                    )
                }

                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            WebView(context).apply {
                                setBackgroundColor(android.graphics.Color.BLACK)
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.cacheMode = WebSettings.LOAD_DEFAULT
                                settings.javaScriptCanOpenWindowsAutomatically = true
                                settings.setSupportMultipleWindows(false)
                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        pageProgress = newProgress
                                    }
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        if (view == null || url == null || videoStarted) return
                                        if (url.contains("/embed/")) {
                                            videoStarted = true
                                            pageProgress = 100
                                            return
                                        }
                                        if (url.contains("youtube.com/results")) {
                                            // Read the first actual video result, then replace the
                                            // hidden search document with YouTube's embedded player.
                                            val script = """
                                                (function() {
                                                  var links = document.querySelectorAll('a[href*="/watch?v="],a[href*="watch?v="]');
                                                  for (var i = 0; i < links.length; i++) {
                                                    var href = links[i].href || links[i].getAttribute('href') || '';
                                                    var match = href.match(/[?&]v=([A-Za-z0-9_-]{11})/);
                                                    if (match) return match[1];
                                                  }
                                                  return '';
                                                })();
                                            """.trimIndent()
                                            view.evaluateJavascript(script) { raw ->
                                                val videoId = raw?.trim()?.removeSurrounding("\"")
                                                    ?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{11}")) }
                                                if (videoId != null && !videoStarted) {
                                                    videoStarted = true
                                                    view.loadUrl(
                                                        "https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0"
                                                    )
                                                } else if (videoId == null) {
                                                    loadError = true
                                                }
                                            }
                                        }
                                    }

                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: android.webkit.WebResourceRequest?
                                    ): Boolean {
                                        val target = request?.url ?: return false
                                        val id = Regex("[?&]v=([A-Za-z0-9_-]{11})")
                                            .find(target.toString())?.groupValues?.getOrNull(1)
                                        if (id != null && view != null) {
                                            videoStarted = true
                                            view.loadUrl("https://www.youtube.com/embed/$id?autoplay=1&playsinline=1&rel=0")
                                            return true
                                        }
                                        return target.host?.endsWith("youtube.com") != true &&
                                            target.host?.endsWith("youtube-nocookie.com") != true
                                    }
                                }
                                webView = this
                                loadUrl(searchUrl)
                            }
                        },
                        update = { view -> if (webView !== view) webView = view }
                    )

                    if (loadError) {
                        Text(
                            "இந்தப் பாடலுக்கான வீடியோ கிடைக்கவில்லை. பின்னர் முயற்சிக்கவும்.",
                            color = Color.White,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            }
        }
    }
}
