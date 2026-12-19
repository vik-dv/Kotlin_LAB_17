
package com.example.sunmap

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sunmap.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import ru.dgis.sdk.Duration
import ru.dgis.sdk.coordinates.GeoPoint
import ru.dgis.sdk.coordinates.Latitude
import ru.dgis.sdk.coordinates.Longitude
import ru.dgis.sdk.map.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var mapViewModel:
            DefaultMapControllerViewModel

    private lateinit var mapView: MapView

    private var dgisMap: ru.dgis.sdk.map.Map? = null

    // Город по умолчанию
    private var currentCity = "Санкт-Петербург"

    // Начальные координаты
    private var currentLatitude = 59.9343
    private var currentLongitude = 30.3351

    // Начальный масштаб карты
    private var currentZoom = 12.0f

    // Список доступных городов
    private val cities = arrayOf(
        "Санкт-Петербург",
        "Москва",
        "Ялта"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(
            layoutInflater
        )

        setContentView(binding.root)

        // Восстановление сохранённого состояния
        if (savedInstanceState != null) {

            currentCity = savedInstanceState.getString(
                "city",
                currentCity
            )

            currentLatitude = savedInstanceState.getDouble(
                "latitude",
                currentLatitude
            )

            currentLongitude = savedInstanceState.getDouble(
                "longitude",
                currentLongitude
            )

            currentZoom = savedInstanceState.getFloat(
                "zoom",
                currentZoom
            )
        }

        // Отображение названия города
        binding.tvCity.text = currentCity

        // Инициализация карты
        initializeMap()

        // Настройка кнопок
        initializeButtons()

        // Настройка навигации
        initializeNavigation()

        // При первом запуске показываем список городов
        if (savedInstanceState == null) {
            showCityDialog()
        }
    }

    // Получение текущих координат
    private fun getCurrentPoint(): GeoPoint {

        return GeoPoint(
            Latitude(currentLatitude),
            Longitude(currentLongitude)
        )
    }

    // Инициализация карты 2ГИС
    private fun initializeMap() {

        val sdkContext =
            (application as SunMapApplication).sdkContext

        val cameraPosition = CameraPosition(
            point = getCurrentPoint(),
            zoom = Zoom(currentZoom)
        )

        val mapOptions = MapControllerOptions(
            position = cameraPosition
        )

        mapViewModel = DefaultMapControllerViewModel(
            sdkContext,
            mapOptions
        )

        mapView = MapView(this)

        mapView.setMapControllerViewModel(
            mapViewModel
        )

        // Добавляем карту в контейнер
        binding.mapContainer.addView(mapView)

        // Получаем объект карты
        lifecycleScope.launch {

            dgisMap = mapViewModel.awaitMap()

            moveCamera()
        }
    }

    // Настройка кнопок
    private fun initializeButtons() {

        // Выбор города
        binding.btnChangeCity.setOnClickListener {

            showCityDialog()
        }

        // Увеличение масштаба
        binding.btnZoomIn.setOnClickListener {

            currentZoom = (currentZoom + 1.0f)
                .coerceAtMost(19.0f)

            moveCamera()
        }

        // Уменьшение масштаба
        binding.btnZoomOut.setOnClickListener {

            currentZoom = (currentZoom - 1.0f)
                .coerceAtLeast(3.0f)

            moveCamera()
        }

        // Переход на экран погоды
        binding.btnWeather.setOnClickListener {

            openWeatherFragment()
        }
    }

    // Диалог выбора города
    private fun showCityDialog() {

        // Определяем текущий город
        var selectedIndex = cities.indexOf(currentCity)

        if (selectedIndex == -1) {
            selectedIndex = 0
        }

        AlertDialog.Builder(this)

            .setTitle("Выберите город")

            // Список городов с RadioButton
            .setSingleChoiceItems(
                cities,
                selectedIndex
            ) { _, which ->

                selectedIndex = which
            }

            // Подтверждение выбора
            .setPositiveButton("Показать") { _, _ ->

                selectCity(cities[selectedIndex])
            }

            // Отмена выбора
            .setNegativeButton("Отмена", null)

            .show()
    }

    // Установка координат выбранного города
    private fun selectCity(city: String) {

        when (city) {

            "Санкт-Петербург" -> {

                currentLatitude = 59.9343
                currentLongitude = 30.3351
            }

            "Москва" -> {

                currentLatitude = 55.7558
                currentLongitude = 37.6173
            }

            "Ялта" -> {

                currentLatitude = 44.4952
                currentLongitude = 34.1663
            }

            else -> return
        }

        // Сохраняем выбранный город
        currentCity = city

        // Сбрасываем масштаб карты
        currentZoom = 12.0f

        // Обновляем название города
        binding.tvCity.text = currentCity

        // Перемещаем камеру
        moveCamera()

        // Уведомление о выборе города
        Toast.makeText(
            this,
            "Выбран город: $currentCity",
            Toast.LENGTH_SHORT
        ).show()
    }

    // Перемещение камеры карты
    private fun moveCamera() {

        val position = CameraPosition(
            point = getCurrentPoint(),
            zoom = Zoom(currentZoom)
        )

        dgisMap?.camera?.move(
            position,
            Duration.ofMilliseconds(1000),
            CameraAnimationType.LINEAR
        )
    }

    // Настройка навигации между экранами
    private fun initializeNavigation() {

        supportFragmentManager
            .addOnBackStackChangedListener {

                updateScreenVisibility()
            }

        updateScreenVisibility()
    }

    // Управление видимостью экранов
    private fun updateScreenVisibility() {

        val weatherOpened =
            supportFragmentManager.backStackEntryCount > 0

        binding.fragmentContainer.visibility =
            if (weatherOpened) {
                View.VISIBLE
            } else {
                View.GONE
            }

        binding.mapScreen.visibility =
            if (weatherOpened) {
                View.INVISIBLE
            } else {
                View.VISIBLE
            }
    }

    // Открытие фрагмента с погодой
    private fun openWeatherFragment() {

        if (supportFragmentManager.isStateSaved) {
            return
        }

        if (supportFragmentManager.backStackEntryCount > 0) {
            return
        }

        // Передаём название и координаты города
        val fragment = WeatherDetailFragment.newInstance(
            currentCity,
            currentLatitude,
            currentLongitude
        )

        binding.btnWeather.isEnabled = false

        supportFragmentManager
            .beginTransaction()
            .setReorderingAllowed(true)
            .replace(
                R.id.fragmentContainer,
                fragment
            )
            .addToBackStack("weather")
            .commit()

        supportFragmentManager.executePendingTransactions()

        binding.btnWeather.isEnabled = true
    }

    // Сохранение состояния Activity
    override fun onSaveInstanceState(outState: Bundle) {

        outState.putString(
            "city",
            currentCity
        )

        outState.putDouble(
            "latitude",
            currentLatitude
        )

        outState.putDouble(
            "longitude",
            currentLongitude
        )

        outState.putFloat(
            "zoom",
            currentZoom
        )

        super.onSaveInstanceState(outState)
    }

    // Освобождение ресурсов карты
    override fun onDestroy() {

        if (::mapViewModel.isInitialized) {

            mapViewModel.close()
        }

        super.onDestroy()
    }
}
