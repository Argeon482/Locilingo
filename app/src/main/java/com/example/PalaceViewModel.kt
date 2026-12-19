package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.TimeUnit

class PalaceViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = PalaceStorage(application)
    private val _uiState = MutableStateFlow(PalaceUiState())
    val uiState: StateFlow<PalaceUiState> = _uiState.asStateFlow()

    val gameEngine = KitchenGameEngine()
    private val foleySoundEngine = FoleySoundEngine(application)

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
        _uiState.update { state ->
            state.copy(
                progressMap = saved.progressMap,
                streak = saved.streak,
                isSfxMuted = saved.isSfxMuted
            )
        }
    }

    fun selectMode(mode: PalaceMode) {
        if (mode == _uiState.value.mode) return
        ttsManager.stop()
        if (mode == PalaceMode.WALK_RECALL) {
            startWalkSession(filter = defaultWalkFilter())
        } else {
            _uiState.update { state ->
                state.copy(
                    mode = PalaceMode.EXPLORE,
                    statusNotice = null
                )
            }
        }
    }

    /**
     * Direct furniture tap on the 2D kitchen canvas: triggers the prop's spring physics action,
     * particle burst, and synthesized foley sound effect anytime!
     */
    fun onFurnitureTapped(locusId: Int) {
        val state = _uiState.value
        val locus = state.loci.find { it.id == locusId } ?: return

        if (state.mode == PalaceMode.EXPLORE) {
            val sound = gameEngine.triggerObject(locusId, forceActive = false)
            foleySoundEngine.play(sound)
            val actionFeedback = when (locusId) {
                1 -> if (gameEngine.doorOpen) "Door swung open · Tap Pin #1 to study" else "Door closed"
                2 -> if (gameEngine.windowOpen) "Window opened · Fresh vent breeze!" else "Window closed"
                3 -> if (gameEngine.fridgeOpen) "Fridge humming · Icy chill!" else "Fridge closed"
                4 -> if (gameEngine.stoveLit) "Stove lit · Giant pot simmering!" else "Stove off"
                5 -> if (gameEngine.sinkRunning) "Sink running · Scrubbing dishes!" else "Sink turned off"
                6 -> if (gameEngine.coffeeWarm) "Hot coffee poured · Warm palms!" else "Coffee mug resting"
                else -> "${locus.landmark} · Tap Pin #${locus.id} to study"
            }
            _uiState.update { it.copy(statusNotice = actionFeedback) }
        } else if (locusId == state.walkSession.activeLocusId) {
            if (state.walkSession.isAnswerRevealed) {
                val sound = gameEngine.triggerObject(locusId, forceActive = false)
                foleySoundEngine.play(sound)
            } else {
                showWalkHint()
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

    fun toggleMastered(locusId: Int) {
        val currentState = _uiState.value
        val existing = currentState.progressMap[locusId] ?: LocusProgress(locusId)
        val nowMastered = !existing.mastered
        val nextCount = if (nowMastered) existing.reviewCount + 1 else existing.reviewCount
        val nextTimestamp = if (nowMastered) {
            computeNextReviewTimestamp(nextCount)
        } else {
            System.currentTimeMillis()
        }

        val updatedMap = currentState.progressMap.toMutableMap().apply {
            put(
                locusId,
                existing.copy(
                    mastered = nowMastered,
                    nextReviewTimestamp = nextTimestamp,
                    reviewCount = nextCount
                )
            )
        }
        storage.save(updatedMap, currentState.streak)
        _uiState.update { it.copy(progressMap = updatedMap) }
    }

    fun startWalkSession(filter: WalkFilter = _uiState.value.walkSession.filter) {
        val state = _uiState.value
        val unmasteredIds = state.loci
            .filter { state.progressMap[it.id]?.mastered != true }
            .map { it.id }

        val effectiveFilter = if (filter == WalkFilter.UNMASTERED && unmasteredIds.isEmpty()) {
            WalkFilter.ALL
        } else {
            filter
        }

        val queue = when (effectiveFilter) {
            WalkFilter.ALL -> state.loci.map { it.id }
            WalkFilter.UNMASTERED -> unmasteredIds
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
                    isCompleted = queue.isEmpty(),
                    filter = effectiveFilter,
                    sessionGotItCount = 0,
                    requeuedIds = emptySet(),
                    totalInitialStops = queue.size
                )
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

    fun markWalkGotIt() {
        val currentState = _uiState.value
        val session = currentState.walkSession
        val activeId = session.activeLocusId ?: return

        val existing = currentState.progressMap[activeId] ?: LocusProgress(activeId)
        val nextReviewCount = existing.reviewCount + 1
        val updatedProgress = existing.copy(
            mastered = true,
            nextReviewTimestamp = computeNextReviewTimestamp(nextReviewCount),
            reviewCount = nextReviewCount
        )
        val updatedMap = currentState.progressMap.toMutableMap().apply {
            put(activeId, updatedProgress)
        }
        val nextStreak = currentState.streak + 1
        storage.save(updatedMap, nextStreak)

        val nextIndex = session.currentIndex + 1
        val completed = nextIndex >= session.queue.size

        ttsManager.stop()
        gameEngine.resetInteractiveStatesForRecall()
        _uiState.update { state ->
            state.copy(
                progressMap = updatedMap,
                streak = nextStreak,
                statusNotice = null,
                walkSession = session.copy(
                    currentIndex = nextIndex,
                    isHintShown = false,
                    isAnswerRevealed = false,
                    isCompleted = completed,
                    sessionGotItCount = session.sessionGotItCount + 1,
                    requeuedIds = session.requeuedIds - activeId
                )
            )
        }
    }

    fun markWalkStillFuzzy() {
        val currentState = _uiState.value
        val session = currentState.walkSession
        val activeId = session.activeLocusId ?: return

        val existing = currentState.progressMap[activeId] ?: LocusProgress(activeId)
        val updatedProgress = existing.copy(
            mastered = false,
            nextReviewTimestamp = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(10)
        )
        val updatedMap = currentState.progressMap.toMutableMap().apply {
            put(activeId, updatedProgress)
        }
        val resetStreak = 0
        storage.save(updatedMap, resetStreak)

        val updatedQueue = session.queue + activeId
        val nextIndex = session.currentIndex + 1

        ttsManager.stop()
        gameEngine.resetInteractiveStatesForRecall()
        _uiState.update { state ->
            state.copy(
                progressMap = updatedMap,
                streak = resetStreak,
                statusNotice = "Queued Pin #$activeId for the end of this walk",
                walkSession = session.copy(
                    queue = updatedQueue,
                    currentIndex = nextIndex,
                    isHintShown = false,
                    isAnswerRevealed = false,
                    isCompleted = false,
                    requeuedIds = session.requeuedIds + activeId
                )
            )
        }
    }

    fun speakSpanish(text: String) {
        ttsManager.speak(text)
    }

    fun clearStatusNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    private fun defaultWalkFilter(): WalkFilter = WalkFilter.ALL

    private fun computeNextReviewTimestamp(reviewCount: Int): Long {
        val days = when {
            reviewCount <= 1 -> 1L
            reviewCount == 2 -> 3L
            reviewCount == 3 -> 7L
            else -> 14L
        }
        return System.currentTimeMillis() + TimeUnit.DAYS.toMillis(days)
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
        foleySoundEngine.release()
    }
}
