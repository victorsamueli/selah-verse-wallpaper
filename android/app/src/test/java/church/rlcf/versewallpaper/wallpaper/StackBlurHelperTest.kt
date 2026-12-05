package church.rlcf.versewallpaper.wallpaper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StackBlurHelperTest {

    @Test
    fun `blurring smooths sharp pixel transition without altering array length`() {
        val w = 16
        val h = 16
        val pixels = IntArray(w * h) { idx ->
            val x = idx % w
            if (x < 8) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        }
        StackBlurHelper.applyStackBlurPixels(pixels, w, h, radius = 4)
        assertEquals(w * h, pixels.size)
        // Middle seam pixel should now be mid-tone gray rather than pure black or pure white
        val seamRed = (pixels[8 * w + 8] shr 16) and 0xFF
        assertTrue("Expected smoothed mid-tone pixel, got $seamRed", seamRed in 40..230)
    }
}
