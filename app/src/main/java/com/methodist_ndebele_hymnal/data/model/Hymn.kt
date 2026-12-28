package com.methodist_ndebele_hymnal.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class HymnCollection(
    val id: String,                  // e.g. "ndebele", "nambya"
    val displayName: String,         // e.g. "Ndebele", "Nambya"
    val nativeTitle: String,         // e.g. "Amaculo Enkonzo", "Nambya Hymnal"
    val subtitle: String,            // e.g. "Methodist Church in Zimbabwe"
    val hymnCount: Int,              // e.g. 418, 50
    val isAvailable: Boolean = true  // true for ready collections, false for upcoming
)

@Immutable
data class Hymn(
    val collectionId: String = "ndebele",
    val number: Int,
    val title: String,
    val verses: List<String>,
    val chorus: String? = null,
    val meter: String? = null,
    val additionalNotes: String? = null,
    val language: String = "nd"
) {
    val compositeId: String get() = "${collectionId}_$number"
}
