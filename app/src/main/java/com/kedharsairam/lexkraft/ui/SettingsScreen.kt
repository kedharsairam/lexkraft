package com.kedharsairam.lexkraft.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import android.content.Intent
import androidx.activity.ComponentActivity
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.speech.tts.Voice
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.BuildConfig
import com.kedharsairam.lexkraft.R
import com.kedharsairam.lexkraft.ui.theme.LexPalette
import com.kedharsairam.lexkraft.ui.theme.LexPalettes
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import androidx.compose.runtime.rememberCoroutineScope
import com.kedharsairam.lexkraft.core.update.LatestRelease
import com.kedharsairam.lexkraft.core.update.UpdateChecker
import com.kedharsairam.lexkraft.core.update.isNewerVersion
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Settings root: grouped sections (Appearance / Language / Support /
 * About) like the other Kraft apps. General, rarely-changed options
 * live here; task-specific choices stay in context on their screens.
 */
private sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(val tag: String) : UpdateCheckState
    data class Available(val info: LatestRelease) : UpdateCheckState
    data object Failed : UpdateCheckState
}

@Composable
fun SettingsScreen(
    languageMeta: String,
    selectedPalette: LexPalette,
    onSelectPalette: (LexPalette) -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenLicences: () -> Unit,
    onResetProgress: () -> Unit,
    onOpenTranslator: () -> Unit = {},
    onOpenHeritage: () -> Unit = {},
    onOpenTravel: () -> Unit = {},
    onOpenDictation: () -> Unit = {},
    onOpenDictionary: () -> Unit = {},
    onOpenNumbers: () -> Unit = {},
    onOpenLetters: () -> Unit = {},
    onOpenPatterns: () -> Unit = {},
    onOpenPlacement: () -> Unit = {},
    onOpenCompanion: () -> Unit = {},
    onOpenCulture: () -> Unit = {},
    onOpenRecaps: () -> Unit = {},
    onOpenMissions: () -> Unit = {},
    onOpenPassPlay: () -> Unit = {},
    onOpenPostCredits: () -> Unit = {},
    onOpenStoryMap: () -> Unit = {},
    onOpenSeasonal: () -> Unit = {},
    onOpenPlaces: () -> Unit = {},
    onOpenYourChoices: () -> Unit = {},
    onOpenWhatsNew: () -> Unit = {},
    onExportProgress: () -> Unit = {},
    textScale: Float = 1f,
    onSelectTextScale: (Float) -> Unit = {},
) {
    val t = LocalInstrument.current
    val context = LocalContext.current
    val openUrl: (String) -> Unit = { url ->
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
    var showExitConfirm by remember { mutableStateOf(false) }
    val exitInteraction = remember { MutableInteractionSource() }
    val exitPressed by exitInteraction.collectIsPressedAsState()
    val exitScale by animateFloatAsState(
        targetValue = if (exitPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "exitPress",
    )
    var updateState by remember { mutableStateOf<UpdateCheckState>(UpdateCheckState.Idle) }
    var updateJob by remember { mutableStateOf<Job?>(null) }
    val updateScope = rememberCoroutineScope()

    fun startUpdateCheck() {
        if (updateState is UpdateCheckState.Checking) return
        updateState = UpdateCheckState.Checking
        updateJob = updateScope.launch {
            updateState = UpdateChecker.fetchLatest().fold(
                onSuccess = { info ->
                    if (isNewerVersion(info.tag, BuildConfig.VERSION_NAME)) {
                        UpdateCheckState.Available(info)
                    } else {
                        UpdateCheckState.UpToDate(info.tag)
                    }
                },
                onFailure = { UpdateCheckState.Failed },
            )
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding(),
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberSaveableScrollState("settingsRoot"))
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Settings",
                color = t.ink,
                fontSize = 31.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            // Exit lives here on Settings itself, in the spot the
            // gear occupies on every other screen.
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = "Exit app" }
                    .clickable(interactionSource = exitInteraction, indication = null) { showExitConfirm = true },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer {
                            scaleX = exitScale
                            scaleY = exitScale
                        }
                        .clip(CircleShape)
                        .background(t.card)
                        .border(1.dp, t.rule, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    LogoutIcon(20.dp, t.ink)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Language, appearance and the fine print. Everything stays on this device.",
            color = t.inkMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )

        SectionHeader("LANGUAGE")
        SettingsGroupCard {
            GroupNavRow("Language", languageMeta, onOpenLanguage)
            Hairline(t.rule)
            GroupNavRow("Voice & sound", "Rate and voice for spoken words", onOpenVoice)
        }

        SectionHeader("MORE")
        SettingsGroupCard {
            GroupNavRow("Phrase translator", "Search the lines your story taught you", onOpenTranslator)
            Hairline(t.rule)
            GroupNavRow("Travel cards", "Big lines to show, tap to hear", onOpenTravel)
            Hairline(t.rule)
            GroupNavRow("World Heritage", "Every UNESCO site worldwide, offline", onOpenHeritage)
            Hairline(t.rule)
            GroupNavRow("Dictation", "Hear a story line, type it in German", onOpenDictation)
            Hairline(t.rule)
            GroupNavRow("Word dictionary", "Every course word, its episode and example", onOpenDictionary)
            Hairline(t.rule)
            GroupNavRow("Number drills", "Hear German numbers, tap the digits", onOpenNumbers)
            Hairline(t.rule)
            GroupNavRow("Letters", "Trace a to z, ä ö ü ß and digraphs", onOpenLetters)
            Hairline(t.rule)
            GroupNavRow("Pattern shelf", "The one pattern from each episode", onOpenPatterns)
            Hairline(t.rule)
            GroupNavRow("Find my level", "Ten questions, a suggested starting episode", onOpenPlacement)
            Hairline(t.rule)
            GroupNavRow("Companion messages", "Every line your companion speaks, in order", onOpenCompanion)
            Hairline(t.rule)
            GroupNavRow("Culture cards", "Small notes tucked under each pattern", onOpenCulture)
            Hairline(t.rule)
            GroupNavRow("Catch-up recaps", "Refresh an episode's pattern and chunks", onOpenRecaps)
            Hairline(t.rule)
            GroupNavRow("Real-world missions", "Use this week's chunks out in the world", onOpenMissions)
            Hairline(t.rule)
            GroupNavRow("Pass and play", "Two players, one phone, one scene", onOpenPassPlay)
            Hairline(t.rule)
            GroupNavRow("Post-credits lines", "The closing line of every episode", onOpenPostCredits)
            Hairline(t.rule)
            GroupNavRow("Your choices", "Every story choice you have made", onOpenYourChoices)
            Hairline(t.rule)
            GroupNavRow("Story map", "Every episode by station, at a glance", onOpenStoryMap)
            Hairline(t.rule)
            GroupNavRow("Seasonal specials", "Lines where the seasons speak", onOpenSeasonal)
            Hairline(t.rule)
            GroupNavRow("Place discoveries", "Real places your story visits", onOpenPlaces)
        }

        SectionHeader("APPEARANCE")
        // Palette capsules: 2x2 grid, tap applies instantly. No
        // names, the selected capsule carries the accent ring.
        LexPalettes.all.chunked(2).forEachIndexed { rowIndex, chunk ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                chunk.forEach { palette ->
                    val isSelected = palette.id == selectedPalette.id
                    val capInteraction = remember { MutableInteractionSource() }
                    val capPressed by capInteraction.collectIsPressedAsState()
                    val capScale by animateFloatAsState(
                        targetValue = if (capPressed) 0.97f else 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                        label = "paletteCapsulePress",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .graphicsLayer {
                                scaleX = capScale
                                scaleY = capScale
                            }
                            .semantics { contentDescription = palette.displayName }
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.card.copy(alpha = 0.82f))
                            .border(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected) t.accent1 else t.rule,
                                RoundedCornerShape(999.dp),
                            )
                            .selectable(
                                selected = isSelected,
                                interactionSource = capInteraction,
                                indication = null,
                                role = Role.RadioButton,
                            ) { onSelectPalette(palette) },
                        contentAlignment = Alignment.Center,
                    ) {
                        // Colour dots inside the pill, as on the
                        // picker rows: bg + the three accents.
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(palette.bg, palette.accent1, palette.accent2, palette.accent3)
                                .forEach { dot ->
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(dot)
                                            .border(1.dp, t.rule, CircleShape),
                                    )
                                }
                        }
                    }
                }
                if (chunk.size < 2) Spacer(Modifier.weight(1f))
            }
            if (rowIndex < LexPalettes.all.chunked(2).lastIndex) Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = "TEXT SIZE",
            color = t.inkMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            listOf(1f to "Standard", 1.15f to "Large", 1.3f to "Extra large").forEach { (scale, label) ->
                val selected = textScale == scale
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = label }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) t.accent1 else t.card)
                        .border(1.dp, if (selected) t.accent1 else t.rule, RoundedCornerShape(999.dp))
                        .clickable { onSelectTextScale(scale) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (selected) t.paper else t.inkMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                    )
                }
            }
        }

        SectionHeader("SUPPORT")
        SettingsGroupCard {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "If you enjoy LexKraft, buy me a coffee:",
                color = t.inkMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(12.dp))
            val bmcInteraction = remember { MutableInteractionSource() }
            val bmcPressed by bmcInteraction.collectIsPressedAsState()
            val bmcScale by animateFloatAsState(
                targetValue = if (bmcPressed) 0.95f else 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "bmcPress",
            )
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.bmc_button),
                    contentDescription = "Buy me a coffee",
                    modifier = Modifier
                        .width(182.dp)
                        .aspectRatio(1090f / 306f)
                        .graphicsLayer {
                            scaleX = bmcScale
                            scaleY = bmcScale
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(interactionSource = bmcInteraction, indication = null) {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://buymeacoffee.com/kedhartech"))
                            )
                        },
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        SectionHeader("ABOUT")
        SettingsGroupCard {
            DeveloperRow()
            Hairline(t.rule)
            Text(
                text = "LexKraft ${BuildConfig.VERSION_NAME}",
                color = t.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 14.dp),
            )
            Hairline(t.rule)
            AboutLinkRow("What's new", onOpenWhatsNew)
            Hairline(t.rule)
            AboutLinkRow("Export progress", onExportProgress)
            Hairline(t.rule)
            AboutLinkRow("Check for updates") {
                startUpdateCheck()
            }
            Hairline(t.rule)
            AboutLinkRow("GitHub") {
                openUrl("https://github.com/kedharsairam/lexkraft")
            }
            Hairline(t.rule)
            AboutLinkRow("Privacy policy", onOpenPrivacy)
            Hairline(t.rule)
            AboutLinkRow("Open-source licences", onOpenLicences)
        }

        SectionHeader("DANGER ZONE")
        SettingsGroupCard {
            ResetProgressRow(onResetProgress)
        }
        Spacer(Modifier.height(84.dp))
    }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(72.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(androidx.compose.ui.graphics.Color.Transparent, t.paper)
                    )
                ),
        )
        if (showExitConfirm) {
            ExitConfirmDialog(
                onDismiss = { showExitConfirm = false },
                onConfirm = {
                    showExitConfirm = false
                    (context as? ComponentActivity)?.finish()
                },
            )
        }
        when (val s = updateState) {
            UpdateCheckState.Idle -> Unit
            UpdateCheckState.Checking -> CheckingUpdatesDialog(
                onDismiss = {
                    updateJob?.cancel()
                    updateState = UpdateCheckState.Idle
                },
            )
            is UpdateCheckState.UpToDate -> UpdateInfoDialog(
                title = "You're up to date",
                body = "LexKraft ${BuildConfig.VERSION_NAME} is the latest version.",
                confirmLabel = "OK",
                showCancel = false,
                onDismiss = { updateState = UpdateCheckState.Idle },
                onConfirm = { updateState = UpdateCheckState.Idle },
            )
            is UpdateCheckState.Available -> UpdateInfoDialog(
                title = "Update available",
                body = "Version ${s.info.tag.removePrefix("v")} is available. " +
                    "You are on ${BuildConfig.VERSION_NAME}.",
                confirmLabel = "Open release",
                showCancel = true,
                onDismiss = { updateState = UpdateCheckState.Idle },
                onConfirm = {
                    updateState = UpdateCheckState.Idle
                    openUrl(s.info.htmlUrl)
                },
            )
            UpdateCheckState.Failed -> UpdateInfoDialog(
                title = "Couldn't check for updates",
                body = "Check your connection and try again.",
                confirmLabel = "Retry",
                showCancel = true,
                onDismiss = { updateState = UpdateCheckState.Idle },
                onConfirm = { startUpdateCheck() },
            )
        }
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable ColumnScope.() -> Unit) {
    val t = LocalInstrument.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(t.card.copy(alpha = 0.82f))
            .border(1.dp, t.rule, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        content()
    }
}

