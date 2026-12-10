package com.monkeypilot.app.progression

import org.junit.Assert.assertEquals
import org.junit.Test

class MapProgressMergerTest {
    private val key = MapProgressKey("monkey-meadow", "easy", "standard")

    private fun record(
        state: MapProgressState,
        confidence: EvidenceConfidence,
        marks: Set<String> = emptySet(),
        time: Long = 100L
    ) = MapProgressRecord(key, state, marks, confidence, time, "netflix-version", "map-screen")

    @Test fun confirmedCompletionCannotBeDowngradedByPartialScan() {
        val completed = record(MapProgressState.COMPLETED, EvidenceConfidence.CONFIRMED, setOf("gold"))
        val partial = record(MapProgressState.UNLOCKED, EvidenceConfidence.INFERRED, time = 200L)
        assertEquals(completed, MapProgressMerger.merge(completed, partial))
    }

    @Test fun unknownObservationDoesNotOverwriteKnownProgress() {
        val known = record(MapProgressState.UNLOCKED, EvidenceConfidence.CONFIRMED)
        val unknown = record(MapProgressState.LOCKED, EvidenceConfidence.UNKNOWN)
        assertEquals(known, MapProgressMerger.merge(known, unknown))
    }

    @Test fun confirmedCompletionAccumulatesVisibleMarks() {
        val first = record(MapProgressState.COMPLETED, EvidenceConfidence.CONFIRMED, setOf("easy-medal"))
        val second = record(MapProgressState.COMPLETED, EvidenceConfidence.CONFIRMED, setOf("easy-medal", "hard-medal"), 300L)
        val merged = MapProgressMerger.merge(first, second)
        assertEquals(setOf("easy-medal", "hard-medal"), merged.completionMarks)
        assertEquals(300L, merged.observedAtEpochMillis)
    }

    @Test fun differentDifficultyIsASeparateRecord() {
        val other = MapProgressKey("monkey-meadow", "medium", "standard")
        assertEquals(false, key == other)
    }
}
