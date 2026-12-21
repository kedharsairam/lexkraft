package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.kedharsairam.lexkraft.core.content.CourseDoc
import com.kedharsairam.lexkraft.core.progress.ProgressStore
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument

/**
 * One entry in the curated language library. [assetFileName] is null
 * until that language's course asset ships in the APK; the row then
 * renders as forthcoming rather than switchable.
 */
data class LanguageEntry(
    val id: String,
    val locale: String,
    val nativeName: String,
    val englishName: String,
    val assetFileName: String?,
)

internal val LANGUAGE_CATALOGUE: List<LanguageEntry> = listOf(
    LanguageEntry("de", "de-DE", "Deutsch", "German", "german.json"),
    LanguageEntry("es", "es-ES", "Español", "Spanish", "spanish.json"),
    LanguageEntry("fr", "fr-FR", "Français", "French", null),
    LanguageEntry("tr", "tr-TR", "Türkçe", "Turkish", null),
    LanguageEntry("ja", "ja-JP", "日本語", "Japanese", null),
    LanguageEntry("ar", "ar", "العربية", "Arabic", null),
    LanguageEntry("it", "it-IT", "Italiano", "Italian", null),
    LanguageEntry("pt", "pt-PT", "Português", "Portuguese", null),
    LanguageEntry("nl", "nl-NL", "Nederlands", "Dutch", null),
    LanguageEntry("hi", "hi-IN", "हिन्दी", "Hindi", null),
    LanguageEntry("id", "id-ID", "Bahasa Indonesia", "Indonesian", null),
    LanguageEntry("sw", "sw-KE", "Kiswahili", "Swahili", null),
    LanguageEntry("ta", "ta-IN", "தமிழ்", "Tamil", null),
    LanguageEntry("sr", "sr-RS", "Српски", "Serbian", null),
    LanguageEntry("th", "th-TH", "ไทย", "Thai", null),
    LanguageEntry("ru", "ru-RU", "Русский", "Russian", null),
    LanguageEntry("ko", "ko-KR", "한국어", "Korean", null),
    LanguageEntry("vi", "vi-VN", "Tiếng Việt", "Vietnamese", null),
    LanguageEntry("zh", "zh-CN", "中文", "Mandarin", null),
    LanguageEntry("en", "en-GB", "English", "English", null),
)

internal fun catalogueEntryForLocale(locale: String): LanguageEntry? {
    val code = locale.lowercase().substringBefore('-').substringBefore('_')
    return LANGUAGE_CATALOGUE.firstOrNull { it.id == code }
}

/** Native display name for a course language, from its locale. */
internal fun nativeLanguageName(language: String, locale: String): String =
    catalogueEntryForLocale(locale)?.nativeName ?: language

/**
 * The language library: which curated course is on this device.
 *
 * Only courses with a bundled asset are active; the rest of the planned
 * catalogue is listed as forthcoming so the shape of the library is
 * visible before those courses ship. Entries join the active set when
 * their course asset lands (see CourseRepository).
 */
