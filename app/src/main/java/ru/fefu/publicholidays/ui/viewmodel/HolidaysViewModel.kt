package ru.fefu.publicholidays.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import ru.fefu.publicholidays.data.repository.HolidaysRepository
import ru.fefu.publicholidays.ui.state.FavouriteHolidaysUiState
import ru.fefu.publicholidays.ui.state.HolidaysUiState
import javax.inject.Inject

@HiltViewModel
class HolidaysViewModel @Inject constructor(
    private val repository: HolidaysRepository
) : ViewModel() {

    var uiState by mutableStateOf<HolidaysUiState>(HolidaysUiState.Loading)
        private set

    var favouritesUiState by mutableStateOf<FavouriteHolidaysUiState>(FavouriteHolidaysUiState.Loading)
        private set

    init {
        observeFavouriteHolidays()
    }

    fun loadHolidays(year: Int = 2026, countryCode: String = "RU") {
        uiState = HolidaysUiState.Loading

        viewModelScope.launch {
            try {
                val result = repository.getHolidays(year, countryCode)
                val favouriteDates = repository.getFavoriteDates().first()

                uiState = if (result.isEmpty()) {
                    HolidaysUiState.Empty
                } else {
                    HolidaysUiState.Success(
                        data = result,
                        favourites = favouriteDates
                    )
                }
            } catch (e: Exception) {
                uiState = HolidaysUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun observeFavouriteHolidays() {
        viewModelScope.launch {
            try {
                repository.getFavoriteHolidays().collectLatest { favourites ->
                    favouritesUiState = if (favourites.isEmpty()) {
                        FavouriteHolidaysUiState.Empty
                    } else {
                        FavouriteHolidaysUiState.Success(favourites)
                    }

                    val current = uiState
                    if (current is HolidaysUiState.Success) {
                        uiState = current.copy(
                            favourites = favourites.map { it.date }.toSet()
                        )
                    }
                }
            } catch (e: Exception) {
                favouritesUiState = FavouriteHolidaysUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun toggleFavourite(date: String) {
        val current = uiState
        if (current !is HolidaysUiState.Success) return

        val holiday = current.data.firstOrNull { it.date == date } ?: return

        viewModelScope.launch {
            repository.toggleFavorite(holiday)
        }
    }

    fun removeFromFavourites(date: String) {
        viewModelScope.launch {
            repository.removeFromFavorites(date)
        }
    }
}