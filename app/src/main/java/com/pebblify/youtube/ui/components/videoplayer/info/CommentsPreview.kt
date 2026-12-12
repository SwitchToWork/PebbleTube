package com.pebblify.youtube.ui.components.videoplayer.info

import com.pebblify.youtube.ui.pebble.PebblifyIcons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CommentsDisabled
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pebblify.youtube.R
import com.pebblify.youtube.ui.pebble.PebbleDim
import com.pebblify.youtube.ui.pebble.pebble
import com.pebblify.youtube.data.model.Comment
import com.pebblify.youtube.data.model.plainRichText
import com.pebblify.youtube.ui.components.shared.rememberRichTextInlineContent
import com.pebblify.youtube.utils.toAnnotatedString

private const val DISABLED_CONTENT_ALPHA = 0.38f
private val DisabledIconSize = 18.dp

@Composable
internal fun CommentsPreview(
    latestComment: Comment?,
    authorAvatar: String?,
    onClick: () -> Unit,
    totalText: String? = null,
    showPreviewText: Boolean = true,
    isDisabled: Boolean = false,
) {
    val disabledContent = MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_CONTENT_ALPHA)
    Surface(
        onClick = onClick,
        enabled = !isDisabled,
        // A Pebble card: the same 28dp corner and the same gutter as everything else on the page.
        // It was a 12dp corner inset by 12, which read as a different system next to the cards
        // above and below it.
        shape = RoundedCornerShape(PebbleDim.card),
        color = pebble.card,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text =
                        if (isDisabled || totalText.isNullOrBlank()) {
                            stringResource(R.string.comments)
                        } else {
                            stringResource(R.string.comments_with_count_template, totalText)
                        },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isDisabled) disabledContent else MaterialTheme.colorScheme.onSurface,
                )
            }

            if (isDisabled) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = PebblifyIcons.CommentsDisabled,
                        contentDescription = null,
                        tint = disabledContent,
                        modifier = Modifier.size(DisabledIconSize),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.comments_turned_off),
                        style = MaterialTheme.typography.bodySmall,
                        color = disabledContent,
                    )
                }
            } else if (showPreviewText && latestComment != null && latestComment.text.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = authorAvatar,
                        contentDescription = null,
                        modifier =
                            Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(modifier = Modifier.width(12.dp))

                    val linkColor = MaterialTheme.colorScheme.primary
                    val textColor = MaterialTheme.colorScheme.onSurface
                    val richText = remember(latestComment) { latestComment.richText ?: plainRichText(latestComment.text) }
                    val annotatedComment =
                        remember(richText, linkColor, textColor) {
                            richText.toAnnotatedString(linkColor = linkColor, textColor = textColor)
                        }

                    Text(
                        text = annotatedComment,
                        inlineContent = rememberRichTextInlineContent(richText),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else if (showPreviewText) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.add_comment_placeholder),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
