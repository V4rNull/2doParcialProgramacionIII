package com.israel.naturalezaclima.data

import androidx.room.withTransaction
import com.israel.naturalezaclima.model.BreedInfo
import com.israel.naturalezaclima.model.CatFactInfo
import com.israel.naturalezaclima.model.WeatherInfo

class WeatherRepository(private val db: NatureDatabase) {
    suspend fun cached(): WeatherInfo? = db.weather().get()?.toModel()

    suspend fun refresh(): WeatherInfo {
        val response = ApiClients.weather.current()
        val current = response.current
        val units = response.units
        check(current.temperature.isFinite() && current.wind.isFinite()) { "Clima incompleto" }
        check(units.temperature.isNotBlank() && units.humidity.isNotBlank() && units.wind.isNotBlank()) {
            "Unidades del clima incompletas"
        }
        val entity = WeatherEntity(
            temperature = current.temperature,
            humidity = current.humidity,
            wind = current.wind,
            temperatureUnit = units.temperature,
            humidityUnit = units.humidity,
            windUnit = units.wind,
            observedAt = current.time,
            savedAt = System.currentTimeMillis()
        )
        db.weather().put(entity)
        return entity.toModel()
    }
}

class AnimalRepository(private val db: NatureDatabase) {
    suspend fun cachedBreeds(): List<BreedInfo> = db.breeds().get().map { it.toModel() }

    suspend fun refreshBreeds(): List<BreedInfo> {
        val response = ApiClients.dogs.breeds()
        check(response.status == "success" && response.message.isNotEmpty()) {
            "La API de perros no devolvió razas"
        }
        val savedAt = System.currentTimeMillis()
        val breeds = response.message.keys.sorted().map { BreedEntity(it, savedAt) }
        val subBreeds = response.message.flatMap { (breed, names) ->
            names.map { SubBreedEntity(breed, it) }
        }
        db.withTransaction {
            db.breeds().clear()
            db.breeds().insertBreeds(breeds)
            db.breeds().insertSubBreeds(subBreeds)
        }
        return breeds.map { breed ->
            BreedInfo(breed.name, response.message.getValue(breed.name).sorted(), savedAt)
        }
    }

    suspend fun cachedCatFacts(): List<CatFactInfo> = db.cats().get().map { it.toModel() }

    suspend fun refreshCatFacts(): List<CatFactInfo> {
        val facts = ApiClients.cats.facts().data
        check(facts.size == 10 && facts.all { it.fact.isNotBlank() }) {
            "La API de gatos no devolvió diez datos"
        }
        val savedAt = System.currentTimeMillis()
        val items = facts.mapIndexed { index, fact ->
            CatFactEntity(index + 1, fact.fact, fact.length, savedAt)
        }
        db.withTransaction {
            db.cats().clear()
            db.cats().insert(items)
        }
        return items.map { it.toModel() }
    }
}

private fun WeatherEntity.toModel() = WeatherInfo(
    temperature, humidity, wind, temperatureUnit, humidityUnit, windUnit, observedAt, savedAt
)

private fun BreedWithSubBreeds.toModel() = BreedInfo(
    breed.name, subBreeds.map { it.name }.sorted(), breed.savedAt
)

private fun CatFactEntity.toModel() = CatFactInfo(position, fact, savedAt)
