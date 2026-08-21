package com.example.data.repository

import com.example.data.datasource.HymnCollections
import com.example.data.local.FavoriteHymnEntity
import com.example.data.local.FavoritesDao
import com.example.data.model.Hymn
import com.example.data.model.HymnCollection
import com.example.data.preferences.AppFontFamily
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.ReaderPreferences
import com.example.data.preferences.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HymnRepository(
    private val favoritesDao: FavoritesDao,
    private val preferencesRepository: PreferencesRepository
) {
    val activeCollectionId: Flow<String> = preferencesRepository.activeCollectionId

    fun getCollections(): List<HymnCollection> = HymnCollections.availableCollections

    fun getAllCollectionsWithUpcoming(): List<HymnCollection> = HymnCollections.allCollectionsWithUpcoming

    fun getCollection(id: String): HymnCollection = HymnCollections.getCollection(id)

    fun getHymnsForCollection(collectionId: String): List<Hymn> =
        HymnCollections.getHymnsForCollection(collectionId)

    fun getHymnByNumber(collectionId: String, number: Int): Hymn? =
        HymnCollections.getHymn(collectionId, number)

    fun searchHymns(collectionId: String, query: String): List<Hymn> =
        HymnCollections.search(collectionId, query)

    fun getFavoriteHymns(collectionId: String): Flow<List<Hymn>> {
        return favoritesDao.getFavoritesForCollection(collectionId).map { entities ->
            val favoriteNumbers = entities.map { it.hymnNumber }.toSet()
            val collectionHymns = HymnCollections.getHymnsForCollection(collectionId)
            collectionHymns.filter { it.number in favoriteNumbers }
        }
    }

    fun isFavorite(collectionId: String, hymnNumber: Int): Flow<Boolean> =
        favoritesDao.isFavorite(collectionId, hymnNumber)

    suspend fun toggleFavorite(collectionId: String, hymnNumber: Int, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            favoritesDao.removeFavorite(collectionId, hymnNumber)
        } else {
            favoritesDao.addFavorite(FavoriteHymnEntity(collectionId = collectionId, hymnNumber = hymnNumber))
        }
    }

    suspend fun removeFavorite(collectionId: String, hymnNumber: Int) {
        favoritesDao.removeFavorite(collectionId, hymnNumber)
    }

    suspend fun clearAllFavorites(collectionId: String) {
        favoritesDao.clearFavoritesForCollection(collectionId)
    }

    suspend fun switchCollection(collectionId: String) {
        preferencesRepository.setActiveCollectionId(collectionId)
    }

    val readerPreferences: Flow<ReaderPreferences> = preferencesRepository.readerPreferences

    suspend fun updateFontSize(size: Int) {
        preferencesRepository.setFontSize(size)
    }

    suspend fun updateFontFamily(fontFamily: AppFontFamily) {
        preferencesRepository.setFontFamily(fontFamily)
    }

    suspend fun updateLineSpacing(multiplier: Float) {
        preferencesRepository.setLineSpacing(multiplier)
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        preferencesRepository.setThemeMode(mode)
    }
}
