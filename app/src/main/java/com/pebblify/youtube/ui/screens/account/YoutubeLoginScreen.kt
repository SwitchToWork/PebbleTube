package com.pebblify.youtube.ui.screens.account

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.pebblify.youtube.ui.pebble.pebble

const val YOUTUBE_LOGIN_ROUTE = "youtube_login"

/** Google's own sign-in page, pointed back at YouTube rather than YouTube Music. */
private const val LOGIN_URL =
    "https://accounts.google.com/ServiceLogin" +
        "?ltmpl=popup&service=youtube&passive=true" +
        "&continue=https%3A%2F%2Fwww.youtube.com%2F"

private const val YOUTUBE_ORIGIN = "https://www.youtube.com"
private const val GOOGLE_ORIGIN = "https://www.google.com"

/**
 * Signs in to YouTube the way the web does: Google's real login page in a WebView, and the session
 * cookie it leaves behind.
 *
 * Nothing is typed into a form this app draws — 2FA and passkeys work because it is the real page.
 * When Google redirects back to youtube.com the cookie is read from the WebView's own jar and kept;
 * every request after that is signed with SAPISIDHASH, the scheme the web client uses.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YoutubeLoginScreen(
    onClose: () -> Unit,
    viewModel: YoutubeLoginViewModel = hiltViewModel(),
) {
    val pal = pebble
    var finished by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webViewClient =
                        object : WebViewClient() {
                            override fun onPageFinished(view: WebView, url: String) {
                                android.util.Log.w("PebbleAuth", "page finished: $url")
                                if (finished || !url.startsWith(YOUTUBE_ORIGIN)) return
                                // SAPISID lives on .google.com, not .youtube.com: a cookie read from
                                // the page alone is missing it, and without it every request goes out
                                // as a guest. Both origins, merged.
                                val jar = CookieManager.getInstance()
                                // Pebblify flushes before reading, and it is the difference between
                                // seeing the session and seeing a half-written jar.
                                jar.flush()
                                val cookie =
                                    listOf(GOOGLE_ORIGIN, YOUTUBE_ORIGIN)
                                        .mapNotNull { origin -> jar.getCookie(origin) }
                                        .joinToString("; ")
                                android.util.Log.w(
                                    "PebbleAuth",
                                    "cookie ${cookie.length} chars, SAPISID=${"SAPISID" in cookie}",
                                )
                                if ("SAPISID" !in cookie) return
                                // The channel, not just the account: one Google login carries
                                // several, and account data is only returned for the one named here.
                                view.evaluateJavascript(
                                    "(function(){try{var c=window.ytcfg;" +
                                        "return (c.get('DATASYNC_ID')||'')+'|'+(c.get('SESSION_INDEX')||'0')}" +
                                        "catch(e){return '|0'}})()",
                                ) { raw ->
                                    finished = true
                                    val parts = raw?.trim()?.trim('"')?.split('|').orEmpty()
                                    val dataSyncId = parts.getOrNull(0).orEmpty()
                                    val authUser = parts.getOrNull(1).orEmpty().ifBlank { "0" }
                                    android.util.Log.w(
                                        "PebbleAuth",
                                        "saving session: channel=$dataSyncId authUser=$authUser",
                                    )
                                    viewModel.saveSession(cookie, dataSyncId, authUser)
                                    onClose()
                                }
                            }
                        }
                    loadUrl(LOGIN_URL)
                }
            },
        )
        if (!finished) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp),
                color = pal.accent,
            )
        }
    }
}
