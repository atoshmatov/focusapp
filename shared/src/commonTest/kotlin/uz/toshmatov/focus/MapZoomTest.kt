package uz.toshmatov.focus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import uz.toshmatov.focus.feature.mahalla.MapTransform
import uz.toshmatov.focus.feature.mahalla.MapZoom

class MapZoomTest {
    private val eps = 0.001f

    @Test
    fun clampKeepsZoomInRange() {
        assertEquals(MapZoom.MIN, MapZoom.clamp(0.1f))
        assertEquals(MapZoom.MAX, MapZoom.clamp(9f))
        assertEquals(1.7f, MapZoom.clamp(1.7f))
    }

    @Test
    fun stepIsClampedAtBothEnds() {
        assertEquals(MapZoom.MAX, MapZoom.step(MapZoom.MAX, zoomIn = true))
        assertEquals(MapZoom.MIN, MapZoom.step(MapZoom.MIN, zoomIn = false))
        assertEquals(1.5f, MapZoom.step(1f, zoomIn = true))
        assertEquals(1f / 1.5f, MapZoom.step(1f, zoomIn = false), eps)
    }

    @Test
    fun doubleTapZoomsInThenResets() {
        assertEquals(2f, MapZoom.doubleTap(1f))
        assertEquals(2f, MapZoom.doubleTap(0.5f))
        assertEquals(1f, MapZoom.doubleTap(2f))
        assertEquals(1f, MapZoom.doubleTap(3f))
    }

    @Test
    fun focalPointStaysFixedWhileZooming() {
        val t = MapTransform(scale = 1.3f, offsetX = -120f, offsetY = -80f)
        val fx = 210f
        val fy = 333f
        val cx = t.toContentX(fx)
        val cy = t.toContentY(fy)
        listOf(0.5f, 0.77f, 1f, 2f, 3f).forEach { s ->
            val z = MapZoom.zoomAbout(t, s, fx, fy)
            assertEquals(s, z.scale)
            assertEquals(cx, z.toContentX(fx), eps)
            assertEquals(cy, z.toContentY(fy), eps)
        }
    }

    @Test
    fun zoomingInAndOutReturnsToTheSameTransform() {
        val t = MapTransform(1f, -100f, -50f)
        val back = MapZoom.zoomAbout(MapZoom.zoomAbout(t, 2f, 200f, 150f), 1f, 200f, 150f)
        assertEquals(t.offsetX, back.offsetX, eps)
        assertEquals(t.offsetY, back.offsetY, eps)
    }

    @Test
    fun pinchWithPanKeepsContentUnderTheMovingFingers() {
        val t = MapTransform(1f, -100f, -100f)
        // Content under the previous centroid (200, 300) must end up under the new centroid (230, 290).
        val cx = t.toContentX(200f)
        val cy = t.toContentY(300f)
        val r = MapZoom.gesture(t, fx = 200f, fy = 300f, panX = 30f, panY = -10f, zoom = 1.2f)
        assertEquals(1.2f, r.scale, eps)
        assertEquals(cx, r.toContentX(230f), eps)
        assertEquals(cy, r.toContentY(290f), eps)
    }

    @Test
    fun dragIsAPlainTranslationIn2D() {
        val r = MapZoom.gesture(MapTransform(2f, -10f, -20f), 0f, 0f, panX = -7f, panY = 13f, zoom = 1f)
        assertEquals(MapTransform(2f, -17f, -7f), r)
    }

    @Test
    fun pinchPastTheLimitsIsSoftAndCapped() {
        // Inside the range the pinch is exact.
        assertEquals(2f, MapZoom.rubberScale(1f, 2f), eps)
        // Past MAX it moves less than the fingers, but still moves.
        val over = MapZoom.rubberScale(MapZoom.MAX, 1.5f)
        assertTrue(over > MapZoom.MAX && over < MapZoom.MAX * 1.5f)
        // And never further than the overshoot cap.
        assertEquals(MapZoom.MAX * (1 + MapZoom.OVERSHOOT), MapZoom.rubberScale(MapZoom.MAX, 1000f), eps)
        assertEquals(MapZoom.MIN * (1 - MapZoom.OVERSHOOT), MapZoom.rubberScale(MapZoom.MIN, 0.0001f), eps)
        // Pinching back towards the range from an overshoot is exact again.
        assertEquals(over * 0.9f, MapZoom.rubberScale(over, 0.9f), eps)
    }

    @Test
    fun panIsBoundedToTheMap() {
        // 1000 x 800 map in a 400 x 300 viewport at 1x: offsets in [-600, 0] x [-500, 0].
        val b = { t: MapTransform -> MapZoom.bounded(t, 1000f, 800f, 400f, 300f) }
        assertEquals(MapTransform(1f, 0f, 0f), b(MapTransform(1f, 50f, 70f)))
        assertEquals(MapTransform(1f, -600f, -500f), b(MapTransform(1f, -900f, -900f)))
        assertEquals(MapTransform(1f, -300f, -200f), b(MapTransform(1f, -300f, -200f)))
        // At 2x the map is twice as big, so it can move twice as far.
        assertEquals(MapTransform(2f, -1600f, -1300f), b(MapTransform(2f, -5000f, -5000f)))
    }

    @Test
    fun mapSmallerThanViewportIsCentred() {
        // 1000 px map at 0.3x = 300 px in a 400 px viewport: centred at 50.
        assertEquals(50f..50f, MapZoom.offsetRange(1000f, 400f, 0.3f))
    }

    @Test
    fun centredOnPutsThePointInTheMiddle() {
        val t = MapZoom.centredOn(500f, 400f, 2f, 400f, 300f)
        assertEquals(500f, t.toContentX(200f), eps)
        assertEquals(400f, t.toContentY(150f), eps)
    }
}
