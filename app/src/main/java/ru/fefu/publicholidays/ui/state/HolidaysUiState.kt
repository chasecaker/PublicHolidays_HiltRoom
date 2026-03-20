package ru.fefu.publicholidays.ui.state

import ru.fefu.publicholidays.data.model.PublicHolidayDto

sealed class HolidaysUiState {
    object Loading : HolidaysUiState()
    data class Success(
        val data: List<PublicHolidayDto>,
        val favourites: Set<String>
    ) : HolidaysUiState()

    data class Error(val message: String) : HolidaysUiState()
    object Empty : HolidaysUiState()
}
