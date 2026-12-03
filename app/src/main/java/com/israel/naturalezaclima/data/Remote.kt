package com.israel.naturalezaclima.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// Los nombres JSON se conservan explícitamente; los tres servicios no requieren clave.
data class WeatherResponse(val current: CurrentWeather, @SerializedName("current_units") val units: WeatherUnits)
data class CurrentWeather(@SerializedName("temperature_2m") val temperature: Double, @SerializedName("relative_humidity_2m") val humidity: Int, @SerializedName("wind_speed_10m") val wind: Double, val time: String)
data class WeatherUnits(@SerializedName("temperature_2m") val temperature: String, @SerializedName("relative_humidity_2m") val humidity: String, @SerializedName("wind_speed_10m") val wind: String)
data class DogResponse(val message: Map<String, List<String>>, val status: String)
data class CatResponse(val data: List<CatFact>)
data class CatFact(val fact: String, val length: Int)

interface WeatherApi {
    @GET("v1/forecast?latitude=-16.5&longitude=-68.15&current=temperature_2m,relative_humidity_2m,wind_speed_10m&timezone=America%2FLa_Paz")
    suspend fun current(): WeatherResponse
}
interface DogApi { @GET("api/breeds/list/all") suspend fun breeds(): DogResponse }
interface CatApi { @GET("facts?limit=10") suspend fun facts(): CatResponse }
object ApiClients {
    private fun retrofit(url: String) = Retrofit.Builder().baseUrl(url).addConverterFactory(GsonConverterFactory.create()).build()
    val weather: WeatherApi = retrofit("https://api.open-meteo.com/").create(WeatherApi::class.java)
    val dogs: DogApi = retrofit("https://dog.ceo/").create(DogApi::class.java)
    val cats: CatApi = retrofit("https://catfact.ninja/").create(CatApi::class.java)
}
