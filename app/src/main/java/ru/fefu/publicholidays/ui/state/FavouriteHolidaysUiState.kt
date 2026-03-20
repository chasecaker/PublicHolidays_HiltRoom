package ru.fefu.publicholidays.ui.state

import ru.fefu.publicholidays.data.model.PublicHolidayDto

sealed class FavouriteHolidaysUiState {
    object Loading : FavouriteHolidaysUiState()
    data class Success(val data: List<PublicHolidayDto>) : FavouriteHolidaysUiState()
    data class Error(val message: String) : FavouriteHolidaysUiState()
    object Empty : FavouriteHolidaysUiState()
}