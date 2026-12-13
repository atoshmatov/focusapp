package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

/** Mahalla building a focus session grows into; the planned length picks the tier. */
@Serializable
enum class BuildingType {
    HOUSE, TEA_HOUSE, BAZAAR, GARDEN, DOME;

    companion object {
        /** <=15 HOUSE, 16..25 TEA_HOUSE, 26..45 BAZAAR, 46..60 GARDEN, >60 DOME. */
        fun forMinutes(min: Int): BuildingType = when {
            min <= 15 -> HOUSE
            min <= 25 -> TEA_HOUSE
            min <= 45 -> BAZAAR
            min <= 60 -> GARDEN
            else -> DOME
        }
    }
}
