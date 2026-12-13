package uz.toshmatov.focus.feature.mahalla

import kotlin.math.pow

/**
 * Where the map content sits on screen: `screen = content * scale + offset` (all in px,
 * content scaled from its top-left corner). One immutable value, so pan and zoom never drift apart.
 */
internal data class MapTransform(
    val scale: Float = MapZoom.DEFAULT,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f
) {
    /** Content point (px, unscaled) currently under the screen point ([sx], [sy]). */
    fun toContentX(sx: Float): Float = (sx - offsetX) / scale
    fun toContentY(sy: Float): Float = (sy - offsetY) / scale
}

/** Pure pan/zoom maths of the mahalla map (kept free of Compose so it can be unit tested). */
internal object MapZoom {
    const val MIN = 0.5f
    const val MAX = 3f
    const val DEFAULT = 1f
    const val BUTTON_STEP = 1.5f
    const val DOUBLE_TAP_ZOOM = 2f

    /** How far a pinch may stretch past [MIN]/[MAX] (as a fraction) before it springs back on release. */
    const val OVERSHOOT = 0.15f

    /** Exponent applied to the pinch factor once past the limits: the further out, the stiffer it gets. */
    private const val RESISTANCE = 0.3f

    fun clamp(zoom: Float): Float = zoom.coerceIn(MIN, MAX)

    /** Zoom after a +/- button press. */
    fun step(current: Float, zoomIn: Boolean): Float =
        clamp(if (zoomIn) current * BUTTON_STEP else current / BUTTON_STEP)

    /** Double tap zooms in; when already zoomed in it resets to 1x. */
    fun doubleTap(current: Float): Float =
        if (current < DOUBLE_TAP_ZOOM - 0.05f) DOUBLE_TAP_ZOOM else DEFAULT

    /**
     * Scale after a pinch of [factor] from [current]. Inside the limits it is exact; past them the pinch
     * meets growing resistance and stops at [OVERSHOOT] beyond the limit (a soft clamp, like map apps).
     */
    fun rubberScale(current: Float, factor: Float): Float {
        val raw = current * factor
        val result = when {
            raw > MAX && factor > 1f -> max(current, MAX) * (raw / max(current, MAX)).pow(RESISTANCE)
            raw < MIN && factor < 1f -> min(current, MIN) * (raw / min(current, MIN)).pow(RESISTANCE)
            else -> raw
        }
        return result.coerceIn(MIN * (1f - OVERSHOOT), MAX * (1f + OVERSHOOT))
    }

    /**
     * [t] re-scaled to [newScale] around the screen point ([fx], [fy]): the content under that point stays
     * exactly under it.
     */
    fun zoomAbout(t: MapTransform, newScale: Float, fx: Float, fy: Float): MapTransform {
        val k = newScale / t.scale
        return MapTransform(
            scale = newScale,
            offsetX = fx - (fx - t.offsetX) * k,
            offsetY = fy - (fy - t.offsetY) * k
        )
    }

    /**
     * One gesture frame: zoom by [zoom] around the previous centroid ([fx], [fy]) and move by ([panX], [panY]).
     * The content that was under the previous centroid ends up under the new one, so pinching and
     * dragging with two fingers at the same time behave like a map.
     */
    fun gesture(t: MapTransform, fx: Float, fy: Float, panX: Float, panY: Float, zoom: Float): MapTransform {
        val zoomed = if (zoom == 1f) t else zoomAbout(t, rubberScale(t.scale, zoom), fx, fy)
        return zoomed.copy(offsetX = zoomed.offsetX + panX, offsetY = zoomed.offsetY + panY)
    }

    /**
     * Allowed offset range on one axis: the content always covers the viewport; when it is smaller
     * (only while a pinch overshoots [MIN]) it is centred instead.
     */
    fun offsetRange(content: Float, view: Float, scale: Float): ClosedFloatingPointRange<Float> {
        val scaled = content * scale
        return if (scaled >= view) (view - scaled)..0f else ((view - scaled) / 2f).let { it..it }
    }

    /** [t] with its offset pulled back inside the map ([contentW] x [contentH] unscaled px in a [viewW] x [viewH] viewport). */
    fun bounded(t: MapTransform, contentW: Float, contentH: Float, viewW: Float, viewH: Float): MapTransform =
        t.copy(
            offsetX = t.offsetX.coerceIn(offsetRange(contentW, viewW, t.scale)),
            offsetY = t.offsetY.coerceIn(offsetRange(contentH, viewH, t.scale))
        )

    /** Transform at [scale] that puts the content point ([cx], [cy]) in the middle of the viewport. */
    fun centredOn(cx: Float, cy: Float, scale: Float, viewW: Float, viewH: Float): MapTransform =
        MapTransform(scale, viewW / 2f - cx * scale, viewH / 2f - cy * scale)

    private fun max(a: Float, b: Float) = if (a > b) a else b
    private fun min(a: Float, b: Float) = if (a < b) a else b
}
