package uz.toshmatov.focus.core.design.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.isIosPlatform

/**
 * Shared back affordance for every inner screen (icon only, localized a11y label).
 * Android: Material arrow with a circular accent ripple. iOS: chevron inside a Liquid Glass circle.
 */
@Composable
fun FocusBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isIos: Boolean = isIosPlatform,
) {
    FocusIconButton(
        icon = if (isIos) FocusIcons.ChevronLeft else FocusIcons.Back,
        contentDescription = LocalStrings.current.navigateBack,
        onClick = onClick,
        style = FocusIconButtonDefaults.leadingStyle(isIos),
        modifier = modifier
    )
}
