package com.tomika.mavinfo.ui.settings

import android.app.Application
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tomika.mavinfo.data.api.NetworkModule
import com.tomika.mavinfo.data.local.appDataStore
import com.tomika.mavinfo.data.repository.TimetableRepositoryImpl
import com.tomika.mavinfo.domain.model.Station
import com.tomika.mavinfo.domain.usecase.SearchStationsUseCase
import com.tomika.mavinfo.ui.main.MainViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SettingsStep {
    data object SelectDeparture : SettingsStep()
    data object SelectArrival : SettingsStep()
    data object Done : SettingsStep()
}

class SettingsViewModel(
    application: Application,
    private val searchStationsUseCase: SearchStationsUseCase
) : AndroidViewModel(application) {

    private val _step = MutableStateFlow<SettingsStep>(SettingsStep.SelectDeparture)
    val step: StateFlow<SettingsStep> = _step.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Station>>(emptyList())
    val searchResults: StateFlow<List<Station>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _selectedDeparture = MutableStateFlow<Station?>(null)
    val selectedDeparture: StateFlow<Station?> = _selectedDeparture.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.length >= 2) {
            searchJob = viewModelScope.launch {
                delay(300)
                _isSearching.value = true
                searchStationsUseCase(query)
                    .onSuccess { _searchResults.value = it }
                    .onFailure { _searchResults.value = emptyList() }
                _isSearching.value = false
            }
        } else {
            _searchResults.value = emptyList()
        }
    }

    fun onStationSelected(station: Station) {
        when (_step.value) {
            is SettingsStep.SelectDeparture -> {
                _selectedDeparture.value = station
                _searchQuery.value = ""
                _searchResults.value = emptyList()
                _step.value = SettingsStep.SelectArrival
            }
            is SettingsStep.SelectArrival -> {
                saveSettings(station)
                _step.value = SettingsStep.Done
            }
            else -> {}
        }
    }

    private fun saveSettings(arrival: Station) {
        val departure = _selectedDeparture.value ?: return
        viewModelScope.launch {
            getApplication<Application>().appDataStore.edit { prefs ->
                prefs[MainViewModel.KEY_START_CODE] = departure.code
                prefs[MainViewModel.KEY_END_CODE] = arrival.code
                prefs[MainViewModel.KEY_START_NAME] = departure.name
                prefs[MainViewModel.KEY_END_NAME] = arrival.name
            }
        }
    }
}

class SettingsViewModelFactory(
    private val application: Application,
    private val networkModule: NetworkModule
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repository = TimetableRepositoryImpl(networkModule.mavApiService)
        val useCase = SearchStationsUseCase(repository)
        return SettingsViewModel(application, useCase) as T
    }
}
