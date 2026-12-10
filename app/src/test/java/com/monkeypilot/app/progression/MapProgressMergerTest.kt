package com.monkeypilot.app.progression

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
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

    @Test fun confirmedProgressCannotBeDowngradedByLaterContradictoryScan() {
        val unlocked = record(MapProgressState.UNLOCKED, EvidenceConfidence.CONFIRMED)
        val locked = record(MapProgressState.LOCKED, EvidenceConfidence.CONFIRMED, time = 200L)
        assertEquals(unlocked, MapProgressMerger.merge(unlocked, locked))
    }

    @Test fun olderObservationCannotReplaceNewerProgress() {
        val newer = record(MapProgressState.COMPLETED, EvidenceConfidence.CONFIRMED, time = 500L)
        val older = record(MapProgressState.UNLOCKED, EvidenceConfidence.CONFIRMED, time = 400L)
        assertEquals(newer, MapProgressMerger.merge(newer, older))
    }

    @Test fun confirmedUnlockedObservationClearsUnconfirmedCompletionMarks() {
        val inferred = record(MapProgressState.COMPLETED, EvidenceConfidence.INFERRED, setOf("possible-medal"))
        val confirmed = record(MapProgressState.UNLOCKED, EvidenceConfidence.CONFIRMED, time = 200L)
        val merged = MapProgressMerger.merge(inferred, confirmed)
        assertEquals(MapProgressState.UNLOCKED, merged.state)
        assertEquals(emptySet<String>(), merged.completionMarks)
    }

    @Test fun differentDifficultyIsASeparateRecord() {
        val other = MapProgressKey("monkey-meadow", "medium", "standard")
        assertNotEquals(key.storageKey(), other.storageKey())
    }

    @Test fun storageKeyDoesNotCollideWhenFieldsContainSeparators() {
        val first = MapProgressKey("map|easy", "hard", "standard")
        val second = MapProgressKey("map", "easy|hard", "standard")
        assertNotEquals(first.storageKey(), second.storageKey())
    }
}
