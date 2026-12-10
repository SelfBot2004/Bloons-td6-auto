package com.monkeypilot.app.progression

import org.json.JSONArray
import org.json.JSONObject

enum class MapProgressState { LOCKED, UNLOCKED, ATTEMPTED, COMPLETED }
enum class EvidenceConfidence { UNKNOWN, INFERRED, CONFIRMED }

data class MapProgressKey(
    val mapId: String,
    val difficulty: String,
    val mode: String
) {
    init {
        require(mapId.isNotBlank() && difficulty.isNotBlank() && mode.isNotBlank())
    }

    fun storageKey(): String = "${mapId.length}:$mapId${difficulty.length}:$difficulty${mode.length}:$mode"
}

data class MapProgressRecord(
    val key: MapProgressKey,
    val state: MapProgressState,
    val completionMarks: Set<String> = emptySet(),
    val confidence: EvidenceConfidence,
    val observedAtEpochMillis: Long,
    val gameVersion: String,
    val evidenceType: String
)

object MapProgressMerger {
    /**
     * Merge only actual observations. Unknown or lower-confidence contradictory
     * observations cannot erase stronger existing progress.
     */
    fun merge(existing: MapProgressRecord?, incoming: MapProgressRecord): MapProgressRecord {
        if (existing == null) return incoming
        require(existing.key == incoming.key)

        if (incoming.confidence == EvidenceConfidence.UNKNOWN) return existing
        if (incoming.observedAtEpochMillis < existing.observedAtEpochMillis) return existing
        if (existing.confidence == EvidenceConfidence.CONFIRMED &&
            incoming.confidence != EvidenceConfidence.CONFIRMED
        ) return existing

        val existingRank = existing.state.ordinal
        val incomingRank = incoming.state.ordinal
        if (existing.confidence == EvidenceConfidence.CONFIRMED &&
            incoming.confidence == EvidenceConfidence.CONFIRMED &&
            incomingRank < existingRank
        ) return existing

        val selected = incoming
        return selected.copy(
            completionMarks = if (selected.state == MapProgressState.COMPLETED) {\n                existing.completionMarks + incoming.completionMarks\n            } else {\n                selected.completionMarks\n            },
            observedAtEpochMillis = maxOf(existing.observedAtEpochMillis, incoming.observedAtEpochMillis)
        )
    }
}

/** Local-only persistence. No account, game data or screenshots are uploaded. */
class MapProgressLedger(private val preferences: android.content.SharedPreferences) {
    @Synchronized
    fun observe(record: MapProgressRecord) {
        val all = readAll().toMutableMap()
        val key = record.key.storageKey()
        all[key] = MapProgressMerger.merge(all[key], record)
        val array = JSONArray()
        all.values.forEach { item ->
            array.put(JSONObject().apply {
                put("mapId", item.key.mapId)
                put("difficulty", item.key.difficulty)
                put("mode", item.key.mode)
                put("state", item.state.name)
                put("completionMarks", JSONArray(item.completionMarks.toList()))
                put("confidence", item.confidence.name)
                put("observedAtEpochMillis", item.observedAtEpochMillis)
                put("gameVersion", item.gameVersion)
                put("evidenceType", item.evidenceType)
            })
        }
        preferences.edit().putString(PREF_KEY, array.toString()).apply()
    }

    @Synchronized
    fun snapshot(): List<MapProgressRecord> = readAll().values.sortedWith(
        compareBy({ it.key.mapId }, { it.key.difficulty }, { it.key.mode })
    )

    private fun readAll(): Map<String, MapProgressRecord> {
        val raw = preferences.getString(PREF_KEY, null) ?: return emptyMap()
        return try {
            val array = JSONArray(raw)
            buildMap {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    val key = MapProgressKey(
                        item.getString("mapId"),
                        item.getString("difficulty"),
                        item.getString("mode")
                    )
                    val marks = item.optJSONArray("completionMarks") ?: JSONArray()
                    val record = MapProgressRecord(
                        key = key,
                        state = MapProgressState.valueOf(item.getString("state")),
                        completionMarks = (0 until marks.length()).map { marks.getString(it) }.toSet(),
                        confidence = EvidenceConfidence.valueOf(item.getString("confidence")),
                        observedAtEpochMillis = item.getLong("observedAtEpochMillis"),
                        gameVersion = item.optString("gameVersion"),
                        evidenceType = item.optString("evidenceType")
                    )
                    put(key.storageKey(), record)
                }
            }
        } catch (error: Exception) {
            // Preserve the original preference payload. Never replace unreadable progress
            // with an empty ledger on the next write.
            throw IllegalStateException("Map progress data could not be read; existing data was left untouched.", error)
        }
    }

    companion object {
        private const val PREF_KEY = "map_progress_ledger_v1"
    }
}
