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
        listOf(
            LauncherIcon(".IconPtSage", R.string.icon_name_pt_sage, R.mipmap.ic_launcher_pt_sage),
            LauncherIcon(".IconPtDark", R.string.icon_name_pt_dark, R.mipmap.ic_launcher_pt_dark),
            LauncherIcon(".IconPtPitch", R.string.icon_name_pt_pitch, R.mipmap.ic_launcher_pt_pitch),
            LauncherIcon(".IconPtWhite", R.string.icon_name_pt_white, R.mipmap.ic_launcher_pt_white),
            LauncherIcon(".IconPtCream", R.string.icon_name_pt_cream, R.mipmap.ic_launcher_pt_cream),
            LauncherIcon(".IconPtInk", R.string.icon_name_pt_ink, R.mipmap.ic_launcher_pt_ink),
            LauncherIcon(".IconPtOutline", R.string.icon_name_pt_outline, R.mipmap.ic_launcher_pt_outline),
            LauncherIcon(".IconPtGlow", R.string.icon_name_pt_glow, R.mipmap.ic_launcher_pt_glow),
            LauncherIcon(".IconPtMono", R.string.icon_name_pt_mono, R.mipmap.ic_launcher_pt_mono),
            LauncherIcon(".IconPtInkDark", R.string.icon_name_pt_inkdark, R.mipmap.ic_launcher_pt_inkdark),
            LauncherIcon(".IconPtMonoDark", R.string.icon_name_pt_monodark, R.mipmap.ic_launcher_pt_monodark),

            // The set the app shipped with before PebbleTube's own, kept for anyone who picked one.
            LauncherIcon(".IconFlowRed", R.string.icon_name_flow_red, R.mipmap.ic_launcher_flow_red),
            LauncherIcon(".IconFlowLight", R.string.icon_name_flow_light, R.mipmap.ic_launcher_flow_light),
            LauncherIcon(".IconFlowPlay", R.string.icon_name_flow_play, R.mipmap.ic_launcher_flow_play),
            LauncherIcon(".IconAmoled", R.string.icon_name_amoled, R.mipmap.ic_launcher_amoled),
            LauncherIcon(".IconMonochrome", R.string.icon_name_monochrome, R.mipmap.ic_launcher_monochrome),
            LauncherIcon(".IconGhost", R.string.icon_name_ghost, R.mipmap.ic_launcher_ghost),
            LauncherIcon(".IconDynamic", R.string.icon_name_dynamic, R.mipmap.ic_launcher_dynamic),
            LauncherIcon(".IconMaterialSky", R.string.icon_name_material_sky, R.mipmap.ic_launcher_material_sky),
            LauncherIcon(".IconMaterialMint", R.string.icon_name_material_mint, R.mipmap.ic_launcher_material_mint),
            LauncherIcon(".IconExpressiveScallop", R.string.icon_name_expressive_scallop, R.mipmap.ic_launcher_expressive_scallop),
            LauncherIcon(".IconExpressiveSegmented", R.string.icon_name_expressive_segmented, R.mipmap.ic_launcher_expressive_segmented),
            LauncherIcon(".IconExpressivePlay", R.string.icon_name_expressive_play, R.mipmap.ic_launcher_expressive_play),
            LauncherIcon(".IconExpressiveSky", R.string.icon_name_expressive_sky, R.mipmap.ic_launcher_expressive_sky),
            LauncherIcon(".IconExpressiveMint", R.string.icon_name_expressive_mint, R.mipmap.ic_launcher_expressive_mint),
            LauncherIcon(".IconExpressiveCookie", R.string.icon_name_expressive_cookie, R.mipmap.ic_launcher_expressive_cookie),
            LauncherIcon(".IconExpressiveOval", R.string.icon_name_expressive_oval, R.mipmap.ic_launcher_expressive_oval),
            LauncherIcon(".IconExpressivePill", R.string.icon_name_expressive_pill, R.mipmap.ic_launcher_expressive_pill),
        )

    val ALL_SUFFIXES: List<String> = ALL.map { it.suffix }

    fun icon(suffix: String): LauncherIcon = ALL.firstOrNull { it.suffix == suffix } ?: ALL.first { it.suffix == DEFAULT_SUFFIX }
}
