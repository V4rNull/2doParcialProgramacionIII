package com.israel.naturalezaclima

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.israel.naturalezaclima.data.AnimalRepository
import com.israel.naturalezaclima.data.NatureDatabase
import com.israel.naturalezaclima.data.WeatherRepository
import com.israel.naturalezaclima.model.BreedInfo
import com.israel.naturalezaclima.model.CatFactInfo
import com.israel.naturalezaclima.model.WeatherInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class SectionState<T>(
    val loading: Boolean = true,
    val data: T? = null,
    val local: Boolean = false,
    val error: String? = null
)

class NatureViewModel(app: Application) : AndroidViewModel(app) {
    private val database = NatureDatabase.get(app)
    private val weatherRepository = WeatherRepository(database)
    private val animalRepository = AnimalRepository(database)
    private val opened = mutableSetOf<Int>()

    var weather by mutableStateOf(SectionState<WeatherInfo>())
        private set
    var dogs by mutableStateOf(SectionState<List<BreedInfo>>())
        private set
    var cats by mutableStateOf(SectionState<List<CatFactInfo>>())
        private set

    fun open(section: Int) {
        if (opened.add(section)) refresh(section)
    }

    fun refresh(section: Int) {
        when (section) {
            0 -> viewModelScope.launch {
                weather = weather.copy(loading = true, error = null)
                try {
                    weatherRepository.cached()?.let {
                        weather = SectionState(data = it, local = true, loading = true)
                    }
                    weather = SectionState(data = weatherRepository.refresh(), loading = false)
                } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    weather = weather.copy(
                        loading = false,
                        local = weather.data != null,
                        error = error.localizedMessage ?: "No se pudo consultar el clima"
                    )
                }
            }
            1 -> viewModelScope.launch {
                dogs = dogs.copy(loading = true, error = null)
                try {
                    animalRepository.cachedBreeds().takeIf { it.isNotEmpty() }?.let {
                        dogs = SectionState(data = it, local = true, loading = true)
                    }
                    dogs = SectionState(data = animalRepository.refreshBreeds(), loading = false)
                } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    dogs = dogs.copy(
                        loading = false,
                        local = dogs.data != null,
                        error = error.localizedMessage ?: "No se pudieron consultar las razas"
                    )
                }
            }
            2 -> viewModelScope.launch {
                cats = cats.copy(loading = true, error = null)
                try {
                    animalRepository.cachedCatFacts().takeIf { it.isNotEmpty() }?.let {
                        cats = SectionState(data = it, local = true, loading = true)
                    }
                    cats = SectionState(data = animalRepository.refreshCatFacts(), loading = false)
                } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    cats = cats.copy(
                        loading = false,
                        local = cats.data != null,
                        error = error.localizedMessage ?: "No se pudieron consultar los datos de gatos"
                    )
                }
            }
        }
    }
}
