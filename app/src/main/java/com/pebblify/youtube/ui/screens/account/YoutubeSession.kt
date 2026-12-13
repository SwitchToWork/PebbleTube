package com.pebblify.youtube.ui.screens.account

import com.pebblify.youtube.innertube.YouTube

/**
 * The one place that hands the signed-in session to the request layer.
 *
 * A blank cookie is a guest, which is what the app has always been; setting one makes every
 * Innertube call carry the cookie and a SAPISIDHASH signature, the same way the web client
 * authenticates. Nothing else in the app needs to know whether it is signed in.
 */
/** The cookie names Google uses for the signing secret. Modern logins often set only the __Secure ones. */
private val API_SID_NAMES = setOf("SAPISID", "__Secure-3PAPISID", "__Secure-1PAPISID")

/** True when [cookie] carries a signing secret under any of the names Google uses. */
fun hasApiSid(cookie: String): Boolean =
    cookie.split(';').any { entry ->
        val name = entry.substringBefore('=').trim()
        val value = entry.substringAfter('=', "").trim()
        name in API_SID_NAMES && value.isNotEmpty()
    }

/** A channel id, or the identity half of `account||identity`. Anything else is not an identity. */
private fun looksLikeIdentity(value: String): Boolean =
    value.isNotBlank() && (value.matches(Regex("UC[\\w-]{22}")) || "||" in value)

object YoutubeSession {
    fun apply(
        cookie: String,
        dataSyncId: String = "",
        authUser: String = "0",
        accessToken: String = "",
    ) {
        // The token wins when there is one: it is the newer, Google-sanctioned credential, and the
        // request layer sends exactly one of the two.
        YouTube.accessToken = accessToken.trim().ifEmpty { null }
        val trimmed = cookie.trim()
        YouTube.cookie = trimmed.ifEmpty { null }
        YouTube.useLoginForBrowse = trimmed.isNotEmpty()
        // Which channel the cookie acts as. A value that is neither a channel id nor the identity
        // half of `account||identity` is dropped rather than sent: a malformed onBehalfOfUser gets a
        // guest response even when the cookie is perfect, which is worse than sending none.
        val identity = dataSyncId.trim()
        YouTube.dataSyncId = identity.takeIf { looksLikeIdentity(it) }
        // Which login of that account. Pebblify sends a brand channel's page id here too, but only
        // from a source that names it; guessing it from DATASYNC_ID would send a header describing
        // an account/channel pair that does not exist, which fails harder than omitting it.
        YouTube.authUser = authUser.trim().ifEmpty { "0" }
        android.util.Log.w(
            "PebbleAuth",
            "applied: cookie=${trimmed.length} sapisid=${"SAPISID" in trimmed} " +
                "channel=${dataSyncId.take(12)} authUser=$authUser login=${trimmed.isNotEmpty()}",
        )
        YouTube.pageId = null
    }

    fun isSignedIn(cookie: String): Boolean = cookie.isNotBlank() && hasApiSid(cookie)
}
