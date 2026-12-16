package com.example.ejercicio2clima

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.Executors
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {
    private val networkExecutor = Executors.newSingleThreadExecutor()
    private lateinit var cityInput: EditText
    private lateinit var searchButton: Button
    private lateinit var loadingIndicator: ProgressBar
    private lateinit var errorMessage: TextView
    private lateinit var weatherContent: LinearLayout
    private lateinit var forecastContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        cityInput = findViewById(R.id.cityInput)
        searchButton = findViewById(R.id.searchButton)
        loadingIndicator = findViewById(R.id.loadingIndicator)
        errorMessage = findViewById(R.id.errorMessage)
        weatherContent = findViewById(R.id.weatherContent)
        forecastContainer = findViewById(R.id.forecastContainer)

        searchButton.setOnClickListener { loadWeather(cityInput.text.toString()) }
        cityInput.setOnEditorActionListener { _, actionId, event ->
            val submitted = actionId == EditorInfo.IME_ACTION_SEARCH ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            if (submitted) {
                loadWeather(cityInput.text.toString())
                true
            } else {
                false
            }
        }
        loadWeather(cityInput.text.toString())
    }

    private fun loadWeather(query: String) {
        if (query.isBlank()) {
            cityInput.error = "Escribe una ciudad"
            return
        }
        cityInput.error = null
        errorMessage.visibility = View.GONE
        loadingIndicator.visibility = View.VISIBLE
        searchButton.isEnabled = false

        networkExecutor.execute {
            try {
                val report = WeatherApi.fetchWeather(query)
                runOnUiThread { showWeather(report) }
            } catch (error: Exception) {
                runOnUiThread {
                    loadingIndicator.visibility = View.GONE
                    searchButton.isEnabled = true
                    errorMessage.text =
                        error.message ?: "No pudimos consultar el clima. Intenta de nuevo."
                    errorMessage.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun showWeather(report: WeatherReport) {
        loadingIndicator.visibility = View.GONE
        searchButton.isEnabled = true
        errorMessage.visibility = View.GONE
        weatherContent.visibility = View.VISIBLE
        val location = listOfNotNull(
            report.city,
            report.region,
            report.country.takeIf { it.isNotBlank() }
        )
        findViewById<TextView>(R.id.locationText).text = location.joinToString(", ")
        findViewById<TextView>(R.id.weatherIcon).text =
            WeatherDescription.icon(report.weatherCode, report.isDay)
        findViewById<TextView>(R.id.temperatureText).text =
            "${report.temperature.roundToInt()}°"
        findViewById<TextView>(R.id.conditionText).text =
            WeatherDescription.text(report.weatherCode)
        findViewById<TextView>(R.id.feelsLikeText).text =
            "Sensación térmica  ${report.apparentTemperature.roundToInt()}°C"
        findViewById<TextView>(R.id.humidityText).text = "${report.humidity}%"
        findViewById<TextView>(R.id.windText).text =
            "${report.windSpeed.roundToInt()} km/h"
        findViewById<TextView>(R.id.apparentStatText).text =
            "${report.apparentTemperature.roundToInt()}°C"
        findViewById<TextView>(R.id.updatedText).text =
            "Actualizado ${report.updatedAt.substringAfter('T', report.updatedAt)}"

        forecastContainer.removeAllViews()
        report.forecast.forEach { day ->
            val row = layoutInflater.inflate(R.layout.item_forecast, forecastContainer, false)
            row.findViewById<TextView>(R.id.forecastDate).text = formatDate(day.date)
            row.findViewById<TextView>(R.id.forecastIcon).text =
                WeatherDescription.icon(day.weatherCode)
            row.findViewById<TextView>(R.id.forecastCondition).text =
                WeatherDescription.text(day.weatherCode)
            row.findViewById<TextView>(R.id.forecastTemperatures).text =
                "${day.maxTemperature.roundToInt()}° / ${day.minTemperature.roundToInt()}°"
            forecastContainer.addView(row)
        }
    }

    private fun formatDate(value: String): String = try {
        val source = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val target = SimpleDateFormat("EEE d", Locale("es", "CO")).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        target.format(source.parse(value) ?: Date()).replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale("es", "CO")) else it.toString()
        }
    } catch (_: Exception) {
        value
    }

    override fun onDestroy() {
        networkExecutor.shutdownNow()
        super.onDestroy()
    }
}
