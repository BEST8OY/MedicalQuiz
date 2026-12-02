package com.medqb.app.shared.platform

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PathSafetyTest {

    @Test
    fun exactDirectoryMatchReturnsTrue() {
        assertTrue(isPathWithinDirectory("/path/media", "/path/media", '/'))
    }

    @Test
    fun nestedChildReturnsTrue() {
        assertTrue(isPathWithinDirectory("/path/media", "/path/media/img.png", '/'))
        assertTrue(isPathWithinDirectory("/path/media", "/path/media/sub/dir/img.png", '/'))
    }

    @Test
    fun siblingPrefixReturnsFalse() {
        assertFalse(isPathWithinDirectory("/path/media", "/path/media_secret/file", '/'))
        assertFalse(isPathWithinDirectory("/path/media", "/path/media_secret", '/'))
    }

    @Test
    fun posixRootMatchesChildrenAndSelf() {
        assertTrue(isPathWithinDirectory("/", "/foo", '/'))
        assertTrue(isPathWithinDirectory("/", "/", '/'))
    }

    @Test
    fun windowsRootAndSiblingPrefixHandledProperly() {
        assertTrue(isPathWithinDirectory("""C:\""", """C:\foo""", '\\'))
        assertTrue(isPathWithinDirectory("""C:\media""", """C:\media\x""", '\\'))
        assertFalse(isPathWithinDirectory("""C:\""", """D:\foo""", '\\'))
        assertFalse(isPathWithinDirectory("""C:\media""", """C:\media_secret\x""", '\\'))
    }

    @Test
    fun emptyStringsReturnFalse() {
        assertFalse(isPathWithinDirectory("", "/path/media", '/'))
        assertFalse(isPathWithinDirectory("/path/media", "", '/'))
        assertFalse(isPathWithinDirectory("", "", '/'))
    }
}
