package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class BlockingMode(val title: String, val description: String) {
    SOFT(
        title = "Soft Block",
        description = "Shows a calm breathing prompt before allowing access"
    ),
    STRICT(
        title = "Strict Block",
        description = "Shields selected distracting apps completely during focus"
    ),
    SCHEDULED(
        title = "Scheduled Block",
        description = "Automatically blocks apps during scheduled focus windows"
    )
}
