package com.pebblify.youtube.data.account

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/**
 * Re-reads the account when the reader moves between screens.
 *
 * The app keeps a local copy of what YouTube holds, so without this a change made on youtube.com only
 * arrived on a cold start. Throttled, because a forced sync per tab tap would ask YouTube far more
 * often than it changes.
 */
@HiltViewModel
class AccountSyncViewModel
    @Inject
    constructor(
        private val accountLibrary: AccountLibrary,
    ) : ViewModel() {
        private var lastSyncAt = 0L

        fun syncNow() {
            if (!accountLibrary.hasSession()) return
            val now = System.currentTimeMillis()
            if (now - lastSyncAt < MIN_INTERVAL_MS) return
            lastSyncAt = now
            viewModelScope.launch {
                runCatching { accountLibrary.sync(force = true) }
                    .onFailure { Log.w("PebbleTube", "screen sync failed: ${it.javaClass.simpleName}") }
            }
        }

        /**
         * Keeps the copy fresh while the app is open, so a change made elsewhere turns up on its own
         * rather than waiting for a screen change or a restart.
         */
        fun startPolling() {
            if (pollJob?.isActive == true) return
            pollJob =
                viewModelScope.launch {
                    while (true) {
                        kotlinx.coroutines.delay(POLL_INTERVAL_MS)
                        if (!accountLibrary.hasSession()) continue
                        runCatching { accountLibrary.sync(force = true) }
                            .onFailure { Log.w("PebbleTube", "poll sync failed: ${it.javaClass.simpleName}") }
                    }
                }
        }

        private var pollJob: kotlinx.coroutines.Job? = null

        private companion object {
            /** Often enough to feel live, rarely enough not to hammer the account. */
            const val POLL_INTERVAL_MS = 20_000L

            /** Long enough that moving between tabs does not re-ask on every tap. */
            const val MIN_INTERVAL_MS = 15_000L
        }
    }
