package uz.toshmatov.focus.feature.mahalla

/** Pure zoom maths of the mahalla map (kept free of Compose so it can be unit tested). */
internal object MapZoom {
    const val MIN = 0.5f
    const val MAX = 3f
    const val DEFAULT = 1f
    const val BUTTON_STEP = 1.25f
    const val DOUBLE_TAP_ZOOM = 2f

    fun clamp(zoom: Float): Float = zoom.coerceIn(MIN, MAX)

    /** Zoom after a +/- button press. */
    fun step(current: Float, zoomIn: Boolean): Float =
        clamp(if (zoomIn) current * BUTTON_STEP else current / BUTTON_STEP)

    /** Double tap zooms in; when already zoomed in it resets to 1x. */
    fun doubleTap(current: Float): Float =
        if (current < DOUBLE_TAP_ZOOM - 0.05f) DOUBLE_TAP_ZOOM else DEFAULT

    /**
     * New scroll offset (px) so the content point under [focal] (viewport px) stays under it
     * when the zoom goes from [oldZoom] to [newZoom]. Never negative.
     */
    fun scrollForZoom(scroll: Float, focal: Float, oldZoom: Float, newZoom: Float): Float =
        (((scroll + focal) / oldZoom) * newZoom - focal).coerceAtLeast(0f)
}
