package uz.toshmatov.focus.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import uz.toshmatov.focus.R
import uz.toshmatov.focus.domain.usecase.SHIELD_MAX
import uz.toshmatov.focus.domain.widget.HomeWidgetSnapshot
import uz.toshmatov.focus.domain.widget.WidgetDay

private fun bgFor(kind: WidgetSize, done: Boolean = false) = when (kind) {
    WidgetSize.Small -> if (done) R.drawable.widget_bg_small_done else R.drawable.widget_bg_small
    WidgetSize.Medium -> if (done) R.drawable.widget_bg_wide_done else R.drawable.widget_bg_wide
    WidgetSize.Large -> if (done) R.drawable.widget_bg_large_done else R.drawable.widget_bg_large
}

private fun HomeWidgetSnapshot.allDone() = total > 0 && done >= total

/** "Bugun" — one glance at the day: the nihol ring as the hero, streak beside it. Tap opens the app. */
class TodayWidget : FocusGlanceWidget() {
    @Composable
    override fun Content(s: HomeWidgetSnapshot, kind: WidgetSize, w: Float, h: Float) {
        WidgetSurface(bgFor(kind, s.allDone()), target = "home", padding = 14) {
            val fraction = if (s.total == 0) 0f else s.done.toFloat() / s.total
            if (kind == WidgetSize.Small) {
                val ring = (minOf(w - 28, h - 28 - 40)).toInt().coerceIn(60, 132)
                CenteredColumn {
                    NiholRing(fraction, ring, strokeDp = (ring / 12f).coerceIn(6f, 10f)) { RingCenter(s, ring) }
                    VSpace(6)
                    when {
                        s.total == 0 -> BodyText(s.addHabitLabel.ifEmpty { s.title }, 12, color = WColors.accent, bold = true, maxLines = 1)
                        s.streakDays > 0 -> StreakPill(s.streakDays.toString())
                        else -> BodyText(s.progressLabel.ifEmpty { s.title }, 12, maxLines = 1)
                    }
                }
            } else {
                val ring = (h - 28).toInt().coerceIn(72, 150)
                Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    NiholRing(fraction, ring, strokeDp = (ring / 12f).coerceIn(6f, 11f)) { RingCenter(s, ring) }
                    HSpace(16)
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        LoraTitle(s.title, 18f, w - 28 - ring - 16)
                        VSpace(4)
                        BodyText(
                            when {
                                s.total == 0 -> s.emptyLabel
                                s.allDone() -> s.allDoneLabel.ifBlank { s.progressLabel }
                                else -> s.progressLabel
                            },
                            13, maxLines = 2
                        )
                        VSpace(10)
                        when {
                            s.total == 0 -> CtaPill(s.addHabitLabel.ifEmpty { "+" }, R.drawable.ic_widget_plus, openApp(LocalContext.current, "habits"))
                            s.streakDays > 0 -> StreakPill(s.streakLabel)
                            else -> s.habits.firstOrNull { !it.done }?.let { next ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    HabitBadge(next, 24)
                                    HSpace(8)
                                    BodyText(next.title, 13, color = WColors.text, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** "Pomodoro" — warm amber ring of today's focus minutes against the daily goal, and a big start button. */
class FocusWidget : FocusGlanceWidget() {
    @Composable
    override fun Content(s: HomeWidgetSnapshot, kind: WidgetSize, w: Float, h: Float) {
        val context = LocalContext.current
        val x = s.extra
        val goal = s.dailyGoalMinutes.coerceAtLeast(1)
        val fraction = s.focusMinutesToday.toFloat() / goal
        val start = openApp(context, "focus")
        val cta = x.focusCta.ifEmpty { context.getString(R.string.widget_focus_cta) }
        WidgetSurface(bgFor(kind, s.focusMinutesToday >= goal && s.dailyGoalMinutes > 0), target = "focus_open", padding = 14) {
            if (kind == WidgetSize.Small) {
                val ring = (minOf(w - 28, h - 28 - 44 - 12)).toInt().coerceIn(56, 120)
                CenteredColumn {
                    NiholRing(fraction, ring, strokeDp = (ring / 12f).coerceIn(6f, 10f), warm = true) { FocusCenter(s, ring) }
                    VSpace(8)
                    CtaPill(cta, R.drawable.ic_widget_play, start, fill = true)
                }
            } else {
                val ring = (h - 28).toInt().coerceIn(72, 150)
                Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    NiholRing(fraction, ring, strokeDp = (ring / 12f).coerceIn(6f, 11f), warm = true) { FocusCenter(s, ring) }
                    HSpace(16)
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        LoraTitle(x.focusTitle.ifEmpty { context.getString(R.string.widget_focus_name) }, 18f, w - 28 - ring - 16)
                        if (s.dailyGoalMinutes > 0 && x.goalTemplate.isNotEmpty()) {
                            VSpace(4)
                            BodyText(x.goalTemplate.replace("{n}", s.dailyGoalMinutes.toString()), 13, maxLines = 1)
                        }
                        VSpace(10)
                        CtaPill(cta, R.drawable.ic_widget_play, start)
                    }
                }
            }
        }
    }

    @Composable
    private fun FocusCenter(s: HomeWidgetSnapshot, ring: Int) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LoraNumber(s.focusMinutesToday.toString(), null, (ring * 0.30f).coerceIn(18f, 40f))
            BodyText(s.extra.minutesShort.ifEmpty { "min" }, 11, maxLines = 1)
        }
    }
}

/** "Mahalla" — the user's own street: the latest buildings on a hill, run-down when focus has been missed. */
class MahallaWidget : FocusGlanceWidget() {
    @Composable
    override fun Content(s: HomeWidgetSnapshot, kind: WidgetSize, w: Float, h: Float) {
        val context = LocalContext.current
        val x = s.extra
        val decayed = s.mahallaDecay != "NONE"
        val title = x.mahallaTitle.ifEmpty { context.getString(R.string.widget_mahalla_name) }
        WidgetSurface(bgFor(kind), target = "mahalla", padding = 14) {
            Column(modifier = GlanceModifier.fillMaxSize()) {
                if (kind == WidgetSize.Small) {
                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                        LoraNumber(s.mahallaBuildings.toString(), null, 26f)
                        HSpace(6)
                        BodyText(x.buildingsTemplate.replace("{n}", "").trim().ifEmpty { title }, 12, maxLines = 1)
                    }
                } else {
                    WidgetHeader(title, 16f, w - 28 - 22 - 80, target = "mahalla") {
                        if (s.mahallaBuildings > 0) BodyText(x.buildingsTemplate.replace("{n}", s.mahallaBuildings.toString()), 12, bold = true, maxLines = 1)
                    }
                }
                VSpace(6)
                if (s.mahallaBuildings == 0) {
                    // Nothing built yet: a seedling on empty ground and the way to the first building.
                    Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                        if (kind != WidgetSize.Medium) Art(R.drawable.widget_art_sprout, if (kind == WidgetSize.Large) 120 else 44)
                        if (kind != WidgetSize.Small) {
                            BodyText(x.mahallaEmpty, 13, center = true, maxLines = 2)
                            VSpace(8)
                        } else VSpace(4)
                        CtaPill(x.focusCta.ifEmpty { context.getString(R.string.widget_focus_cta) }, R.drawable.ic_widget_play, openApp(context, "focus"), fill = kind == WidgetSize.Small)
                    }
                    return@Column
                }
                Box(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), contentAlignment = Alignment.BottomCenter) {
                    Street(s, kind, w - 28)
                    if (decayed) {
                        Image(ImageProvider(R.drawable.widget_veil), null, GlanceModifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                        Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                            if (kind != WidgetSize.Small) LoraTitle(x.mahallaFadedTitle, 15f, w - 60)
                            if (kind == WidgetSize.Large) BodyText(x.mahallaFadedBody, 12, center = true)
                            VSpace(6)
                            CtaPill(x.focusCta.ifEmpty { context.getString(R.string.widget_focus_cta) }, R.drawable.ic_widget_play, openApp(context, "focus"))
                        }
                    }
                }
                if (!decayed && kind != WidgetSize.Small) {
                    VSpace(6)
                    BodyText(if (s.mahallaBuildings == 0) x.mahallaEmpty else x.mahallaFresh, 12, maxLines = 1)
                }
            }
        }
    }

