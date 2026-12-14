package com.pebblify.youtube.ui.screens.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pebblify.youtube.data.local.PlayerPreferences
import com.pebblify.youtube.data.profile.ActiveProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import com.pebblify.youtube.innertube.AccountChannel
import com.pebblify.youtube.innertube.YouTube
import com.pebblify.youtube.innertube.parseAccountChannels
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Keeps the signed-in session in one place: stored, and applied to the client. */
@HiltViewModel
class YoutubeLoginViewModel
    @Inject
    constructor(
        private val preferences: PlayerPreferences,
        private val subscriptions: com.pebblify.youtube.data.local.SubscriptionRepository,
        private val homeFeedCache: com.pebblify.youtube.data.local.HomeFeedCacheRepository,
        @dagger.hilt.android.qualifiers.ApplicationContext private val appContext: android.content.Context,
    ) : ViewModel() {
        /** True once a session with a SAPISID in it is stored. */
        val signedIn: StateFlow<Boolean> =
            preferences.youtubeSessionCookie
                .map { YoutubeSession.isSignedIn(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

        /**
         * What is actually stored, in one line. Without it, "signed in but no data" is a guess:
         * a cookie with no SAPISID and a cookie with one look the same from the outside.
         */
        val diagnostics: StateFlow<String> =
            combine(
                preferences.youtubeSessionCookie,
                preferences.youtubeDataSyncId,
                preferences.youtubeAuthUser,
            ) { cookie, dataSyncId, authUser ->
                val hasSapisid = "SAPISID" in cookie
                val channel = dataSyncId.substringBefore("||").ifBlank { "none" }
                val clientCookie = com.pebblify.youtube.innertube.YouTube.cookie
                val browse = com.pebblify.youtube.innertube.YouTube.useLoginForBrowse
                "cookie ${cookie.length} chars · SAPISID ${if (hasSapisid) "yes" else "no"} · " +
                    "channel $channel · u/${authUser} · " +
                    // What the client actually holds right now, so the answer does not depend on
                    // catching a log line inside the report's window.
                    "client=${clientCookie?.length ?: 0} browse=$browse"
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

        init {
            // Apply whatever was saved last run before the first request goes out.
            viewModelScope.launch {
                // A profile that carries a session wins: after a switch, the global store still holds
                // the previous profile's account, and applying that would sign the new profile in as
                // the wrong one.
                val profileSession =
                    runCatching {
                        val running = ActiveProfile.get(appContext)
                        ActiveProfile.registry(appContext).youtubeSessionOf(running.id)
                    }.getOrNull()
                if (profileSession?.hasYoutubeSession == true) {
                    YoutubeSession.apply(
                        cookie = profileSession.youtubeCookie,
                        dataSyncId = profileSession.youtubeDataSyncId,
                        authUser = profileSession.youtubeAuthUser.ifBlank { "0" },
                    )
                    importAccountSubscriptions()
                    return@launch
                }

                combine(
                    preferences.youtubeSessionCookie,
                    preferences.youtubeDataSyncId,
                    preferences.youtubeAuthUser,
                ) { cookie, dataSyncId, authUser -> Triple(cookie, dataSyncId, authUser) }
                    .collect { (cookie, dataSyncId, authUser) ->
                        YoutubeSession.apply(cookie, dataSyncId, authUser)
                        importAccountSubscriptions()
                    }
            }
        }

        /**
         * Brings the account's channels into the local store.
         *
         * The subscription tab is built from per-channel RSS, so it can only show channels the app
         * knows about. Signing in is the moment to learn them: FEchannels is the account's own list.
         */
        private val importScope =
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO)

        fun importAccountSubscriptions() {
            importScope.launch {
                val body =
                    runCatching { com.pebblify.youtube.innertube.YouTube.accountChannelsFeed() }
                        .getOrElse { error ->
                            android.util.Log.w(
                                "PebbleAuth",
                                "FEchannels failed: ${error.javaClass.simpleName}: ${error.message}",
                            )
                            return@launch
                        }
                android.util.Log.w("PebbleAuth", "FEchannels returned ${body.length} chars")
                val channels = parseSubscribedChannels(body)
                if (channels.isEmpty()) {
                    android.util.Log.w("PebbleAuth", "no channels parsed from FEchannels")
                    return@launch
                }
                android.util.Log.w("PebbleAuth", "importing ${channels.size} subscribed channels")
                runCatching { subscriptions.subscribeAll(channels) }
            }
        }

        /** Applies the stored session again — what the profile sheet's button does. */
        fun applyStoredSession() {
            viewModelScope.launch {
                YoutubeSession.apply(
                    cookie = preferences.youtubeSessionCookie.first(),
                    dataSyncId = preferences.youtubeDataSyncId.first(),
                    authUser = preferences.youtubeAuthUser.first(),
                )
            }
        }

        /** The channels the current session carries, as YouTube reports them. */
        private val _channels = MutableStateFlow<List<AccountChannel>>(emptyList())
        val channels: StateFlow<List<AccountChannel>> = _channels.asStateFlow()

        fun loadChannels() {
            viewModelScope.launch {
                runCatching { parseAccountChannels(YouTube.accountSwitcher()) }
                    .onSuccess { _channels.value = it }
            }
        }

        /** Acts as [channel] from here on, and remembers the choice. */
        fun selectChannel(channel: AccountChannel) {
            viewModelScope.launch {
                preferences.setYoutubeDataSyncId(channel.dataSyncId.orEmpty())
                YoutubeSession.apply(
                    cookie = preferences.youtubeSessionCookie.first(),
                    dataSyncId = channel.dataSyncId.orEmpty(),
                    authUser = preferences.youtubeAuthUser.first(),
                )
                YouTube.pageId = channel.pageId
                _channels.value = _channels.value.map { it.copy(selected = it.pageId == channel.pageId) }
            }
        }

        fun saveSession(
            cookie: String,
            dataSyncId: String = "",
            authUser: String = "0",
            clientVersion: String = "",
            visitorData: String = "",
        ) {
            viewModelScope.launch {
                preferences.setYoutubeSessionCookie(cookie)
                preferences.setYoutubeDataSyncId(dataSyncId)
                preferences.setYoutubeAuthUser(authUser)
                // Applied right here, not on the next launch: signing in should start using the
                // account at once, without the reader having to pick it again from the sheet.
                YoutubeSession.apply(
                    cookie = cookie,
                    dataSyncId = dataSyncId,
                    authUser = authUser,
                    accessToken = "",
                )
                // The feed on screen was fetched as a guest. Clearing it is what makes the app ask
                // again — with the session this time — instead of showing the cached guest response.
                runCatching { homeFeedCache.clearAll() }
                importAccountSubscriptions()
                com.pebblify.youtube.innertube.YouTube.clientVersionOverride = clientVersion.ifBlank { null }
                // The page's own visitor id, bound to this session: better than an anonymous one.
                com.pebblify.youtube.innertube.YouTube.visitorData = visitorData.ifBlank { null }
                // And onto the profile running right now, so the account belongs to it rather than
                // to the app — which is what lets the sheet switch between accounts later.
                runCatching {
                    val context = appContext ?: return@runCatching
                    val running = ActiveProfile.get(context)
                    ActiveProfile.registry(context).setYoutubeSession(
                        id = running.id,
                        cookie = cookie,
                        dataSyncId = dataSyncId,
                        authUser = authUser,
                    )
                }
            }
        }

        fun signOut() {
            viewModelScope.launch { preferences.setYoutubeSessionCookie("") }
        }
    }

/**
 * Reads the channels out of the account's FEchannels response.
 *
 * Shape-based rather than path-based, for the same reason the switcher parser is: the renderer names
 * move, but a channel id is always `UC` and 22 characters, and the name sits beside it.
 */
private fun parseSubscribedChannels(body: String): List<com.pebblify.youtube.data.local.ChannelSubscription> {
    val ids = Regex("\"channelId\"\\s*:\\s*\"(UC[\\w-]{22})\"").findAll(body).map { it.groupValues[1] }.toList()
    if (ids.isEmpty()) return emptyList()
    val names =
        Regex("\"title\"\\s*:\\s*\\{[^}]*\"(?:simpleText|content)\"\\s*:\\s*\"([^\"]{1,80})\"")
            .findAll(body)
            .map { it.groupValues[1] }
            .toList()
    return ids.distinct().mapIndexed { index, id ->
        com.pebblify.youtube.data.local.ChannelSubscription(
            channelId = id,
            channelName = names.getOrNull(index) ?: id,
            channelThumbnail = "",
        )
    }
}
