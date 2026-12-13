package com.pebblify.youtube.ui.screens.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pebblify.youtube.data.local.PlayerPreferences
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
                "cookie ${cookie.length} chars · SAPISID ${if (hasSapisid) "yes" else "no"} · " +
                    "channel $channel · u/${authUser}"
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

        init {
            // Apply whatever was saved last run before the first request goes out.
            viewModelScope.launch {
                combine(
                    preferences.youtubeSessionCookie,
                    preferences.youtubeDataSyncId,
                    preferences.youtubeAuthUser,
                ) { cookie, dataSyncId, authUser -> Triple(cookie, dataSyncId, authUser) }
                    .collect { (cookie, dataSyncId, authUser) ->
                        YoutubeSession.apply(cookie, dataSyncId, authUser)
                    }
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
        ) {
            viewModelScope.launch {
                preferences.setYoutubeSessionCookie(cookie)
                preferences.setYoutubeDataSyncId(dataSyncId)
                preferences.setYoutubeAuthUser(authUser)
            }
        }

        fun signOut() {
            viewModelScope.launch { preferences.setYoutubeSessionCookie("") }
        }
    }
