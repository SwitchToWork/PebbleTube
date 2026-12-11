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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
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
import androidx.compose.foundation.layout.width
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
    onScrubSelect: (Int) -> Unit = {},
    content: @Composable RowScope.(activeIndex: Int) -> Unit,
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
        val density = LocalDensity.current
        val haptics = LocalHapticFeedback.current
        val widthPx = with(density) { maxWidth.toPx() }
        val slotWidth = if (slotCount > 0) widthPx / slotCount else widthPx

        // Scrubbing: a drag along the bar moves the selection with the finger, and the tab under it
        // opens when the finger lifts. Nothing is committed mid-drag, so a drag that wanders across
        // three tabs on its way does not open three screens on the way.
        var scrubbing by remember { mutableStateOf(false) }
        var scrubX by remember { mutableFloatStateOf(0f) }
        var scrubIndex by remember { mutableIntStateOf(-1) }

        val travel by animateFloatAsState(
            targetValue = selectedIndex.toFloat(),
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            label = "navTravel",
        )

        if (slotCount > 0 && selectedIndex in 0 until slotCount) {
            val pillLeft =
                if (scrubbing) {
                    (scrubX - slotWidth / 2f).coerceIn(0f, (widthPx - slotWidth).coerceAtLeast(0f))
                } else {
                    travel * slotWidth
                }
            Box(
                Modifier
                    .width(with(density) { slotWidth.toDp() })
                    .fillMaxHeight()
                    .graphicsLayer { translationX = pillLeft }
                    .clip(shape)
                    .background(pal.soft),
            )
        }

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
    highlighted: Boolean = selected,
) {
    val pal = pebble
    val tint by animateColorAsState(
        targetValue = if (highlighted || selected) pal.accentDeep else pal.muted,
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
    highlighted: Boolean = selected,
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
                color = if (highlighted || selected) pal.accentDeep else pal.muted,
            )
            if (showsLabel) {
                Spacer(Modifier.height(1.dp))
                Text(text = name, style = PebbleType.tab, color = pal.muted, maxLines = 1)
            }
        }
    }
}
