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
    const val DEFAULT_SUFFIX = ".IconPtStone"

    /**
     * Every launcher alias, in manifest declaration order. A shipped alias is never removed or renamed:
     * a user who picked it would be left with no launcher entry after the update. Retire an icon by
     * pointing its alias at new art instead.
     */
    val ALL: List<LauncherIcon> =
        listOf(
            LauncherIcon(".IconPtStone", R.string.icon_name_pt_stone, R.mipmap.ic_launcher_pt_stone),
            LauncherIcon(".IconPtStoneBlack", R.string.icon_name_pt_stoneblack, R.mipmap.ic_launcher_pt_stoneblack),
            LauncherIcon(".IconPtStoneWhite", R.string.icon_name_pt_stonewhite, R.mipmap.ic_launcher_pt_stonewhite),
            LauncherIcon(".IconPtStoneMono", R.string.icon_name_pt_stonemono, R.mipmap.ic_launcher_pt_stonemono),
            LauncherIcon(".IconPtSageOval", R.string.icon_name_pt_sage_oval, R.mipmap.ic_launcher_pt_sage_oval),
            LauncherIcon(".IconPtSageRect", R.string.icon_name_pt_sage_rect, R.mipmap.ic_launcher_pt_sage_rect),
            LauncherIcon(".IconPtAmberOval", R.string.icon_name_pt_amber_oval, R.mipmap.ic_launcher_pt_amber_oval),
            LauncherIcon(".IconPtAmberRect", R.string.icon_name_pt_amber_rect, R.mipmap.ic_launcher_pt_amber_rect),
            LauncherIcon(".IconPtClayOval", R.string.icon_name_pt_clay_oval, R.mipmap.ic_launcher_pt_clay_oval),
            LauncherIcon(".IconPtClayRect", R.string.icon_name_pt_clay_rect, R.mipmap.ic_launcher_pt_clay_rect),
            LauncherIcon(".IconPtRoseOval", R.string.icon_name_pt_rose_oval, R.mipmap.ic_launcher_pt_rose_oval),
            LauncherIcon(".IconPtRoseRect", R.string.icon_name_pt_rose_rect, R.mipmap.ic_launcher_pt_rose_rect),
            LauncherIcon(".IconPtLavenderOval", R.string.icon_name_pt_lavender_oval, R.mipmap.ic_launcher_pt_lavender_oval),
            LauncherIcon(".IconPtLavenderRect", R.string.icon_name_pt_lavender_rect, R.mipmap.ic_launcher_pt_lavender_rect),
            LauncherIcon(".IconPtOceanOval", R.string.icon_name_pt_ocean_oval, R.mipmap.ic_launcher_pt_ocean_oval),
            LauncherIcon(".IconPtOceanRect", R.string.icon_name_pt_ocean_rect, R.mipmap.ic_launcher_pt_ocean_rect),
            LauncherIcon(".IconPtRedOval", R.string.icon_name_pt_red_oval, R.mipmap.ic_launcher_pt_red_oval),
            LauncherIcon(".IconPtRedRect", R.string.icon_name_pt_red_rect, R.mipmap.ic_launcher_pt_red_rect),
            LauncherIcon(".IconPtGreenOval", R.string.icon_name_pt_green_oval, R.mipmap.ic_launcher_pt_green_oval),
            LauncherIcon(".IconPtGreenRect", R.string.icon_name_pt_green_rect, R.mipmap.ic_launcher_pt_green_rect),
            LauncherIcon(".IconPtMintOval", R.string.icon_name_pt_mint_oval, R.mipmap.ic_launcher_pt_mint_oval),
            LauncherIcon(".IconPtMintRect", R.string.icon_name_pt_mint_rect, R.mipmap.ic_launcher_pt_mint_rect),
            LauncherIcon(".IconPtCyanOval", R.string.icon_name_pt_cyan_oval, R.mipmap.ic_launcher_pt_cyan_oval),
            LauncherIcon(".IconPtCyanRect", R.string.icon_name_pt_cyan_rect, R.mipmap.ic_launcher_pt_cyan_rect),
            LauncherIcon(".IconPtIndigoOval", R.string.icon_name_pt_indigo_oval, R.mipmap.ic_launcher_pt_indigo_oval),
            LauncherIcon(".IconPtIndigoRect", R.string.icon_name_pt_indigo_rect, R.mipmap.ic_launcher_pt_indigo_rect),
            LauncherIcon(".IconPtMagentaOval", R.string.icon_name_pt_magenta_oval, R.mipmap.ic_launcher_pt_magenta_oval),
            LauncherIcon(".IconPtMagentaRect", R.string.icon_name_pt_magenta_rect, R.mipmap.ic_launcher_pt_magenta_rect),
        )

    val ALL_SUFFIXES: List<String> = ALL.map { it.suffix }

    fun icon(suffix: String): LauncherIcon = ALL.firstOrNull { it.suffix == suffix } ?: ALL.first { it.suffix == DEFAULT_SUFFIX }
}
