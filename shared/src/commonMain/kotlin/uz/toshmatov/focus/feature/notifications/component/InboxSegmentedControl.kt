package uz.toshmatov.focus.feature.notifications.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.glassSurface
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.isIosPlatform

/**
 * Two-segment switch with a spring-sliding thumb. iOS: glass track (capsule), Android: tonal track (12dp).
 * [badges] shows a small count pill next to a label (0 = hidden).
 */
@Composable
fun InboxSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    badges: List<Int> = emptyList(),
    isIos: Boolean = isIosPlatform,
) {
    val scheme = MaterialTheme.colorScheme
    val trackShape = if (isIos) CircleShape else RoundedCornerShape(14.dp)
    val thumbShape = if (isIos) CircleShape else RoundedCornerShape(10.dp)
    val track = if (isIos) Modifier.glassSurface(trackShape, shadow = false)
    else Modifier.clip(trackShape).background(scheme.surfaceVariant.copy(alpha = 0.7f))

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .then(track)
            .padding(4.dp)
    ) {
        val segment = maxWidth / labels.size
        val thumbX by animateDpAsState(
            targetValue = segment * selectedIndex,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
            label = "segment-thumb"
        )
        Box(
            Modifier
                .offset(x = thumbX)
                .width(segment)
                .height(36.dp)
                .shadow(if (isIos) 3.dp else 1.dp, thumbShape, ambientColor = scheme.primary.copy(alpha = 0.2f), spotColor = scheme.primary.copy(alpha = 0.2f))
                .clip(thumbShape)
                .background(if (scheme.background.luminance() < 0.5f) scheme.secondaryContainer else scheme.surface)
        )
        Row(Modifier.fillMaxWidth()) {
            labels.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val color by animateColorAsState(
                    if (selected) scheme.onSurface else scheme.onSurfaceVariant,
                    label = "segment-label"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .semantics { this.selected = selected }
                        .softClickable(onClick = { onSelect(index) }, shape = thumbShape, pressedScale = 0.96f, role = Role.Tab),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    val count = badges.getOrNull(index) ?: 0
                    if (count > 0) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .heightIn(min = 18.dp)
                                .clip(CircleShape)
                                .background(scheme.secondary)
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (count > 99) "99+" else count.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                color = scheme.onSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
