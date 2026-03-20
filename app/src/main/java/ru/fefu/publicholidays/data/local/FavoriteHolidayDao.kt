package ru.fefu.publicholidays.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteHolidayDao {

    @Query("SELECT * FROM favorite_holidays ORDER BY date ASC")
    fun getAllFavorites(): Flow<List<FavoriteHolidayEntity>>

    @Query("SELECT date FROM favorite_holidays")
    fun getAllFavoriteDates(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(holiday: FavoriteHolidayEntity)

    @Query("DELETE FROM favorite_holidays WHERE date = :date")
    suspend fun deleteFavoriteByDate(date: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_holidays WHERE date = :date)")
    suspend fun isFavorite(date: String): Boolean
}