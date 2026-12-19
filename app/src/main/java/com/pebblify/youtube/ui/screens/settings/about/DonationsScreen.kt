package com.pebblify.youtube.ui.screens.settings.about

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.R
import com.pebblify.youtube.ui.components.settings.SettingsPage

/**
 * Where a reader can follow the project.
 *
 * It used to ask for money — Open Collective, Patreon, wallets — none of which belong to this
 * project. What it asks for now is a join: the channel carries the releases and the answers.
 */
@Composable
fun DonationsScreen(onNavigateBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current

    SettingsPage(
        title = stringResource(R.string.support_donations_title),
        onBack = onNavigateBack,
        snackbarHostState = remember { SnackbarHostState() },
    ) {
        item("support.telegram") {
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                TelegramChannelCard(
                    handle = TELEGRAM_CHANNEL,
                    onJoin = { runCatching { uriHandler.openUri(TELEGRAM_CHANNEL_URL) } },
                )
            }
        }
    }
}
