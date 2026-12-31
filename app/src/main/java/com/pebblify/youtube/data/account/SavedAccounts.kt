package com.pebblify.youtube.data.account

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * The Google accounts this device has signed in to, and which one is in use.
 *
 * A session is four values — cookie, dataSyncId, authUser, pageId — and they belong to one account
 * together: mixing a cookie from one with an authUser from another is what makes YouTube answer as
 * a guest. So they are stored and switched as one record.
 *
 * Kept per profile: two people using the app must not see each other's accounts. The profile id is
 * part of the storage key, so switching profile switches the list.
 */
data class SavedAccount(
    val id: String,
    val label: String,
    val handle: String = "",
    val cookie: String,
    val dataSyncId: String = "",
    val authUser: String = "0",
    val pageId: String = "",
)

object SavedAccounts {
    private const val PREFS = "pebble_saved_accounts"
    private const val KEY_LIST = "accounts"
    private const val KEY_ACTIVE = "active"

    private fun prefs(context: Context, profileId: String) =
        context.applicationContext.getSharedPreferences("$PREFS:$profileId", Context.MODE_PRIVATE)

    fun load(context: Context, profileId: String): List<SavedAccount> {
        val raw = prefs(context, profileId).getString(KEY_LIST, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val o = array.optJSONObject(index) ?: return@mapNotNull null
                val cookie = o.optString("cookie")
                if (cookie.isBlank()) return@mapNotNull null
                SavedAccount(
                    id = o.optString("id"),
                    label = o.optString("label"),
                    handle = o.optString("handle"),
                    cookie = cookie,
                    dataSyncId = o.optString("dataSyncId"),
                    authUser = o.optString("authUser", "0"),
                    pageId = o.optString("pageId"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun activeId(context: Context, profileId: String): String? =
        prefs(context, profileId).getString(KEY_ACTIVE, null)?.takeIf { it.isNotBlank() }

    fun active(context: Context, profileId: String): SavedAccount? {
        val id = activeId(context, profileId) ?: return null
        return load(context, profileId).firstOrNull { it.id == id }
    }

    fun setActive(context: Context, profileId: String, id: String?) {
        prefs(context, profileId).edit().putString(KEY_ACTIVE, id.orEmpty()).apply()
    }

    /** Adds or replaces an account by its id, and makes it the active one. */
    fun put(context: Context, profileId: String, account: SavedAccount) {
        val next = load(context, profileId).filterNot { it.id == account.id } + account
        write(context, profileId, next)
        setActive(context, profileId, account.id)
    }

    /** Forgets one account. When it was the active one, another takes over, or none. */
    fun remove(context: Context, profileId: String, id: String) {
        val next = load(context, profileId).filterNot { it.id == id }
        write(context, profileId, next)
        if (activeId(context, profileId) == id) setActive(context, profileId, next.firstOrNull()?.id)
    }

    private fun write(context: Context, profileId: String, accounts: List<SavedAccount>) {
        val array = JSONArray()
        accounts.forEach { a ->
            array.put(
                JSONObject()
                    .put("id", a.id)
                    .put("label", a.label)
                    .put("handle", a.handle)
                    .put("cookie", a.cookie)
                    .put("dataSyncId", a.dataSyncId)
                    .put("authUser", a.authUser)
                    .put("pageId", a.pageId),
            )
        }
        prefs(context, profileId).edit().putString(KEY_LIST, array.toString()).apply()
    }
}
