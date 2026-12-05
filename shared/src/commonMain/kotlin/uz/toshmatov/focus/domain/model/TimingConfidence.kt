package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TimingConfidence {
    ACCURATE,
    ESTIMATED_AFTER_CLOCK_JUMP
}
