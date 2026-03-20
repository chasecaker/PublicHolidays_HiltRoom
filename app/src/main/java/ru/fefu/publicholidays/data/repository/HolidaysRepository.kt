package ru.fefu.publicholidays.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.fefu.publicholidays.data.local.FavoriteHolidayDao
import ru.fefu.publicholidays.data.local.FavoriteHolidayEntity
import ru.fefu.publicholidays.data.model.PublicHolidayDto
import ru.fefu.publicholidays.data.remote.HolidaysApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HolidaysRepository @Inject constructor(
    private val api: HolidaysApi,
    private val favoriteHolidayDao: FavoriteHolidayDao
) {

    private var cachedHolidays: List<PublicHolidayDto>? = null

    suspend fun getHolidays(year: Int, countryCode: String): List<PublicHolidayDto> {
        val result = api.getPublicHolidays(year, countryCode)
        cachedHolidays = result
        return result
    }

    suspend fun getHolidayByDate(
        date: String,
        year: Int,
        countryCode: String
    ): PublicHolidayDto? {
        val list = cachedHolidays ?: getHolidays(year, countryCode)
        return list.firstOrNull { it.date == date }
    }

    fun getFavoriteHolidays(): Flow<List<PublicHolidayDto>> {
        return favoriteHolidayDao.getAllFavorites().map { favorites ->
            favorites.map { entity ->
                entity.toDto()
            }
        }
    }

    fun getFavoriteDates(): Flow<Set<String>> {
        return favoriteHolidayDao.getAllFavoriteDates().map { dates ->
            dates.toSet()
        }
    }

    suspend fun isFavorite(date: String): Boolean {
        return favoriteHolidayDao.isFavorite(date)
    }

    suspend fun addToFavorites(holiday: PublicHolidayDto) {
        favoriteHolidayDao.insertFavorite(holiday.toEntity())
    }

    suspend fun removeFromFavorites(date: String) {
        favoriteHolidayDao.deleteFavoriteByDate(date)
    }

    suspend fun toggleFavorite(holiday: PublicHolidayDto) {
        if (favoriteHolidayDao.isFavorite(holiday.date)) {
            favoriteHolidayDao.deleteFavoriteByDate(holiday.date)
        } else {
            favoriteHolidayDao.insertFavorite(holiday.toEntity())
        }
    }

    private fun PublicHolidayDto.toEntity(): FavoriteHolidayEntity {
        return FavoriteHolidayEntity(
            date = date,
            localName = localName,
            name = name,
            countryCode = countryCode,
            fixed = fixed,
            global = global
        )
    }

    private fun FavoriteHolidayEntity.toDto(): PublicHolidayDto {
        return PublicHolidayDto(
            date = date,
            localName = localName,
            name = name,
            countryCode = countryCode,
            fixed = fixed,
            global = global,
            counties = null,
            launchYear = null,
            types = emptyList()
        )
    }
}