@Composable
fun LanguagesScreen(
    course: CourseDoc,
    onBack: () -> Unit,
    onGear: () -> Unit,
    onSelectLanguage: (LanguageEntry) -> Unit,
) {
    val t = LocalInstrument.current
    val context = LocalContext.current
    val totalUnits = course.units.firstOrNull()?.totalUnits ?: 60
    val code = course.locale.lowercase().substringBefore('-').substringBefore('_').uppercase().take(2)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding(),
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberSaveableScrollState("languagesScroll"))
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleBackButton(onBack)
            Spacer(Modifier.width(12.dp))
            Text(
                text = "SETTINGS · LANGUAGE",
                color = t.inkMuted,
                fontSize = 11.sp,
                letterSpacing = 1.6.sp,
                modifier = Modifier.weight(1f),
            )
            GearButton(onGear)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Language",
            color = t.ink,
            fontSize = 25.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.3).sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "One language at a time. Switching keeps your progress per language.",
            color = t.inkMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )

        Spacer(Modifier.height(20.dp))
        val activeEntry = catalogueEntryForLocale(course.locale) ?: LANGUAGE_CATALOGUE.first()
        val ordered = LANGUAGE_CATALOGUE.sortedBy { it.englishName.lowercase() }
        val availableEntries = ordered.filter { it.assetFileName != null }
        val soonEntries = ordered.filter { it.assetFileName == null }
        val sectioned = buildList {
            add("Available now" to availableEntries)
            add("Coming soon" to soonEntries)
        }
        sectioned.forEach { (sectionTitle, sectionEntries) ->
            Text(
                text = sectionTitle.uppercase(),
                color = t.inkMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            sectionEntries.forEachIndexed { index, entry ->
            val isActive = entry.id == activeEntry.id
            val selectable = !isActive && entry.assetFileName != null
            val doneCount = if (entry.assetFileName != null) {
                ProgressStore.forLanguage(context, entry.id).loadDone().size
            } else {
                0
            }
            val leavesText = when {
                doneCount == 0 -> "Not started"
                doneCount == 1 -> "1 leaf done"
                else -> "$doneCount leaves done"
            }
            LanguageRow(
                active = isActive,
                flagId = entry.id,
                name = entry.nativeName,
                meta = when {
                    isActive -> "A1-B2 · ${course.units.size}/$totalUnits units · $leavesText"
                    entry.assetFileName != null -> leavesText
                    entry.id == "es" -> "Next in the library"
                    else -> "In the library"
                },
                pill = when {
                    isActive -> "Current"
                    selectable -> "Switch"
                    else -> ""
                },
                onClick = if (selectable) ({ onSelectLanguage(entry) }) else null,
            )
            if (index < sectionEntries.lastIndex) Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(18.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "New languages join the library only when their course is finished and checked, not before.",
            color = t.inkMuted,
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
        )
        // Clears the 72dp bottom fade below, so the footer text
        // rests fully above it at max scroll.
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

    }
}

@Composable
private fun LanguageRow(
    active: Boolean,
    flagId: String,
    name: String,
    meta: String,
    pill: String,
    onClick: (() -> Unit)?,
) {
    val t = LocalInstrument.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (active) 1f else 0.75f }
            .then(
                if (active) {
                    Modifier.border(2.dp, t.accent1, RoundedCornerShape(20.dp))
                } else {
                    Modifier.border(1.dp, t.rule, RoundedCornerShape(20.dp))
                }
            )
            .clip(RoundedCornerShape(20.dp))
            .background(t.card.copy(alpha = 0.82f))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .then(
                    if (active) {
                        Modifier.border(2.dp, t.accent1, CircleShape)
                    } else {
                        Modifier.border(1.dp, t.rule, CircleShape)
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            FlagIcon(flagId, 44.dp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = t.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(meta, color = t.inkMuted, fontSize = 12.sp)
        }
        // Status pill only when there is a status to show
        // (Current/Switch); forthcoming rows carry no pill.
        if (pill.isNotBlank()) {
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .then(
                        if (active) {
                            Modifier.background(Brush.horizontalGradient(listOf(t.accent1, t.accent2)))
                        } else {
                            Modifier.border(1.dp, t.rule, RoundedCornerShape(999.dp))
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
                Text(
                    text = pill,
                    color = if (active) t.onAccent else t.inkMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}


@Composable
fun FirstRunScreen(
    onPick: (LanguageEntry) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val t = LocalInstrument.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            .verticalScroll(rememberSaveableScrollState("firstRunScroll"))
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "WELCOME TO LEXKRAFT",
                color = t.inkMuted,
                fontSize = 11.sp,
                letterSpacing = 1.6.sp,
                modifier = Modifier.weight(1f),
            )
            GearButton(onOpenSettings)
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = buildAnnotatedString {
                append("Choose your\n")
                withStyle(
                    SpanStyle(
                        brush = Brush.horizontalGradient(listOf(t.accent1, t.accent2))
                    )
                ) { append("language") }
            },
            color = t.ink,
            fontSize = 31.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "One language at a time, everything on your device. You can change this later in Settings.",
            color = t.inkMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(18.dp))
        val orderedCatalogue = LANGUAGE_CATALOGUE.sortedBy { it.englishName.lowercase() }
        // Two sections, each alphabetical on its own: shipped courses
        // first (tappable), the rest are shown as coming soon.
        val gateSections = listOf(
            "Available now" to orderedCatalogue.filter { it.assetFileName != null },
            "Coming soon" to orderedCatalogue.filter { it.assetFileName == null },
        )
        val gateFontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
        val gateColumns = if (gateFontScale >= 1.5f) 2 else 4
        gateSections.forEach { (sectionTitle, sectionEntries) ->
        Text(
            text = sectionTitle.uppercase(),
            color = t.inkMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        sectionEntries.chunked(gateColumns).forEachIndexed { rowIndex, chunk ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
            ) {
                chunk.forEach { entry ->
                    val available = entry.assetFileName != null
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                contentDescription = if (available) {
                                    "${entry.englishName}, Start"
                                } else {
                                    "${entry.englishName}, coming soon"
                                }
                            }
                            .then(if (available) Modifier.clickable { onPick(entry) } else Modifier)
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .graphicsLayer { alpha = if (available) 1f else 0.75f }
                                .clip(CircleShape)
                                .border(
                                    if (available) 2.dp else 1.dp,
                                    if (available) t.accent1 else t.rule,
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            FlagIcon(entry.id, 56.dp)
                        }
                        Spacer(Modifier.height(5.dp))
                        // Fixed 30dp slot, text centred: every row
                        // has identical pitch whether its labels
                        // wrap to one line or two.
                        Box(
                            Modifier.height((30 * gateFontScale.coerceAtMost(2f)).dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = entry.nativeName,
                                color = if (available) t.ink else t.inkMuted,
                                fontSize = 12.sp,
                                lineHeight = 15.sp,
                                fontWeight = if (available) FontWeight.SemiBold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                repeat(gateColumns - chunk.size) { Spacer(Modifier.weight(1f)) }
            }
            if (rowIndex < sectionEntries.chunked(gateColumns).lastIndex) Spacer(Modifier.height(4.dp))
        }
        Spacer(Modifier.height(18.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "German is ready. More languages join when their courses are finished and checked, not before.",
            color = t.inkMuted,
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
        )
        Spacer(Modifier.height(32.dp))
    }
}
