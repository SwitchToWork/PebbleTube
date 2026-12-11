package com.pebblify.youtube.util

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.pebblify.youtube.R

/** A launcher alias: its manifest suffix, the name the picker shows and the adaptive icon it installs. */
data class LauncherIcon(
    val suffix: String,
    @StringRes val nameRes: Int,
    @DrawableRes val iconRes: Int,
)

object AppIcons {
    /** Component name prefix shared by every alias (the application id namespace). */
    const val NAMESPACE = "com.pebblify.youtube"

    /** The alias enabled by default in the manifest. Used as a safe fallback. */
    const val DEFAULT_SUFFIX = ".IconPtSage"

    /**
     * Every launcher alias, in manifest declaration order. A shipped alias is never removed or renamed:
     * a user who picked it would be left with no launcher entry after the update. Retire an icon by
     * pointing its alias at new art instead.
     */
    val ALL: List<LauncherIcon> =
        listOf(,,,,,
            LauncherIcon(".IconPtSage", R.string.icon_name_pt_sage, R.mipmap.ic_launcher_pt_sage),
            LauncherIcon(".IconPtInk", R.string.icon_name_pt_ink, R.mipmap.ic_launcher_pt_ink),,,,
            LauncherIcon(".IconPtInkDark", R.string.icon_name_pt_inkdark, R.mipmap.ic_launcher_pt_inkdark),,

            // The set the app shipped with before PebbleTube's own, kept for anyone who picked one.,,,,,,,,,,,,,,,,,
        )

    val ALL_SUFFIXES: List<String> = ALL.map { it.suffix }

    fun icon(suffix: String): LauncherIcon = ALL.firstOrNull { it.suffix == suffix } ?: ALL.first { it.suffix == DEFAULT_SUFFIX }
}
