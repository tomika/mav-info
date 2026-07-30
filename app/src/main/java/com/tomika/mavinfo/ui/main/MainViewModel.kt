package com.tomika.mavinfo.ui.main

import android.app.Application
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tomika.mavinfo.data.api.NetworkModule
import com.tomika.mavinfo.data.local.appDataStore
import com.tomika.mavinfo.data.repository.TimetableRepositoryImpl
import com.tomika.mavinfo.domain.model.TrainDeparture
import com.tomika.mavinfo.domain.usecase.GetDeparturesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class MainUiState {
    data object Loading : MainUiState()
    data class Success(val departures: List<TrainDeparture>) : MainUiState()
    data class Error(val message: String) : MainUiState()
    data object NotConfigured : MainUiState()
}

class MainViewModel(
    application: Application,
    private val getDeparturesUseCase: GetDeparturesUseCase
) : AndroidViewModel(application) {

    companion object {
        val KEY_START_CODE = stringPreferencesKey("start_station_code")
        val KEY_END_CODE = stringPreferencesKey("end_station_code")
        val KEY_START_NAME = stringPreferencesKey("start_station_name")
        val KEY_END_NAME = stringPreferencesKey("end_station_name")
    }

    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _startStationName = MutableStateFlow("")
    val startStationName: StateFlow<String> = _startStationName.asStateFlow()

    private val _endStationName = MutableStateFlow("")
    val endStationName: StateFlow<String> = _endStationName.asStateFlow()

    init {
        loadDepartures()
    }

    fun loadDepartures() {
        viewModelScope.launch {
            _uiState.value = MainUiState.Loading
            val prefs = getApplication<Application>().appDataStore.data.first()
            val startCode = prefs[KEY_START_CODE]
            val endCode = prefs[KEY_END_CODE]
            _startStationName.value = prefs[KEY_START_NAME] ?: ""
            _endStationName.value = prefs[KEY_END_NAME] ?: ""

            if (startCode.isNullOrBlank() || endCode.isNullOrBlank()) {
                _uiState.value = MainUiState.NotConfigured
                return@launch
            }

            getDeparturesUseCase(startCode, endCode)
                .onSuccess { departures ->
                    _uiState.value = if (departures.isEmpty()) {
                        MainUiState.Error("Nincs elérhető járat")
                    } else {
                        MainUiState.Success(departures)
                    }
                }
                .onFailure { error ->
                    _uiState.value = MainUiState.Error(error.message ?: "Hálózati hiba")
                }
        }
    }
}

class MainViewModelFactory(
    private val application: Application,
    private val networkModule: NetworkModule
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repository = TimetableRepositoryImpl(networkModule.mavApiService)
        val useCase = GetDeparturesUseCase(repository)
        return MainViewModel(application, useCase) as T
    }
}
