package com.pebblify.youtube.ui.screens.settings.home

import com.pebblify.youtube.ui.pebble.PebblifyIcons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ManageSearch
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.outlined.WorkHistory
import androidx.compose.ui.graphics.vector.ImageVector
import com.pebblify.youtube.ui.components.settings.SettingsDestination

/** One distinct icon per settings page, used on its row in the settings list. */
internal fun destinationIcon(destination: SettingsDestination): ImageVector =
    when (destination.root) {
        SettingsDestination.HOME -> PebblifyIcons.Settings
        SettingsDestination.TASTE -> Icons.Outlined.Psychology
        SettingsDestination.APPEARANCE -> PebblifyIcons.Palette
        SettingsDestination.LANGUAGE_REGION -> PebblifyIcons.Globe
        SettingsDestination.PLAYBACK -> PebblifyIcons.PlayCircle
        SettingsDestination.QUALITY -> PebblifyIcons.HighQuality
        SettingsDestination.CONTENT -> Icons.Outlined.ViewAgenda
        SettingsDestination.TOPICS -> Icons.Outlined.FilterAlt
        SettingsDestination.INTEGRATIONS -> Icons.Outlined.Extension
        SettingsDestination.BACKUP -> PebblifyIcons.CloudSync
        SettingsDestination.SYNC -> Icons.Outlined.Devices
        SettingsDestination.HISTORY -> PebblifyIcons.RefreshClockwise
        SettingsDestination.DOWNLOADS -> PebblifyIcons.Download
        SettingsDestination.NOTIFICATIONS -> Icons.Outlined.NotificationsNone
        SettingsDestination.NETWORK -> PebblifyIcons.Globe
        SettingsDestination.WELLBEING -> Icons.Outlined.SelfImprovement
        SettingsDestination.SECURITY -> PebblifyIcons.Lock
        SettingsDestination.WIDGETS -> Icons.Outlined.Widgets
        SettingsDestination.ABOUT -> PebblifyIcons.Info
        SettingsDestination.DIAGNOSTICS -> PebblifyIcons.BugReport
        else -> PebblifyIcons.Settings
    }

internal object HomeRowIcons {
    val DeepFlow: ImageVector = PebblifyIcons.Hidden
    val DeepFlowDuration: ImageVector = PebblifyIcons.Clock
    val DeepFlowHistory: ImageVector = Icons.Outlined.WorkHistory
    val DeepFlowScrobble: ImageVector = PebblifyIcons.CloudUpload
    val DeepFlowOnSearch: ImageVector = Icons.AutoMirrored.Outlined.ManageSearch
    val Updates: ImageVector = Icons.Outlined.Update
    val Support: ImageVector = Icons.Outlined.VolunteerActivism
}
