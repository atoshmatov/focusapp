package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.navigation.NavigationItem

val FocusBottomBarHeight = 64.dp

/**
 * Premium Floating Pill Bottom Navigation Bar.
 * Built directly following the concentric corner radius rule:
 * Outer R = Inner R + Padding (Outer 32dp = Inner 26dp + Padding 6dp).
 * Steady invariant icons (icons do NOT jump or morph when selected),
 * comfortable internal padding, and precise navigation-bar safe positioning.
 */
@Composable
fun CalmBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    labels: Map<NavigationItem, String>? = null
) {
    val scheme = MaterialTheme.colorScheme
    // Concentric corner radius rule: Outer R (32dp) = Inner R (26dp) + Padding (6dp)
    val outerRadius = 32.dp
    val barPadding = 6.dp
    val innerRadius = outerRadius - barPadding // 26.dp

    val shape = RoundedCornerShape(outerRadius)
    val capsuleShape = RoundedCornerShape(innerRadius)

    val tabItems = listOf(
        FocusTabItem(
            route = NavigationItem.DASHBOARD.route,
            label = labels?.get(NavigationItem.DASHBOARD) ?: "Diqqat",
            icon = FocusIcons.Timer
        ),
        FocusTabItem(
            route = NavigationItem.TASKS.route,
            label = labels?.get(NavigationItem.TASKS) ?: "Vazifalar",
            icon = FocusIcons.Tasks
        ),
        FocusTabItem(
            route = NavigationItem.BLOCKING.route,
            label = labels?.get(NavigationItem.BLOCKING) ?: "Himoya",
            icon = FocusIcons.Shield
        ),
        FocusTabItem(
            route = NavigationItem.ANALYTICS.route,
            label = labels?.get(NavigationItem.ANALYTICS) ?: "Hisobot",
            icon = FocusIcons.Analytics
        ),
        FocusTabItem(
            route = NavigationItem.SETTINGS.route,
            label = labels?.get(NavigationItem.SETTINGS) ?: "Sozlamalar",
            icon = FocusIcons.Settings
        )
    )

    val selectedIndex = tabItems.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(FocusBottomBarHeight)
                .shadow(
                    elevation = 12.dp,
                    shape = shape,
                    ambientColor = scheme.primary.copy(alpha = 0.10f),
                    spotColor = scheme.primary.copy(alpha = 0.16f)
                )
                .clip(shape)
                .background(scheme.surface)
                .border(1.dp, scheme.outline, shape)
                .padding(barPadding)
        ) {
            val cellWidth = maxWidth / tabItems.size

            // Animated sliding spring pill behind active tab
            val pillOffset by animateDpAsState(
                targetValue = cellWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "pill-offset"
            )

            Box(
                modifier = Modifier
                    .offset(x = pillOffset)
                    .width(cellWidth)
                    .fillMaxHeight()
                    .clip(capsuleShape)
                    .background(scheme.primaryContainer)
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabItems.forEachIndexed { index, item ->
                    val isSelected = index == selectedIndex
                    val iconColor by animateColorAsState(
                        targetValue = if (isSelected) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.75f),
                        animationSpec = tween(durationMillis = 180),
                        label = "tab-color"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .softClickable(
                                onClick = {
                                    if (!isSelected) onNavigate(item.route)
                                },
                                shape = capsuleShape,
                                pressedScale = 0.94f
                            )
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Invariant icon: does not change shape when selected, strictly keeping icon identity
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = iconColor,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = iconColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
