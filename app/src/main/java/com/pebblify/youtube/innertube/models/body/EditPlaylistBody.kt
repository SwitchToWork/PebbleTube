package com.pebblify.youtube.innertube.models.body

import com.pebblify.youtube.innertube.models.Context
import kotlinx.serialization.Serializable

/**
 * A change to one playlist, as `browse/edit_playlist` expects it.
 *
 * The account is the only place a playlist really lives; the local list is a copy that has to be
 * told the same thing, not the other way round.
 */
@Serializable
data class EditPlaylistBody(
    val context: Context,
    val playlistId: String,
    val actions: List<Action>,
) {
    @Serializable
    data class Action(
        val action: String,
        val addedVideoId: String? = null,
        val removedVideoId: String? = null,
    ) {
        companion object {
            const val ADD = "ACTION_ADD_VIDEO"
            const val REMOVE = "ACTION_REMOVE_VIDEO_BY_VIDEO_ID"
        }
    }
}
