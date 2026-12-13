package uz.toshmatov.focus.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import uz.toshmatov.focus.MainActivity
import uz.toshmatov.focus.R
import uz.toshmatov.focus.core.design.icon.HabitIcons
import uz.toshmatov.focus.core.design.icon.HabitTone
import uz.toshmatov.focus.core.design.theme.AmberDark
import uz.toshmatov.focus.core.design.theme.CalmMint
import uz.toshmatov.focus.core.design.theme.DeepForest
import uz.toshmatov.focus.core.design.theme.ForestInk
import uz.toshmatov.focus.core.design.theme.IvoryText
import uz.toshmatov.focus.core.design.theme.MintGlow
import uz.toshmatov.focus.core.design.theme.MutedGreen
import uz.toshmatov.focus.core.design.theme.PureWhite
import uz.toshmatov.focus.core.design.theme.SoftGreyText
import uz.toshmatov.focus.core.design.theme.SupportiveBlue
import uz.toshmatov.focus.core.design.theme.WarningAmber
import uz.toshmatov.focus.domain.widget.WidgetHabit

/**
 * Brand of the widgets in one place (the name/logo are still being decided): the name is `@string/app_name`,
 * the mark is [logo]. Swap them here and every widget follows.
 */
object WidgetBrand {
    @DrawableRes val logo: Int = R.drawable.ic_widget_leaf
    fun name(context: Context): String = context.getString(R.string.app_name)
}

/** Calm Organic tokens (core/design/theme/Color.kt) as day/night pairs for the launcher to pick from. */
internal object WColors {
    val text = ColorProvider(day = ForestInk, night = IvoryText)
    val muted = ColorProvider(day = Color(0xFF4A5C52), night = SoftGreyText)
    val doneText = ColorProvider(day = Color(0xFF557060), night = Color(0xFF8DA597))
    val accent = ColorProvider(day = CalmMint, night = MintGlow)
    val accentSoft = ColorProvider(day = Color(0xFFA6D8B4), night = Color(0xFF2A6343))
    val track = ColorProvider(day = Color(0xFFD3E2D4), night = Color(0xFF1E3028))
    val ringFace = ColorProvider(day = Color(0xB3FFFFFF), night = Color(0xFF111D18))
    val checkEmpty = ColorProvider(day = MutedGreen, night = Color(0xFF6C8A78))
    val amber = ColorProvider(day = Color(0xFFA8560F), night = AmberDark)
    val amberSoft = ColorProvider(day = Color(0xFFF5C98F), night = Color(0xFF5A3A17))
    val amberStrong = ColorProvider(day = WarningAmber, night = Color(0xFFF2B25C))
    val ctaText = ColorProvider(day = PureWhite, night = DeepForest)
    val shield = ColorProvider(day = SupportiveBlue, night = Color(0xFF7FB8C9))
    val tick = ColorProvider(day = PureWhite, night = DeepForest)
}

internal enum class WidgetSize { Small, Medium, Large }

internal fun widgetSize(widthDp: Float, heightDp: Float): WidgetSize = when {
    widthDp < 200f -> WidgetSize.Small
    heightDp < 250f -> WidgetSize.Medium
    else -> WidgetSize.Large
}

/** Opens the app; [target] lands on a screen (see LaunchRequests.openFromWidget). Unique data Uri per target. */
internal fun openApp(context: Context, target: String = "home"): Action =
    actionStartActivity(
        Intent(context, MainActivity::class.java)
            .setData(Uri.parse("focusapp://widget/$target"))
            .putExtra(MainActivity.EXTRA_WIDGET_OPEN, target)
    )

