package com.fusion.provideo

import com.fusion.provideo.domain.model.VideoResolution
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for VideoResolution model
 */
class VideoResolutionTest {

    @Test
    fun testResolutionDimensions() {
        assertEquals(1280, VideoResolution.RES_720P.width)
        assertEquals(720, VideoResolution.RES_720P.height)
        
        assertEquals(1920, VideoResolution.RES_1080P.width)
        assertEquals(1080, VideoResolution.RES_1080P.height)
        
        assertEquals(3840, VideoResolution.RES_4K.width)
        assertEquals(2160, VideoResolution.RES_4K.height)
    }

    @Test
    fun testResolutionDisplayName() {
        assertEquals("720p", VideoResolution.RES_720P.displayName)
        assertEquals("1080p", VideoResolution.RES_1080P.displayName)
        assertEquals("4K", VideoResolution.RES_4K.displayName)
    }

    @Test
    fun testAspectRatio() {
        assertEquals(16f/9f, VideoResolution.RES_720P.aspectRatio, 0.01f)
        assertEquals(16f/9f, VideoResolution.RES_1080P.aspectRatio, 0.01f)
        assertEquals(16f/9f, VideoResolution.RES_4K.aspectRatio, 0.01f)
    }

    @Test
    fun testAllResolutionsList() {
        assertEquals(3, VideoResolution.ALL.size)
        assertTrue(VideoResolution.ALL.contains(VideoResolution.RES_720P))
        assertTrue(VideoResolution.ALL.contains(VideoResolution.RES_1080P))
        assertTrue(VideoResolution.ALL.contains(VideoResolution.RES_4K))
    }

    @Test
    fun testFromDisplayName() {
        assertEquals(VideoResolution.RES_720P, VideoResolution.fromDisplayName("720p"))
        assertEquals(VideoResolution.RES_1080P, VideoResolution.fromDisplayName("1080p"))
        assertEquals(VideoResolution.RES_4K, VideoResolution.fromDisplayName("4K"))
        assertEquals(VideoResolution.RES_1080P, VideoResolution.fromDisplayName("invalid"))
    }
}
