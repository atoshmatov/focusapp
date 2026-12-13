package uz.toshmatov.focus.feature.dashboard.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.brand.GrowthAnimation
import uz.toshmatov.focus.core.brand.TomatreeMark
import uz.toshmatov.focus.core.localization.rememberStreakShieldStrings
import uz.toshmatov.focus.domain.usecase.Celebration
import uz.toshmatov.focus.feature.mahalla.MahallaReviveBurst

/** One-off confetti (goal / streak milestone; none for the shield note) plus a short congratulation card. */
@Composable
fun CelebrationOverlay(celebration: Celebration, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val texts = rememberStreakShieldStrings()
    val (title, body) = remember(celebration, texts) {
        when (celebration) {
            Celebration.GoalReached -> texts.goalTitle to texts.goalBody
            is Celebration.StreakMilestone -> texts.milestoneTitle(celebration.days) to texts.milestoneBody(celebration.days)
            Celebration.ShieldSaved -> texts.savedTitle to texts.savedBody
        }
    }
    Box(modifier.fillMaxSize()) {
        if (celebration != Celebration.ShieldSaved) {
            // The mahalla burst is the app's confetti; it plays once and the card stays until dismissed.
            MahallaReviveBurst(onDone = {}, modifier = Modifier.fillMaxSize())
        }
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 72.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Small sprout grows once per celebration; replaces nothing else, sits above the title.
                TomatreeMark(size = 44.dp, animate = GrowthAnimation.Grow, replayKey = celebration)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = onDismiss) { Text(texts.dismiss) }
            }
        }
    }
}
