package uz.toshmatov.focus.core.design.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Calm Minimalist Balanced Shapes for FocusFlow.
 * Reined in excessive balloon radiuses to sleek, modern 10-18dp contours.
 */
val FocusShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),    // Balanced standard card radius
    large = RoundedCornerShape(18.dp),     // Primary surfaces, dialogs & bottom sheets
    extraLarge = RoundedCornerShape(22.dp) // Floating bottom bar
)
