package com.pebblify.youtube.ui.screens.onboarding

import com.pebblify.youtube.ui.pebble.PebblifyIcons

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.pebblify.youtube.ui.pebble.PebbleDim
import com.pebblify.youtube.ui.pebble.pebble
import com.pebblify.youtube.ui.screens.settings.about.TelegramChannelCard
import com.pebblify.youtube.ui.screens.settings.about.TELEGRAM_CHANNEL
import com.pebblify.youtube.ui.screens.settings.about.TELEGRAM_CHANNEL_URL
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Interests
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.R
import com.pebblify.youtube.ui.components.shared.PebbleMorphingPortrait

private val PortraitSize = 56.dp
private val ChipSpacing = 8.dp
private const val PORTRAIT_DELAY = 2

/** Where to find the developer, and what they build in. */
private const val DEV_GITHUB = "https://github.com/SwitchToWork"
private const val DEV_REPO = "https://github.com/SwitchToWork/PebbleTube"
private const val DEV_GITHUB_HANDLE = "SwitchToWork"
private const val DEV_GITHUB_AVATAR = "https://github.com/SwitchToWork.png?size=144"
private val DEV_STACK = listOf("Kotlin", "Compose", "Gradle", "XML")

/** Where subscribed channels land around the hero, in the order they were added. */
private val PortraitOrbit =
    listOf(
        DpOffset((-114).dp, (-78).dp),
        DpOffset(116.dp, (-92).dp),
        DpOffset((-120).dp, 70.dp),
        DpOffset(120.dp, 58.dp),
        DpOffset(0.dp, (-124).dp),
    )

@Composable
internal fun ReadyStep(
    state: OnboardingUiState,
    artistCount: Int,
    hero: HeroSlot,
    onEdit: (OnboardingStep) -> Unit,
    contentPadding: PaddingValues,
) {
    var devExpanded by rememberSaveable { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    // A tap opens the details and brings them into view itself: asking the reader to scroll to what
    // they just opened is the thing this control exists to avoid.
    LaunchedEffect(devExpanded) {
        if (devExpanded) scrollState.animateScrollTo(scrollState.maxValue)
    }
    Box(Modifier.fillMaxSize()) {
    BookendLayout(
        scrollState = scrollState,
        contentPadding = contentPadding,
        stage = {
            hero(HeroReady)
            state.subscribed.take(PortraitOrbit.size).forEachIndexed { index, channel ->
                val offset = PortraitOrbit[index]
                PebbleMorphingPortrait(
                    imageUrl = channel.thumbnailUrl,
                    fallback = channel.name,
                    diameter = PortraitSize,
                    accent = MaterialTheme.colorScheme.secondaryContainer,
                    onAccent = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.offset(offset.x, offset.y),
                    delayIndex = index + PORTRAIT_DELAY,
                )
            }
        },
    ) {
        Text(
            text = stringResource(R.string.onboarding_ready_title),
            style = MaterialTheme.typography.displaySmallEmphasized,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.onboarding_ready_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(ChipSpacing)) {
            SummaryChip(
                text = pluralStringResource(R.plurals.onboarding_ready_interests, state.topics.size, state.topics.size),
                icon = Icons.Filled.Interests,
            ) { onEdit(OnboardingStep.INTERESTS) }
            SummaryChip(
                text = pluralStringResource(R.plurals.onboarding_ready_channels, state.subscribed.size, state.subscribed.size),
                icon = PebblifyIcons.Podcast,
            ) { onEdit(OnboardingStep.CHANNELS) }
            if (artistCount > 0) {
                SummaryChip(
                    text = pluralStringResource(R.plurals.onboarding_ready_artists, artistCount, artistCount),
                    icon = PebblifyIcons.Library,
                ) { onEdit(OnboardingStep.ARTISTS) }
            }
            if (state.importedSources.isNotEmpty()) {
                SummaryChip(
                    text = pluralStringResource(R.plurals.onboarding_ready_imports, state.importedSources.size, state.importedSources.size),
                    icon = Icons.Filled.MoveToInbox,
                ) { onEdit(OnboardingStep.IMPORT) }
            }
        }

        // Who made it, and how to reach them. The last thing on the last step, where someone who has
        // just finished setting up is most likely to read it.
        Spacer(Modifier.height(28.dp))
        Text(
            text = stringResource(R.string.onboarding_made_by),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        val uri = LocalUriHandler.current
        DeveloperCard()
        // The card alone is what most people read; the rest is one tap away, and the arrow says so
        // rather than leaving the details to be discovered by scrolling past them.

        if (devExpanded) {
            Spacer(Modifier.height(8.dp))
            DeveloperLinks(onOpen = { url -> runCatching { uri.openUri(url) } })
        }
        Spacer(Modifier.height(8.dp))
        TelegramChannelCard(onJoin = { runCatching { uri.openUri(TELEGRAM_CHANNEL_URL) } })
    }
        // Pinned: the details live below the fold on a short phone, and a control nobody can see is
        // not a control.
        MoreDetailsArrow(
            expanded = devExpanded,
            onToggle = { devExpanded = !devExpanded },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp),
        )
    }
}

/** The developer: portrait, name, and what they did. */
@Composable
private fun DeveloperCard() {
    val pal = pebble
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(PebbleDim.card))
                .background(pal.card)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.dev_avatar),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(52.dp).clip(CircleShape),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.about_creator_name),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = pal.ink,
            )
            Text(
                text = stringResource(R.string.settings_creator_role),
                style = MaterialTheme.typography.bodySmall,
                color = pal.muted,
            )
            Text(
                text = stringResource(R.string.about_owner) + " · " + stringResource(R.string.about_owner_name),
                style = MaterialTheme.typography.bodySmall,
                color = pal.muted,
            )
        }
    }
}

