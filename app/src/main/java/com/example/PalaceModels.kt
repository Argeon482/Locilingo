package com.example

enum class NounGender(val article: String) {
    MASCULINE("el"),
    FEMININE("la")
}

enum class PalaceMode {
    EXPLORE,
    WALK_RECALL
}

enum class WalkFilter {
    ALL,
    UNMASTERED
}

data class LocusItem(
    val id: Int,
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
    val mastered: Boolean = false,
    val nextReviewTimestamp: Long = 0L,
    val reviewCount: Int = 0
)

data class WalkSessionState(
    val queue: List<Int> = emptyList(),
    val currentIndex: Int = 0,
    val isHintShown: Boolean = false,
    val isAnswerRevealed: Boolean = false,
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

data class PalaceUiState(
    val loci: List<LocusItem> = PalaceData.kitchenLoci,
    val progressMap: Map<Int, LocusProgress> = emptyMap(),
    val streak: Int = 0,
    val mode: PalaceMode = PalaceMode.EXPLORE,
    val showExploreVisualAids: Boolean = true,
    val isSfxMuted: Boolean = false,
    val selectedExploreLocusId: Int? = null,
    val walkSession: WalkSessionState = WalkSessionState(),
    val isTtsReady: Boolean = false,
    val isTtsSpeaking: Boolean = false,
    val ttsError: String? = null,
    val statusNotice: String? = null
) {
    val masteredCount: Int
        get() = loci.count { progressMap[it.id]?.mastered == true }

    val unmasteredCount: Int
        get() = loci.size - masteredCount

    val selectedExploreLocus: LocusItem?
        get() = loci.find { it.id == selectedExploreLocusId }

    val activeWalkLocus: LocusItem?
        get() = walkSession.activeLocusId?.let { activeId -> loci.find { it.id == activeId } }

    fun isMastered(locusId: Int): Boolean = progressMap[locusId]?.mastered == true
}
