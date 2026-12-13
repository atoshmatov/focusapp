package uz.toshmatov.focus.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.graphics.PathParser
import uz.toshmatov.focus.core.design.icon.HabitIcon
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Glance has no Canvas and no custom fonts, so the custom bits of the widget are drawn here as white alpha masks.
 * Every mask is tinted in the layout with a day/night ColorProvider, so the launcher still switches light/dark
 * on its own without the widget being redrawn.
 */
internal object WidgetArt {

    /** Ring layers: [track] full circle, [arc] the progress arc, [glow] an alpha ramp along the arc + the leaf tip. */
    class Ring(val track: Bitmap, val arc: Bitmap?, val glow: Bitmap)

    /**
     * The "nihol" ring: a soft gradient arc (light at the start, deep at the tip) that ends in a small leaf, as if
     * the day's progress were a growing shoot. With nothing done yet the leaf waits alone at 12 o'clock.
     */
    fun ring(sizePx: Int, strokePx: Float, fraction: Float): Ring {
        val f = fraction.coerceIn(0f, 1f)
        val leafRoom = strokePx * 0.9f
        val inset = strokePx / 2f + leafRoom
        val oval = RectF(inset, inset, sizePx - inset, sizePx - inset)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            strokeCap = Paint.Cap.ROUND
            color = Color.WHITE
        }

        val track = newBitmap(sizePx, sizePx)
        Canvas(track).drawArc(oval, 0f, 360f, false, stroke)

        val sweep = 360f * f
        val arc = if (f > 0f) newBitmap(sizePx, sizePx).also { Canvas(it).drawArc(oval, -90f, sweep, false, stroke) } else null

        val glow = newBitmap(sizePx, sizePx)
        val canvas = Canvas(glow)
        if (f > 0f) {
            val c = sizePx / 2f
            val end = (sweep / 360f).coerceAtMost(0.999f)
            val shader = SweepGradient(c, c, intArrayOf(Color.argb(20, 255, 255, 255), Color.WHITE, Color.WHITE), floatArrayOf(0f, end, 1f))
            shader.setLocalMatrix(Matrix().apply { setRotate(-90f, c, c) })
            canvas.drawArc(oval, -90f, sweep, false, Paint(stroke).apply { this.shader = shader })
        }
        drawLeafTip(canvas, oval, sweep, strokePx)
        return Ring(track, arc, glow)
    }

    /** A leaf growing out of the arc's end, pointing along the direction of travel and leaning slightly outward. */
    private fun drawLeafTip(canvas: Canvas, oval: RectF, sweep: Float, strokePx: Float) {
        val r = oval.width() / 2f
        val angle = Math.toRadians((-90f + sweep).toDouble())
        val x = oval.centerX() + r * cos(angle).toFloat()
        val y = oval.centerY() + r * sin(angle).toFloat()
        val length = strokePx * 2.9f
        val width = strokePx * 0.95f
        // Pointed almond leaf: fuller near the stem, a fine tip.
        val leaf = Path().apply {
            moveTo(0f, 0f)
            cubicTo(length * 0.18f, -width * 1.15f, length * 0.62f, -width * 1.05f, length, -width * 0.1f)
            cubicTo(length * 0.62f, width * 0.95f, length * 0.18f, width * 0.95f, 0f, 0f)
            close()
        }
        canvas.save()
        canvas.translate(x, y)
        // Tangent of a clockwise circle is the radius angle + 90 deg; -28 deg tilts the leaf out of the ring.
        canvas.rotate(sweep - 38f)
        canvas.drawPath(leaf, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.drawCircle(0f, 0f, strokePx * 0.48f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.restore()
    }

    /**
     * Single-line text mask. [boxHeightPx]/[baselinePx] let two masks of different sizes share a baseline
     * when they sit side by side (big counter + small "/5").
     */
    fun text(
        text: String,
        typeface: Typeface,
        textSizePx: Float,
        maxWidthPx: Float = Float.MAX_VALUE,
        boxHeightPx: Int? = null,
        baselinePx: Float? = null
    ): Bitmap {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.typeface = typeface
            textSize = textSizePx
            color = Color.WHITE
        }
        val shown = TextUtils.ellipsize(text, paint, maxWidthPx, TextUtils.TruncateAt.END).toString().ifEmpty { " " }
        val fm = paint.fontMetrics
        val height = boxHeightPx ?: ceil(fm.descent - fm.ascent).toInt()
        val width = ceil(paint.measureText(shown)).toInt().coerceAtLeast(1) + 2
        val bitmap = newBitmap(width, height)
        Canvas(bitmap).drawText(shown, 1f, baselinePx ?: -fm.ascent, paint)
        return bitmap
    }

    fun baselineOf(typeface: Typeface, textSizePx: Float): Pair<Int, Float> {
        val fm = Paint().apply { this.typeface = typeface; textSize = textSizePx }.fontMetrics
        return ceil(fm.descent - fm.ascent).toInt() to -fm.ascent
    }

    /** The habit's own app icon (24-unit outline paths) as a mask, same glyph as HabitIconBadge in the app. */
    fun icon(icon: HabitIcon, sizePx: Int): Bitmap {
        val bitmap = newBitmap(sizePx, sizePx)
        val canvas = Canvas(bitmap)
        val scale = sizePx / 24f
        canvas.scale(scale, scale)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.9f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = Color.WHITE
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        icon.strokePaths.forEach { d -> runCatching { PathParser.createPathFromPathData(d) }.getOrNull()?.let { canvas.drawPath(it, strokePaint) } }
        icon.fillPaths.forEach { d -> runCatching { PathParser.createPathFromPathData(d) }.getOrNull()?.let { canvas.drawPath(it, fillPaint) } }
        return bitmap
    }

    private fun newBitmap(w: Int, h: Int) = Bitmap.createBitmap(w.coerceAtLeast(1), h.coerceAtLeast(1), Bitmap.Config.ARGB_8888)

    fun px(dp: Float, density: Float): Int = (dp * density).roundToInt().coerceAtLeast(1)

    /** The app's Lora (bundled as Compose resources in the APK assets); falls back to the system serif. */
    object Fonts {
        private const val DIR = "composeResources/focusapp.shared.generated.resources/font/"
        @Volatile private var bold: Typeface? = null
        @Volatile private var semi: Typeface? = null

        fun loraBold(context: Context): Typeface =
            bold ?: load(context, "lora_bold.ttf", Typeface.BOLD).also { bold = it }

        fun loraSemiBold(context: Context): Typeface =
            semi ?: load(context, "lora_semibold.ttf", Typeface.BOLD).also { semi = it }

        private fun load(context: Context, file: String, fallbackStyle: Int): Typeface =
            runCatching { Typeface.createFromAsset(context.applicationContext.assets, DIR + file) }.getOrNull()
                ?: Typeface.create(Typeface.SERIF, fallbackStyle)
    }
}
