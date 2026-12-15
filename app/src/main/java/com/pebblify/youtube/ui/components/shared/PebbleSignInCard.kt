package com.pebblify.youtube.ui.components.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.R
import com.pebblify.youtube.ui.pebble.PebbleDim
import com.pebblify.youtube.ui.pebble.PebblifyIcons
import com.pebblify.youtube.ui.pebble.pebble

/**
 * The offer to sign in, on the screens a signed-out reader actually lands on.
 *
 * Hidden in Settings, the account page was found only by people already looking for it; this puts it
 * where the app is opened.
 */
@Composable
fun PebbleSignInCard(
    onSignIn: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(PebbleDim.card))
                .background(pebble.card)
                .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.account_sign_in_card_title),
                style = MaterialTheme.typography.titleSmall,
                color = pebble.ink,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.account_sign_in_card_body),
                style = MaterialTheme.typography.bodySmall,
                color = pebble.muted,
                maxLines = 1,
            )
        }
        PebbleActionButton(
            text = stringResource(R.string.account_sign_in_short),
            onClick = onSignIn,
            leading = PebblifyIcons.Person,
            modifier = Modifier.wrapContentWidth(),
        )
        androidx.compose.material3.IconButton(onClick = onDismiss) {
            androidx.compose.material3.Icon(
                imageVector = PebblifyIcons.Close,
                contentDescription = stringResource(R.string.whats_new_done),
                tint = pebble.muted,
            )
        }
    }
}
