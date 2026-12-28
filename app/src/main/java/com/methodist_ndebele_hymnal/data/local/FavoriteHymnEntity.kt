package com.methodist_ndebele_hymnal.data.local

import androidx.room.Entity

@Entity(
    tableName = "favorites",
    primaryKeys = ["collectionId", "hymnNumber"]
)
data class FavoriteHymnEntity(
    val collectionId: String = "ndebele",
    val hymnNumber: Int,
    val timestamp: Long = System.currentTimeMillis()
)
