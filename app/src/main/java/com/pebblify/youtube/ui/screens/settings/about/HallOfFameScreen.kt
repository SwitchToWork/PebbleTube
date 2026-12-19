package com.pebblify.youtube.ui.screens.settings.about

import androidx.compose.foundation.layout.fillMaxSize
import kotlinx.coroutines.delay
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.R
import com.pebblify.youtube.ui.components.settings.SettingsPage
import com.pebblify.youtube.ui.pebble.PebbleDim
import com.pebblify.youtube.ui.pebble.pebble
import org.json.JSONObject

/**
 * The people who helped build PebbleTube.
 *
 * The list arrives on a shared topic and is cached, so this page reads instantly and works offline;
 * a refresh replaces it with whatever the owner last published. Admin is reached from the version
 * line on About, which is why nothing here is behind a password until that tap counter fires.
 */
@Composable
fun HallOfFameScreen(
    onNavigateBack: () -> Unit,
    hall: HallOfFame = rememberHallOfFame(),
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    var showSignIn by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<JSONObject?>(null) }
    var adding by remember { mutableStateOf(false) }
    var person by remember { mutableStateOf<JSONObject?>(null) }

    LaunchedEffect(Unit) {
        hall.refresh()
        hall.keepAlive()
    }

    SettingsPage(
        title = stringResource(R.string.hall_of_fame_title),
        onBack = onNavigateBack,
        snackbarHostState = snackbarHostState,
    ) {
        if (hall.members.size > 1) {
            item("hof.spotlight") {
                ContributorSpotlight(
                    members = hall.members,
                    label = hall::label,
                    contribution = hall::contribution,
                    about = hall::about,
                    onOpen = { person = it },
                )
            }
        }

        if (hall.admin) {
            item("hof.admin") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(onClick = { adding = true }) { Text("Add") }
                    TextButton(onClick = { hall.refresh(force = true) }) { Text("Refresh all") }
                    TextButton(onClick = { hall.publish() }) { Text("Publish") }
                    TextButton(onClick = { hall.signOut() }) { Text("Sign out") }
                }
            }
        }

        if (hall.upload != null) {
            item("hof.upload") {
                Text(
                    text = hall.upload.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }

        hall.members.forEachIndexed { index, member ->
            item("hof.member.$index") {
                MemberRow(
                    name = hall.label(member),
                    contribution = hall.contribution(member),
                    about = hall.about(member),
                    picture = member.optString("picLocal").ifBlank { member.optString("ghAvatar") }.ifBlank { member.optString("tgAvatar") },
                    github = member.optString("login"),
                    telegram = member.optString("telegram"),
                    admin = hall.admin,
                    onOpen = { person = member },
                    onEdit = { editing = member },
                    onRemove = { hall.remove(member) },
                )
            }
        }
    }

    person?.let { opened ->
        PersonSheet(
            name = hall.label(opened),
            contribution = hall.contribution(opened),
            about = hall.about(opened),
            picture = opened.optString("picLocal").ifBlank { opened.optString("ghAvatar") }.ifBlank { opened.optString("tgAvatar") },
            github = opened.optString("login"),
            telegram = opened.optString("telegram"),
            onOpenLink = { url -> runCatching { uriHandler.openUri(url) } },
            onDismiss = { person = null },
        )
    }

    if (showSignIn) {
        SignInDialog(
            onDismiss = { showSignIn = false },
            onSignIn = { user, pass ->
                if (hall.signIn(user, pass)) showSignIn = false
            },
        )
    }

    if (adding || editing != null) {
        MemberDialog(
            existing = editing,
            onDismiss = { adding = false; editing = null },
            onSave = { member ->
                hall.upsert(editing, member)
                adding = false
                editing = null
            },
        )
    }
}

@Composable
private fun rememberHallOfFame(): HallOfFame {
    val context = LocalContext.current
    return remember { HallOfFame(context.applicationContext) }
}

