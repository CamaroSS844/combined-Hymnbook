package com.methodist_ndebele_hymnal.data.datasource

import com.methodist_ndebele_hymnal.data.model.Hymn
import com.methodist_ndebele_hymnal.data.model.HymnCollection

object HymnCollections {
    val NDEBELE = HymnCollection(
        id = "ndebele",
        displayName = "Ndebele",
        nativeTitle = "Amaculo Enkonzo",
        subtitle = "Methodist Church in Zimbabwe",
        hymnCount = 418,
        isAvailable = true
    )

    val NAMBYA = HymnCollection(
        id = "nambya",
        displayName = "Nambya",
        nativeTitle = "Nambya Hymnal",
        subtitle = "Methodist Church in Zimbabwe",
        hymnCount = 50,
        isAvailable = true
    )

    val UPCOMING_SHONA = HymnCollection(
        id = "shona",
        displayName = "Shona",
        nativeTitle = "Nziyo Dzekuchechi",
        subtitle = "Coming Soon",
        hymnCount = 0,
        isAvailable = false
    )

    val UPCOMING_ENGLISH = HymnCollection(
        id = "english",
        displayName = "English",
        nativeTitle = "Methodist Hymn Book",
        subtitle = "Coming Soon",
        hymnCount = 0,
        isAvailable = false
    )

    val availableCollections: List<HymnCollection> = listOf(NDEBELE, NAMBYA)
    val allCollectionsWithUpcoming: List<HymnCollection> = listOf(
        NDEBELE,
        NAMBYA,
        UPCOMING_SHONA,
        UPCOMING_ENGLISH
    )

    fun getCollection(id: String): HymnCollection {
        return availableCollections.firstOrNull { it.id == id } ?: NDEBELE
    }

    fun getHymnsForCollection(collectionId: String): List<Hymn> {
        return when (collectionId) {
            "nambya" -> NambyaHymns.list
            else -> HymnCatalog.allHymns
        }
    }

    fun getHymn(collectionId: String, number: Int): Hymn? {
        return when (collectionId) {
            "nambya" -> NambyaHymns.getHymn(number)
            else -> HymnCatalog.getHymn(number)
        }
    }

    fun search(collectionId: String, query: String): List<Hymn> {
        return when (collectionId) {
            "nambya" -> NambyaHymns.search(query)
            else -> HymnCatalog.search(query)
        }
    }
}
