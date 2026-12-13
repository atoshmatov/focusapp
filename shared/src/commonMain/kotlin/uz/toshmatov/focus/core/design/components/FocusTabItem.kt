package uz.toshmatov.focus.core.design.components

import androidx.compose.ui.graphics.vector.ImageVector
import uz.toshmatov.focus.core.navigation.NavigationItem

data class FocusTabItem(
    val item: NavigationItem,
    val label: String,
    val icon: ImageVector
)
