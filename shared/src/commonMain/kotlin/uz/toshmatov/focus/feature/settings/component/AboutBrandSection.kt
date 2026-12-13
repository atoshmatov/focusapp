package uz.toshmatov.focus.feature.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.brand.AppBrand
import uz.toshmatov.focus.core.brand.GrowthAnimation
import uz.toshmatov.focus.core.brand.TomatreeMark
import uz.toshmatov.focus.core.brand.TomatreeWordmark
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.rememberBrandStrings

/** Settings > About: the mark (tap it to watch the sprout grow again), name, tagline, version, philosophy line. */
@Composable
fun AboutBrandSection(modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    val brand = rememberBrandStrings()
    val scheme = MaterialTheme.colorScheme
    var replay by remember { mutableIntStateOf(0) }

    SettingsSectionHeader(title = strings.aboutTitle.uppercase(), icon = FocusIcons.Leaf)
    FocusCard(modifier = modifier.fillMaxWidth(), contentPadding = 20.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            TomatreeMark(
                size = 84.dp,
                animate = GrowthAnimation.Grow,
                replayKey = replay,
                modifier = Modifier.softClickable(onClick = { replay++ }, shape = CircleShape, pressedScale = 0.94f)
            )
            Spacer(Modifier.height(12.dp))
            TomatreeWordmark(tagline = brand.tagline, nameColor = scheme.onSurface, nameSize = 28.sp)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "${strings.appVersion} ${AppBrand.VERSION}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.onSurfaceVariant
            )
            Text(
                text = strings.philosophySubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}