@Composable
private fun GroupNavRow(title: String, subtitle: String, onClick: () -> Unit) {
    val t = LocalInstrument.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "groupNavPress",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = t.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = t.inkMuted, fontSize = 12.sp)
        }
        Spacer(Modifier.width(12.dp))
        ChevronRightIcon(18.dp, t.inkMuted)
    }
}


@Composable
private fun AboutLinkRow(title: String, onClick: () -> Unit) {
    val t = LocalInstrument.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "aboutLinkPress",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = t.ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        ChevronRightIcon(18.dp, t.inkMuted)
    }
}

@Composable
internal fun SectionHeader(text: String) {
    val t = LocalInstrument.current
    Text(
        text = text,
        color = t.inkMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(top = 22.dp, bottom = 10.dp),
    )
}

@Composable
internal fun SettingsRowShell(
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val t = LocalInstrument.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(20.dp))
            .then(if (selected) Modifier.background(t.card) else Modifier)
            .border(if (selected) 2.dp else 1.dp, if (selected) t.accent1 else t.rule, RoundedCornerShape(20.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}

@Composable
private fun SettingsNavRow(title: String, subtitle: String, onClick: () -> Unit) {
    val t = LocalInstrument.current
    SettingsRowShell(onClick = onClick) {
        Column(Modifier.weight(1f)) {
            Text(title, color = t.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = t.inkMuted, fontSize = 12.sp)
        }
        Spacer(Modifier.width(12.dp))
        ChevronRightIcon(18.dp, t.inkMuted)
    }
}

@Composable
internal fun InfoRow(title: String, value: String) {
    val t = LocalInstrument.current
    // Two-line layout (title over value, full width): side-by-side
    // title/value crushed long titles mid-word whenever the value
    // ran long. Same column pattern as DeveloperRow.
    SettingsRowShell {
        Column(Modifier.weight(1f)) {
            Text(title, color = t.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = value,
                color = t.inkMuted,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun DeveloperRow() {
    val t = LocalInstrument.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.github_avatar),
            contentDescription = null,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp)),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("Kedhar", color = t.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("Developer & Designer", color = t.inkMuted, fontSize = 12.sp)
        }
    }
}

@Composable
internal fun SettingsSubHeader(kicker: String, onBack: () -> Unit, onGear: () -> Unit) {
    val t = LocalInstrument.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleBackButton(onBack)
        Spacer(Modifier.width(12.dp))
        Text(
            text = kicker,
            color = t.inkMuted,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        GearButton(onGear)
    }
}