/** A chevron that opens the rest of the developer's details, and closes them again. */
@Composable
private fun MoreDetailsArrow(
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pal = pebble
    Row(
        modifier =
            modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(pebble.card)
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(if (expanded) R.string.onboarding_dev_less else R.string.onboarding_dev_more),
            style = MaterialTheme.typography.labelLarge,
            color = pal.accentDeep,
        )
        Icon(
            imageVector = if (expanded) PebblifyIcons.KeyboardArrowUp else PebblifyIcons.KeyboardArrowDown,
            contentDescription = null,
            tint = pal.accentDeep,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** What the developer builds with, and where to find them. */
@Composable
private fun DeveloperLinks(onOpen: (String) -> Unit) {
    val pal = pebble
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(PebbleDim.card))
                .background(pal.card)
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.onboarding_dev_about),
            style = MaterialTheme.typography.bodySmall,
            color = pal.muted,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DEV_STACK.forEach { item ->
                Text(
                    text = item,
                    style = MaterialTheme.typography.labelSmall,
                    color = pal.accentDeep,
                    modifier =
                        Modifier
                            .background(pal.soft, RoundedCornerShape(percent = 50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SocialPill(
                icon = PebblifyIcons.Star,
                label = stringResource(R.string.onboarding_dev_star),
                onClick = { onOpen(DEV_REPO) },
                modifier = Modifier.weight(1f),
            )
            SocialPill(
                icon = PebblifyIcons.PersonAdd,
                label = stringResource(R.string.onboarding_dev_follow),
                onClick = { onOpen(DEV_GITHUB) },
                modifier = Modifier.weight(1f),
            )
            SocialPill(
                icon = PebblifyIcons.ChatBubble,
                label = stringResource(R.string.onboarding_dev_join),
                onClick = { onOpen(TELEGRAM_CHANNEL_URL) },
                modifier = Modifier.weight(1f),
            )
        }
        LinkRow(
            title = "GitHub",
            subtitle = DEV_GITHUB_HANDLE,
            avatarUrl = DEV_GITHUB_AVATAR,
            onClick = { onOpen(DEV_GITHUB) },
        )
        LinkRow(
            title = "Telegram",
            subtitle = "@$TELEGRAM_CHANNEL",
            avatarUrl = null,
            onClick = { onOpen(TELEGRAM_CHANNEL_URL) },
        )
    }
}

/** A labelled pill with a mark: the things a reader might do about a project they just installed. */
@Composable
private fun SocialPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pal = pebble
    Row(
        modifier =
            modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(pal.chip)
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = pal.accentDeep, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = pal.ink, maxLines = 1)
    }
}

@Composable
private fun LinkRow(
    title: String,
    subtitle: String,
    avatarUrl: String?,
    onClick: () -> Unit,
) {
    val pal = pebble
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(percent = 50))
                .background(pal.chip)
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (avatarUrl != null) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(32.dp).clip(CircleShape),
            )
        } else {
            Icon(PebblifyIcons.ChatBubble, contentDescription = null, tint = pal.accentDeep, modifier = Modifier.size(24.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = pal.ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = pal.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text("›", style = MaterialTheme.typography.titleMedium, color = pal.muted)
    }
}

@Composable
private fun SummaryChip(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    SuggestionChip(
        onClick = onClick,
        label = { Text(text) },
        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(SuggestionChipDefaults.IconSize)) },
        colors =
            SuggestionChipDefaults.suggestionChipColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                iconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
        border = null,
    )
}
