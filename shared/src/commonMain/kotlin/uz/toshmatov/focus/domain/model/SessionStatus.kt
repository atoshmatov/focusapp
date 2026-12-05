package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class SessionStatus {
    READY,
    RUNNING,
    PAUSED,
    COMPLETED,
    ENDED_EARLY,
    DISCARDED
}
