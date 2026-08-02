package com.fusion.provideo

import com.fusion.provideo.domain.model.EISMode
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for EISMode model
 */
class EISModeTest {

    @Test
    fun testEisModeDisplayNames() {
        assertEquals("OFF", EISMode.OFF.displayName)
        assertEquals("Standard", EISMode.STANDARD.displayName)
        assertEquals("Strong", EISMode.STRONG.displayName)
        assertEquals("Ultra", EISMode.ULTRA.displayName)
    }

    @Test
    fun testEisModeStrength() {
        assertEquals(0f, EISMode.OFF.strength, 0.01f)
        assertEquals(0.5f, EISMode.STANDARD.strength, 0.01f)
        assertEquals(0.75f, EISMode.STRONG.strength, 0.01f)
        assertEquals(1.0f, EISMode.ULTRA.strength, 0.01f)
    }

    @Test
    fun testFromDisplayName() {
        assertEquals(EISMode.OFF, EISMode.fromDisplayName("OFF"))
        assertEquals(EISMode.STANDARD, EISMode.fromDisplayName("Standard"))
        assertEquals(EISMode.STRONG, EISMode.fromDisplayName("Strong"))
        assertEquals(EISMode.ULTRA, EISMode.fromDisplayName("Ultra"))
        assertEquals(EISMode.STANDARD, EISMode.fromDisplayName("invalid"))
    }
}
