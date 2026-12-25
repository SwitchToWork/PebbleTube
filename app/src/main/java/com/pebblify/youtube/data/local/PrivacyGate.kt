package com.pebblify.youtube.data.local

import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * What Deep Flow and paused watch history allow to be recorded. Writers ask here instead of reading
 * the preferences themselves, so every one of them follows the same rules.
 */
@Singleton
class PrivacyGate internal constructor(
    private val deepFlowActive: suspend () -> Boolean,
    private val watchHistoryPaused: suspend () -> Boolean,
    private val scrobbleDuringDeepFlow: suspend () -> Boolean,
    private val incognitoOn: suspend () -> Boolean,
) {
    @Inject
    constructor(preferences: PlayerPreferences) : this(
        deepFlowActive = preferences::isDeepFlowCurrentlyActive,
        watchHistoryPaused = { preferences.watchHistoryPaused.first() },
        scrobbleDuringDeepFlow = { preferences.deepFlowScrobble.first() },
        incognitoOn = { preferences.incognitoEnabled.first() },
    )

    /**
     * Private browsing: nothing is recorded at all. Every question below answers no, so a writer
     * that asks the gate stops without needing a second check of its own.
     */
    suspend fun isIncognito(): Boolean = incognitoOn()

    /** Deep Flow is on and its timer has not run out. */
    suspend fun isDeepFlowActive(): Boolean = deepFlowActive()

    suspend fun isWatchHistoryPaused(): Boolean = watchHistoryPaused()

    /** Listens go to scrobbling services unless Deep Flow is on and the user kept them private. */
    suspend fun allowsScrobbling(): Boolean = !incognitoOn() && (!deepFlowActive() || scrobbleDuringDeepFlow())

    /** Searches stay out of history during Deep Flow, whatever the watch history switch says. */
    suspend fun allowsSearchHistory(): Boolean = !incognitoOn() && !deepFlowActive()
}
