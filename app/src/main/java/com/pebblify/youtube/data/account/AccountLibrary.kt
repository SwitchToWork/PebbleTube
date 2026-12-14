package com.pebblify.youtube.data.account

import android.util.Log
import com.pebblify.youtube.data.local.SubscriptionRepository
import com.pebblify.youtube.data.model.Video
import com.pebblify.youtube.data.subscriptions.SubscriptionFeedRepository
import com.pebblify.youtube.innertube.YouTube
import com.pebblify.youtube.innertube.pages.account.accountFeedChannels
import com.pebblify.youtube.innertube.pages.account.accountFeedVideos
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import javax.inject.Inject
import javax.inject.Singleton

/**
 * What the signed-in Google account holds, brought into the app.
 *
 * The subscription list and the subscription feed are local stores, filled from RSS and channel
 * tabs. Neither asks the account anything, so a signed-in reader still saw only the channels this
 * device had added by hand. This is the one place that copies the account's own answers into
 * those stores, and Home reads the same feed, so the uploads reach both screens.
 */
@Singleton
class AccountLibrary
    @Inject
    constructor(
        private val subscriptions: SubscriptionRepository,
        private val subscriptionFeed: SubscriptionFeedRepository,
    ) {
        private val syncLock = Mutex()

        /** One account page, kept for [PAGE_TTL_MS] so a screen that re-reads it does not refetch it. */
        private class CachedPage(
            val videos: List<Video>,
            val readAt: Long,
        )

        private val pages = java.util.concurrent.ConcurrentHashMap<String, CachedPage>()

        /** Imports the account's channels and their recent uploads. */
        suspend fun sync(): Boolean {
            if (!YouTube.useLoginForBrowse || YouTube.cookie.isNullOrBlank()) return false
            // Two syncs would only duplicate each other's writes, and both are called at start-up.
            if (!syncLock.tryLock()) return false
            // A sync is the moment to look again: the pages below were read under the old cookie.
            pages.clear()
            return try {
                importChannels()
                importUploads()
                true
            } catch (error: kotlinx.coroutines.CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.w(TAG, "account sync failed: ${error::class.simpleName}: ${error.message}")
                false
            } finally {
                syncLock.unlock()
            }
        }

        /**
         * The account's own home feed: the videos youtube.com shows this account, in its order.
         *
         * Empty when signed out, so a caller can read "nothing" as "keep what the app already had".
         */
        suspend fun homeVideos(): List<Video> = page("FEwhat_to_watch") { YouTube.accountHomeFeed() }

        /** The account's own subscription videos, newest first as youtube.com lists them. */
        suspend fun subscriptionVideos(): List<Video> = page("FEsubscriptions") { YouTube.accountSubscriptionsFeed() }

        private suspend fun page(
            browseId: String,
            fetch: suspend () -> String,
        ): List<Video> {
            if (!YouTube.useLoginForBrowse || YouTube.cookie.isNullOrBlank()) return emptyList()
            val now = System.currentTimeMillis()
            pages[browseId]?.takeIf { now - it.readAt < PAGE_TTL_MS }?.let { return it.videos }
            val videos =
                runCatching { accountFeedVideos(fetch()) }
                    .onFailure { Log.w(TAG, "$browseId failed: ${it.javaClass.simpleName}: ${it.message}") }
                    .getOrDefault(emptyList())
            if (videos.isEmpty()) {
                Log.w(TAG, "$browseId listed no videos")
            } else {
                pages[browseId] = CachedPage(videos, now)
            }
            return videos
        }

        /**
         * The channels the account subscribes to, into the local list.
         *
         * A channel unsubscribed on this device stays out: [SubscriptionRepository] remembers the
         * unsubscribe, and a sync that re-added it would undo the reader's own choice on every
         * launch.
         */
        suspend fun importChannels(): Int {
            val body =
                runCatching { YouTube.accountChannelsFeed() }.getOrElse { error ->
                    Log.w(TAG, "FEchannels failed: ${error.javaClass.simpleName}: ${error.message}")
                    return 0
                }
            val channels = accountFeedChannels(body)
            if (channels.isEmpty()) {
                Log.w(TAG, "FEchannels listed no channels")
                return 0
            }
            val tombstones: Map<String, Long> =
                runCatching { subscriptions.unsubscribedTombstones() }.getOrDefault(emptyMap())
            val imported = channels.filterNot { it.channelId in tombstones }
            if (imported.isEmpty()) return 0
            val known: Set<String> =
                runCatching { subscriptions.getAllSubscriptions().first().map { it.channelId }.toSet() }
                    .getOrDefault(emptySet())
            subscriptions.subscribeAll(imported)
            val added = imported.count { it.channelId !in known }
            Log.w(TAG, "imported ${imported.size} subscribed channels ($added new)")
            return added
        }

        /** The account's own subscription videos, into the feed Home and Subscriptions both read. */
        suspend fun importUploads(): Int {
            val body =
                runCatching { YouTube.accountSubscriptionsFeed() }.getOrElse { error ->
                    Log.w(TAG, "FEsubscriptions failed: ${error.javaClass.simpleName}: ${error.message}")
                    return 0
                }
            val videos = accountFeedVideos(body)
            if (videos.isEmpty()) {
                Log.w(TAG, "FEsubscriptions listed no videos")
                return 0
            }
            subscriptionFeed.mergeChannelTabUploads(videos)
            Log.w(TAG, "merged ${videos.size} account uploads into the subscription feed")
            return videos.size
        }

        private companion object {
            const val TAG = "AccountLibrary"

            /** A signed-in home page is worth reusing for a few screens' worth of reads. */
            const val PAGE_TTL_MS = 3L * 60L * 1000L
        }
    }
