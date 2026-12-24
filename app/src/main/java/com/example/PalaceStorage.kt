package com.example

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

data class SavedPalaceData(
    val progressMap: Map<Int, LocusProgress>,
    val streak: Int,
    val isSfxMuted: Boolean = false,
    val atmosphere: RoomAtmosphere = RoomAtmosphere.MORNING,
    val currentRoomId: Int = 1
)

class PalaceStorage(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun load(): SavedPalaceData {
        val streak = prefs.getInt(KEY_STREAK, 0)
        val isSfxMuted = prefs.getBoolean(KEY_SFX_MUTED, false)
        val atmosphereName = prefs.getString(KEY_ATMOSPHERE, RoomAtmosphere.MORNING.name)
        val atmosphere = RoomAtmosphere.entries.find { it.name == atmosphereName }
            ?: RoomAtmosphere.MORNING
        val currentRoomId = prefs.getInt(KEY_CURRENT_ROOM_ID, 1).coerceIn(1, 10)

        val rawJson = prefs.getString(KEY_PROGRESS_JSON, null) ?: return SavedPalaceData(
            progressMap = emptyMap(),
            streak = streak,
            isSfxMuted = isSfxMuted,
            atmosphere = atmosphere,
            currentRoomId = currentRoomId
        )
        val parsed = mutableMapOf<Int, LocusProgress>()
        runCatching {
            val root = JSONObject(rawJson)
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val locusId = key.toIntOrNull() ?: continue
                val obj = root.optJSONObject(key) ?: continue

                val legacyMastered = obj.optBoolean(FIELD_MASTERED, false)
                val legacyReviewCount = obj.optInt(FIELD_REVIEW_COUNT, 0)
                val reps = if (obj.has(FIELD_REPETITIONS)) {
                    obj.optInt(FIELD_REPETITIONS, 0)
                } else {
                    if (legacyMastered) legacyReviewCount.coerceAtLeast(1) else 0
                }
                val customHookRaw = obj.optString(FIELD_CUSTOM_HOOK, "")

                parsed[locusId] = LocusProgress(
                    locusId = locusId,
                    repetitions = reps,
                    easeFactor = obj.optDouble(FIELD_EASE_FACTOR, 2.5).toFloat(),
                    intervalMinutes = obj.optLong(FIELD_INTERVAL_MIN, if (reps > 0) 1440L else 0L),
                    lastReviewedTimestamp = obj.optLong(FIELD_LAST_REVIEWED, 0L),
                    nextReviewTimestamp = obj.optLong(FIELD_NEXT_REVIEW, 0L),
                    lapses = obj.optInt(FIELD_LAPSES, 0),
                    customMemoryHook = customHookRaw.takeIf { it.isNotBlank() }
                )
            }
        }
        return SavedPalaceData(
            progressMap = parsed,
            streak = streak,
            isSfxMuted = isSfxMuted,
            atmosphere = atmosphere,
            currentRoomId = currentRoomId
        )
    }

    fun save(progressMap: Map<Int, LocusProgress>, streak: Int) {
        val root = JSONObject()
        progressMap.forEach { (id, progress) ->
            val obj = JSONObject().apply {
                put(FIELD_MASTERED, progress.mastered)
                put(FIELD_REPETITIONS, progress.repetitions)
                put(FIELD_EASE_FACTOR, progress.easeFactor.toDouble())
                put(FIELD_INTERVAL_MIN, progress.intervalMinutes)
                put(FIELD_LAST_REVIEWED, progress.lastReviewedTimestamp)
                put(FIELD_NEXT_REVIEW, progress.nextReviewTimestamp)
                put(FIELD_LAPSES, progress.lapses)
                if (!progress.customMemoryHook.isNullOrBlank()) {
                    put(FIELD_CUSTOM_HOOK, progress.customMemoryHook)
                }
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

    fun saveAtmosphere(atmosphere: RoomAtmosphere) {
        prefs.edit().putString(KEY_ATMOSPHERE, atmosphere.name).apply()
    }

    fun saveCurrentRoomId(roomId: Int) {
        prefs.edit().putInt(KEY_CURRENT_ROOM_ID, roomId.coerceIn(1, 10)).apply()
    }

    companion object {
        private const val PREFS_NAME = "locilingo_srs_prefs"
        private const val KEY_PROGRESS_JSON = "loci_progress_json"
        private const val KEY_STREAK = "recall_streak"
        private const val KEY_SFX_MUTED = "sfx_muted"
        private const val KEY_ATMOSPHERE = "room_atmosphere"
        private const val KEY_CURRENT_ROOM_ID = "current_room_id"
        private const val FIELD_MASTERED = "mastered"
        private const val FIELD_REVIEW_COUNT = "reviewCount"
        private const val FIELD_REPETITIONS = "repetitions"
        private const val FIELD_EASE_FACTOR = "easeFactor"
        private const val FIELD_INTERVAL_MIN = "intervalMinutes"
        private const val FIELD_LAST_REVIEWED = "lastReviewedTimestamp"
        private const val FIELD_NEXT_REVIEW = "nextReviewTimestamp"
        private const val FIELD_LAPSES = "lapses"
        private const val FIELD_CUSTOM_HOOK = "customMemoryHook"
    }
}
