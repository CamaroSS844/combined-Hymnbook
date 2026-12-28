package com.methodist_ndebele_hymnal.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritesDao {
    @Query("SELECT * FROM favorites WHERE collectionId = :collectionId ORDER BY hymnNumber ASC")
    fun getFavoritesForCollection(collectionId: String): Flow<List<FavoriteHymnEntity>>

    @Query("SELECT * FROM favorites ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<FavoriteHymnEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE collectionId = :collectionId AND hymnNumber = :hymnNumber)")
    fun isFavorite(collectionId: String, hymnNumber: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteHymnEntity)

    @Query("DELETE FROM favorites WHERE collectionId = :collectionId AND hymnNumber = :hymnNumber")
    suspend fun removeFavorite(collectionId: String, hymnNumber: Int)

    @Query("DELETE FROM favorites WHERE collectionId = :collectionId")
    suspend fun clearFavoritesForCollection(collectionId: String)

    @Query("DELETE FROM favorites")
    suspend fun clearAllFavorites()
}
