package com.israel.naturalezaclima.model

data class WeatherInfo(
    val temperature: Double,
    val humidity: Int,
    val wind: Double,
    val temperatureUnit: String,
    val humidityUnit: String,
    val windUnit: String,
    val observedAt: String,
    val savedAt: Long
)

data class BreedInfo(val name: String, val subBreeds: List<String>, val savedAt: Long)

data class CatFactInfo(val position: Int, val fact: String, val savedAt: Long)
