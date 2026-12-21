package com.kedharsairam.lexkraft.ui

import com.kedharsairam.lexkraft.LexViewModel
import com.kedharsairam.lexkraft.NavState
import com.kedharsairam.lexkraft.NavStateSaver
import com.kedharsairam.lexkraft.isForward
import com.kedharsairam.lexkraft.Dest
import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.kedharsairam.lexkraft.ui.HomeScreen
import com.kedharsairam.lexkraft.ui.LanguagesScreen
import com.kedharsairam.lexkraft.ui.LicencesScreen
import com.kedharsairam.lexkraft.ui.PrivacyScreen
import com.kedharsairam.lexkraft.ui.LANGUAGE_CATALOGUE
import com.kedharsairam.lexkraft.ui.LanguageEntry
import com.kedharsairam.lexkraft.ui.SettingsScreen
import com.kedharsairam.lexkraft.ui.VoiceScreen
import com.kedharsairam.lexkraft.ui.nativeLanguageName
import com.kedharsairam.lexkraft.ui.MeterScreen
import com.kedharsairam.lexkraft.ui.UnitScreen
import com.kedharsairam.lexkraft.ui.theme.LexPalettes
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.LocalReducedMotion
import com.kedharsairam.lexkraft.ui.theme.LexKraftTheme
import com.kedharsairam.lexkraft.ui.WarningTriangleIcon
import com.kedharsairam.lexkraft.ui.BottomTabBar
import com.kedharsairam.lexkraft.ui.HeritageScreen
import com.kedharsairam.lexkraft.ui.DictationScreen
import com.kedharsairam.lexkraft.ui.DictionaryScreen
import com.kedharsairam.lexkraft.ui.LettersScreen
import com.kedharsairam.lexkraft.ui.NumberDrillsScreen
import com.kedharsairam.lexkraft.ui.PatternShelfScreen
import com.kedharsairam.lexkraft.ui.PlacementScreen
import com.kedharsairam.lexkraft.ui.WhatsNewScreen
import com.kedharsairam.lexkraft.ui.TranslatorScreen
import com.kedharsairam.lexkraft.ui.TravelScreen
import com.kedharsairam.lexkraft.ui.CreatorScreen
import com.kedharsairam.lexkraft.ui.PhrasesScreen
import com.kedharsairam.lexkraft.ui.ReviewScreen
import com.kedharsairam.lexkraft.ui.CompanionScreen
import com.kedharsairam.lexkraft.ui.SessionScreen
import com.kedharsairam.lexkraft.ui.CultureScreen
import com.kedharsairam.lexkraft.ui.MissionsScreen
import com.kedharsairam.lexkraft.ui.PassPlayScreen
import com.kedharsairam.lexkraft.ui.RecapsScreen
import com.kedharsairam.lexkraft.ui.PostCreditsScreen
import com.kedharsairam.lexkraft.ui.SeasonalScreen
import com.kedharsairam.lexkraft.ui.StoryMapScreen
import com.kedharsairam.lexkraft.ui.PlacesScreen
import com.kedharsairam.lexkraft.ui.YourChoicesScreen
import com.kedharsairam.lexkraft.ui.FirstRunScreen

/**
 * App composition root: theme, navigation state, and destination
 * routing. Kept out of [com.kedharsairam.lexkraft.MainActivity],
 * which now only creates the ViewModel and calls setContent.
 */
