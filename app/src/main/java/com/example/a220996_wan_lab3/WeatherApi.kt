package com.example.a220996_wan_lab3

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// ── Weather Data Classes ───────────────────────────────────────────────────
data class WeatherResponse(
    val name:    String,
    val main:    MainData,
    val weather: List<WeatherData>,
    val wind:    WindData
)

data class MainData(
    val temp:       Double,
    val feels_like: Double,
    val humidity:   Int
)

data class WeatherData(
    val main:        String,
    val description: String,
    val icon:        String
)

data class WindData(
    val speed: Double
)

// ── Retrofit API Interface ─────────────────────────────────────────────────
interface WeatherApiService {
    @GET("weather")
    suspend fun getWeather(
        @Query("q")     city:    String,
        @Query("appid") apiKey:  String,
        @Query("units") units:   String = "metric"
    ): WeatherResponse
}

// ── Retrofit Instance ──────────────────────────────────────────────────────
object WeatherApi {
    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"

    val service: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }
}