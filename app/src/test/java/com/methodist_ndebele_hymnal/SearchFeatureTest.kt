package com.methodist_ndebele_hymnal

import com.methodist_ndebele_hymnal.data.datasource.HymnCatalog
import com.methodist_ndebele_hymnal.data.datasource.HymnCollections
import com.methodist_ndebele_hymnal.data.datasource.NambyaHymns
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchFeatureTest {

    @Test
    fun `search with empty query returns all hymns in collection`() {
        val ndebeleAll = HymnCollections.search("ndebele", "")
        assertEquals(418, ndebeleAll.size)

        val nambyaAll = HymnCollections.search("nambya", "")
        assertEquals(50, nambyaAll.size)
    }

    @Test
    fun `search by title and lyrics preserves query and filters accurately`() {
        val query = "kasi"
        val results = HymnCollections.search("ndebele", query)
        assertTrue(results.isNotEmpty())
        // Every result matches either title, lyrics, or chorus
        assertTrue(results.all { hymn ->
            hymn.title.contains(query, ignoreCase = true) ||
                    hymn.verses.any { it.contains(query, ignoreCase = true) } ||
                    (hymn.chorus?.contains(query, ignoreCase = true) == true)
        })
    }

    @Test
    fun `search with rapid typing words returns matching results`() {
        val query = "ngiyabonga"
        val results = HymnCollections.search("ndebele", query)
        // Should find matching hymns
        assertTrue(results.all { hymn ->
            hymn.title.contains(query, ignoreCase = true) ||
                    hymn.verses.any { it.contains(query, ignoreCase = true) }
        })
    }

    @Test
    fun `number search filters by number prefix`() {
        val results = HymnCollections.search("ndebele", "14")
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.number.toString().startsWith("14") })
    }

    @Test
    fun `switching languages and searching operates independently`() {
        val ndebeleResults = HymnCollections.search("ndebele", "1")
        val nambyaResults = HymnCollections.search("nambya", "1")

        assertTrue(ndebeleResults.all { it.collectionId == "ndebele" })
        assertTrue(nambyaResults.all { it.collectionId == "nambya" })
    }
}
