package com.pebblify.youtube.ui.components.layout.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.ui.components.backdrop.backdrops.LayerBackdrop
import com.pebblify.youtube.ui.pebble.PebbleDim
import com.pebblify.youtube.ui.pebble.PebbleType
import com.pebblify.youtube.ui.pebble.glassRim
import com.pebblify.youtube.ui.pebble.glassTint
import com.pebblify.youtube.ui.pebble.pebble
import com.pebblify.youtube.ui.pebble.pebbleGlass

/**
 * The app's primary navigation, in Pebble.
 *
 * One slab, floating a gutter above the system bar, and one pill per tab inside it.
 * The chosen tab is filled with the accent's wash; everything else is muted ink.
 * The fill belongs to the tab, not to an indicator that travels between them, so a
 * tab can never be wider than the slot it sits in.
 *
 * The slab is glass: the page behind it is recorded once and blurred under it, so
 * the feed keeps moving beneath the bar as you scroll.
 */
@Composable
internal fun PebbleNavBar(
    modifier: Modifier = Modifier,
    selectedIndex: Int = -1,
    slotCount: Int = 0,
    backdrop: LayerBackdrop? = null,
    glassFrozen: () -> Boolean = { false },
    onScrubSelect: (Int) -> Unit = {},
    content: @Composable RowScope.(activeIndex: Int) -> Unit,
) {
    val pal = pebble
    val shape = RoundedCornerShape(PebbleDim.pill)

    BoxWithConstraints(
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
                .pebbleGlass(
                    backdrop = backdrop,
                    shape = shape,
                    tint = glassTint(pal),
                    border = glassRim(pal),
                    frozen = glassFrozen,
                )
                .padding(horizontal = 6.dp),
    ) {
        val density = LocalDensity.current
        val haptics = LocalHapticFeedback.current
        val widthPx = with(density) { maxWidth.toPx() }
        val slotWidth = if (slotCount > 0) widthPx / slotCount else widthPx

        // Scrubbing: a drag along the bar moves the highlight with the finger and the tab under it
        // opens on release, so a drag that crosses three tabs opens the one you stopped on.
        var scrubbing by remember { mutableStateOf(false) }
        var scrubX by remember { mutableStateOf(0f) }
        var scrubIndex by remember { mutableIntStateOf(-1) }

        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .pointerInput(slotCount, widthPx) {
                        if (slotCount <= 0) return@pointerInput
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                scrubbing = true
                                scrubX = offset.x.coerceIn(0f, widthPx)
                                scrubIndex = (scrubX / slotWidth).toInt().coerceIn(0, slotCount - 1)
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                scrubX = (scrubX + dragAmount).coerceIn(0f, widthPx)
                                val index = (scrubX / slotWidth).toInt().coerceIn(0, slotCount - 1)
                                if (index != scrubIndex) {
                                    scrubIndex = index
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onDragEnd = {
                                scrubbing = false
                                if (scrubIndex in 0 until slotCount) onScrubSelect(scrubIndex)
                                scrubIndex = -1
                            },
                            onDragCancel = {
                                scrubbing = false
                                scrubIndex = -1
                            },
                        )
                    },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            content(if (scrubbing) scrubIndex else selectedIndex)
        }
    }
}

/**
 * One tab.
 *
 * The chosen tab takes the wash and the deeper accent for its glyph and name. The
 * fill is this tab's own background, so it is exactly as wide as the tab and cannot
 * spill past the bar.
 */
@Composable
internal fun RowScope.PebbleNavItem(
    icon: ImageVector,
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    showsLabel: Boolean,
    modifier: Modifier = Modifier,
    highlighted: Boolean = selected,
) {
    val pal = pebble
    val active = selected || highlighted
    val fill by animateColorAsState(if (active) pal.soft else pal.card.copy(alpha = 0f), tween(160), label = "navFill")
    val tint by animateColorAsState(if (active) pal.accentDeep else pal.muted, tween(160), label = "navTint")

    Box(
        modifier =
            modifier
                .weight(1f)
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
internal fun RowScope.PebbleNavMoreItem(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    showsLabel: Boolean,
    modifier: Modifier = Modifier,
    highlighted: Boolean = selected,
) {
    val pal = pebble
    val active = selected || highlighted
    Box(
        modifier =
            modifier
                .weight(1f)
                .height(54.dp)
                .clip(RoundedCornerShape(PebbleDim.pill))
                .background(if (active) pal.soft else pal.card.copy(alpha = 0f))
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
                color = if (active) pal.accentDeep else pal.muted,
            )
            if (showsLabel) {
                Spacer(Modifier.height(1.dp))
                Text(text = name, style = PebbleType.tab, color = pal.muted, maxLines = 1)
            }
        }
    }
}
