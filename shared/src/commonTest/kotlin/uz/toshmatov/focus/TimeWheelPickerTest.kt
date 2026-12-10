package uz.toshmatov.focus

import uz.toshmatov.focus.core.design.components.minuteWheelCount
import uz.toshmatov.focus.core.design.components.timeToWheelIndices
import uz.toshmatov.focus.core.design.components.wheelIndicesToTime
import kotlin.test.Test
import kotlin.test.assertEquals

class TimeWheelPickerTest {
    @Test
    fun midnightMapsToFirstRows() {
        assertEquals(0 to 0, timeToWheelIndices("00:00"))
        assertEquals("00:00", wheelIndicesToTime(0, 0))
    }

    @Test
    fun lastRowIs2355() {
        assertEquals(23 to 11, timeToWheelIndices("23:55"))
        assertEquals("23:55", wheelIndicesToTime(23, 11))
        assertEquals(12, minuteWheelCount())
    }

    @Test
    fun regularTimeRoundTrips() {
        assertEquals(8 to 6, timeToWheelIndices("08:30"))
        assertEquals("08:30", wheelIndicesToTime(8, 6))
    }

    @Test
    fun offGridMinutesRoundToNearestAndClamp() {
        assertEquals(9 to 1, timeToWheelIndices("09:03"))
        assertEquals(23 to 11, timeToWheelIndices("23:58"))
    }

    @Test
    fun invalidInputFallsBackToNine() {
        assertEquals(9 to 0, timeToWheelIndices("abc"))
    }

    @Test
    fun outOfRangeIndicesAreClamped() {
        assertEquals("23:55", wheelIndicesToTime(99, 99))
        assertEquals("00:00", wheelIndicesToTime(-1, -1))
    }
}
