package com.example.demo3.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.demo3.data.WeatherRepository
import com.example.demo3.data.model.Cast
import com.example.demo3.data.model.LiveWeather

class CityViewModel : ViewModel() {
    private val repo = WeatherRepository()

    private val _selectedCity = MutableLiveData<String>("广州")
    val selectedCity: LiveData<String> = _selectedCity

    private val _liveWeather = MutableLiveData<LiveWeather?>()
    val liveWeather: LiveData<LiveWeather?> = _liveWeather

    private val _forecast = MutableLiveData<List<Cast>>(emptyList())
    val forecast: LiveData<List<Cast>> = _forecast

    private val cityMap = mapOf(
        "北京" to "110100",
        "上海" to "310100",
        "广州" to "440100",
        "深圳" to "440300"
    )

    init {
        refresh()
    }

    fun setCity(name: String) {
        if (cityMap.containsKey(name)) {
            _selectedCity.value = name
            refresh()
        }
    }

    private fun refresh() {
        val ad = currentAdcode()
        repo.fetchLiveWeather(ad) { _liveWeather.postValue(it) }
        repo.fetchForecast(ad) { _forecast.postValue(it) }
    }

    fun currentAdcode(): String {
        val name = _selectedCity.value ?: "广州"
        return cityMap[name] ?: "440100"
    }
}
