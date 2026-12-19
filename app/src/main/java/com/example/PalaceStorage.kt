package com.example

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

data class SavedPalaceData(
    val progressMap: Map<Int, LocusProgress>,
    val streak: Int,
    val isSfxMuted: Boolean = false
)

class PalaceStorage(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun load(): SavedPalaceData {
        val streak = prefs.getInt(KEY_STREAK, 0)
        val isSfxMuted = prefs.getBoolean(KEY_SFX_MUTED, false)
        val rawJson = prefs.getString(KEY_PROGRESS_JSON, null) ?: return SavedPalaceData(
            progressMap = emptyMap(),
            streak = streak,
            isSfxMuted = isSfxMuted
        )
        val parsed = mutableMapOf<Int, LocusProgress>()
        runCatching {
            val root = JSONObject(rawJson)
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val locusId = key.toIntOrNull() ?: continue
                val obj = root.optJSONObject(key) ?: continue
                parsed[locusId] = LocusProgress(
                    locusId = locusId,
                    mastered = obj.optBoolean(FIELD_MASTERED, false),
                    nextReviewTimestamp = obj.optLong(FIELD_NEXT_REVIEW, 0L),
                    reviewCount = obj.optInt(FIELD_REVIEW_COUNT, 0)
                )
            }
        }
        return SavedPalaceData(progressMap = parsed, streak = streak, isSfxMuted = isSfxMuted)
    }

    fun save(progressMap: Map<Int, LocusProgress>, streak: Int) {
        val root = JSONObject()
        progressMap.forEach { (id, progress) ->
            val obj = JSONObject().apply {
                put(FIELD_MASTERED, progress.mastered)
                put(FIELD_NEXT_REVIEW, progress.nextReviewTimestamp)
                put(FIELD_REVIEW_COUNT, progress.reviewCount)
            }
            root.put(id.toString(), obj)
        }
        prefs.edit()
            .putString(KEY_PROGRESS_JSON, root.toString())
            .putInt(KEY_STREAK, streak)
            .apply()
    }

    fun saveSfxMuted(muted: Boolean) {
        prefs.edit().putBoolean(KEY_SFX_MUTED, muted).apply()
    }

    companion object {
        private const val PREFS_NAME = "locilingo_srs_prefs"
        private const val KEY_PROGRESS_JSON = "loci_progress_json"
        private const val KEY_STREAK = "recall_streak"
        private const val KEY_SFX_MUTED = "sfx_muted"
        private const val FIELD_MASTERED = "mastered"
        private const val FIELD_NEXT_REVIEW = "nextReviewTimestamp"
        private const val FIELD_REVIEW_COUNT = "reviewCount"
    }
}
