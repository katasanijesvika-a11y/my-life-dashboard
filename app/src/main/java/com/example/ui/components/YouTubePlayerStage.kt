package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.audio.YouTubePlayerCommand
import kotlinx.coroutines.flow.SharedFlow

/**
 * Persistent in-app YouTube IFrame Player stage.
 * Kept alive at the app root so music continues playing smoothly even when
 * the Music Studio sheet is minimized to the mini player bar.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeIFrameStage(
    commands: SharedFlow<YouTubePlayerCommand>,
    onStateChanged: (isPlaying: Boolean, ended: Boolean) -> Unit,
    onProgress: (positionMs: Int, durationMs: Int) -> Unit,
    onError: (errorCode: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isPlayerReady by remember { mutableStateOf(false) }
    var pendingVideoCommand by remember { mutableStateOf<YouTubePlayerCommand.LoadVideo?>(null) }

    val bridge = remember(onStateChanged, onProgress, onError) {
        object {
            @JavascriptInterface
            fun onReady() {
                mainHandler.post {
                    isPlayerReady = true
                    pendingVideoCommand?.let { cmd ->
                        webViewRef?.evaluateJavascript(
                            "window.loadYtVideo('${cmd.videoId}', ${cmd.autoPlay});",
                            null
                        )
                        pendingVideoCommand = null
                    }
                }
            }

            @JavascriptInterface
            fun onPlayerState(state: Int) {
                mainHandler.post {
                    when (state) {
                        1 -> onStateChanged(true, false)  // PLAYING
                        2 -> onStateChanged(false, false) // PAUSED
                        0 -> onStateChanged(false, true)  // ENDED
                    }
                }
            }

            @JavascriptInterface
            fun onPlayerProgress(posSec: Double, durSec: Double) {
                mainHandler.post {
                    onProgress((posSec * 1000).toInt(), (durSec * 1000).toInt())
                }
            }

            @JavascriptInterface
            fun onPlayerError(code: Int) {
                mainHandler.post { onError(code) }
            }
        }
    }

    LaunchedEffect(commands) {
        commands.collect { cmd ->
            val wv = webViewRef ?: return@collect
            when (cmd) {
                is YouTubePlayerCommand.LoadVideo -> {
                    if (isPlayerReady) {
                        wv.evaluateJavascript("window.loadYtVideo('${cmd.videoId}', ${cmd.autoPlay});", null)
                    } else {
                        pendingVideoCommand = cmd
                    }
                }
                YouTubePlayerCommand.Play -> {
                    if (isPlayerReady) wv.evaluateJavascript("window.playYt();", null)
                }
                YouTubePlayerCommand.Pause -> {
                    if (isPlayerReady) wv.evaluateJavascript("window.pauseYt();", null)
                }
                is YouTubePlayerCommand.SeekToSeconds -> {
                    if (isPlayerReady) wv.evaluateJavascript("window.seekYt(${cmd.seconds});", null)
                }
                YouTubePlayerCommand.Stop -> {
                    pendingVideoCommand = null
                    if (isPlayerReady) wv.evaluateJavascript("window.stopYt();", null)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                loadUrl("about:blank")
                destroy()
            }
            webViewRef = null
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(android.graphics.Color.BLACK)
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        cacheMode = WebSettings.LOAD_DEFAULT
                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    }
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val url = request?.url?.toString().orEmpty()
                            if (url.startsWith("http://") || url.startsWith("https://")) {
                                if (!url.contains("youtube.com/embed") && !url.contains("youtube.com/iframe_api")) {
                                    runCatching {
                                        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                    return true
                                }
                            }
                            return false
                        }
                    }
                    addJavascriptInterface(bridge, "AndroidYtBridge")
                    loadDataWithBaseURL(
                        "https://www.youtube.com",
                        buildYouTubePlayerHtml(),
                        "text/html",
                        "utf-8",
                        null
                    )
                    webViewRef = this
                }
            }
        )
    }
}

private fun buildYouTubePlayerHtml(): String = """
    <!DOCTYPE html>
    <html>
    <head>
      <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no"/>
      <style>
        html, body, #player {
          margin: 0; padding: 0; width: 100%; height: 100%;
          background: #08070D; overflow: hidden;
        }
      </style>
    </head>
    <body>
      <div id="player"></div>
      <script>
        var player = null;
        var progressTimer = null;

        var tag = document.createElement('script');
        tag.src = "https://www.youtube.com/iframe_api";
        var firstScriptTag = document.getElementsByTagName('script')[0];
        firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

        function onYouTubeIframeAPIReady() {
          player = new YT.Player('player', {
            width: '100%',
            height: '100%',
            playerVars: {
              'playsinline': 1,
              'autoplay': 0,
              'controls': 1,
              'rel': 0,
              'modestbranding': 1,
              'fs': 0,
              'origin': 'https://www.youtube.com'
            },
            events: {
              'onReady': function() {
                AndroidYtBridge.onReady();
                if (progressTimer) clearInterval(progressTimer);
                progressTimer = setInterval(function() {
                  if (player && player.getCurrentTime && player.getDuration) {
                    var state = player.getPlayerState ? player.getPlayerState() : -1;
                    if (state === 1) {
                      AndroidYtBridge.onPlayerProgress(player.getCurrentTime() || 0, player.getDuration() || 0);
                    }
                  }
                }, 700);
              },
              'onStateChange': function(event) {
                AndroidYtBridge.onPlayerState(event.data);
              },
              'onError': function(event) {
                AndroidYtBridge.onPlayerError(event.data);
              }
            }
          });
        }

        window.loadYtVideo = function(videoId, autoPlay) {
          if (!player) return;
          if (autoPlay) {
            player.loadVideoById(videoId);
          } else {
            player.cueVideoById(videoId);
          }
        };
        window.playYt = function() { if (player && player.playVideo) player.playVideo(); };
        window.pauseYt = function() { if (player && player.pauseVideo) player.pauseVideo(); };
        window.seekYt = function(sec) { if (player && player.seekTo) player.seekTo(sec, true); };
        window.stopYt = function() { if (player && player.stopVideo) player.stopVideo(); };
      </script>
    </body>
    </html>
""".trimIndent()
