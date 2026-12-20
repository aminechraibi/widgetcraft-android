package com.example.data.weather

import com.example.domain.model.CachedWeather
import com.example.domain.model.CitySearchResult
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val current: OpenMeteoCurrent? = null,
    val daily: OpenMeteoDaily? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCurrent(
    @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
    @Json(name = "apparent_temperature") val apparentTemperature: Double = 0.0,
    @Json(name = "relative_humidity_2m") val relativeHumidity: Int = 0,
    @Json(name = "wind_speed_10m") val windSpeed: Double = 0.0,
    @Json(name = "weather_code") val weatherCode: Int = 0
)

@JsonClass(generateAdapter = true)
data class OpenMeteoDaily(
    @Json(name = "temperature_2m_max") val maxTemps: List<Double> = emptyList(),
    @Json(name = "temperature_2m_min") val minTemps: List<Double> = emptyList()
)

@JsonClass(generateAdapter = true)
data class GeocodingResponse(
    val results: List<GeocodingResult>? = null
)

@JsonClass(generateAdapter = true)
data class GeocodingResult(
    val name: String = "",
    val admin1: String = "",
    val country: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

interface OpenMeteoForecastApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m",
        @Query("daily") daily: String = "temperature_2m_max,temperature_2m_min",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 1
    ): OpenMeteoResponse
}

interface OpenMeteoGeocodingApi {
    @GET("v1/search")
    suspend fun searchCity(
        @Query("name") query: String,
        @Query("count") count: Int = 6,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json"
    ): GeocodingResponse
}

class WeatherService {
    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val forecastApi: OpenMeteoForecastApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoForecastApi::class.java)

    private val geocodingApi: OpenMeteoGeocodingApi = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoGeocodingApi::class.java)

    suspend fun fetchCurrentWeather(
        cityName: String,
        latitude: Double,
        longitude: Double,
        isUsingFahrenheit: Boolean
    ): Result<CachedWeather> = runCatching {
        val response = forecastApi.getForecast(latitude = latitude, longitude = longitude)
        val current = response.current ?: error("Missing weather payload")
        val maxC = response.daily?.maxTemps?.firstOrNull() ?: current.temperature2m
        val minC = response.daily?.minTemps?.firstOrNull() ?: current.temperature2m
        CachedWeather(
            cityName = cityName,
            latitude = latitude,
            longitude = longitude,
            temperatureC = current.temperature2m,
            apparentTempC = current.apparentTemperature,
            humidityPercent = current.relativeHumidity,
            windKmh = current.windSpeed,
            conditionLabel = mapWmoCodeToLabel(current.weatherCode),
            weatherCode = current.weatherCode,
            highC = maxC,
            lowC = minC,
            fetchedAtMillis = System.currentTimeMillis(),
            isUsingFahrenheit = isUsingFahrenheit
        )
    }

    suspend fun searchCities(query: String): Result<List<CitySearchResult>> = runCatching {
        if (query.trim().length < 2) return@runCatching emptyList()
        val response = geocodingApi.searchCity(query = query.trim())
        response.results.orEmpty().map {
            CitySearchResult(
                name = it.name,
                region = it.admin1,
                country = it.country,
                latitude = it.latitude,
                longitude = it.longitude
            )
        }
    }

    companion object {
        fun mapWmoCodeToLabel(code: Int): String = when (code) {
            0 -> "Clear"
            1 -> "Mostly Clear"
            2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Foggy"
            51, 53, 55 -> "Drizzle"
            56, 57 -> "Freezing Drizzle"
            61, 63, 65 -> "Rain"
            66, 67 -> "Freezing Rain"
            71, 73, 75, 77 -> "Snow"
            80, 81, 82 -> "Showers"
            85, 86 -> "Snow Showers"
            95, 96, 99 -> "Thunderstorm"
            else -> "Calm"
        }
    }
}
