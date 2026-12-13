package com.pebblify.youtube.ui.screens.settings.account

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pebblify.youtube.R
import com.pebblify.youtube.ui.components.settings.SettingsPage
import com.pebblify.youtube.ui.components.shared.PebbleTubeNavRow
import com.pebblify.youtube.ui.pebble.PebblifyIcons
import com.pebblify.youtube.ui.pebble.pebble
import com.pebblify.youtube.ui.screens.account.YoutubeLoginViewModel

/**
 * The YouTube account: sign in through Google's own page, or sign out again.
 *
 * Signing in is what turns the session cookie on. Without it the app browses as a guest, which is
 * how it has always worked.
 */
@Composable
internal fun AccountScreen(
    onBack: (() -> Unit)?,
    onSignIn: () -> Unit,
    onDeviceSignIn: () -> Unit = {},
    viewModel: YoutubeLoginViewModel = hiltViewModel(),
) {
    val signedIn by viewModel.signedIn.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnostics.collectAsStateWithLifecycle()
    val channels by viewModel.channels.collectAsStateWithLifecycle()
    // One Google login can carry several channels; ask which ones once the page is open.
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadChannels() }
    val pal = pebble

    SettingsPage(
        title = stringResource(R.string.account_title),
        onBack = onBack,
    ) {
        item("account.body") {
            Text(
                text =
                    stringResource(if (signedIn) R.string.account_signed_in else R.string.account_sign_in_summary) +
                        if (diagnostics.isNotBlank()) "\n\n" + diagnostics else "",
                style = MaterialTheme.typography.bodyMedium,
                color = pal.muted,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
        if (channels.isNotEmpty()) {
            group(key = "account.channels", header = R.string.account_channels) {
                channels.forEach { channel ->
                    row("account.channel.${channel.pageId}") { shape ->
                        PebbleTubeNavRow(
                            title = channel.name,
                            supportingText = if (channel.selected) stringResource(R.string.account_channel_active) else null,
                            onClick = { viewModel.selectChannel(channel) },
                            showChevron = false,
                            shape = shape,
                        )
                    }
                }
            }
        }
        if (!signedIn) {
            group(key = "account.device") {
                row("account.device") { shape ->
                    Button(
                        onClick = onDeviceSignIn,
                        shape = shape,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        Text(stringResource(R.string.device_sign_in_title))
                    }
                }
            }
        }
        group(key = "account.actions") {
            row("account.action") { shape ->
                androidx.compose.material3.Button(
                    onClick = { if (signedIn) viewModel.signOut() else onSignIn() },
                    shape = shape,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text(stringResource(if (signedIn) R.string.account_sign_out else R.string.account_sign_in))
                }
            }
        }
    }
}