@SuppressLint("ContextCastToActivity") // AppRoot is only hosted by MainActivity
@androidx.compose.runtime.Composable
fun AppRoot(vm: LexViewModel) {
            // Every colourway is dark; system bar icons follow that, always.
            val palette = LexPalettes.byId(vm.paletteId)

            val activityWindow = (LocalContext.current as Activity).window
            LaunchedEffect(Unit) {
                val controller = WindowCompat.getInsetsController(activityWindow, activityWindow.decorView)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }

            LexKraftTheme(palette = palette, textScale = vm.textScale) {

                var nav by rememberSaveable(saver = NavStateSaver) { mutableStateOf(NavState()) }
                if (vm.languageId == null && nav.settingsSection == null) {
                    FirstRunScreen(
                        onPick = { entry ->
                            vm.pickLanguage(entry.id)
                            if (!vm.creatorDone) nav = nav.openCreator()
                        },
                        onOpenSettings = { nav = nav.openSettings("root") },
                    )
                    return@LexKraftTheme
                }
                val languageEntry = LANGUAGE_CATALOGUE.firstOrNull { it.id == vm.languageId }
                    ?: LANGUAGE_CATALOGUE.first()
                val assetFileName = languageEntry.assetFileName ?: "german.json"
                // Defined loading state: the ViewModel parses the asset off
                // the main thread; LoadingCourse shows until it lands (or
                // LoadFailure if it throws). null = not settled yet.
                LaunchedEffect(assetFileName) { vm.loadCourse(assetFileName) }
                val loaded = vm.loadedCourse
                val course = loaded?.getOrNull()
                if (loaded == null) {
                    LoadingCourse()
                } else if (course == null) {
                    LoadFailure(onRetry = { vm.retryLoad() })
                } else {
                    val done = vm.done
                    val speaker = vm.speakerFor(course)

                    // Reading meter: vocabulary forms from finished units,
                    // priced against the measured frequency curve. Counted
                    // only for units with every leaf marked done.
                    val report = remember(course, done) { vm.meterReport(course) }

                    // -1 = home. Otherwise index into course.units.
                    var openLeaf by rememberSaveable { mutableIntStateOf(1) }
                    // Hoisted so the trail keeps its scroll position across
                    // tab switches (saveable-in-screen does not survive the
                    // AnimatedContent branch swap reliably).
                    val homeScrollState = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
                    // Leaf scroll, keyed by unit+leaf: preserved across tab
                    // switches, reset when the leaf changes.
                    val leafScrollState = rememberSaveable(
                        key = "leaf-${nav.openUnit}-$openLeaf",
                        saver = ScrollState.Saver,
                    ) { ScrollState(0) }

                    // Direction-aware screen transitions: forward into a
                    // unit/meter/palette, back out to the trail.
                    val reducedMotion = LocalReducedMotion.current
                    val dest: Dest = nav.dest(course.units.size, hasReport = report != null)
                    // System back pops the in-app stack instead of exiting:
                    // sub-settings -> parent section -> Home tab; unit ->
                    // trail; other tabs -> Home tab. Only Home itself exits.
                    BackHandler(enabled = dest != Dest.Home) {
                        nav = nav.onBack(course.units.size, hasReport = report != null)
                    }

                    AnimatedContent(
                        targetState = dest,
                        modifier = Modifier.fillMaxSize(),
                        transitionSpec = {
                            // Stack pushes/pops slide by depth.
                            val forward = isForward(initialState, targetState)
                            val fadeEnter = fadeIn(tween(if (reducedMotion) 0 else 240, easing = FastOutSlowInEasing))
                            val fadeExit = fadeOut(tween(if (reducedMotion) 0 else 180))
                            val enter = if (forward) {
                                fadeEnter + slideInHorizontally(tween(if (reducedMotion) 0 else 240, easing = FastOutSlowInEasing)) { if (reducedMotion) 0 else it / 4 }
                            } else {
                                fadeEnter + slideInHorizontally(tween(if (reducedMotion) 0 else 240, easing = FastOutSlowInEasing)) { if (reducedMotion) 0 else -it / 4 }
                            }
                            val exit = if (forward) {
                                fadeExit + slideOutHorizontally(tween(if (reducedMotion) 0 else 180)) { if (reducedMotion) 0 else -it / 8 }
                            } else {
                                fadeExit + slideOutHorizontally(tween(if (reducedMotion) 0 else 180)) { if (reducedMotion) 0 else it / 8 }
                            }
                            enter togetherWith exit using SizeTransform(clip = false)
                        },
                        label = "screen",
                    ) { destState ->
                        when (destState) {
                            Dest.Review -> ReviewScreen(course = course, done = done, speaker = speaker, schedule = vm.reviewSchedule, onGrade = { term, good -> vm.gradeReview(term, good) })
                            Dest.Session -> SessionScreen(course = course, done = done, onOpenLeaf = { unitIndex, leafIndex -> nav = nav.openUnitAt(unitIndex); openLeaf = leafIndex }, onOpenPractice = { nav = nav.openSettings(it) }, onOpenReview = { nav = nav.openReview() })
                            Dest.Phrases -> PhrasesScreen(course = course, done = done, speaker = speaker)
                            Dest.Creator -> CreatorScreen(
                                initial = vm.creatorProfile,
                                onDone = { profile ->
                                    vm.saveCreator(profile)
                                    nav = nav.closeCreator()
                                },
                            )
                            is Dest.SettingsDest -> when (destState.section) {
                                "language" -> LanguagesScreen(
                                    course = course,
                                    onBack = { nav = nav.openSettings("root") },
                                    onGear = { nav = nav.openSettings("root") },
                                    onSelectLanguage = { entry: LanguageEntry ->
                                        vm.pickLanguage(entry.id)
                                    },
                                )
                                "privacy" -> PrivacyScreen(onBack = { nav = nav.openSettings("root") }, onGear = { nav = nav.openSettings("root") })
                                "licences" -> LicencesScreen(onBack = { nav = nav.openSettings("root") }, onGear = { nav = nav.openSettings("root") })
                                "translator" -> TranslatorScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "heritage" -> HeritageScreen(speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "travel" -> TravelScreen(speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "dictation" -> DictationScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "dictionary" -> DictionaryScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") }, schedule = vm.reviewSchedule)
                                "numbers" -> NumberDrillsScreen(speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "letters" -> LettersScreen(speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "patterns" -> PatternShelfScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "companion" -> CompanionScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "culture" -> CultureScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "recaps" -> RecapsScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "missions" -> MissionsScreen(course = course, speaker = speaker, store = vm.missionStore, onBack = { nav = nav.openSettings("root") })
                                "passplay" -> PassPlayScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "postcredits" -> PostCreditsScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "storymap" -> StoryMapScreen(course = course, done = done, onOpenUnit = { nav = nav.openUnitAt(it) }, onBack = { nav = nav.openSettings("root") })
                                "seasonal" -> SeasonalScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "places" -> PlacesScreen(course = course, speaker = speaker, homeCity = vm.creatorProfile?.city, onBack = { nav = nav.openSettings("root") })
                                "yourchoices" -> YourChoicesScreen(course = course, choices = vm.choices, speaker = speaker, onBack = { nav = nav.openSettings("root") })
                                "placement" -> PlacementScreen(course = course, speaker = speaker, onBack = { nav = nav.openSettings("root") }, onOpenUnit = { nav = nav.openUnitAt(it) })
                                "whatsnew" -> WhatsNewScreen(onBack = { nav = nav.openSettings("root") })
                                "voice" -> VoiceScreen(
                                    speaker = speaker,
                                    locale = course.locale,
                                    onBack = { nav = nav.openSettings("root") },
                                    onGear = { nav = nav.openSettings("root") },
                                    onRateChange = { vm.saveRate(it) },
                                    onVoiceChange = { vm.saveVoiceName(it) },
                                    castAssignments = vm.castAssignments,
                                    onCastChange = { key, voiceName -> vm.setCast(key, voiceName) },
                                )
                                else -> {
                                    val exportContext = LocalContext.current
                                    SettingsScreen(
                                    languageMeta = "${nativeLanguageName(course.language, course.locale)} \u00b7 ${course.units.size} of ${course.units.firstOrNull()?.totalUnits ?: 60} units",
                                    selectedPalette = palette,
                                    onSelectPalette = { chosen ->
                                        vm.selectPalette(chosen)
                                    },
                                    onOpenLanguage = { nav = nav.openSettings("language") },
                                    onOpenVoice = { nav = nav.openSettings("voice") },
                                    onOpenPrivacy = { nav = nav.openSettings("privacy") },
                                    onOpenLicences = { nav = nav.openSettings("licences") },
                                    onResetProgress = { vm.resetProgress() },
                                    onOpenTranslator = { nav = nav.openSettings("translator") },
                                    onOpenHeritage = { nav = nav.openSettings("heritage") },
                                    onOpenTravel = { nav = nav.openSettings("travel") },
                                    onOpenDictation = { nav = nav.openSettings("dictation") },
                                    onOpenDictionary = { nav = nav.openSettings("dictionary") },
                                    onOpenNumbers = { nav = nav.openSettings("numbers") },
                                    onOpenLetters = { nav = nav.openSettings("letters") },
                                    onOpenPatterns = { nav = nav.openSettings("patterns") },
                                    onOpenPlacement = { nav = nav.openSettings("placement") },
                                    onOpenCompanion = { nav = nav.openSettings("companion") },
                                    onOpenCulture = { nav = nav.openSettings("culture") },
                                    onOpenRecaps = { nav = nav.openSettings("recaps") },
                                    onOpenMissions = { nav = nav.openSettings("missions") },
                                    onOpenPassPlay = { nav = nav.openSettings("passplay") },
                                    onOpenPostCredits = { nav = nav.openSettings("postcredits") },
                                    onOpenStoryMap = { nav = nav.openSettings("storymap") },
                                    onOpenSeasonal = { nav = nav.openSettings("seasonal") },
                                    onOpenPlaces = { nav = nav.openSettings("places") },
                                    onOpenYourChoices = { nav = nav.openSettings("yourchoices") },
                                    onOpenWhatsNew = { nav = nav.openSettings("whatsnew") },
                                    textScale = vm.textScale,
                                    onSelectTextScale = { vm.selectTextScale(it) },
                                    onExportProgress = {
                                        val totalLeaves = course.units.sumOf { it.leaves.size }
                                        val doneEpisodes = course.units.count { unit ->
                                            (1..unit.leaves.size).all { leaf -> done.contains("${unit.id}:$leaf") }
                                        }
                                        val text = "LexKraft progress\n" +
                                            "Language: ${course.language}\n" +
                                            "Leaves done: ${done.size} of $totalLeaves\n" +
                                            "Episodes finished: $doneEpisodes of ${course.units.size}\n" +
                                            "Made on your device. Nothing was sent anywhere by LexKraft."
                                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(android.content.Intent.EXTRA_SUBJECT, "LexKraft progress")
                                            putExtra(android.content.Intent.EXTRA_TEXT, text)
                                        }
                                        runCatching {
                                            exportContext.startActivity(
                                                android.content.Intent.createChooser(intent, "Export progress")
                                            )
                                        }
                                    },
                                )
                                }
                            }
                            Dest.Meter -> report?.let { MeterScreen(report = it, onBack = { nav = nav.closeMeter() }, onGear = { nav = nav.openSettings("root") }) }
                            Dest.Home -> HomeScreen(
                                course = course,
                                done = done,
                                scrollState = homeScrollState,
                                report = report,
                                onOpenUnit = { unitIndex, leafIndex ->
                                    nav = nav.openUnitAt(unitIndex)
                                    openLeaf = leafIndex
                                },
                                onOpenSettings = { nav = nav.openSettings("root") },
                                onOpenMeter = { nav = nav.openMeter() },
                                onOpenSession = { nav = nav.openSession() },
                                showLanguageHint = !vm.languageHintSeen,
                                onDismissLanguageHint = { vm.dismissLanguageHint() },
                            )
                            is Dest.UnitDest -> {
                                val unit = course.units[destState.index]
                                UnitScreen(
                                    unit = unit,
                                    initialLeaf = openLeaf,
                                    scrollState = leafScrollState,
                                    done = done,
                                    onLeafDoneChange = { leafIndex, isDone ->
                                        vm.setLeafDone(unit.id, leafIndex, isDone)
                                    },
                                    onBack = { nav = nav.closeUnit() },
                                    onGear = { nav = nav.openSettings("root") },
                                    speaker = speaker,
                                    choices = vm.choices,
                                    onChoiceMade = { scope, option -> vm.makeChoice(scope, option) },
                                    countryCode = vm.countryCode,
                                    reasonCode = vm.reasonCode,
                                )
                            }
                        }
                    }
                    if (dest == Dest.Home || dest == Dest.Review || dest == Dest.Phrases) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = androidx.compose.ui.Alignment.BottomCenter,
                        ) {
                            BottomTabBar(
                                selected = when (dest) {
                                    Dest.Review -> "review"
                                    Dest.Phrases -> "phrases"
                                    else -> "home"
                                },
                                onHome = { nav = nav.goHomeTab() },
                                onReview = { nav = nav.openReview() },
                                onPhrases = { nav = nav.openPhrases() },
                                onSettings = { nav = nav.openSettings("root") },
                            )
                        }
                    }
                }
            }
}

@androidx.compose.runtime.Composable
private fun LoadingCourse() {
    val t = LocalInstrument.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = t.accent1,
                strokeWidth = 3.dp,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Loading your course",
                color = t.ink,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Reading the lessons stored on this device.",
                color = t.inkMuted,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun LoadFailure(onRetry: () -> Unit) {
    val t = LocalInstrument.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(t.card.copy(alpha = 0.82f))
                    .border(1.dp, t.rule, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                WarningTriangleIcon(34.dp, t.danger, t.card)
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Course data failed to load",
                color = t.ink,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Something went wrong reading the lessons stored on this device. Your progress is untouched, try again.",
                color = t.inkMuted,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            val retryInteraction = remember { MutableInteractionSource() }
            val retryPressed by retryInteraction.collectIsPressedAsState()
            val retryScale by animateFloatAsState(
                targetValue = if (retryPressed) 0.97f else 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "retryPress",
            )
            Row(
                modifier = Modifier
                    .widthIn(min = 160.dp)
                    .height(50.dp)
                    .graphicsLayer {
                        scaleX = retryScale
                        scaleY = retryScale
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(t.accent1, t.accent2)))
                    .clickable(interactionSource = retryInteraction, indication = null) { onRetry() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Retry", color = t.onAccent, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
