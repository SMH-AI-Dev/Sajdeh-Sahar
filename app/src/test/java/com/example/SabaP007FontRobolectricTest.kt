package com.example

import com.example.ui.theme.PersianFontCatalog
import com.example.ui.theme.buildSabaTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SabaP007FontRobolectricTest {

    @Test
    fun fontCatalog_tenVerifiedFontsAndScalingBounds() {
        assertEquals(10, PersianFontCatalog.fonts.size)
        assertEquals(10, PersianFontCatalog.fonts.map { it.id }.toSet().size)
        assertFalse(
            "Readex Pro must stay excluded",
            PersianFontCatalog.fonts.any { it.id.contains("readex", ignoreCase = true) }
        )
        assertTrue(PersianFontCatalog.fonts.all { it.license.contains("OFL") && it.sizeKb > 100 })

        val normal = buildSabaTypography("vazirmatn", "lalezar", 1.0f)
        val large = buildSabaTypography("vazirmatn", "lalezar", 2.5f) // clamps to 1.35x
        assertTrue(large.bodyLarge.fontSize.value > normal.bodyLarge.fontSize.value)
        assertEquals(
            normal.bodyLarge.fontSize.value * PersianFontCatalog.MAX_SCALE,
            large.bodyLarge.fontSize.value,
            0.01f
        )
    }
}
