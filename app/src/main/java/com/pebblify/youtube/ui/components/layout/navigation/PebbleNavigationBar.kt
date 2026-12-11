package com.pebblify.youtube.ui.components.layout.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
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
    selectedIndex: Int = -1,
    slotCount: Int = 0,
    content: @Composable RowScope.() -> Unit,
) {
    val pal = pebble
    val shape = RoundedCornerShape(PebbleDim.pill)
    val slab =
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                ShortNavigationBarDefaults.windowInsets.only(
                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                ),
            )
            .padding(horizontal = PebbleDim.gutter, vertical = 8.dp)
            .height(66.dp)
            .clip(shape)
            .background(pal.card)
            .border(1.dp, pal.hair, shape)
            .padding(horizontal = 6.dp)

    BoxWithConstraints(modifier = slab) {
        // The selection is one pill that travels, not a fill that appears on the tab you touched and
        // another that disappears behind it. A travelling pill is a single translation in the draw
        // phase: the row is never re-measured, so nothing under the finger can shift or flash while
        // it moves. Two colours changing at once is what read as jitter before.
        if (slotCount > 0 && selectedIndex in 0 until slotCount) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() } / slotCount
            val travel by animateFloatAsState(
                targetValue = selectedIndex.toFloat(),
                animationSpec =
                    spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                label = "navTravel",
            )
            Box(
                Modifier
                    .width(with(density) { widthPx.toDp() })
                    .fillMaxHeight()
                    .graphicsLayer { translationX = travel * widthPx }
                    .clip(shape)
                    .background(pal.soft),
            )
        }
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            content = content,
        )
    }
}

/**
 * One tab.
 *
 * Every tab keeps the same width, so the row is laid out once and never again: the
 * chosen one is marked by the travelling pill behind it and by its ink, not by
 * growing. A tab that widened would push its neighbours on every frame of the
 * switch, which is the jitter this bar used to have.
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
    val tint by animateColorAsState(
        targetValue = if (selected) pal.accentDeep else pal.muted,
        animationSpec = tween(180),
        label = "navTint",
    )

    Box(
        modifier =
            modifier
                .weight(1f)
                .height(54.dp)
                .clip(RoundedCornerShape(PebbleDim.pill))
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
