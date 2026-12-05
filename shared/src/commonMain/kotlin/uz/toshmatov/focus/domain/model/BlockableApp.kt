package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class BlockableApp(
    val packageName: String,
    val appName: String,
    val iconIdentifier: String? = null,
    val category: String = "Social"
)