@Composable
private fun MemberRow(
    name: String,
    contribution: String,
    about: String,
    picture: String,
    github: String,
    telegram: String,
    admin: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(PebbleDim.card))
                .background(pebble.card)
                .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MemberPhoto(path = picture, name = name, size = 44.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val handleLine = handleLine(github = member.optString("login"), telegram = member.optString("telegram"))
                Text(
                    text = handleLine.ifBlank { contribution },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (about.isNotBlank()) {
            Text(
                text = about,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (admin) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onRemove) { Text("Remove") }
            }
        }
    }
}

@Composable
internal fun SignInDialog(
    onDismiss: () -> Unit,
    onSignIn: (String, String) -> Unit,
) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.hall_of_fame_admin_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("Name") })
                OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("Password") })
            }
        },
        confirmButton = { TextButton(onClick = { onSignIn(user, pass) }) { Text("Sign in") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun MemberDialog(
    existing: JSONObject?,
    onDismiss: () -> Unit,
    onSave: (JSONObject) -> Unit,
) {
    var github by remember { mutableStateOf(existing?.optString("login").orEmpty()) }
    var telegram by remember { mutableStateOf(existing?.optString("telegram").orEmpty()) }
    var name by remember { mutableStateOf(existing?.optString("name").orEmpty()) }
    var helped by remember { mutableStateOf(existing?.optString("helped").orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add a person" else "Edit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = github, onValueChange = { github = it }, label = { Text("GitHub username") })
                OutlinedTextField(value = telegram, onValueChange = { telegram = it }, label = { Text("Telegram username") })
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name (optional)") })
                OutlinedTextField(value = helped, onValueChange = { helped = it }, label = { Text("What they contributed") })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // Start from the existing row so fetched pictures and bios are kept.
                    val member = existing?.let { JSONObject(it.toString()) } ?: JSONObject()
                    member.put("login", github.trim())
                    member.put("telegram", telegram.trim())
                    member.put("name", name.trim())
                    member.put("helped", helped.trim())
                    onSave(member)
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** The cached picture, or the person's first letter until one is downloaded. */
@Composable
private fun MemberPhoto(
    path: String,
    name: String,
    size: androidx.compose.ui.unit.Dp,
) {
    val bitmap =
        remember(path) {
            path.takeIf { it.isNotBlank() }
                ?.let { file -> runCatching { android.graphics.BitmapFactory.decodeFile(file) }.getOrNull() }
                ?.asImageBitmap()
        }
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size).clip(CircleShape),
            )
        } else {
            Text(
                text = name.trimStart('@').take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** One person, full screen, for anyone who taps their row. */
@Composable
private fun PersonSheet(
    name: String,
    contribution: String,
    about: String,
    picture: String,
    github: String,
    telegram: String,
    onOpenLink: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MemberPhoto(path = picture, name = name, size = 96.dp)
            Text(text = name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            if (contribution.isNotBlank()) {
                Text(
                    text = contribution,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (about.isNotBlank()) {
                Text(
                    text = about,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (github.isNotBlank()) {
                TextButton(onClick = { onOpenLink("https://github.com/" + github.trim().removePrefix("@")) }) {
                    Text("github.com/" + github.trim().removePrefix("@"))
                }
            }
            if (telegram.isNotBlank()) {
                TextButton(onClick = { onOpenLink("https://t.me/" + telegram.trim().removePrefix("@")) }) {
                    Text("t.me/" + telegram.trim().removePrefix("@"))
                }
            }
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    }
}

/**
 * One contributor at a time, moving on by itself.
 *
 * The card is a fixed height so a long contribution never pushes the page around, and only the inner
 * card moves: the arriving one comes in from the side the motion comes from while the leaving one
 * goes out the other way and fades. 5.2 seconds a slide, the same pace as the browser app, and it
 * stops when there are fewer than two people or the system asks for reduced motion.
 */
@Composable
private fun ContributorSpotlight(
    members: List<JSONObject>,
    label: (JSONObject) -> String,
    contribution: (JSONObject) -> String,
    about: (JSONObject) -> String,
    onOpen: (JSONObject) -> Unit,
) {
    // Shuffled once, so the order is not always the same list order.
    val order = remember(members.size) { members.indices.shuffled() }
    var index by remember(members.size) { mutableIntStateOf(0) }
    var step by remember(members.size) { mutableIntStateOf(1) }
    // Android's own "remove animations" switch: when animations are off, the spotlight holds still.
    val context = LocalContext.current
    val reduced =
        remember(context) {
            runCatching {
                android.provider.Settings.Global.getFloat(
                    context.contentResolver,
                    android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f,
                ) == 0f
            }.getOrDefault(false)
        }

    if (order.isEmpty()) return
    val current = members.getOrNull(order[index % order.size]) ?: return

    // A manual step restarts the clock, so a tap is never followed a moment later by an automatic one.
    LaunchedEffect(index, order.size, reduced) {
        if (reduced || order.size < 2) return@LaunchedEffect
        delay(SpotlightIntervalMs)
        step = 1
        index = (index + 1) % order.size
    }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(PebbleDim.card))
                .background(pebble.card)
                .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Contributor spotlight",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { step = -1; index = (index - 1 + order.size) % order.size }) { Text("‹") }
            TextButton(onClick = { step = 1; index = (index + 1) % order.size }) { Text("›") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text = "\u2665", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            Text(
                text = "Thank you for your contribution and your support.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Fixed height: the slide happens inside this box, so the page below never jumps.
        Box(modifier = Modifier.fillMaxWidth().height(SpotlightHeight)) {
            AnimatedContent(
                targetState = current,
                transitionSpec = {
                    val forward = step >= 0
                    val incoming = slideInHorizontally(SpotlightSpec) { width -> if (forward) width else -width } +
                        fadeIn(SpotlightSpec)
                    val outgoing = slideOutHorizontally(SpotlightSpec) { width -> if (forward) -width else width } +
                        fadeOut(SpotlightSpec)
                    incoming togetherWith outgoing
                },
                label = "spotlight",
            ) { member ->
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(PebbleDim.card))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onOpen(member) }
                            .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MemberPhoto(
                            path = member.optString("picLocal").ifBlank { member.optString("ghAvatar") }.ifBlank { member.optString("tgAvatar") },
                            name = label(member),
                            size = 54.dp,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label(member),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "CONTRIBUTOR",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier =
                                    Modifier
                                        .padding(top = 3.dp)
                                        .clip(CircleShape)
                                        .background(pebble.card)
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    // Whole lines only: a contribution is never cut in half.
                    val lines = contribution(member).lines().map { it.trim().trimStart('-', '•', '*', '·').trim() }.filter { it.isNotEmpty() }
                    if (lines.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            lines.take(SpotlightLines).forEach { line ->
                                Text(
                                    text = "• $line",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else if (about(member).isNotBlank()) {
                        Text(
                            text = about(member),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            order.indices.forEach { dot ->
                val active = dot == index % order.size
                Box(
                    modifier =
                        Modifier
                            .padding(horizontal = 2.5.dp)
                            .height(6.dp)
                            .width(if (active) 18.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            ),
                )
            }
        }
    }
}

private const val SpotlightIntervalMs = 5200L
private const val SpotlightLines = 3
private val SpotlightHeight = 132.dp
private val SpotlightSpec = tween<Float>(durationMillis = 440, easing = CubicBezierEasing(0.22f, 0.8f, 0.24f, 1f))

/** "@name on Telegram", "@name on GitHub", or both, in the order the row shows them. */
private fun handleLine(github: String, telegram: String): String {
    val tg = telegram.trim().removePrefix("@")
    val gh = github.trim().removePrefix("@")
    return when {
        tg.isNotBlank() && gh.isNotBlank() -> "@$tg on Telegram, @$gh on GitHub"
        tg.isNotBlank() -> "@$tg on Telegram"
        gh.isNotBlank() -> "@$gh on GitHub"
        else -> ""
    }
}
