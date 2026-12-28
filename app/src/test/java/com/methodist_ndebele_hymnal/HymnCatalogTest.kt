package com.methodist_ndebele_hymnal

import com.methodist_ndebele_hymnal.data.datasource.HymnCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HymnCatalogTest {

    @Test
    fun `catalog contains exactly 418 hymns`() {
        val hymns = HymnCatalog.allHymns
        assertEquals(418, hymns.size)
        assertEquals(1, hymns.first().number)
        assertEquals(418, hymns.last().number)
    }

    @Test
    fun `get hymn by number returns correct hymn`() {
        val hymn1 = HymnCatalog.getHymn(1)
        assertNotNull(hymn1)
        assertEquals(1, hymn1?.number)
        assertEquals("DUMISANI uJehova", hymn1?.title)

        val hymn418 = HymnCatalog.getHymn(418)
        assertNotNull(hymn418)
        assertEquals(418, hymn418?.number)
    }

    @Test
    fun `numeric search matches prefixes`() {
        val results = HymnCatalog.search("41")
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.number.toString().startsWith("41") })
    }

    @Test
    fun `text search finds hymns matching title or lyrics`() {
        val results = HymnCatalog.search("Jehova")
        assertTrue(results.isNotEmpty())
        assertTrue(results.any { it.number == 1 })
    }

    @Test
    fun `chorus detection correctly identifies hymns with and without choruses`() {
        val hymnWithChorus = HymnCatalog.allHymns.firstOrNull { !it.chorus.isNullOrBlank() }
        assertNotNull(hymnWithChorus)
        assertTrue(!hymnWithChorus?.chorus.isNullOrBlank())

        val hymnWithoutChorus = HymnCatalog.allHymns.firstOrNull { it.chorus.isNullOrBlank() }
        assertNotNull(hymnWithoutChorus)
        assertTrue(hymnWithoutChorus?.chorus.isNullOrBlank())
    }
}
