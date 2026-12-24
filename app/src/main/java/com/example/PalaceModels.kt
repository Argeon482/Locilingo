package com.example

enum class NounGender(val article: String) {
    MASCULINE("el"),
    FEMININE("la")
}

enum class PalaceMode {
    EXPLORE,
    WALK_RECALL,
    FIND_IT
}

enum class WalkFilter {
    DUE,
    UNMASTERED,
    ALL
}

enum class RoomAtmosphere {
    MORNING,
    GOLDEN_HOUR,
    CANDLELIT_DUSK;

    fun next(): RoomAtmosphere = when (this) {
        MORNING -> GOLDEN_HOUR
        GOLDEN_HOUR -> CANDLELIT_DUSK
        CANDLELIT_DUSK -> MORNING
    }
}

enum class RecallGrade {
    STILL_FUZZY,
    GOT_IT,
    EASY
}

data class PalaceRoom(
    val id: Int,
    val title: String,
    val spanishTitle: String,
    val floorLabel: String,
    val pathwayNote: String,
    val loci: List<LocusItem>
)

data class LocusItem(
    val id: Int,
    val roomId: Int,
    val roomOrder: Int,
    val landmark: String,
    val normalizedX: Float,
    val normalizedY: Float,
    val spanishFull: String,
    val english: String,
    val gender: NounGender,
    val memoryHook: String,
    val hookKeyword: String,
    val exampleSpanish: String,
    val exampleEnglish: String
) {
    val article: String
        get() = gender.article

    val nounWithoutArticle: String
        get() = spanishFull.removePrefix("${gender.article} ").trim()
}

data class LocusProgress(
    val locusId: Int,
    val repetitions: Int = 0,
    val easeFactor: Float = 2.5f,
    val intervalMinutes: Long = 0L,
    val lastReviewedTimestamp: Long = 0L,
    val nextReviewTimestamp: Long = 0L,
    val lapses: Int = 0,
    val customMemoryHook: String? = null
) {
    val mastered: Boolean
        get() = repetitions >= 1
}

data class WalkSessionState(
    val queue: List<Int> = emptyList(),
    val currentIndex: Int = 0,
    val isHintShown: Boolean = false,
    val isAnswerRevealed: Boolean = false,
    val selectedGenderGuess: NounGender? = null,
    val isCompleted: Boolean = false,
    val filter: WalkFilter = WalkFilter.ALL,
    val sessionGotItCount: Int = 0,
    val requeuedIds: Set<Int> = emptySet(),
    val totalInitialStops: Int = 0
) {
    val activeLocusId: Int?
        get() = if (!isCompleted && currentIndex in queue.indices) queue[currentIndex] else null

    val currentStepNumber: Int
        get() = (currentIndex + 1).coerceAtMost(queue.size.coerceAtLeast(1))
}

data class FindItSessionState(
    val queue: List<Int> = emptyList(),
    val currentIndex: Int = 0,
    val usePhrasePrompt: Boolean = false,
    val isSpotlightHintActive: Boolean = false,
    val lastMatchedLocusId: Int? = null,
    val lastWrongLocusId: Int? = null,
    val firstTryHits: Int = 0,
    val hadMissOnCurrent: Boolean = false,
    val isCompleted: Boolean = false
) {
    val targetLocusId: Int?
        get() = if (!isCompleted && currentIndex in queue.indices) queue[currentIndex] else null

    val currentRoundNumber: Int
        get() = (currentIndex + 1).coerceAtMost(queue.size.coerceAtLeast(1))
}

data class PalaceUiState(
    val rooms: List<PalaceRoom> = PalaceData.houseRooms,
    val currentRoomId: Int = 1,
    val progressMap: Map<Int, LocusProgress> = emptyMap(),
    val streak: Int = 0,
    val mode: PalaceMode = PalaceMode.EXPLORE,
    val atmosphere: RoomAtmosphere = RoomAtmosphere.MORNING,
    val showExploreVisualAids: Boolean = true,
    val isSfxMuted: Boolean = false,
    val showHousePathwaySheet: Boolean = false,
    val selectedExploreLocusId: Int? = null,
    val walkSession: WalkSessionState = WalkSessionState(),
    val findItSession: FindItSessionState = FindItSessionState(),
    val isTtsReady: Boolean = false,
    val isTtsSpeaking: Boolean = false,
    val ttsError: String? = null,
    val statusNotice: String? = null
) {
    val nowMs: Long
        get() = System.currentTimeMillis()

    val currentRoom: PalaceRoom
        get() = rooms.find { it.id == currentRoomId } ?: rooms.first()

    val loci: List<LocusItem>
        get() = currentRoom.loci

    val allLoci: List<LocusItem>
        get() = PalaceData.allLoci

    val currentRoomIndex: Int
        get() = rooms.indexOfFirst { it.id == currentRoomId }.coerceAtLeast(0)

    val hasNextRoom: Boolean
        get() = currentRoomIndex < rooms.lastIndex

    val hasPreviousRoom: Boolean
        get() = currentRoomIndex > 0

    val nextRoom: PalaceRoom?
        get() = rooms.getOrNull(currentRoomIndex + 1)

    val previousRoom: PalaceRoom?
        get() = rooms.getOrNull(currentRoomIndex - 1)

    val masteredCount: Int
        get() = loci.count { SrsScheduler.memoryStrength(progressMap[it.id], nowMs) >= 0.5f }

    val totalHouseMasteredCount: Int
        get() = allLoci.count { SrsScheduler.memoryStrength(progressMap[it.id], nowMs) >= 0.5f }

    val dueCount: Int
        get() = loci.count { SrsScheduler.isDue(progressMap[it.id], nowMs) }

    val unmasteredCount: Int
        get() = loci.count { (progressMap[it.id]?.repetitions ?: 0) == 0 }

    val selectedExploreLocus: LocusItem?
        get() = loci.find { it.id == selectedExploreLocusId }

    val activeWalkLocus: LocusItem?
        get() = walkSession.activeLocusId?.let { activeId -> loci.find { it.id == activeId } }

    val activeFindItLocus: LocusItem?
        get() = findItSession.targetLocusId?.let { targetId -> loci.find { it.id == targetId } }

    fun roomMasteredCount(room: PalaceRoom): Int =
        room.loci.count { SrsScheduler.memoryStrength(progressMap[it.id], nowMs) >= 0.5f }

    fun roomDueCount(room: PalaceRoom): Int =
        room.loci.count { SrsScheduler.isDue(progressMap[it.id], nowMs) }

    fun isMastered(locusId: Int): Boolean = progressMap[locusId]?.mastered == true

    fun effectiveMemoryHook(locus: LocusItem): String {
        val custom = progressMap[locus.id]?.customMemoryHook
        return if (!custom.isNullOrBlank()) custom else locus.memoryHook
    }
}
