package uz.toshmatov.focus.core.design.icon

import androidx.compose.ui.graphics.vector.ImageVector
import uz.toshmatov.focus.domain.model.EnergyLevel

/** UI icon for an energy level (the model's emoji stays data-only). */
val EnergyLevel.icon: ImageVector
    get() = when (this) {
        EnergyLevel.LOW -> FocusIcons.EnergyLow
        EnergyLevel.NORMAL -> FocusIcons.EnergyNormal
        EnergyLevel.HIGH -> FocusIcons.EnergyHigh
    }