/** Root of every widget: hand-drawn organic background (night variant from drawable-night) + 28dp corners. */
@Composable
internal fun WidgetSurface(@DrawableRes background: Int, target: String, padding: Int, content: @Composable () -> Unit) {
    val context = LocalContext.current
    Box(
        modifier = GlanceModifier.fillMaxSize().appWidgetBackground().cornerRadius(28.dp).clickable(openApp(context, target)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            provider = ImageProvider(background),
            contentDescription = null,
            modifier = GlanceModifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Box(modifier = GlanceModifier.fillMaxSize().padding(padding.dp), contentAlignment = Alignment.Center) { content() }
    }
}

private fun Context.density() = resources.displayMetrics.density

/**
 * The "nihol" ring (see [WidgetArt.ring]) on a soft face disk; [warm] swaps the mint for the amber of the focus widget.
 */
@Composable
internal fun NiholRing(fraction: Float, sizeDp: Int, strokeDp: Float, warm: Boolean = false, center: @Composable () -> Unit) {
    val density = LocalContext.current.density()
    val ring = WidgetArt.ring(WidgetArt.px(sizeDp.toFloat(), density), strokeDp * density, fraction)
    val faceDp = (sizeDp - 2 * (strokeDp * 1.9f + strokeDp)).toInt().coerceAtLeast(8)
    Box(modifier = GlanceModifier.size(sizeDp.dp), contentAlignment = Alignment.Center) {
        Image(ImageProvider(R.drawable.widget_badge), null, GlanceModifier.size(faceDp.dp), colorFilter = ColorFilter.tint(WColors.ringFace))
        Image(ImageProvider(ring.track), null, GlanceModifier.size(sizeDp.dp), colorFilter = ColorFilter.tint(WColors.track))
        ring.arc?.let {
            Image(ImageProvider(it), null, GlanceModifier.size(sizeDp.dp), colorFilter = ColorFilter.tint(if (warm) WColors.amberSoft else WColors.accentSoft))
        }
        Image(ImageProvider(ring.glow), null, GlanceModifier.size(sizeDp.dp), colorFilter = ColorFilter.tint(if (warm) WColors.amberStrong else WColors.accent))
        center()
    }
}

/** Big Lora counter with a smaller suffix sharing its baseline ("3" + "/5", "45" + " daq"). */
@Composable
internal fun LoraNumber(main: String, suffix: String?, sizeSp: Float, color: ColorProvider = WColors.text) {
    val context = LocalContext.current
    val d = context.density()
    val bold = WidgetArt.Fonts.loraBold(context)
    val semi = WidgetArt.Fonts.loraSemiBold(context)
    val (boxH, baseline) = WidgetArt.baselineOf(bold, sizeSp * d)
    val mainBmp = WidgetArt.text(main, bold, sizeSp * d, boxHeightPx = boxH, baselinePx = baseline)
    Row(verticalAlignment = Alignment.Bottom) {
        Image(ImageProvider(mainBmp), main, GlanceModifier.width((mainBmp.width / d).dp).height((boxH / d).dp), colorFilter = ColorFilter.tint(color))
        if (!suffix.isNullOrEmpty()) {
            val sufBmp = WidgetArt.text(suffix, semi, sizeSp * 0.46f * d, boxHeightPx = boxH, baselinePx = baseline)
            Image(ImageProvider(sufBmp), suffix, GlanceModifier.width((sufBmp.width / d).dp).height((boxH / d).dp), colorFilter = ColorFilter.tint(WColors.muted))
        }
    }
}

/** A Lora title (serif like the app's headings), ellipsized to [maxWidthDp]. */
@Composable
internal fun LoraTitle(text: String, sizeSp: Float, maxWidthDp: Float, color: ColorProvider = WColors.text) {
    val context = LocalContext.current
    val d = context.density()
    val bmp = WidgetArt.text(text, WidgetArt.Fonts.loraSemiBold(context), sizeSp * d, maxWidthPx = maxWidthDp * d)
    Image(ImageProvider(bmp), text, GlanceModifier.width((bmp.width / d).dp).height((bmp.height / d).dp), colorFilter = ColorFilter.tint(color))
}

@Composable
internal fun BodyText(text: String, sizeSp: Int = 13, color: ColorProvider = WColors.muted, maxLines: Int = 2, center: Boolean = false, bold: Boolean = false, modifier: GlanceModifier = GlanceModifier) {
    Text(
        text = text,
        maxLines = maxLines,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = sizeSp.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            textAlign = if (center) TextAlign.Center else TextAlign.Start
        )
    )
}

@Composable
internal fun StreakPill(label: String) {
    Row(
        modifier = GlanceModifier.background(ImageProvider(R.drawable.widget_pill_streak)).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(ImageProvider(R.drawable.ic_widget_flame), null, GlanceModifier.size(14.dp), colorFilter = ColorFilter.tint(WColors.amberStrong))
        Spacer(GlanceModifier.width(4.dp))
        Text(label, maxLines = 1, style = TextStyle(color = WColors.amber, fontSize = 12.sp, fontWeight = FontWeight.Bold))
    }
}

