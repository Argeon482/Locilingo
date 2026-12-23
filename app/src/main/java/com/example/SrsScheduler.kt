package com.example

import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong

/**
 * Offline SM-2-inspired Spaced Repetition scheduler for LociLingo.
 * Tracks ease factor, interval growth, lapses, due state, and smooth memory strength decay.
 */
object SrsScheduler {

    private const val MIN_EASE = 1.3f
    private const val MAX_EASE = 3.0f
    private const val MINUTES_PER_HOUR = 60L
    private const val MINUTES_PER_DAY = 1440L

    fun evaluate(
        current: LocusProgress?,
        locusId: Int,
        grade: RecallGrade,
        nowMs: Long = System.currentTimeMillis()
    ): LocusProgress {
        val base = current ?: LocusProgress(locusId = locusId)
        return when (grade) {
            RecallGrade.STILL_FUZZY -> {
                val nextEase = (base.easeFactor - 0.20f).coerceAtLeast(MIN_EASE)
                val nextIntervalMin = 10L
                base.copy(
                    repetitions = 0,
                    easeFactor = nextEase,
                    intervalMinutes = nextIntervalMin,
                    lastReviewedTimestamp = nowMs,
                    nextReviewTimestamp = nowMs + TimeUnit.MINUTES.toMillis(nextIntervalMin),
                    lapses = base.lapses + 1
                )
            }

            RecallGrade.GOT_IT -> {
                val nextIntervalMin = computeIntervalMinutes(base, RecallGrade.GOT_IT)
                base.copy(
                    repetitions = base.repetitions + 1,
                    easeFactor = base.easeFactor.coerceIn(MIN_EASE, MAX_EASE),
                    intervalMinutes = nextIntervalMin,
                    lastReviewedTimestamp = nowMs,
                    nextReviewTimestamp = nowMs + TimeUnit.MINUTES.toMillis(nextIntervalMin)
                )
            }

            RecallGrade.EASY -> {
                val nextEase = (base.easeFactor + 0.15f).coerceAtMost(MAX_EASE)
                val nextIntervalMin = computeIntervalMinutes(base, RecallGrade.EASY)
                base.copy(
                    repetitions = base.repetitions + 1,
                    easeFactor = nextEase,
                    intervalMinutes = nextIntervalMin,
                    lastReviewedTimestamp = nowMs,
                    nextReviewTimestamp = nowMs + TimeUnit.MINUTES.toMillis(nextIntervalMin)
                )
            }
        }
    }

    fun isDue(progress: LocusProgress?, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (progress == null || progress.repetitions == 0) return true
        return progress.nextReviewTimestamp <= nowMs
    }

    fun isOverdueLearned(progress: LocusProgress?, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (progress == null || progress.repetitions == 0) return false
        return progress.nextReviewTimestamp <= nowMs
    }

    /**
     * Computes visual memory strength in 0.0f..1.0f for the hairline pin arc and study sheet meter.
     * Decays gracefully as the review deadline approaches and passes.
     */
    fun memoryStrength(progress: LocusProgress?, nowMs: Long = System.currentTimeMillis()): Float {
        if (progress == null || progress.repetitions == 0) return 0f

        val baseCeiling = when (progress.repetitions) {
            1 -> 0.58f
            2 -> 0.78f
            3 -> 0.90f
            else -> 1.0f
        }
        val intervalMs = TimeUnit.MINUTES.toMillis(progress.intervalMinutes.coerceAtLeast(10L))
        val elapsedMs = (nowMs - progress.lastReviewedTimestamp).coerceAtLeast(0L)
        val ratio = elapsedMs.toFloat() / intervalMs.toFloat()

        return when {
            ratio <= 0.6f -> baseCeiling
            ratio <= 1.0f -> {
                val decay = (ratio - 0.6f) / 0.4f
                (baseCeiling - decay * 0.25f).coerceAtLeast(0.28f)
            }
            else -> {
                val overdue = ((ratio - 1.0f) * 0.18f).coerceAtMost(0.32f)
                (baseCeiling - 0.25f - overdue).coerceAtLeast(0.18f)
            }
        }
    }

    fun formatIntervalPreview(progress: LocusProgress?, grade: RecallGrade): String {
        if (grade == RecallGrade.STILL_FUZZY) return "Retry"
        val base = progress ?: LocusProgress(locusId = 0)
        return formatMinutes(computeIntervalMinutes(base, grade))
    }

    fun formatStatusLabel(progress: LocusProgress?, nowMs: Long = System.currentTimeMillis()): String {
        if (progress == null || progress.repetitions == 0) {
            return "New · Ready to anchor"
        }
        val remainingMs = progress.nextReviewTimestamp - nowMs
        if (remainingMs <= 0L) {
            return "Due now · Refresh anchor"
        }
        val remainingMin = TimeUnit.MILLISECONDS.toMinutes(remainingMs).coerceAtLeast(1L)
        val tier = when {
            memoryStrength(progress, nowMs) >= 0.80f -> "Strong"
            memoryStrength(progress, nowMs) >= 0.50f -> "Building"
            else -> "Fading"
        }
        return "$tier · Next in ${formatMinutes(remainingMin)}"
    }

    private fun computeIntervalMinutes(base: LocusProgress, grade: RecallGrade): Long {
        return when (grade) {
            RecallGrade.STILL_FUZZY -> 10L
            RecallGrade.GOT_IT -> when (base.repetitions) {
                0 -> MINUTES_PER_DAY
                1 -> MINUTES_PER_DAY * 3L
                else -> (base.intervalMinutes.coerceAtLeast(MINUTES_PER_DAY) * base.easeFactor)
                    .roundToLong()
                    .coerceAtLeast(MINUTES_PER_DAY * 4L)
            }
            RecallGrade.EASY -> when (base.repetitions) {
                0 -> MINUTES_PER_DAY * 4L
                1 -> MINUTES_PER_DAY * 7L
                else -> (base.intervalMinutes.coerceAtLeast(MINUTES_PER_DAY * 3L) * base.easeFactor * 1.3f)
                    .roundToLong()
                    .coerceAtLeast(MINUTES_PER_DAY * 8L)
            }
        }
    }

    private fun formatMinutes(minutes: Long): String {
        return when {
            minutes < MINUTES_PER_HOUR -> "${minutes}m"
            minutes < MINUTES_PER_DAY -> "${(minutes / MINUTES_PER_HOUR).coerceAtLeast(1L)}h"
            else -> "${(minutes / MINUTES_PER_DAY).coerceAtLeast(1L)}d"
        }
    }
}
