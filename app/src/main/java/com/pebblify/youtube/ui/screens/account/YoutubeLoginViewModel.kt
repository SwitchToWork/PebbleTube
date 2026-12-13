package com.pebblify.youtube.ui.screens.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pebblify.youtube.data.local.PlayerPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Keeps the signed-in session in one place: stored, and applied to the client. */
@HiltViewModel
class YoutubeLoginViewModel
    @Inject
    constructor(
        private val preferences: PlayerPreferences,
    ) : ViewModel() {
        init {
            // Apply whatever was saved last run before the first request goes out.
            viewModelScope.launch {
                preferences.youtubeSessionCookie.collect { cookie ->
                    YoutubeSession.apply(cookie)
                }
            }
        }

        fun saveSession(cookie: String) {
            viewModelScope.launch { preferences.setYoutubeSessionCookie(cookie) }
        }

        fun signOut() {
            viewModelScope.launch { preferences.setYoutubeSessionCookie("") }
        }
    }
