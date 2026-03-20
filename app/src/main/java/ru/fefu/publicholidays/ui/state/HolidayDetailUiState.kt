package ru.fefu.publicholidays.ui.state

import ru.fefu.publicholidays.data.model.PublicHolidayDto

sealed interface HolidayDetailUiState {
    data object Loading : HolidayDetailUiState
    data class Error(val message: String) : HolidayDetailUiState
    data class Success(val holiday: PublicHolidayDto) : HolidayDetailUiState
    data object NotFound : HolidayDetailUiState
}
