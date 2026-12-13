package uz.toshmatov.focus.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.color.ColorProvider
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.compose.ui.graphics.Color
import uz.toshmatov.focus.MainActivity
import uz.toshmatov.focus.domain.widget.HomeWidgetSnapshot
import uz.toshmatov.focus.platform.AndroidPlatformContext

/** Home-screen widget: today's habits (done/total + short list) and the current streak. Tap opens the app. */
class HomeWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // The widget can run in a process where the app UI never started.
        AndroidPlatformContext.init(context)
        val snapshot = HomeWidgetSnapshot.loadForToday()
        provideContent {
            Content(snapshot)
        }
    }

    @Composable
    private fun Content(snapshot: HomeWidgetSnapshot?) {
        val size = androidx.glance.LocalSize.current
        val showList = size.height >= 110.dp
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Colors.background)
                .cornerRadius(20.dp)
                .padding(14.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.Top
        ) {
            if (snapshot == null) {
                Text(
                    text = "FocusApp",
                    style = TextStyle(color = Colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                )
                return@Column
            }
            Text(
                text = snapshot.title,
                style = TextStyle(color = Colors.muted, fontSize = 12.sp)
            )
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${snapshot.done}/${snapshot.total}",
                    style = TextStyle(color = Colors.accent, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(GlanceModifier.width(10.dp))
                Text(
                    text = snapshot.streakLabel,
                    style = TextStyle(color = Colors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                )
            }
            if (showList) {
                Spacer(GlanceModifier.height(6.dp))
                if (snapshot.habits.isEmpty()) {
                    Text(
                        text = snapshot.emptyLabel,
                        style = TextStyle(color = Colors.muted, fontSize = 13.sp)
                    )
                }
                val rows = ((size.height - 80.dp) / 20.dp).toInt().coerceIn(1, HomeWidgetSnapshot.MAX_LISTED)
                snapshot.habits.take(rows).forEach { habit ->
                    Text(
                        text = (if (habit.done) "✓ " else "○ ") + habit.title,
                        maxLines = 1,
                        style = TextStyle(
                            color = if (habit.done) Colors.muted else Colors.text,
                            fontSize = 13.sp
                        ),
                        modifier = GlanceModifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }

    private object Colors {
        val background = ColorProvider(day = Color(0xFFF4F7F5), night = Color(0xFF1B1F1D))
        val text = ColorProvider(day = Color(0xFF1B1F1D), night = Color(0xFFE6EBE8))
        val muted = ColorProvider(day = Color(0xFF5B635F), night = Color(0xFF9AA5A0))
        val accent = ColorProvider(day = Color(0xFF2E7D5B), night = Color(0xFF6FD3A6))
    }
}
