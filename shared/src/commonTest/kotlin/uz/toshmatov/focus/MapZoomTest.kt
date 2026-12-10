package uz.toshmatov.focus

import kotlin.test.Test
import kotlin.test.assertEquals
import uz.toshmatov.focus.feature.mahalla.MapZoom

class MapZoomTest {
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
        assertEquals(1.25f, MapZoom.step(1f, zoomIn = true))
        assertEquals(0.8f, MapZoom.step(1f, zoomIn = false), 0.0001f)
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
        // Content point under the focal: (100 + 200) / 1 = 300. At 2x it must sit at 600, so scroll = 600 - 200.
        assertEquals(400f, MapZoom.scrollForZoom(scroll = 100f, focal = 200f, oldZoom = 1f, newZoom = 2f))
        // Zooming back out returns to the original scroll.
        assertEquals(100f, MapZoom.scrollForZoom(scroll = 400f, focal = 200f, oldZoom = 2f, newZoom = 1f))
    }

    @Test
    fun zoomWithFocalAtViewportEdgeScalesScroll() {
        assertEquals(200f, MapZoom.scrollForZoom(scroll = 100f, focal = 0f, oldZoom = 1f, newZoom = 2f))
    }

    @Test
    fun scrollNeverGoesNegative() {
        assertEquals(0f, MapZoom.scrollForZoom(scroll = 0f, focal = 100f, oldZoom = 2f, newZoom = 0.5f))
    }
}
