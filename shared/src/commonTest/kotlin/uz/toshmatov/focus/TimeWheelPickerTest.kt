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
    fun everyMinuteAndEveryHourIsARow() {
        assertEquals(60, minuteWheelCount())
        assertEquals(23 to 59, timeToWheelIndices("23:59"))
        assertEquals("23:59", wheelIndicesToTime(23, 59))
    }

    @Test
    fun anyMinuteRoundTripsExactly() {
        assertEquals(7 to 42, timeToWheelIndices("07:42"))
        assertEquals("07:42", wheelIndicesToTime(7, 42))
        assertEquals(9 to 3, timeToWheelIndices("09:03"))
        for (h in 0..23) for (m in 0..59) {
            val t = wheelIndicesToTime(h, m)
            val (hi, mi) = timeToWheelIndices(t)
            assertEquals(t, wheelIndicesToTime(hi, mi))
        }
    }

    @Test
    fun chipTimesMapToTheirRows() {
        assertEquals(7 to 0, timeToWheelIndices("07:00"))
        assertEquals(8 to 30, timeToWheelIndices("08:30"))
    }

    @Test
    fun invalidInputFallsBackToNine() {
        assertEquals(9 to 0, timeToWheelIndices("abc"))
    }

    @Test
    fun outOfRangeValuesAreClamped() {
        assertEquals(23 to 59, timeToWheelIndices("25:75"))
        assertEquals("23:59", wheelIndicesToTime(99, 99))
        assertEquals("00:00", wheelIndicesToTime(-1, -1))
    }
}
