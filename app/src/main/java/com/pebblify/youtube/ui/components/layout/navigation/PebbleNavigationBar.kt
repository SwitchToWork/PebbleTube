package com.pebblify.youtube.ui.components.layout.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.ui.pebble.PebbleDim
import com.pebblify.youtube.ui.pebble.glassRim
import com.pebblify.youtube.ui.pebble.glassTint
import com.pebblify.youtube.ui.pebble.pebbleGlass
import com.pebblify.youtube.ui.pebble.PebbleType
import com.pebblify.youtube.ui.pebble.pebble

/**
 * The app's primary navigation, in Pebble.
 *
 * Pebble draws navigation as one slab: a card that floats a gutter above the
 * system bar, hairline-edged, with no shadow. A tab is a pill inside it; the
 * chosen one is filled with the accent's wash and its glyph and name take the
 * deeper accent, so "where am I" is answered by a fill rather than by a colour
 * on the text alone. Everything not chosen is muted ink, and the whole bar is
 * one tap target per tab — no ripples bleeding outside the slab.
 *
 * The bar carries the same five-tab limit Material's does, because a sixth tab
 * would squeeze every name to an ellipsis; the overflow lives behind "More".
 */
@Composable
internal fun PebbleNavBar(
    modifier: Modifier = Modifier,
    backdrop: com.pebblify.youtube.ui.components.backdrop.backdrops.LayerBackdrop? = null,
    glassFrozen: () -> Boolean = { false },
    content: @Composable RowScope.() -> Unit,
) {
    val pal = pebble
    val shape = RoundedCornerShape(PebbleDim.pill)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    ShortNavigationBarDefaults.windowInsets.only(
                        WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                    ),
                )
                .padding(horizontal = PebbleDim.gutter, vertical = 8.dp)
                .height(66.dp)
                // The slab is a solid card.
                //
                // It was glass: the page recorded into a layer and blurred under it. On a feed that
                // scrolls that is a full-screen copy and a blur every frame, and it is what made
                // switching tabs stutter — the cost lands exactly when a screen is being composed.
                // Pebble's bar reads the same either way: it is a slab with a hairline, and the
                // picture behind it is a wash rather than anything you were looking at.
                .clip(shape)
                .background(pal.card)
                .border(1.dp, pal.hair, shape)
                .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        content = content,
    )
}

/**
 * One tab.
 *
 * The chosen tab widens a little to hold its name and takes the wash; the
 * others keep their glyph alone unless the listener asked for every label. The
 * width and the fill move together, so the row re-balances instead of jumping.
 */
@Composable
internal fun RowScope.PebbleNavItem(
    icon: ImageVector,
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    showsLabel: Boolean,
    modifier: Modifier = Modifier,
) {
    val pal = pebble
    // The chosen pill is the accent's wash laid on the glass; the others are the glass itself.
    val fill by animateColorAsState(if (selected) pal.soft.copy(alpha = 0.92f) else Color.Transparent, label = "navFill")
    val tint by animateColorAsState(if (selected) pal.accentDeep else pal.muted, label = "navTint")
    // Not animated: a weight that springs re-measures the whole row on every frame of a tab
    // change, which is the one moment the bar must not cost anything.
    val stretch = if (selected && showsLabel) 1.4f else 1f

    Box(
        modifier =
            modifier
                .weight(stretch)
                .height(54.dp)
                .clip(RoundedCornerShape(PebbleDim.pill))
                .background(fill)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Tab,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = if (showsLabel) null else name,
                tint = tint,
                modifier = Modifier.size(23.dp),
            )
            if (showsLabel) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = name,
                    style = PebbleType.tab,
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** The "More" slot: a tab that opens the ones the bar had no room for. */
@Composable
internal fun PebbleNavMoreItem(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    showsLabel: Boolean,
    modifier: Modifier = Modifier,
) {
    val pal = pebble
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(PebbleDim.pill))
                .background(if (selected) pal.soft.copy(alpha = 0.92f) else Color.Transparent)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Tab,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "•••",
                style = PebbleType.pill,
                color = if (selected) pal.accentDeep else pal.muted,
            )
            if (showsLabel) {
                Spacer(Modifier.height(1.dp))
                Text(text = name, style = PebbleType.tab, color = pal.muted, maxLines = 1)
            }
        }
    }
}
