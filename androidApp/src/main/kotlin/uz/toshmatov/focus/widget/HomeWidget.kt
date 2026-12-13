package uz.toshmatov.focus.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import uz.toshmatov.focus.MainActivity
import uz.toshmatov.focus.R
import uz.toshmatov.focus.core.design.theme.AmberDark
import uz.toshmatov.focus.core.design.theme.CalmMint
import uz.toshmatov.focus.core.design.theme.CalmMintLight
import uz.toshmatov.focus.core.design.theme.Charcoal
import uz.toshmatov.focus.core.design.theme.DarkCharcoal
import uz.toshmatov.focus.core.design.theme.DarkSurfaceElevated
import uz.toshmatov.focus.core.design.theme.DeepForest
import uz.toshmatov.focus.core.design.theme.ForestInk
import uz.toshmatov.focus.core.design.theme.IvoryText
import uz.toshmatov.focus.core.design.theme.MintGlow
import uz.toshmatov.focus.core.design.theme.MutedGreen
import uz.toshmatov.focus.core.design.theme.MutedSageDark
import uz.toshmatov.focus.core.design.theme.PureWhite
import uz.toshmatov.focus.core.design.theme.SoftGreyText
import uz.toshmatov.focus.core.design.theme.SoftSage
import uz.toshmatov.focus.core.design.theme.WarmIvory
import uz.toshmatov.focus.core.design.theme.WarningAmber
import uz.toshmatov.focus.domain.widget.HomeWidgetSnapshot
import uz.toshmatov.focus.domain.widget.WidgetHabit
import uz.toshmatov.focus.platform.AndroidPlatformContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

/**
 * Home-screen widget in the app's Calm Organic look (light + dark follow the system). Three layouts by size:
 * small (ring + streak), medium (ring + 3 habits), large (header + habit list). A habit's checkbox ticks it
 * right from the widget; everything else opens the app.
 */
class HomeWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(Small, Medium, MediumTall, Large))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // The widget can run in a process where the app UI never started.
        AndroidPlatformContext.init(context)
        HomeWidgetData.reload()
        provideContent {
            // Read through a flow: a Glance session that is still alive only recomposes on state changes.
            val snapshot by HomeWidgetData.snapshot.collectAsState()
            Content(snapshot)
        }
    }

    @Composable
    private fun Content(snapshot: HomeWidgetSnapshot?) {
        val size = LocalSize.current
        val allDone = snapshot != null && snapshot.total > 0 && snapshot.done == snapshot.total
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .background(if (allDone) Colors.backgroundDone else Colors.background)
                .cornerRadius(24.dp)
                .padding(if (size.width < Medium.width) 12.dp else 14.dp)
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            when {
                snapshot == null -> Text("FocusApp", style = TextStyle(color = Colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold))
                size.width < Medium.width -> SmallLayout(snapshot)
                size.height < Large.height -> MediumLayout(snapshot, maxRows = if (size.height >= MediumTall.height) 4 else 3)
                else -> LargeLayout(snapshot)
            }
        }
    }

    // ---- layouts -------------------------------------------------------------------------------------------

    @Composable
    private fun SmallLayout(s: HomeWidgetSnapshot) {
        if (s.total == 0) {
            EmptyMessage(s, centered = true)
            return
        }
        Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(s, ringDp = 66, strokeDp = 7, numberSp = 22)
            if (s.streakDays > 0) {
                Spacer(GlanceModifier.height(6.dp))
                StreakChip(s.streakDays.toString())
            }
        }
    }

    @Composable
    private fun MediumLayout(s: HomeWidgetSnapshot, maxRows: Int) {
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            if (s.total == 0) {
                ProgressRing(s, ringDp = 60, strokeDp = 6, numberSp = 20)
                Spacer(GlanceModifier.width(14.dp))
                EmptyMessage(s, centered = false)
                return@Row
            }
            Column(modifier = GlanceModifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(s, ringDp = 62, strokeDp = 6, numberSp = 20)
                if (s.streakDays > 0) {
                    Spacer(GlanceModifier.height(5.dp))
                    StreakChip(s.streakDays.toString())
                }
            }
            Spacer(GlanceModifier.width(14.dp))
            Column(modifier = GlanceModifier.defaultWeight().fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                if (s.done == s.total) AllDoneBanner(s) else HabitRows(s.habits, maxRows = maxRows, rowDp = 26)
            }
        }
    }

    @Composable
    private fun LargeLayout(s: HomeWidgetSnapshot) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(s, ringDp = 54, strokeDp = 6, numberSp = 17)
                Spacer(GlanceModifier.width(12.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = s.title,
                        maxLines = 1,
                        style = TextStyle(color = Colors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    )
                    if (s.streakDays > 0) {
                        Spacer(GlanceModifier.height(4.dp))
                        StreakChip(s.streakLabel)
                    }
                }
            }
            Spacer(GlanceModifier.height(10.dp))
            when {
                s.total == 0 -> Box(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), contentAlignment = Alignment.Center) { EmptyMessage(s, centered = true) }
                else -> Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    if (s.done == s.total) {
                        AllDoneBanner(s)
                        Spacer(GlanceModifier.height(4.dp))
                        HabitRows(s.habits, maxRows = 3, rowDp = 26)
                    } else {
                        HabitRows(s.habits, maxRows = 5, rowDp = 28)
                    }
                }
            }
        }
    }

    // ---- pieces --------------------------------------------------------------------------------------------

    @Composable
    private fun EmptyMessage(s: HomeWidgetSnapshot, centered: Boolean) {
        Text(
            text = s.emptyLabel,
            maxLines = 4,
            style = TextStyle(
                color = Colors.muted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start
            )
        )
    }

    @Composable
    private fun AllDoneBanner(s: HomeWidgetSnapshot) {
        Row(
            modifier = GlanceModifier.fillMaxWidth().background(Colors.surface).cornerRadius(16.dp).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_check_circle),
                contentDescription = null,
                modifier = GlanceModifier.size(22.dp),
                colorFilter = ColorFilter.tint(Colors.accent)
            )
            Spacer(GlanceModifier.width(10.dp))
            Text(
                text = s.allDoneLabel.ifBlank { s.title },
                maxLines = 2,
                modifier = GlanceModifier.defaultWeight(),
                style = TextStyle(color = Colors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            )
        }
    }

    @Composable
    private fun HabitRows(habits: List<WidgetHabit>, maxRows: Int, rowDp: Int) {
        habits.take(maxRows).forEachIndexed { index, habit ->
            if (index > 0) Spacer(GlanceModifier.height(4.dp))
            HabitRow(habit, rowDp)
        }
    }

    /** The checkbox cell ticks the habit from the widget; the title (and the rest of the card) opens the app. */
    @Composable
    private fun HabitRow(habit: WidgetHabit, rowDp: Int) {
        Row(
            modifier = GlanceModifier.fillMaxWidth().height(rowDp.dp).background(Colors.surface).cornerRadius(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val toggle = if (habit.id.isEmpty()) {
                GlanceModifier
            } else {
                GlanceModifier.clickable(actionRunCallback<ToggleHabitAction>(actionParametersOf(ToggleHabitAction.HabitIdKey to habit.id)))
            }
            Box(modifier = toggle.width(34.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Image(
                    provider = ImageProvider(if (habit.done) R.drawable.ic_widget_check_circle else R.drawable.ic_widget_circle_outline),
                    contentDescription = null,
                    modifier = GlanceModifier.size(19.dp),
                    colorFilter = ColorFilter.tint(if (habit.done) Colors.accent else Colors.checkEmpty)
                )
            }
            Text(
                text = habit.title,
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight().padding(end = 10.dp),
                style = TextStyle(
                    color = if (habit.done) Colors.doneText else Colors.text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (habit.done) TextDecoration.LineThrough else TextDecoration.None
                )
            )
        }
    }

    @Composable
    private fun StreakChip(label: String) {
        Row(
            modifier = GlanceModifier.background(Colors.amberSoft).cornerRadius(12.dp).padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_flame),
                contentDescription = null,
                modifier = GlanceModifier.size(13.dp),
                colorFilter = ColorFilter.tint(Colors.amber)
            )
            Spacer(GlanceModifier.width(3.dp))
            Text(label, maxLines = 1, style = TextStyle(color = Colors.amber, fontSize = 12.sp, fontWeight = FontWeight.Bold))
        }
    }

    /** Glance has no Canvas: the ring is two alpha-mask bitmaps (track + progress arc) tinted with day/night colors. */
    @Composable
    private fun ProgressRing(s: HomeWidgetSnapshot, ringDp: Int, strokeDp: Int, numberSp: Int) {
        val density = LocalContext.current.resources.displayMetrics.density
        val fraction = if (s.total == 0) 0f else (s.done.toFloat() / s.total).coerceIn(0f, 1f)
        Box(modifier = GlanceModifier.size(ringDp.dp), contentAlignment = Alignment.Center) {
            Image(
                provider = ImageProvider(ringBitmap(density, ringDp, strokeDp, 360f)),
                contentDescription = null,
                modifier = GlanceModifier.size(ringDp.dp),
                colorFilter = ColorFilter.tint(Colors.track)
            )
            if (fraction > 0f) {
                Image(
                    provider = ImageProvider(ringBitmap(density, ringDp, strokeDp, 360f * fraction)),
                    contentDescription = null,
                    modifier = GlanceModifier.size(ringDp.dp),
                    colorFilter = ColorFilter.tint(Colors.accent)
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(s.done.toString(), style = TextStyle(color = Colors.text, fontSize = numberSp.sp, fontWeight = FontWeight.Bold))
                if (s.total > 0) Text("/${s.total}", style = TextStyle(color = Colors.muted, fontSize = (numberSp * 0.6f).sp, fontWeight = FontWeight.Medium))
            }
        }
    }

    private fun ringBitmap(density: Float, sizeDp: Int, strokeDp: Int, sweep: Float): Bitmap {
        val px = (sizeDp * density).roundToInt().coerceAtLeast(1)
        val stroke = strokeDp * density
        val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            color = android.graphics.Color.WHITE
        }
        val inset = stroke / 2f
        Canvas(bitmap).drawArc(RectF(inset, inset, px - inset, px - inset), -90f, sweep, false, paint)
        return bitmap
    }

    /** App tokens (core/design/theme/Color.kt) as day/night pairs. */
    private object Colors {
        val background = ColorProvider(day = WarmIvory, night = DeepForest)
        val backgroundDone = ColorProvider(day = CalmMintLight, night = DarkSurfaceElevated)
        val surface = ColorProvider(day = PureWhite, night = DarkCharcoal)
        val text = ColorProvider(day = ForestInk, night = IvoryText)
        val muted = ColorProvider(day = Charcoal, night = SoftGreyText)
        val doneText = ColorProvider(day = Color(0xFF6B8071), night = Color(0xFF7D8E85))
        val accent = ColorProvider(day = CalmMint, night = MintGlow)
        val track = ColorProvider(day = SoftSage, night = MutedSageDark)
        val checkEmpty = ColorProvider(day = MutedGreen, night = SoftGreyText)
        val amber = ColorProvider(day = WarningAmber, night = AmberDark)
        val amberSoft = ColorProvider(day = WarningAmber.copy(alpha = 0.14f), night = AmberDark.copy(alpha = 0.18f))
    }

    companion object {
        /** Re-reads the stored snapshot and redraws every placed widget (live sessions included). */
        suspend fun refresh(context: Context) {
            AndroidPlatformContext.init(context)
            HomeWidgetData.reload()
            HomeWidget().updateAll(context)
        }

        private val Small = DpSize(110.dp, 110.dp)
        private val Medium = DpSize(250.dp, 110.dp)
        private val MediumTall = DpSize(250.dp, 180.dp)
        private val Large = DpSize(250.dp, 250.dp)
    }
}

/** Last snapshot read from storage, shared by every widget session in this process. */
internal object HomeWidgetData {
    private val _snapshot = MutableStateFlow<HomeWidgetSnapshot?>(null)
    val snapshot: StateFlow<HomeWidgetSnapshot?> = _snapshot.asStateFlow()

    fun reload() {
        _snapshot.value = HomeWidgetSnapshot.loadForToday()
    }
}
