package com.pebblify.youtube.ui.screens.whatsnew

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.R
import com.pebblify.youtube.ui.components.shared.PebbleActionButton
import com.pebblify.youtube.ui.pebble.PebbleDim
import com.pebblify.youtube.ui.pebble.pebble

const val FEATURE_REQUESTS_ROUTE = "feature_requests"

/** One request a reader sent in, and who sent it. */
data class FeatureRequest(
    val number: Int,
    val title: String,
    val body: String,
    val by: String,
    val closed: Boolean,
)

/** The requests that shipped, newest first. A closed request is one that is in the app. */
val FEATURE_REQUESTS: List<FeatureRequest> =
    listOf(
        FeatureRequest(
            number = 6,
            title = "Transcript button in the watch page",
            body =
                "The transcript took two steps: open the description, scroll, tap the chip. It now " +
                    "sits in the action row under the video, so it is one tap.",
            by = "magi44ken",
            closed = true,
        ),
    )

/**
 * The feature requests people sent in, with the handle of the person who asked for each.
 *
 * Nothing is fetched: the list is the requests that shipped, written down as they were reported,
 * and the button opens the request itself on GitHub.
 */
@Composable
fun FeatureRequestsScreen(onDone: () -> Unit) {
    val pal = pebble
    val uriHandler = LocalUriHandler.current

    Column(modifier = Modifier.fillMaxSize().background(pal.bg)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 18.dp)) {
            Text(
                text = stringResource(R.string.feature_requests_title),
                style = MaterialTheme.typography.displaySmallEmphasized,
                color = pal.ink,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.feature_requests_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = pal.muted,
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(FEATURE_REQUESTS, key = { it.number }) { request ->
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(PebbleDim.card))
                            .background(pal.card)
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = request.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = pal.ink,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = stringResource(
                                if (request.closed) R.string.feature_request_shipped else R.string.feature_request_open,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (request.closed) pal.accent else pal.muted,
                        )
                    }
                    Text(text = request.body, style = MaterialTheme.typography.bodySmall, color = pal.muted)
                    Text(
                        text = stringResource(R.string.feature_request_by, request.by, request.number),
                        style = MaterialTheme.typography.labelMedium,
                        color = pal.muted,
                    )
                    PebbleActionButton(
                        text = stringResource(R.string.feature_request_open_on_github),
                        onClick = {
                            uriHandler.openUri("https://github.com/SwitchToWork/PebbleTube/issues/${request.number}")
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        PebbleActionButton(
            text = stringResource(R.string.done),
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        )
    }
}
