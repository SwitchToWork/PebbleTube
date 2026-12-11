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
    const val DEFAULT_SUFFIX = ".IconPtSageOval"

    /**
     * Every launcher alias, in manifest declaration order. A shipped alias is never removed or renamed:
     * a user who picked it would be left with no launcher entry after the update. Retire an icon by
     * pointing its alias at new art instead.
     */
    val ALL: List<LauncherIcon> =
        listOf(
            LauncherIcon(".IconPtSageOval", R.string.icon_name_pt_sage_oval, R.mipmap.ic_launcher_pt_sage_oval),
            LauncherIcon(".IconPtSageRect", R.string.icon_name_pt_sage_rect, R.mipmap.ic_launcher_pt_sage_rect),
            LauncherIcon(".IconPtBlackOval", R.string.icon_name_pt_black_oval, R.mipmap.ic_launcher_pt_black_oval),
            LauncherIcon(".IconPtBlackRect", R.string.icon_name_pt_black_rect, R.mipmap.ic_launcher_pt_black_rect),
            LauncherIcon(".IconPtWhiteOval", R.string.icon_name_pt_white_oval, R.mipmap.ic_launcher_pt_white_oval),
            LauncherIcon(".IconPtWhiteRect", R.string.icon_name_pt_white_rect, R.mipmap.ic_launcher_pt_white_rect),
            LauncherIcon(".IconPtRedOval", R.string.icon_name_pt_red_oval, R.mipmap.ic_launcher_pt_red_oval),
            LauncherIcon(".IconPtRedRect", R.string.icon_name_pt_red_rect, R.mipmap.ic_launcher_pt_red_rect),
            LauncherIcon(".IconPtMonoOval", R.string.icon_name_pt_mono_oval, R.mipmap.ic_launcher_pt_mono_oval),
            LauncherIcon(".IconPtMonoRect", R.string.icon_name_pt_mono_rect, R.mipmap.ic_launcher_pt_mono_rect),
        )

    val ALL_SUFFIXES: List<String> = ALL.map { it.suffix }

    fun icon(suffix: String): LauncherIcon = ALL.firstOrNull { it.suffix == suffix } ?: ALL.first { it.suffix == DEFAULT_SUFFIX }
}
