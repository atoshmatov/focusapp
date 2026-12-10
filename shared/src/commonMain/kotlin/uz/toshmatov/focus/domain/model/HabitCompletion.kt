package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

/** One habit done on one calendar day ([date] is local ISO "yyyy-MM-dd"). Each pair grows one mahalla tree. */
@Serializable
data class HabitCompletion(
    val habitId: String,
    val date: String
)
