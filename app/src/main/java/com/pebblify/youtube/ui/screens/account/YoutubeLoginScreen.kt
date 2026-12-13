package com.pebblify.youtube.ui.screens.account

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import com.pebblify.youtube.R
import com.pebblify.youtube.ui.components.shared.PebbleActionButton
import com.pebblify.youtube.ui.pebble.pebble

const val YOUTUBE_LOGIN_ROUTE = "youtube_login"


/** The value Innertube accepts as `onBehalfOfUser`: the identity half of `account||identity`. */
private fun normalizeDataSyncId(raw: String): String {
    val value = raw.trim()
    if ("||" !in value) return value
    return value.substringAfter("||").ifBlank { value.substringBefore("||") }
}

private const val IDENTITY_PROBE =
    "(function(){try{var c=window.ytcfg;" +
        "return JSON.stringify({" +
        "pageId:c.get('DELEGATED_SESSION_ID')||''," +
        "channelId:c.get('PAGE_ID')||c.get('CHANNEL_ID')||''," +
        "dataSyncId:c.get('DATASYNC_ID')||''," +
        "authUser:c.get('SESSION_INDEX')||'0'," +
        "clientVersion:c.get('INNERTUBE_CLIENT_VERSION')||''," +
        "visitorData:c.get('VISITOR_DATA')||''," +
        "loggedIn:String(!!c.get('LOGGED_IN'))})" +
        "}catch(e){return '{}'}})()"

/** The page's identity, read by name so a field can never land in the wrong slot. */
private data class PageIdentity(
    val loggedIn: Boolean,
    val channelId: String,
    val authUser: String,
    val clientVersion: String,
    val visitorData: String,
)

private fun parseIdentity(raw: String?): PageIdentity {
    val json = raw?.let { runCatching { Json.parseToJsonElement(it.trim('"').replace("\\\"", "\"")).jsonObject }.getOrNull() }
    fun field(key: String) = json?.get(key)?.jsonPrimitive?.contentOrNull.orEmpty()
    val channel =
        field("pageId").ifBlank { field("channelId") }.ifBlank {
            normalizeDataSyncId(field("dataSyncId"))
        }
    return PageIdentity(
        loggedIn = field("loggedIn") == "true",
        channelId = channel,
        authUser = field("authUser").ifBlank { "0" },
        clientVersion = field("clientVersion"),
        visitorData = field("visitorData"),
    )
}


/** Google's own sign-in page, pointed back at YouTube rather than YouTube Music. */
private const val LOGIN_URL =
    "https://accounts.google.com/ServiceLogin" +
        "?service=youtube&passive=true" +
        "&continue=https%3A%2F%2Fwww.youtube.com%2F"

private const val YOUTUBE_ORIGIN = "https://www.youtube.com"
private const val GOOGLE_ORIGIN = "https://www.google.com"

/** A session read off the page, waiting for the reader to say yes. */
private data class CapturedSession(
    val cookie: String,
    val dataSyncId: String,
    val authUser: String,
)

/**
 * Signs in to YouTube the way the web does: Google's real login page in a WebView, and the session
 * cookie it leaves behind.
 *
 * It does not take the session by itself. Reaching youtube.com only means the page is ready — a
 * login with more than one channel can still be waiting for the reader to pick an identity on that
 * very page, and taking the jar at that moment is how a session ends up attached to the wrong one.
 * So the page reports what it found, and nothing is saved until the button is pressed.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YoutubeLoginScreen(
    onClose: () -> Unit,
    viewModel: YoutubeLoginViewModel = hiltViewModel(),
) {
    val pal = pebble
    var captured by remember { mutableStateOf<CapturedSession?>(null) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    // Reads the session on demand, whatever page the browser is on. The automatic capture only
    // fires on a youtube.com page that already carries SAPISID; after a sign-in that lands anywhere
    // else there was no way to ask for it, which is what "no button to import" was.
    fun importSession() {
        val view = webView ?: return
        val jar = CookieManager.getInstance()
        jar.flush()
        val cookie =
            listOfNotNull(view.url, GOOGLE_ORIGIN, YOUTUBE_ORIGIN)
                .mapNotNull { origin -> jar.getCookie(origin) }
                .distinct()
                .joinToString("; ")
        android.util.Log.w("PebbleAuth", "manual import: ${cookie.length} chars, hasApiSid=${hasApiSid(cookie)}")
        view.evaluateJavascript(IDENTITY_PROBE) { raw ->
            android.util.Log.w("PebbleAuth", "identity probe: $raw")
            val identity = parseIdentity(raw)
            android.util.Log.w("PebbleAuth", "manual import: loggedIn=${identity.loggedIn}")
            if (!identity.loggedIn) return@evaluateJavascript
            viewModel.saveSession(
                cookie,
                identity.channelId,
                identity.authUser,
                identity.clientVersion,
                identity.visitorData,
            )
            onClose()
        }
    }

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
                                if (!url.startsWith(YOUTUBE_ORIGIN)) return
                                // The jar lags the page; a read before the flush sees half of it.
                                val jar = CookieManager.getInstance()
                                jar.flush()
                                // The page's own origin first: that is where the session lives, and a
                                // redirect can leave it somewhere other than the two fixed origins.
                                val cookie =
                                    listOfNotNull(url, GOOGLE_ORIGIN, YOUTUBE_ORIGIN)
                                        .mapNotNull { origin -> jar.getCookie(origin) }
                                        .distinct()
                                        .joinToString("; ")
                                android.util.Log.w(
                                    "PebbleAuth",
                                    "cookie ${cookie.length} chars, hasApiSid=${hasApiSid(cookie)}",
                                )
                                if (!hasApiSid(cookie)) return
                                view.evaluateJavascript(IDENTITY_PROBE) { raw ->
                                    val identity = parseIdentity(raw)
                                    captured =
                                        CapturedSession(
                                            cookie = cookie,
                                            dataSyncId = identity.channelId,
                                            authUser = identity.authUser,
                                        )
                                }
                            }
                        }
                    webView = this
                    loadUrl(LOGIN_URL)
                }
            },
        )

        if (captured == null) {
            PebbleActionButton(
                text = stringResource(R.string.account_import_session),
                onClick = { importSession() },
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
            )
        }

        captured?.let { session ->
            Column(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(pal.card)
                        .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.account_sign_in_found),
                    style = MaterialTheme.typography.titleLarge,
                    color = pal.ink,
                )
                Text(
                    text =
                        if (session.dataSyncId.isBlank()) {
                            stringResource(R.string.account_sign_in_no_channel)
                        } else {
                            session.dataSyncId.substringBefore("||")
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    color = pal.muted,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            android.util.Log.w(
                                "PebbleAuth",
                                "confirmed: channel=${session.dataSyncId} authUser=${session.authUser}",
                            )
                            viewModel.saveSession(session.cookie, session.dataSyncId, session.authUser)
                            onClose()
                        },
                    ) {
                        Text(stringResource(R.string.account_sign_in_use))
                    }
                    TextButton(onClick = { captured = null }) {
                        Text(stringResource(R.string.account_sign_in_wait))
                    }
                }
            }
        }
    }
}
