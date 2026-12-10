package uz.toshmatov.focus.core.design.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings

/** Shared back affordance for every inner screen (icon only, localized a11y label). */
@Composable
fun FocusBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FocusIconButton(
        icon = FocusIcons.Back,
        contentDescription = LocalStrings.current.navigateBack,
        onClick = onClick,
        modifier = modifier
    )
}
