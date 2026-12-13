package uz.toshmatov.focus.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.ImageProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import uz.toshmatov.focus.R
import uz.toshmatov.focus.domain.widget.HomeWidgetSnapshot
import uz.toshmatov.focus.platform.AndroidPlatformContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Base of the FocusApp widgets: reads the shared snapshot and draws [Content] at the exact size the launcher gives
 * (SizeMode.Exact, so the hand-drawn ring/text bitmaps are rendered pixel-sharp for that size).
 */
abstract class FocusGlanceWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // The widget can run in a process where the app UI never started.
        AndroidPlatformContext.init(context)
        HomeWidgetData.reload()
        provideContent {
            // Read through a flow: a Glance session that is still alive only recomposes on state changes.
            val snapshot by HomeWidgetData.snapshot.collectAsState()
            val size = LocalSize.current
            Content(snapshot ?: HomeWidgetData.placeholder(LocalContext.current), widgetSize(size.width.value, size.height.value), size.width.value, size.height.value)
        }
    }

    @Composable
    internal abstract fun Content(s: HomeWidgetSnapshot, kind: WidgetSize, w: Float, h: Float)
}

/**
 * "Odatlar" — the interactive habit list: chips tick a habit right from the home screen.
 * (Class name kept from v1/v2 so widgets already placed on a home screen keep working.)
 */
class HomeWidget : FocusGlanceWidget() {

    @Composable
    override fun Content(s: HomeWidgetSnapshot, kind: WidgetSize, w: Float, h: Float) {
        val allDone = s.total > 0 && s.done >= s.total
        val bg = when (kind) {
            WidgetSize.Small -> if (allDone) R.drawable.widget_bg_small_done else R.drawable.widget_bg_small
            WidgetSize.Medium -> if (allDone) R.drawable.widget_bg_wide_done else R.drawable.widget_bg_wide
            WidgetSize.Large -> if (allDone) R.drawable.widget_bg_large_done else R.drawable.widget_bg_large
        }
        WidgetSurface(bg, target = "habits", padding = if (kind == WidgetSize.Small) 12 else 14) {
            when (kind) {
                WidgetSize.Small -> Small(s, w - 24, h - 24)
                WidgetSize.Medium -> Medium(s, w - 28, h - 28)
                WidgetSize.Large -> Large(s, w - 28, h - 28)
            }
        }
    }

    @Composable
    private fun Small(s: HomeWidgetSnapshot, w: Float, h: Float) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            WidgetHeader(s.title, 13f, w - 22, target = "habits")
            VSpace(8)
            when {
                s.total == 0 -> EmptyBody(s, artDp = (h - 24 - 8 - 44 - 10).toInt().coerceIn(36, 90), compact = true)
                s.done >= s.total -> CelebrateBody(s, artDp = (h - 24 - 8 - 24).toInt().coerceIn(40, 96), compact = true)
                else -> ChipList(s, ((h - 24 - 8 + 6) / (40 + 6)).toInt().coerceIn(1, 3), 40, more = false, showCheck = false)
            }
        }
    }

    @Composable
    private fun Medium(s: HomeWidgetSnapshot, w: Float, h: Float) {
        val ring = h.toInt().coerceAtMost(120)
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            HabitsRing(s, ring)
            HSpace(14)
            Column(modifier = GlanceModifier.defaultWeight().fillMaxHeight()) {
                WidgetHeader(s.title, 14f, w - ring - 14 - 22 - (if (s.streakDays > 0) 52 else 0), target = "habits") {
                    if (s.streakDays > 0) StreakPill(s.streakDays.toString())
                }
                VSpace(8)
                when {
                    s.total == 0 -> {
                        BodyText(s.emptyLabel, 12, maxLines = 2)
                        VSpace(6)
                        CtaPill(s.addHabitLabel.ifEmpty { "+" }, R.drawable.ic_widget_plus, openApp(LocalContext.current, "habits"))
                    }
                    s.done >= s.total -> CelebrateCard(s.allDoneLabel.ifBlank { s.title })
                    else -> ChipList(s, ((h - 24 - 8 + 6) / (40 + 6)).toInt().coerceIn(1, 4), 40, more = false)
                }
            }
        }
    }

    @Composable
    private fun Large(s: HomeWidgetSnapshot, w: Float, h: Float) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                HabitsRing(s, 96)
                HSpace(16)
                Column(modifier = GlanceModifier.defaultWeight()) {
                    WidgetHeader(s.title, 19f, w - 96 - 16 - 22, target = "habits")
                    VSpace(4)
                    BodyText(
                        when {
                            s.total == 0 -> s.emptyLabel
                            s.done >= s.total -> s.allDoneLabel.ifBlank { s.progressLabel }
                            else -> s.progressLabel
                        },
                        13, maxLines = 2
                    )
                    if (s.streakDays > 0) {
                        VSpace(8)
                        StreakPill(s.streakLabel)
                    }
                }
            }
            VSpace(14)
            when {
                s.total == 0 -> Box(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), contentAlignment = Alignment.Center) {
                    EmptyBody(s, artDp = (h - 96 - 14 - 70).toInt().coerceIn(56, 130), compact = false)
                }
                s.done >= s.total -> Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    ChipList(s, ((h - 96 - 14 + 6) / (44 + 6)).toInt().coerceIn(1, 6), 44)
                }
                else -> Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    ChipList(s, ((h - 96 - 14 + 6) / (44 + 6)).toInt().coerceIn(1, 6), 44)
                }
            }
        }
    }

    @Composable
    private fun HabitsRing(s: HomeWidgetSnapshot, sizeDp: Int) {
        val fraction = if (s.total == 0) 0f else s.done.toFloat() / s.total
        NiholRing(fraction, sizeDp, strokeDp = (sizeDp / 13f).coerceIn(6f, 9f)) {
            RingCenter(s, sizeDp)
        }
    }

    @Composable
    private fun ChipList(s: HomeWidgetSnapshot, rows: Int, chipDp: Int, more: Boolean = true, showCheck: Boolean = true) {
        // Large: when more habits wait than fit, the last row becomes a short "+N" note (the ring keeps the full count).
        val hidden = s.habits.size - rows
        val shown = if (hidden > 0 && more && rows >= 2) rows - 1 else rows
        s.habits.take(shown).forEachIndexed { i, habit ->
            if (i > 0) VSpace(6)
            HabitChip(habit, chipDp, showCheck)
        }
        if (hidden > 0 && more && shown >= 1) {
            VSpace(6)
            Box(
                modifier = GlanceModifier.background(ImageProvider(R.drawable.widget_pill_more)).padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) { BodyText("+${s.total - shown}", 12, bold = true, maxLines = 1) }
        }
    }
}

