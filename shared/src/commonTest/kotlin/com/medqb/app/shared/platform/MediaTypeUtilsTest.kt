package com.medqb.app.shared.platform

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MediaTypeUtilsTest {

    @Test
    fun jpgAndJpegAreImages() {
        assertEquals(MediaType.IMAGE, MediaTypeUtils.fromFileName("photo.jpg"))
        assertEquals(MediaType.IMAGE, MediaTypeUtils.fromFileName("photo.jpeg"))
        assertTrue(MediaTypeUtils.isImage("jpg"))
        assertTrue(MediaTypeUtils.isImage("jpeg"))
        assertTrue(MediaTypeUtils.isImage(".jpg"))
    }

    @Test
    fun svgIsUnknownAndNotImage() {
        assertEquals(MediaType.UNKNOWN, MediaTypeUtils.fromFileName("diagram.svg"))
        assertEquals(MediaType.UNKNOWN, MediaTypeUtils.fromFileName("big_x.svg"))
        assertFalse(MediaTypeUtils.isImage("svg"))
        assertFalse(MediaTypeUtils.isImage(".svg"))
    }

    @Test
    fun mp4IsVideo() {
        assertEquals(MediaType.VIDEO, MediaTypeUtils.fromFileName("clip.mp4"))
        assertTrue(MediaTypeUtils.isVideo("mp4"))
    }
}