    @Composable
    private fun Street(s: HomeWidgetSnapshot, kind: WidgetSize, widthDp: Float) {
        val count = s.mahallaBuildings
        val slots = when (kind) { WidgetSize.Small -> 3; WidgetSize.Medium -> 5; WidgetSize.Large -> 5 }
        val bDp = (widthDp / slots).toInt().coerceAtMost(if (kind == WidgetSize.Large) 62 else 52)
        Column(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (kind == WidgetSize.Large && count > slots) {
                // Back row: the older part of the street, smaller (further away).
                val back = listOf(
                    R.drawable.widget_building_garden, R.drawable.widget_building_tea, R.drawable.widget_building_dome,
                    R.drawable.widget_building_garden, R.drawable.widget_building_house
                ).take((count - slots).coerceAtMost(5))
                Row(verticalAlignment = Alignment.Bottom) {
                    back.forEach { res ->
                        Image(ImageProvider(res), null, GlanceModifier.width((bDp * 0.78f).toInt().dp).height((bDp * 0.78f * 64 / 56).toInt().dp))
                    }
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                if (count == 0) {
                    Art(R.drawable.widget_art_sprout, (bDp * 1.3f).toInt())
                } else {
                    // Tier ladder by count: the street gets richer as more focus is put in.
                    val ladder = listOf(
                        R.drawable.widget_building_house, R.drawable.widget_building_garden, R.drawable.widget_building_tea,
                        R.drawable.widget_building_dome, R.drawable.widget_building_bazaar, R.drawable.widget_building_house
                    )
                    ladder.take(count.coerceAtMost(slots)).forEachIndexed { i, res ->
                        val big = i == 3 || i == 2
                        Image(ImageProvider(res), null, GlanceModifier.width(bDp.dp).height(((if (big) 1.12f else 1f) * bDp * 64 / 56).toInt().dp))
                    }
                }
            }
            Box(contentAlignment = Alignment.BottomCenter) {
                Image(ImageProvider(R.drawable.widget_mahalla_ground), null, GlanceModifier.fillMaxWidth().height(14.dp), contentScale = ContentScale.FillBounds)
                if (s.mahallaDecay == "OVERGROWN") {
                    Image(ImageProvider(R.drawable.widget_mahalla_weeds), null, GlanceModifier.fillMaxWidth().height(18.dp), contentScale = ContentScale.FillBounds)
                }
            }
        }
    }
}

/** "Streak" — the flame, the count, banked shields and a mini week of focus days. Opens achievements. */
class StreakWidget : FocusGlanceWidget() {
    @Composable
    override fun Content(s: HomeWidgetSnapshot, kind: WidgetSize, w: Float, h: Float) {
        val x = s.extra
        WidgetSurface(bgFor(kind), target = "achievements", padding = 14) {
            if (kind == WidgetSize.Small) {
                CenteredColumn {
                    Art(R.drawable.widget_art_flame, (h * 0.32f).toInt().coerceIn(36, 64))
                    Row(verticalAlignment = Alignment.Bottom) {
                        LoraNumber(s.streakDays.toString(), " ${x.daysUnit}".trimEnd(), 30f)
                    }
                    VSpace(6)
                    if (s.streakDays == 0 && x.streakEmpty.isNotEmpty()) BodyText(x.streakEmpty, 11, center = true, maxLines = 2) else Shields(s.shields)
                }
            } else {
                Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = GlanceModifier.fillMaxHeight().width(96.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                        Art(R.drawable.widget_art_flame, 54)
                        LoraNumber(s.streakDays.toString(), null, 32f)
                        BodyText(x.daysUnit, 12, maxLines = 1)
                    }
                    HSpace(12)
                    Column(modifier = GlanceModifier.defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            BodyText(x.weekTitle.ifEmpty { x.streakTitle }, 12, bold = true, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                            Shields(s.shields)
                        }
                        VSpace(10)
                        Week(s, (w - 28 - 96 - 12))
                        if (s.streakDays == 0 && x.streakEmpty.isNotEmpty()) {
                            VSpace(10)
                            BodyText(x.streakEmpty, 12, maxLines = 2)
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun Shields(count: Int) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(SHIELD_MAX) { i ->
                if (i > 0) HSpace(3)
                val filled = i < count
                Image(
                    ImageProvider(if (filled) R.drawable.ic_widget_shield else R.drawable.ic_widget_shield_outline),
                    null,
                    GlanceModifier.size(18.dp),
                    colorFilter = ColorFilter.tint(if (filled) WColors.shield else WColors.checkEmpty)
                )
            }
        }
    }

    @Composable
    private fun Week(s: HomeWidgetSnapshot, widthDp: Float) {
        val days = s.week.ifEmpty { return }
        val cell = (widthDp / 7f).toInt().coerceIn(26, 44)
        val dot = (cell - 6).coerceIn(20, 30)
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            days.forEachIndexed { i, day ->
                Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        s.weekdayLabels.getOrNull(day.dow - 1)?.take(2).orEmpty(),
                        maxLines = 1,
                        style = TextStyle(color = if (i == days.lastIndex) WColors.accent else WColors.muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    )
                    VSpace(4)
                    DayDot(day, today = i == days.lastIndex, sizeDp = dot)
                }
            }
        }
    }

    @Composable
    private fun DayDot(day: WidgetDay, today: Boolean, sizeDp: Int) {
        Box(modifier = GlanceModifier.size(sizeDp.dp), contentAlignment = Alignment.Center) {
            when {
                day.focused -> {
                    Image(ImageProvider(R.drawable.widget_badge), null, GlanceModifier.size(sizeDp.dp), colorFilter = ColorFilter.tint(WColors.accent))
                    Image(ImageProvider(R.drawable.ic_widget_tick), null, GlanceModifier.size((sizeDp * 0.7f).toInt().dp), colorFilter = ColorFilter.tint(WColors.tick))
                }
                day.shielded -> Image(ImageProvider(R.drawable.ic_widget_shield), null, GlanceModifier.size(sizeDp.dp), colorFilter = ColorFilter.tint(WColors.shield))
                today -> Image(ImageProvider(R.drawable.ic_widget_circle_outline), null, GlanceModifier.size(sizeDp.dp), colorFilter = ColorFilter.tint(WColors.accent))
                else -> Image(ImageProvider(R.drawable.widget_badge), null, GlanceModifier.size((sizeDp * 0.8f).toInt().dp), colorFilter = ColorFilter.tint(WColors.track))
            }
        }
    }
}
