package uz.toshmatov.focus

import uz.toshmatov.focus.domain.model.BuildingType
import kotlin.test.Test
import kotlin.test.assertEquals

class BuildingTypeTest {
    @Test
    fun forMinutesPicksTierAtEachBoundary() {
        assertEquals(BuildingType.HOUSE, BuildingType.forMinutes(0))
        assertEquals(BuildingType.HOUSE, BuildingType.forMinutes(15))
        assertEquals(BuildingType.TEA_HOUSE, BuildingType.forMinutes(16))
        assertEquals(BuildingType.TEA_HOUSE, BuildingType.forMinutes(25))
        assertEquals(BuildingType.BAZAAR, BuildingType.forMinutes(26))
        assertEquals(BuildingType.BAZAAR, BuildingType.forMinutes(45))
        assertEquals(BuildingType.GARDEN, BuildingType.forMinutes(46))
        assertEquals(BuildingType.GARDEN, BuildingType.forMinutes(60))
        assertEquals(BuildingType.DOME, BuildingType.forMinutes(61))
        assertEquals(BuildingType.DOME, BuildingType.forMinutes(180))
    }
}