/** Dark (light theme) / mint (dark theme) call-to-action pill, at least 44dp tall. */
@Composable
internal fun CtaPill(label: String, @DrawableRes icon: Int, action: Action, fill: Boolean = false) {
    Row(
        modifier = (if (fill) GlanceModifier.fillMaxWidth() else GlanceModifier)
            .height(44.dp)
            .background(ImageProvider(R.drawable.widget_pill_cta))
            .padding(horizontal = if (fill) 10.dp else 16.dp)
            .clickable(action),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(ImageProvider(icon), null, GlanceModifier.size(16.dp), colorFilter = ColorFilter.tint(WColors.ctaText))
        Spacer(GlanceModifier.width(6.dp))
        Text(label, maxLines = 1, style = TextStyle(color = WColors.ctaText, fontSize = 14.sp, fontWeight = FontWeight.Bold))
    }
}

/** Header: brand mark + Lora title, opens the app. [trailing] sits at the end (streak pill). */
@Composable
internal fun WidgetHeader(title: String, titleSp: Float, maxTitleDp: Float, target: String, trailing: (@Composable () -> Unit)? = null) {
    val context = LocalContext.current
    Row(modifier = GlanceModifier.fillMaxWidth().clickable(openApp(context, target)), verticalAlignment = Alignment.CenterVertically) {
        Image(ImageProvider(WidgetBrand.logo), WidgetBrand.name(context), GlanceModifier.size(16.dp), colorFilter = ColorFilter.tint(WColors.accent))
        Spacer(GlanceModifier.width(6.dp))
        LoraTitle(title, titleSp, maxTitleDp)
        Spacer(GlanceModifier.defaultWeight())
        trailing?.invoke()
    }
}

/** The habit's tonal badge, same colours and glyph as HabitIconBadge in the app (inverted when done). */
@Composable
internal fun HabitBadge(habit: WidgetHabit, sizeDp: Int) {
    val icon = HabitIcons.resolve(habit.icon.ifEmpty { null })
    val tone = HabitTone.entries.firstOrNull { it.name == habit.tone } ?: icon.tone
    val container = ColorProvider(day = tone.lightContainer, night = tone.darkContainer)
    val content = ColorProvider(day = tone.lightContent, night = tone.darkContent)
    val d = LocalContext.current.density()
    val glyphDp = (sizeDp * 0.56f)
    Box(modifier = GlanceModifier.size(sizeDp.dp), contentAlignment = Alignment.Center) {
        Image(ImageProvider(R.drawable.widget_badge), null, GlanceModifier.size(sizeDp.dp), colorFilter = ColorFilter.tint(if (habit.done) content else container))
        Image(
            ImageProvider(WidgetArt.icon(icon, WidgetArt.px(glyphDp, d))),
            null,
            GlanceModifier.size(glyphDp.dp),
            colorFilter = ColorFilter.tint(if (habit.done) container else content)
        )
    }
}

/** One habit as a soft chip; the whole chip (>= 40dp tall) ticks/unticks it right from the widget. */
@Composable
internal fun HabitChip(habit: WidgetHabit, heightDp: Int, showCheck: Boolean = true) {
    val toggle = if (habit.id.isEmpty()) GlanceModifier else
        GlanceModifier.clickable(actionRunCallback<ToggleHabitAction>(actionParametersOf(ToggleHabitAction.HabitIdKey to habit.id)))
    Row(
        modifier = GlanceModifier.fillMaxWidth().height(heightDp.dp)
            .background(ImageProvider(if (habit.done) R.drawable.widget_chip_done else R.drawable.widget_chip_pending))
            .padding(start = 6.dp, end = 12.dp)
            .then(toggle),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HabitBadge(habit, (heightDp - 14).coerceIn(22, 32))
        Spacer(GlanceModifier.width(10.dp))
        Text(
            text = habit.title,
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight(),
            style = TextStyle(color = if (habit.done) WColors.doneText else WColors.text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        )
        if (showCheck) {
            Spacer(GlanceModifier.width(8.dp))
            Image(
                ImageProvider(if (habit.done) R.drawable.ic_widget_check_circle else R.drawable.ic_widget_circle_outline),
                contentDescription = null,
                modifier = GlanceModifier.size(22.dp),
                colorFilter = ColorFilter.tint(if (habit.done) WColors.accent else WColors.checkEmpty)
            )
        }
    }
}

@Composable
internal fun Art(@DrawableRes res: Int, sizeDp: Int) {
    Image(ImageProvider(res), null, GlanceModifier.size(sizeDp.dp), contentScale = ContentScale.Fit)
}

@Composable
internal fun VSpace(dp: Int) = Spacer(GlanceModifier.height(dp.dp))

@Composable
internal fun HSpace(dp: Int) = Spacer(GlanceModifier.width(dp.dp))

@Composable
internal fun CenteredColumn(content: @Composable () -> Unit) {
    Column(
        modifier = GlanceModifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) { content() }
}