/** Shared centre of the habit ring: counter, a bloom when all is done, a seedling when there is nothing yet. */
@Composable
internal fun RingCenter(s: HomeWidgetSnapshot, ringDp: Int) {
    when {
        s.total == 0 -> Art(R.drawable.widget_art_sprout, (ringDp * 0.62f).toInt())
        s.done >= s.total -> Art(R.drawable.widget_art_bloom, (ringDp * 0.66f).toInt())
        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LoraNumber(s.done.toString(), "/${s.total}", (ringDp * 0.30f).coerceIn(18f, 40f))
            if (ringDp >= 84 && s.todayLabel.isNotEmpty()) BodyText(s.todayLabel, 11, maxLines = 1)
        }
    }
}

@Composable
internal fun EmptyBody(s: HomeWidgetSnapshot, artDp: Int, compact: Boolean) {
    Column(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Art(R.drawable.widget_art_sprout, artDp)
        if (!compact) {
            BodyText(s.emptyLabel, 13, center = true)
            VSpace(8)
        } else VSpace(4)
        CtaPill(s.addHabitLabel.ifEmpty { "+" }, R.drawable.ic_widget_plus, openApp(LocalContext.current, "habits"), fill = compact)
    }
}

@Composable
internal fun CelebrateBody(s: HomeWidgetSnapshot, artDp: Int, compact: Boolean) {
    Column(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Art(R.drawable.widget_art_bloom, artDp)
        val text = s.allDoneLabel.ifBlank { s.title }
        // Small widget: only the exclamation ("Barakalla!") fits under the flower.
        val shown = if (compact && '!' in text) text.substringBefore('!') + "!" else text
        BodyText(shown, if (compact) 13 else 14, color = WColors.text, center = true, bold = true, maxLines = if (compact) 1 else 2)
    }
}

@Composable
internal fun CelebrateCard(text: String) {
    Row(
        modifier = GlanceModifier.fillMaxWidth().background(ImageProvider(R.drawable.widget_card_celebrate)).padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Art(R.drawable.widget_art_bloom, 40)
        HSpace(8)
        BodyText(text, 13, color = WColors.text, bold = true, modifier = GlanceModifier.defaultWeight())
    }
}

/** Last snapshot read from storage, shared by every widget session in this process; also the gallery sample. */
internal object HomeWidgetData {
    private val _snapshot = MutableStateFlow<HomeWidgetSnapshot?>(null)
    val snapshot: StateFlow<HomeWidgetSnapshot?> = _snapshot.asStateFlow()

    fun reload() {
        _snapshot.value = HomeWidgetSnapshot.loadForToday()
    }

    /** Before the app has published anything: an inviting empty state in the system language (never a bare name). */
    fun placeholder(context: Context): HomeWidgetSnapshot = HomeWidgetSnapshot(
        date = "",
        done = 0,
        total = 0,
        streakDays = 0,
        habits = emptyList(),
        title = context.getString(R.string.widget_habits_name),
        streakLabel = "",
        emptyLabel = context.getString(R.string.widget_open_app_hint),
        addHabitLabel = context.getString(R.string.widget_open_app_cta)
    )

    /** Redraws every FocusApp widget (all kinds, live sessions included). */
    suspend fun updateAll(context: Context) {
        HomeWidget().updateAll(context)
        TodayWidget().updateAll(context)
        FocusWidget().updateAll(context)
        MahallaWidget().updateAll(context)
        StreakWidget().updateAll(context)
    }
}

/** Re-reads the stored snapshot and redraws every placed widget. */
suspend fun refreshHomeWidgets(context: Context) {
    AndroidPlatformContext.init(context)
    HomeWidgetData.reload()
    HomeWidgetData.updateAll(context)
}
