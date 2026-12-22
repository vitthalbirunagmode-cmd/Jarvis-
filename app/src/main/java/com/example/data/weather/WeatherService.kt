package com.example.data.weather

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val current: CurrentWeatherDto? = null
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "temperature_2m") val temperatureC: Double = 0.0,
    @Json(name = "relative_humidity_2m") val humidityPercent: Int = 0,
    @Json(name = "apparent_temperature") val feelsLikeC: Double = 0.0,
    @Json(name = "weather_code") val weatherCode: Int = 0,
    @Json(name = "wind_speed_10m") val windKmh: Double = 0.0
)

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m",
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponse
}

data class CityCoordinate(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

data class WeatherSnapshot(
    val locationLabel: String,
    val temperatureC: Double,
    val feelsLikeC: Double,
    val humidityPercent: Int,
    val windKmh: Double,
    val conditionText: String
)

object WeatherRepository {
    val presetCities = listOf(
        CityCoordinate("Mumbai", 19.0760, 72.8777),
        CityCoordinate("Pune", 18.5204, 73.8567),
        CityCoordinate("New Delhi", 28.6139, 77.2090),
        CityCoordinate("Bengaluru", 12.9716, 77.5946),
        CityCoordinate("London", 51.5072, -0.1276),
        CityCoordinate("New York", 40.7128, -74.0060)
    )

    private val api: OpenMeteoApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(OpenMeteoApi::class.java)
    }

    suspend fun fetchWeather(label: String, lat: Double, lon: Double): Result<WeatherSnapshot> {
        return try {
            val response = api.getCurrentWeather(lat, lon)
            val current = response.current
                ?: return Result.failure(IllegalStateException("Weather telemetry unavailable."))
            Result.success(
                WeatherSnapshot(
                    locationLabel = label,
                    temperatureC = current.temperatureC,
                    feelsLikeC = current.feelsLikeC,
                    humidityPercent = current.humidityPercent,
                    windKmh = current.windKmh,
                    conditionText = mapWmoCode(current.weatherCode)
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mapWmoCode(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2, 3 -> "Partly Cloudy"
        45, 48 -> "Fog / Mist"
        51, 53, 55 -> "Light Drizzle"
        61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Rain Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Atmospheric Nominal"
    }
}
