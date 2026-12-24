package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PalaceViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = PalaceStorage(application)
    private val _uiState = MutableStateFlow(PalaceUiState())
    val uiState: StateFlow<PalaceUiState> = _uiState.asStateFlow()

    val gameEngine = KitchenGameEngine()
    private val foleySoundEngine = FoleySoundEngine(application)
    private var findItSpeakJob: Job? = null

    private val ttsManager = TtsManager(application) { isReady, isSpeaking, errorMessage ->
        _uiState.update { state ->
            state.copy(
                isTtsReady = isReady,
                isTtsSpeaking = isSpeaking,
                ttsError = errorMessage
            )
        }
    }

    init {
        val saved = storage.load()
        foleySoundEngine.setMuted(saved.isSfxMuted)
        gameEngine.targetAtmosphere = saved.atmosphere
        gameEngine.onRoomChanged(saved.currentRoomId)
        _uiState.update { state ->
            state.copy(
                currentRoomId = saved.currentRoomId,
                progressMap = saved.progressMap,
                streak = saved.streak,
                isSfxMuted = saved.isSfxMuted,
                atmosphere = saved.atmosphere
            )
        }
    }

    // --- 10-Room House Pathway Navigation ---

    fun openHousePathway() {
        _uiState.update { it.copy(showHousePathwaySheet = true) }
    }

    fun dismissHousePathway() {
        _uiState.update { it.copy(showHousePathwaySheet = false) }
    }

    fun selectRoom(roomId: Int) {
        val state = _uiState.value
        val targetRoom = state.rooms.find { it.id == roomId } ?: return
        if (targetRoom.id == state.currentRoomId) {
            _uiState.update { it.copy(showHousePathwaySheet = false) }
            return
        }

        findItSpeakJob?.cancel()
        ttsManager.stop()
        gameEngine.onRoomChanged(targetRoom.id)
        storage.saveCurrentRoomId(targetRoom.id)

        val currentMode = state.mode
        _uiState.update { current ->
            current.copy(
                currentRoomId = targetRoom.id,
                selectedExploreLocusId = null,
                showHousePathwaySheet = false,
                statusNotice = "${targetRoom.title} · ${targetRoom.spanishTitle}"
            )
        }

        when (currentMode) {
            PalaceMode.EXPLORE -> Unit
            PalaceMode.WALK_RECALL -> startWalkSession(filter = defaultWalkFilter())
            PalaceMode.FIND_IT -> startFindItSession()
        }
    }

    fun goToNextRoom() {
        val next = _uiState.value.nextRoom ?: return
        selectRoom(next.id)
    }

    fun goToPreviousRoom() {
        val prev = _uiState.value.previousRoom ?: return
        selectRoom(prev.id)
    }

    fun selectMode(mode: PalaceMode) {
        if (mode == _uiState.value.mode) return
        findItSpeakJob?.cancel()
        ttsManager.stop()
        when (mode) {
            PalaceMode.EXPLORE -> {
                _uiState.update { state ->
                    state.copy(
                        mode = PalaceMode.EXPLORE,
                        statusNotice = null
                    )
                }
            }

            PalaceMode.WALK_RECALL -> {
                startWalkSession(filter = defaultWalkFilter())
            }

            PalaceMode.FIND_IT -> {
                startFindItSession()
            }
        }
    }

    fun cycleAtmosphere() {
        val next = _uiState.value.atmosphere.next()
        gameEngine.targetAtmosphere = next
        storage.saveAtmosphere(next)
        _uiState.update { state ->
            state.copy(atmosphere = next)
        }
    }

    /**
     * Direct 3D fixture tap:
     * - Explore: triggers spring physics, particles, and foley SFX.
     * - Walk & Recall: triggers hint or replays prop action once revealed.
     * - Find It: checks whether the learner located the spoken Spanish landmark.
     */
    fun onFurnitureTapped(locusId: Int) {
        val state = _uiState.value
        val locus = state.loci.find { it.id == locusId } ?: return

        when (state.mode) {
            PalaceMode.EXPLORE -> {
                val sound = gameEngine.triggerObject(locusId, forceActive = false)
                foleySoundEngine.play(sound)
                val actionFeedback = when (locusId) {
                    1 -> if (gameEngine.doorOpen) "Door opened · Tap Pin #1 to study" else "Door closed"
                    2 -> if (gameEngine.fridgeOpen) "Fridge opened · Cold hum active" else "Fridge closed"
                    3 -> "Chair shifted · Tap Pin #3 to study"
                    4 -> if (gameEngine.windowOpen) "Window opened · Breeze entering" else "Window closed"
                    5 -> "Dining table · Tap Pin #5 to study"
                    6 -> "Chef's knife · Tap Pin #6 to study"
                    7 -> if (gameEngine.stoveLit) "Burner lit · Copper pot warming" else "Burner off"
                    8 -> "Cobalt platter · Tap Pin #8 to study"
                    9 -> if (gameEngine.sinkRunning) "Tap running · Basin filling" else "Tap turned off"
                    10 -> if (gameEngine.coffeeWarm) "Espresso poured · Stoneware warm" else "Mug resting"
                    else -> "${locus.landmark} · Tap Pin #${locus.roomOrder} to study"
                }
                _uiState.update { it.copy(statusNotice = actionFeedback) }
            }

            PalaceMode.WALK_RECALL -> {
                if (locusId == state.walkSession.activeLocusId) {
                    if (state.walkSession.isAnswerRevealed) {
                        val sound = gameEngine.triggerObject(locusId, forceActive = false)
                        foleySoundEngine.play(sound)
                    } else {
                        showWalkHint()
                    }
                }
            }

            PalaceMode.FIND_IT -> {
                handleFindItFixtureTap(locus)
            }
        }
    }

    fun openExplorePin(locusId: Int) {
        val sound = gameEngine.triggerObject(locusId, forceActive = true)
        foleySoundEngine.play(sound)
        _uiState.update { state ->
            state.copy(
                selectedExploreLocusId = locusId,
                statusNotice = null
            )
        }
    }

    fun replayObjectAction(locusId: Int) {
        val sound = gameEngine.triggerObject(locusId, forceActive = false)
        foleySoundEngine.play(sound)
    }

    fun dismissExploreSheet() {
        ttsManager.stop()
        _uiState.update { it.copy(selectedExploreLocusId = null) }
    }

    fun toggleExploreVisualAids() {
        _uiState.update { it.copy(showExploreVisualAids = !it.showExploreVisualAids) }
    }

    fun toggleSfxMuted() {
        val nextMuted = !_uiState.value.isSfxMuted
        foleySoundEngine.setMuted(nextMuted)
        storage.saveSfxMuted(nextMuted)
        _uiState.update {
            it.copy(
                isSfxMuted = nextMuted,
                statusNotice = if (nextMuted) "Sound effects muted" else "Sound effects on"
            )
        }
    }

    fun saveCustomMemoryHook(locusId: Int, hookText: String?) {
        val cleaned = hookText?.trim()?.takeIf { it.isNotEmpty() }
        val currentState = _uiState.value
        val existing = currentState.progressMap[locusId] ?: LocusProgress(locusId)
        val updated = existing.copy(customMemoryHook = cleaned)
        val updatedMap = currentState.progressMap.toMutableMap().apply {
            put(locusId, updated)
        }
        storage.save(updatedMap, currentState.streak)
        _uiState.update {
            it.copy(
                progressMap = updatedMap,
                statusNotice = if (cleaned != null) "Personal memory hook saved" else "Default memory hook restored"
            )
        }
    }

    fun toggleMastered(locusId: Int) {
        val currentState = _uiState.value
        val existing = currentState.progressMap[locusId] ?: LocusProgress(locusId)
        val updated = if (!existing.mastered) {
            SrsScheduler.evaluate(existing, locusId, RecallGrade.GOT_IT)
        } else {
            existing.copy(
                repetitions = 0,
                intervalMinutes = 0L,
                nextReviewTimestamp = 0L
            )
        }

        val updatedMap = currentState.progressMap.toMutableMap().apply {
            put(locusId, updated)
        }
        storage.save(updatedMap, currentState.streak)
        _uiState.update { it.copy(progressMap = updatedMap) }
    }

    fun startWalkSession(filter: WalkFilter = _uiState.value.walkSession.filter) {
        findItSpeakJob?.cancel()
        val state = _uiState.value
        val nowMs = System.currentTimeMillis()
        val dueIds = state.loci
            .filter { SrsScheduler.isDue(state.progressMap[it.id], nowMs) }
            .map { it.id }
        val newIds = state.loci
            .filter { (state.progressMap[it.id]?.repetitions ?: 0) == 0 }
            .map { it.id }

        val effectiveFilter = when (filter) {
            WalkFilter.DUE -> if (dueIds.isNotEmpty()) WalkFilter.DUE else WalkFilter.ALL
            WalkFilter.UNMASTERED -> if (newIds.isNotEmpty()) WalkFilter.UNMASTERED else WalkFilter.ALL
            WalkFilter.ALL -> WalkFilter.ALL
        }

        val queue = when (effectiveFilter) {
            WalkFilter.DUE -> dueIds
            WalkFilter.UNMASTERED -> newIds
            WalkFilter.ALL -> state.loci.map { it.id }
        }

        ttsManager.stop()
        gameEngine.resetInteractiveStatesForRecall()
        _uiState.update { current ->
            current.copy(
                mode = PalaceMode.WALK_RECALL,
                selectedExploreLocusId = null,
                statusNotice = null,
                walkSession = WalkSessionState(
                    queue = queue,
                    currentIndex = 0,
                    isHintShown = false,
                    isAnswerRevealed = false,
                    selectedGenderGuess = null,
                    isCompleted = queue.isEmpty(),
                    filter = effectiveFilter,
                    sessionGotItCount = 0,
                    requeuedIds = emptySet(),
                    totalInitialStops = queue.size
                )
            )
        }
    }

    fun selectWalkGenderGuess(gender: NounGender) {
        _uiState.update { state ->
            if (state.walkSession.isAnswerRevealed) state
            else state.copy(
                walkSession = state.walkSession.copy(selectedGenderGuess = gender)
            )
        }
    }

    fun showWalkHint() {
        val activeId = _uiState.value.walkSession.activeLocusId ?: return
        val sound = gameEngine.triggerObject(activeId, forceActive = true)
        foleySoundEngine.play(sound)
        _uiState.update { state ->
            state.copy(
                walkSession = state.walkSession.copy(isHintShown = true),
                statusNotice = null
            )
        }
    }

    fun revealWalkAnswer() {
        val activeId = _uiState.value.walkSession.activeLocusId
        if (activeId != null && !_uiState.value.walkSession.isHintShown) {
            val sound = gameEngine.triggerObject(activeId, forceActive = true)
            foleySoundEngine.play(sound)
        }
        _uiState.update { state ->
            state.copy(
                walkSession = state.walkSession.copy(
                    isHintShown = true,
                    isAnswerRevealed = true
                ),
                statusNotice = null
            )
        }
    }

    fun gradeWalkLocus(grade: RecallGrade) {
        val currentState = _uiState.value
        val session = currentState.walkSession
        val activeId = session.activeLocusId ?: return
        val roomOrder = currentState.loci.find { it.id == activeId }?.roomOrder ?: activeId

        val existing = currentState.progressMap[activeId]
        val updatedProgress = SrsScheduler.evaluate(existing, activeId, grade)
        val updatedMap = currentState.progressMap.toMutableMap().apply {
            put(activeId, updatedProgress)
        }

        ttsManager.stop()
        gameEngine.resetInteractiveStatesForRecall()

        if (grade == RecallGrade.STILL_FUZZY) {
            val resetStreak = 0
            storage.save(updatedMap, resetStreak)
            val updatedQueue = session.queue + activeId
            val nextIndex = session.currentIndex + 1

            _uiState.update { state ->
                state.copy(
                    progressMap = updatedMap,
                    streak = resetStreak,
                    statusNotice = "Queued Pin #$roomOrder for the end of this walk",
                    walkSession = session.copy(
                        queue = updatedQueue,
                        currentIndex = nextIndex,
                        isHintShown = false,
                        isAnswerRevealed = false,
                        selectedGenderGuess = null,
                        isCompleted = false,
                        requeuedIds = session.requeuedIds + activeId
                    )
                )
            }
        } else {
            val nextStreak = currentState.streak + 1
            storage.save(updatedMap, nextStreak)
            foleySoundEngine.playStreakHarmonic(nextStreak)

            val nextIndex = session.currentIndex + 1
            val completed = nextIndex >= session.queue.size

            _uiState.update { state ->
                state.copy(
                    progressMap = updatedMap,
                    streak = nextStreak,
                    statusNotice = null,
                    walkSession = session.copy(
                        currentIndex = nextIndex,
                        isHintShown = false,
                        isAnswerRevealed = false,
                        selectedGenderGuess = null,
                        isCompleted = completed,
                        sessionGotItCount = session.sessionGotItCount + 1,
                        requeuedIds = session.requeuedIds - activeId
                    )
                )
            }
        }
    }

    // --- Find It Spatial Listening Mode ---

    fun startFindItSession(usePhrasePrompt: Boolean = _uiState.value.findItSession.usePhrasePrompt) {
        findItSpeakJob?.cancel()
        ttsManager.stop()
        gameEngine.resetInteractiveStatesForRecall()

        val shuffledIds = _uiState.value.loci.map { it.id }.shuffled()
        val firstLocus = shuffledIds.firstOrNull()?.let { id ->
            _uiState.value.loci.find { it.id == id }
        }

        _uiState.update { state ->
            state.copy(
                mode = PalaceMode.FIND_IT,
                selectedExploreLocusId = null,
                statusNotice = null,
                findItSession = FindItSessionState(
                    queue = shuffledIds,
                    currentIndex = 0,
                    usePhrasePrompt = usePhrasePrompt,
                    isSpotlightHintActive = false,
                    lastMatchedLocusId = null,
                    lastWrongLocusId = null,
                    firstTryHits = 0,
                    hadMissOnCurrent = false,
                    isCompleted = shuffledIds.isEmpty()
                )
            )
        }

        if (firstLocus != null) {
            speakFindItTarget(firstLocus, usePhrasePrompt, delayMs = 260L)
        }
    }

    fun setFindItPromptType(usePhrase: Boolean) {
        val current = _uiState.value
        if (current.findItSession.usePhrasePrompt == usePhrase) return
        _uiState.update { state ->
            state.copy(
                findItSession = state.findItSession.copy(usePhrasePrompt = usePhrase)
            )
        }
        current.activeFindItLocus?.let { target ->
            speakFindItTarget(target, usePhrase, delayMs = 0L)
        }
    }

    fun replayFindItAudio() {
        val state = _uiState.value
        val target = state.activeFindItLocus ?: return
        speakFindItTarget(target, state.findItSession.usePhrasePrompt, delayMs = 0L)
    }

    fun activateFindItSpotlightHint() {
        val targetId = _uiState.value.findItSession.targetLocusId ?: return
        val sound = gameEngine.triggerObject(targetId, forceActive = true)
        foleySoundEngine.play(sound, volume = 0.65f)
        _uiState.update { state ->
            state.copy(
                findItSession = state.findItSession.copy(isSpotlightHintActive = true)
            )
        }
    }

    private fun handleFindItFixtureTap(tappedLocus: LocusItem) {
        val state = _uiState.value
        val session = state.findItSession
        val targetId = session.targetLocusId ?: return

        if (tappedLocus.id == targetId) {
            val foley = gameEngine.triggerObject(tappedLocus.id, forceActive = true)
            foleySoundEngine.play(foley, volume = 0.85f)

            val nextStreak = state.streak + 1
            foleySoundEngine.playStreakHarmonic(nextStreak)
            storage.save(state.progressMap, nextStreak)

            val nextFirstTry = if (!session.hadMissOnCurrent) session.firstTryHits + 1 else session.firstTryHits
            val nextIndex = session.currentIndex + 1
            val completed = nextIndex >= session.queue.size

            _uiState.update { current ->
                current.copy(
                    streak = nextStreak,
                    statusNotice = "${tappedLocus.spanishFull} · ${tappedLocus.landmark}",
                    findItSession = session.copy(
                        currentIndex = nextIndex,
                        isSpotlightHintActive = false,
                        lastMatchedLocusId = tappedLocus.id,
                        lastWrongLocusId = null,
                        firstTryHits = nextFirstTry,
                        hadMissOnCurrent = false,
                        isCompleted = completed
                    )
                )
            }

            if (!completed) {
                val nextTargetId = session.queue[nextIndex]
                val nextTarget = state.loci.find { it.id == nextTargetId }
                if (nextTarget != null) {
                    speakFindItTarget(nextTarget, session.usePhrasePrompt, delayMs = 950L)
                }
            }
        } else {
            gameEngine.triggerWrongGuessNudge()
            foleySoundEngine.play(FoleySound.SOFT_NUDGE, volume = 0.7f)
            _uiState.update { current ->
                current.copy(
                    statusNotice = "That is the ${tappedLocus.landmark.lowercase()} — listen again",
                    findItSession = session.copy(
                        lastWrongLocusId = tappedLocus.id,
                        hadMissOnCurrent = true
                    )
                )
            }
        }
    }

    private fun speakFindItTarget(locus: LocusItem, usePhrase: Boolean, delayMs: Long) {
        findItSpeakJob?.cancel()
        val spokenText = if (usePhrase) locus.exampleSpanish else locus.spanishFull
        if (delayMs <= 0L) {
            ttsManager.speak(spokenText)
        } else {
            findItSpeakJob = viewModelScope.launch {
                delay(delayMs)
                if (_uiState.value.mode == PalaceMode.FIND_IT && !_uiState.value.findItSession.isCompleted) {
                    ttsManager.speak(spokenText)
                }
            }
        }
    }

    fun speakSpanish(text: String) {
        ttsManager.speak(text)
    }

    fun clearStatusNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    private fun defaultWalkFilter(): WalkFilter {
        val state = _uiState.value
        return if (state.dueCount in 1 until state.loci.size) {
            WalkFilter.DUE
        } else {
            WalkFilter.ALL
        }
    }

    override fun onCleared() {
        super.onCleared()
        findItSpeakJob?.cancel()
        ttsManager.shutdown()
        foleySoundEngine.release()
    }
}
