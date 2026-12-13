package uz.toshmatov.focus.feature.tasks.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings

@Composable
fun CreateTaskFab(
    bottomOffset: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current

    Box(
        modifier = modifier
            .padding(bottom = bottomOffset, end = 20.dp)
            .size(56.dp)
            .shadow(elevation = 10.dp, shape = CircleShape)
            .softClickable(
                onClick = onClick,
                shape = CircleShape,
                pressedScale = 0.92f,
                rippleColor = scheme.onPrimary,
                role = Role.Button
            )
            .background(scheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = FocusIcons.Add,
            contentDescription = strings.newTask,
            tint = scheme.onPrimary,
            modifier = Modifier.size(26.dp)
        )
    }
}
