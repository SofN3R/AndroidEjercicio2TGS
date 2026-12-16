package com.example.ejercicio2clima

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

data class ForecastDay(
    val date: String,
    val weatherCode: Int,
    val maxTemperature: Double,
    val minTemperature: Double
)

data class WeatherReport(
    val city: String,
    val region: String?,
    val country: String,
    val temperature: Double,
    val apparentTemperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val updatedAt: String,
    val forecast: List<ForecastDay>
)

object WeatherApi {
    private data class Location(
        val name: String,
        val region: String?,
        val country: String,
        val latitude: Double,
        val longitude: Double
    )

    fun fetchWeather(cityQuery: String): WeatherReport {
        val place = findLocation(cityQuery)
        val latitude = String.format(Locale.US, "%.5f", place.latitude)
        val longitude = String.format(Locale.US, "%.5f", place.longitude)
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
            "&temperature_unit=celsius&wind_speed_unit=kmh&timezone=auto&forecast_days=5"

        val response = getJson(url)
        val current = response.getJSONObject("current")
        val daily = response.getJSONObject("daily")
        val dates = daily.getJSONArray("time")
        val codes = daily.getJSONArray("weather_code")
        val highs = daily.getJSONArray("temperature_2m_max")
        val lows = daily.getJSONArray("temperature_2m_min")
        val days = (0 until dates.length()).map { index ->
            ForecastDay(
                dates.getString(index),
                codes.getInt(index),
                highs.getDouble(index),
                lows.getDouble(index)
            )
        }

        return WeatherReport(
            city = place.name,
            region = place.region,
            country = place.country,
            temperature = current.getDouble("temperature_2m"),
            apparentTemperature = current.getDouble("apparent_temperature"),
            humidity = current.getInt("relative_humidity_2m"),
            windSpeed = current.getDouble("wind_speed_10m"),
            weatherCode = current.getInt("weather_code"),
            isDay = current.getInt("is_day") == 1,
            updatedAt = current.optString("time"),
            forecast = days
        )
    }

    private fun findLocation(query: String): Location {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val response = getJson(
            "https://geocoding-api.open-meteo.com/v1/search" +
                "?name=$encoded&count=1&language=es&format=json"
        )
        val results = response.optJSONArray("results")
            ?: throw IOException("No encontramos esa ciudad. Prueba con otro nombre.")
        if (results.length() == 0) {
            throw IOException("No encontramos esa ciudad. Prueba con otro nombre.")
        }
        val result = results.getJSONObject(0)
        return Location(
            name = result.optString("name", query),
            region = result.optString("admin1").takeIf { it.isNotBlank() },
            country = result.optString("country"),
            latitude = result.getDouble("latitude"),
            longitude = result.getDouble("longitude")
        )
    }

    private fun getJson(address: String): JSONObject {
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/json")
        }
        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
                    ?: throw IOException("El servicio del clima respondió con error ($status).")
            }
            val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (status !in 200..299) {
                throw IOException("El servicio del clima respondió con error ($status).")
            }
            return JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }
}

object WeatherDescription {
    fun text(code: Int): String = when (code) {
        0 -> "Despejado"
        1 -> "Mayormente despejado"
        2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Niebla"
        51, 53, 55 -> "Llovizna"
        56, 57 -> "Llovizna helada"
        61, 63, 65 -> "Lluvia"
        66, 67 -> "Lluvia helada"
        71, 73, 75, 77 -> "Nieve"
        80, 81, 82 -> "Chubascos"
        85, 86 -> "Nevadas"
        95 -> "Tormenta"
        96, 99 -> "Tormenta con granizo"
        else -> "Condición variable"
    }

    fun icon(code: Int, isDay: Boolean = true): String = when (code) {
        0 -> if (isDay) "☀️" else "🌙"
        1, 2 -> if (isDay) "🌤️" else "☁️"
        3 -> "☁️"
        45, 48 -> "🌫️"
        51, 53, 55, 56, 57 -> "🌦️"
        61, 63, 65, 66, 67, 80, 81, 82 -> "🌧️"
        71, 73, 75, 77, 85, 86 -> "❄️"
        95, 96, 99 -> "⛈️"
        else -> "🌡️"
    }
}
