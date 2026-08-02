package com.fusion.provideo

import com.fusion.provideo.domain.model.VideoCodec
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for VideoCodec model
 */
class VideoCodecTest {

    @Test
    fun testCodecMimeTypes() {
        assertEquals("video/avc", VideoCodec.H264.mimeType)
        assertEquals("video/hevc", VideoCodec.HEVC.mimeType)
    }

    @Test
    fun testCodecDisplayNames() {
        assertEquals("H.264", VideoCodec.H264.displayName)
        assertEquals("HEVC", VideoCodec.HEVC.displayName)
    }

    @Test
    fun testFromDisplayName() {
        assertEquals(VideoCodec.H264, VideoCodec.fromDisplayName("H.264"))
        assertEquals(VideoCodec.HEVC, VideoCodec.fromDisplayName("HEVC"))
        assertEquals(VideoCodec.H264, VideoCodec.fromDisplayName("invalid"))
    }
}
