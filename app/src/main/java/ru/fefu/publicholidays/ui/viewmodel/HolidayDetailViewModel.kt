package ru.fefu.publicholidays.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.fefu.publicholidays.data.repository.HolidaysRepository
import ru.fefu.publicholidays.ui.navigation.Routes
import ru.fefu.publicholidays.ui.state.HolidayDetailUiState
import javax.inject.Inject

@HiltViewModel
class HolidayDetailViewModel @Inject constructor(
    private val repository: HolidaysRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var uiState: HolidayDetailUiState by mutableStateOf(HolidayDetailUiState.Loading)
        private set

    private val holidayDate: String = savedStateHandle.get<String>(Routes.ARG_ID).orEmpty()

    init {
        if (holidayDate.isNotBlank()) {
            loadHoliday()
        } else {
            uiState = HolidayDetailUiState.NotFound
        }
    }

    fun loadHoliday(date: String = holidayDate) {
        if (date.isBlank()) {
            uiState = HolidayDetailUiState.NotFound
            return
        }

        uiState = HolidayDetailUiState.Loading

        viewModelScope.launch {
            try {
                val holiday = repository.getHolidayByDate(
                    date = date,
                    year = 2026,
                    countryCode = "RU"
                )

                uiState = if (holiday == null) {
                    HolidayDetailUiState.NotFound
                } else {
                    HolidayDetailUiState.Success(holiday)
                }
            } catch (e: Exception) {
                uiState = HolidayDetailUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}