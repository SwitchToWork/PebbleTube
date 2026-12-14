package com.pebblify.youtube.innertube

/**
 * One channel a login carries.
 *
 * [pageId] is the brand channel (numeric delegated page ID); it is null for the account's own
 * channel, which is exactly the distinction `X-Goog-PageId` needs. [dataSyncId] is the channel/
 * account id sent as `onBehalfOfUser`.
 */
data class AccountChannel(
    val name: String,
    val pageId: String?,
    val dataSyncId: String?,
    val selected: Boolean,
)

/**
 * Reads the channels out of YouTube's account-menu / account-switcher response.
 *
 * Deliberately tolerant rather than path-based: the switcher's JSON has moved twice and a strict
 * walk breaks silently on the third move.
 */
internal fun parseAccountChannels(body: String): List<AccountChannel> {
    val channelIds =
        Regex("\"(?:externalChannelId|browseId)\"\\s*:\\s*\"(UC[\\w-]{22})\"")
            .findAll(body)
            .map { it.groupValues[1] }
            .distinct()
            .toList()
    if (channelIds.isEmpty()) return emptyList()

    val names =
        Regex("\"accountName\"\\s*:\\s*\\{[^}]*\"(?:simpleText|content)\"\\s*:\\s*\"([^\"]{1,80})\"")
            .findAll(body)
            .map { it.groupValues[1] }
            .toList()

    val pageIds =
        Regex("\"pageId\"\\s*:\\s*\"(\\d+)\"")
            .findAll(body)
            .map { it.groupValues[1] }
            .toList()

    val selectedId =
        Regex("\"isSelected\"\\s*:\\s*true[\\s\\S]{0,400}?\"(UC[\\w-]{22})\"")
            .find(body)
            ?.groupValues
            ?.get(1)

    return channelIds.mapIndexed { index, id ->
        AccountChannel(
            name = names.getOrNull(index) ?: id,
            pageId = pageIds.getOrNull(index),
            dataSyncId = id,
            selected = id == selectedId || (selectedId == null && index == 0),
        )
    }
}
