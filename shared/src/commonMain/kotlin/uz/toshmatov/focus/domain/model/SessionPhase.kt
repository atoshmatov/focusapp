package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class SessionPhase {
    FOCUS,
    SHORT_BREAK,
    LONG_BREAK
}
