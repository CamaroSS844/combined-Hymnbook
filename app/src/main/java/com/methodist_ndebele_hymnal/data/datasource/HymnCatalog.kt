package com.methodist_ndebele_hymnal.data.datasource

import com.methodist_ndebele_hymnal.data.model.Hymn

object HymnCatalog {
    val allHymns: List<Hymn> by lazy {
        (Hymns1to50.list +
                Hymns51to150.list +
                Hymns151to250.list +
                Hymns251to350.list +
                Hymns351to418.list).sortedBy { it.number }
    }

    private val hymnMap: Map<Int, Hymn> by lazy {
        allHymns.associateBy { it.number }
    }

    fun getHymn(number: Int): Hymn? = hymnMap[number]

    fun search(query: String): List<Hymn> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return allHymns

        val numberQuery = trimmed.toIntOrNull()
        return if (numberQuery != null) {
            allHymns.filter { it.number.toString().startsWith(trimmed) }
        } else {
            allHymns.filter { hymn ->
                hymn.title.contains(trimmed, ignoreCase = true) ||
                        hymn.verses.any { verse -> verse.contains(trimmed, ignoreCase = true) } ||
                        (hymn.chorus?.contains(trimmed, ignoreCase = true) == true)
            }
        }
    }
}
