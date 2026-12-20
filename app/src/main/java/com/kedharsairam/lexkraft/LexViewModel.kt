package com.kedharsairam.lexkraft

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.CourseDoc
import com.kedharsairam.lexkraft.core.content.CourseRepository
import com.kedharsairam.lexkraft.core.creator.CreatorProfile
import com.kedharsairam.lexkraft.core.creator.CreatorStore
import com.kedharsairam.lexkraft.core.content.formsInFinishedUnits
import com.kedharsairam.lexkraft.core.coverage.CoverageRepository
import com.kedharsairam.lexkraft.core.coverage.MeterReport
import com.kedharsairam.lexkraft.core.progress.LanguageStore
import com.kedharsairam.lexkraft.core.progress.PaletteStore
import com.kedharsairam.lexkraft.core.progress.ProgressStore
import com.kedharsairam.lexkraft.core.progress.VoiceStore
import com.kedharsairam.lexkraft.ui.theme.LexPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * App-level state holder: selected language and colourway, the loaded
 * course, leaf progress, the reading-meter report, and the TTS speaker.
 *
 * Survives configuration changes and owns the speaker's lifecycle
 * (shutdown in [onCleared]) instead of tying it to a composition branch.
 * Navigation and scroll state stay in the composition (rememberSaveable),
 * where process-death saving already works. All persistence still goes
 * through the synchronous-commit stores, so a process kill loses nothing
 * the learner has marked.
 */
class LexViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val paletteStore = PaletteStore(appContext)
    private val languageStore = LanguageStore(appContext)
    private val voiceStore = VoiceStore(appContext)
    private val creatorStore = CreatorStore(appContext)
    private val reviewStore = com.kedharsairam.lexkraft.core.progress.ReviewStore(appContext)
    private val choiceStore = com.kedharsairam.lexkraft.core.progress.ChoiceStore(appContext)

    /** Story identity; null until the learner finishes character setup. */
    var creatorProfile by mutableStateOf(creatorStore.load())
        private set

    val creatorDone: Boolean get() = creatorProfile != null

    /** JOB or STUDY from the creator reason. */
    val reasonCode: String
        get() = if (creatorProfile?.reason?.contains("tud", ignoreCase = true) == true) "STUDY" else "JOB"

    /** DE, AT or CH from the creator city (legacy English names included). */
    val countryCode: String
        get() = when (creatorProfile?.city) {
            "Wien", "Vienna" -> "AT"
            "Zürich", "Zurich" -> "CH"
            else -> "DE"
        }

    var paletteId by mutableStateOf(paletteStore.load())
        private set

    var textScale by mutableStateOf(paletteStore.loadTextScale())
        private set

    var choices by mutableStateOf(choiceStore.loadAll())
        private set

    fun makeChoice(scope: String, option: Int) {
        choiceStore.save(scope, option)
        choices = choices + (scope to option)
    }

    var reviewSchedule by mutableStateOf(reviewStore.loadAll())
        private set

    fun gradeReview(term: String, good: Boolean) {
        val next = reviewStore.grade(term, good, System.currentTimeMillis())
        reviewSchedule = reviewSchedule + (term to next)
    }

    var packEnabled by mutableStateOf(voiceStore.loadPackEnabled())
        private set

    var packCastAssignments by mutableStateOf(voiceStore.loadPackCast())
        private set

    fun applyPackCast(key: String, voiceId: String?) {
        voiceStore.savePackCast(key, voiceId)
        packCastAssignments = if (voiceId == null) {
            packCastAssignments - key
        } else {
            packCastAssignments + (key to voiceId)
        }
        speakerInstance?.loadPackCast(packCastAssignments)
    }

    /** Bundled-voice defaults from the creator profile: the
     * protagonist follows the chosen gender, the companion the
     * other bundled voice. */
    private fun packDefaults(): Pair<String, String> {
        val female = creatorProfile?.gender?.contains("fem", ignoreCase = true) == true
        val you = if (female) "kerstin" else "thorsten"
        val companion = if (female) "thorsten" else "kerstin"
        return you to companion
    }

    fun applyPackEnabled(on: Boolean) {
        voiceStore.savePackEnabled(on)
        packEnabled = on
        speakerInstance?.applyPackEnabled(on)
    }

    var castAssignments by mutableStateOf(
        voiceStore.loadCast(com.kedharsairam.lexkraft.audio.MAIN_CAST.map { it.key })
    )
        private set

    var languageId by mutableStateOf(languageStore.load())
        private set

    // Per-language progress: switching languages swaps the store and
    // reloads its done set, so each course keeps its own marks.
    private var progressStore = ProgressStore.forLanguage(appContext, languageId)

    var done by mutableStateOf(progressStore.loadDone())
        private set

    var languageHintSeen by mutableStateOf(languageStore.hasSeenLanguageHint())
        private set

    /** null = still loading; success carries the course, failure the error. */
    var loadedCourse by mutableStateOf<Result<CourseDoc>?>(null)
        private set

    private var loadingFor: String? = null
    private var loadedFile: String? = null
    private var speakerInstance: Speaker? = null
    private var speakerLocale: String? = null

    fun pickLanguage(id: String) {
        languageStore.save(id)
        languageId = id
        progressStore = ProgressStore.forLanguage(appContext, id)
        done = progressStore.loadDone()
    }

    fun saveCreator(profile: CreatorProfile) {
        creatorStore.save(profile)
        creatorProfile = profile
        speakerInstance?.setCompanionName(profile.companionName)
        speakerInstance?.loadPackDefaults(
            if (profile.gender.contains("fem", ignoreCase = true)) "kerstin" else "thorsten",
            if (profile.gender.contains("fem", ignoreCase = true)) "thorsten" else "kerstin",
        )
        val fileName = loadedFile ?: loadingFor ?: return
        loadedFile = null
        loadCourse(fileName)
    }

    fun dismissLanguageHint() {
        languageStore.markLanguageHintSeen()
        languageHintSeen = true
    }

    fun selectPalette(palette: LexPalette) {
        paletteId = palette.id
        paletteStore.save(palette.id)
    }

    fun selectTextScale(scale: Float) {
        textScale = scale
        paletteStore.saveTextScale(scale)
    }

    fun saveRate(rate: Float) = voiceStore.saveRate(rate)

    fun saveVoiceName(name: String?) = voiceStore.saveVoiceName(name)

    fun setCast(key: String, voiceName: String?) {
        voiceStore.saveCast(key, voiceName)
        castAssignments = if (voiceName == null) {
            castAssignments - key
        } else {
            castAssignments + (key to voiceName)
        }
        speakerInstance?.loadCast(castAssignments)
    }

    fun loadCourse(fileName: String) {
        if (fileName == loadingFor) return
        if (fileName == loadedFile && loadedCourse?.isSuccess == true) return
        loadingFor = fileName
        loadedCourse = null
        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    // Defaults guarantee placeholders never reach the screen,
                    // even if setup was skipped before saving a profile.
                    CourseRepository.load(appContext.assets, fileName, creatorProfile ?: CreatorProfile())
                }
            }
            loadedCourse = result
            loadingFor = null
            if (result.isSuccess) {
                loadedFile = fileName
                speakerFor(result.getOrThrow())
            }
        }
    }

    fun retryLoad() {
        val fileName = loadingFor ?: loadedFile ?: return
        loadedFile = null
        loadCourse(fileName)
    }

    /** The speaker for [course]'s locale, created once and reused. */
    fun speakerFor(course: CourseDoc): Speaker {
        val existing = speakerInstance
        if (existing != null && speakerLocale == course.locale) return existing
        existing?.shutdown()
        return Speaker(
            appContext,
            course.locale,
            initialRate = voiceStore.loadRate(),
            initialVoiceName = voiceStore.loadVoiceName(),
        ).also {
            it.loadCast(castAssignments)
            it.applyPackEnabled(packEnabled)
            it.loadPackCast(packCastAssignments)
            packDefaults().let { (you, companion) -> it.loadPackDefaults(you, companion) }
            it.setCompanionName((creatorProfile ?: com.kedharsairam.lexkraft.core.creator.CreatorProfile()).companionName)
            speakerInstance = it
            speakerLocale = course.locale
        }
    }

    /** Reading meter for [course] at the current [done] state, or null if the curve asset is unreadable. */
    fun meterReport(course: CourseDoc): MeterReport? = runCatching {
        val repo = CoverageRepository(appContext.assets)
        val lang = course.locale.substringBefore('-').lowercase()
        val code = repo.available().firstOrNull { it.startsWith(lang) } ?: lang
        repo.meter(code).report(formsInFinishedUnits(course, done))
    }.getOrNull()

    fun setLeafDone(unitId: String, leafIndex: Int, isDone: Boolean) {
        val key = "$unitId:$leafIndex"
        done = if (isDone) done + key else done - key
        progressStore.saveDone(done)
    }

    fun resetProgress() {
        done = emptySet()
        progressStore.saveDone(done)
    }

    override fun onCleared() {
        speakerInstance?.shutdown()
        speakerInstance = null
        super.onCleared()
    }
}
