package uz.toshmatov.focus

import uz.toshmatov.focus.domain.model.BuildingType
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.feature.mahalla.MahallaUiState
import uz.toshmatov.focus.feature.mahalla.buildMahalla
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MahallaBuildingsTest {
    private val min = 60_000L

    private fun session(
        id: String, status: SessionStatus, startedAt: Long, plannedMin: Int,
        ranMin: Int = plannedMin, phase: SessionPhase = SessionPhase.FOCUS
    ) = FocusSession(
        id = id, status = status, phase = phase, startedAtUtc = startedAt,
        plannedDurationMs = plannedMin * min, endedAtUtc = startedAt + ranMin * min
    )

    @Test
    fun completedIsFullEarlyEndIsPartialNewestFirst() {
        val result = buildMahalla(
            listOf(
                session("old", SessionStatus.COMPLETED, 1_000L, 25),
                session("early", SessionStatus.ENDED_EARLY, 3_000L, 50, ranMin = 20),
                session("new", SessionStatus.COMPLETED, 5_000L, 90),
                session("break", SessionStatus.COMPLETED, 6_000L, 5, phase = SessionPhase.SHORT_BREAK),
                session("dropped", SessionStatus.DISCARDED, 7_000L, 25)
            )
        )
        assertEquals(listOf("new", "early", "old"), result.map { it.sessionId })
        assertEquals(1f, result[0].progress)
        assertEquals(BuildingType.DOME, result[0].type)
        assertTrue(result[1].progress > 0f && result[1].progress < 1f)
        assertEquals(0.4f, result[1].progress, 0.001f)
        assertEquals(BuildingType.GARDEN, result[1].type)
        assertEquals(20, result[1].focusMinutes)
        assertEquals(BuildingType.TEA_HOUSE, result[2].type)
    }

    @Test
    fun zeroMinuteEarlyEndIsDroppedOneMinuteStaysCompletedAlwaysStays() {
        val result = buildMahalla(
            listOf(
                session("zero", SessionStatus.ENDED_EARLY, 1_000L, 25, ranMin = 0),
                session("justUnder", SessionStatus.ENDED_EARLY, 2_000L, 25).copy(endedAtUtc = 2_000L + 59_999L),
                session("one", SessionStatus.ENDED_EARLY, 3_000L, 25, ranMin = 1),
                session("done", SessionStatus.COMPLETED, 4_000L, 25, ranMin = 0)
            )
        )
        assertEquals(listOf("done", "one"), result.map { it.sessionId })
        assertEquals(1, result.first { it.sessionId == "one" }.focusMinutes)
        assertEquals(1, MahallaUiState(result).completedCount)
        assertEquals(26, MahallaUiState(result).totalFocusMinutes)
    }
}
