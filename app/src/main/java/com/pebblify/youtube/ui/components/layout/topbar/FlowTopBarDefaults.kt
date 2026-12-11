package com.pebblify.youtube.ui.components.layout.topbar

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.ui.pebble.PebbleType
import com.pebblify.youtube.ui.pebble.pebble

/**
 * Shared look of every non-player top bar.
 *
 * The values here are not Material defaults on purpose: Flow paints screens on
 * `colorScheme.background` rather than `surface`, and [WindowInsets] owns no status-bar padding
 * because the root `Scaffold` in `FlowApp` already consumes `WindowInsets.systemBars`. Letting a
 * `TopAppBar` apply its own insets would double the status-bar gap on every screen.
 */
object FlowTopBarDefaults {
    /** Air between the bar and the first thing on the page. */
    val BarToContentSpacing: Dp = 6.dp

    /** Status bar padding is applied once by the root scaffold, never by an individual bar. */
    val WindowInsets: WindowInsets = WindowInsets(0.dp)

    /**
     * Internal because [TopAppBarColors] is an experimental Material type: exposing it would force
     * every calling screen to opt in, which is exactly what this component exists to avoid.
     */
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    internal fun colors(): TopAppBarColors =
        // Pebble: the bar is the page. It does not lift or tint when the content scrolls under it,
        // because a page here is one wash from the status bar to the nav slab, and a bar that
        // changed colour would draw a line across it.
        TopAppBarDefaults.topAppBarColors(
            containerColor = pebble.bg,
            scrolledContainerColor = pebble.bg,
            titleContentColor = pebble.ink,
            navigationIconContentColor = pebble.muted,
            actionIconContentColor = pebble.muted,
        )

    /**
     * A page's name is the largest fixed thing on the page, so the bar sets it at Pebble's title
     * size rather than at Material's app-bar size. Everything under it — the cards, the rows — is
     * then visibly quieter, which is what makes the page read top-down.
     */
    val titleStyle: TextStyle
        @Composable get() = PebbleType.title.copy(color = pebble.ink)

    /** The line above a title: a date, a count, where you are. */
    val subtitleStyle: TextStyle
        @Composable get() = PebbleType.eyebrow
}
