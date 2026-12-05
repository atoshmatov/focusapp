package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class BlockingAuthorizationStatus {
    NOT_DETERMINED,
    RESTRICTED,
    DENIED,
    AUTHORIZED
}
