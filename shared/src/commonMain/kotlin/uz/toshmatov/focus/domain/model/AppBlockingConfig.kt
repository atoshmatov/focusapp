package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class AppBlockingConfig(
    val isEnabled: Boolean = true,
    val mode: BlockingMode = BlockingMode.STRICT,
    val selectedApps: List<BlockableApp> = defaultDistractingApps(),
    val authorizationStatus: BlockingAuthorizationStatus = BlockingAuthorizationStatus.NOT_DETERMINED,
    val scheduledStartHour: Int = 9,
    val scheduledEndHour: Int = 18
) {
    companion object {
        fun defaultDistractingApps() = listOf(
            BlockableApp("com.instagram.android", "Instagram", "instagram", "Social"),
            BlockableApp("com.zhiliaoapp.musically", "TikTok", "tiktok", "Social"),
            BlockableApp("com.google.android.youtube", "YouTube", "youtube", "Entertainment"),
            BlockableApp("org.telegram.messenger", "Telegram", "telegram", "Communication"),
            BlockableApp("com.facebook.katana", "Facebook", "facebook", "Social"),
            BlockableApp("com.twitter.android", "X / Twitter", "twitter", "News")
        )
    }
}
