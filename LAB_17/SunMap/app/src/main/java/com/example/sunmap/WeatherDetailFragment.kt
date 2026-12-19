package com.example.sunmap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.sunmap.databinding.FragmentWeatherDetailBinding
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class WeatherDetailFragment : Fragment() {

    private var _binding: FragmentWeatherDetailBinding? = null

    private val binding
        get() = _binding!!

    private var city = ""

    private var latitude = 0.0

    private var longitude = 0.0


    private var requestId = 0

    companion object {

        fun newInstance(
            city: String,
            latitude: Double,
            longitude: Double
        ): WeatherDetailFragment {

            val fragment = WeatherDetailFragment()

            val args = Bundle()

            args.putString("city", city)

            args.putDouble("latitude", latitude)

            args.putDouble("longitude", longitude)

            fragment.arguments = args

            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        city = arguments?.getString("city") ?: ""

        latitude = arguments?.getDouble("latitude") ?: 0.0

        longitude = arguments?.getDouble("longitude") ?: 0.0
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentWeatherDetailBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)


        binding.tvCity.text = city


        loadWeather()


        binding.btnRefresh.setOnClickListener {
            loadWeather()
        }


        binding.btnBack.setOnClickListener {

            parentFragmentManager.popBackStack()
        }
    }


    private fun loadWeather() {

        val currentRequest = ++requestId

        binding.progressBar.visibility = View.VISIBLE

        binding.btnRefresh.isEnabled = false

        binding.ivWeather.visibility = View.GONE

        binding.tvTemperature.text = ""

        binding.tvDescription.text = "Загрузка погоды..."

        binding.tvFeelsLike.text = ""

        binding.tvHumidity.text = ""

        binding.tvWind.text = ""

        val urlString =
            "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=$latitude" +
                    "&longitude=$longitude" +
                    "&current=temperature_2m," +
                    "relative_humidity_2m," +
                    "apparent_temperature," +
                    "weather_code," +
                    "wind_speed_10m" +
                    "&wind_speed_unit=ms" +
                    "&timezone=auto"


        Thread {

            var connection: HttpURLConnection? = null

            try {

                val url = URL(urlString)

                connection =
                    url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"

                connection.connectTimeout = 10000

                connection.readTimeout = 10000

                val responseCode = connection.responseCode

                if (responseCode != HttpURLConnection.HTTP_OK) {

                    throw Exception(
                        "HTTP error: $responseCode"
                    )
                }

                val response = connection.inputStream
                    .bufferedReader()
                    .use {
                        it.readText()
                    }

                val json = JSONObject(response)

                val current = json.getJSONObject("current")

                val temperature = current.getDouble(
                    "temperature_2m"
                )

                val humidity = current.getInt(
                    "relative_humidity_2m"
                )

                val feelsLike = current.getDouble(
                    "apparent_temperature"
                )

                val wind = current.getDouble(
                    "wind_speed_10m"
                )

                val weatherCode = current.getInt(
                    "weather_code"
                )


                activity?.runOnUiThread {

                    if (_binding != null &&
                        currentRequest == requestId
                    ) {

                        showWeather(
                            temperature,
                            humidity,
                            feelsLike,
                            wind,
                            weatherCode
                        )
                    }
                }

            } catch (e: Exception) {

                activity?.runOnUiThread {

                    if (_binding != null &&
                        currentRequest == requestId
                    ) {

                        binding.progressBar.visibility =
                            View.GONE

                        binding.btnRefresh.isEnabled = true

                        binding.tvDescription.text =
                            "Не удалось загрузить погоду"

                        binding.tvFeelsLike.text =
                            "Проверьте интернет-соединение"

                        binding.tvHumidity.text =
                            e.message ?: ""
                    }
                }

            } finally {

                connection?.disconnect()
            }

        }.start()
    }


    private fun showWeather(
        temperature: Double,
        humidity: Int,
        feelsLike: Double,
        wind: Double,
        weatherCode: Int
    ) {

        binding.progressBar.visibility = View.GONE

        binding.btnRefresh.isEnabled = true

        binding.ivWeather.visibility = View.VISIBLE

        binding.tvTemperature.text =
            "$temperature °C"

        binding.tvFeelsLike.text =
            "Ощущается: $feelsLike °C"

        binding.tvHumidity.text =
            "Влажность: $humidity %"

        binding.tvWind.text =
            "Скорость ветра: $wind м/с"


        setWeatherImage(weatherCode)
    }


    private fun setWeatherImage(code: Int) {

        val description: String

        val image: Int

        when (code) {

            0 -> {

                description = "Ясно"

                image = R.drawable.ic_weather_sunny
            }

            1, 2, 3 -> {

                description = when (code) {

                    1 -> "Преимущественно ясно"

                    2 -> "Переменная облачность"

                    else -> "Пасмурно"
                }

                image = R.drawable.ic_weather_cloudy
            }

            45, 48 -> {

                description = "Туман"

                image = R.drawable.ic_weather_fog
            }

            51, 53, 55, 56, 57 -> {

                description = "Морось"

                image = R.drawable.ic_weather_rain
            }

            61, 63, 65, 66, 67 -> {

                description = "Дождь"

                image = R.drawable.ic_weather_rain
            }

            71, 73, 75, 77 -> {

                description = "Снег"

                image = R.drawable.ic_weather_snow
            }

            80, 81, 82 -> {

                description = "Ливень"

                image = R.drawable.ic_weather_rain
            }

            85, 86 -> {

                description = "Снегопад"

                image = R.drawable.ic_weather_snow
            }

            95, 96, 99 -> {

                description = "Гроза"

                image = R.drawable.ic_weather_thunder
            }

            else -> {

                description = "Неизвестная погода"

                image = R.drawable.ic_weather_cloudy
            }
        }

        binding.tvDescription.text = description

        binding.ivWeather.setImageResource(image)

        binding.ivWeather.contentDescription = description
    }

    override fun onDestroyView() {

        requestId++

        super.onDestroyView()

        _binding = null
    }
}