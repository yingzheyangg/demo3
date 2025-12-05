package com.example.demo3.data

import com.example.demo3.data.model.Cast
import com.example.demo3.data.model.LiveWeather
import com.example.demo3.network.GaodeWeatherApi

class WeatherRepository {
    fun fetchLiveWeather(adcode: String, cb: (LiveWeather?) -> Unit) {
        GaodeWeatherApi.getLiveWeather(adcode, object : GaodeWeatherApi.ApiCallback<LiveWeather> {
            override fun onSuccess(data: LiveWeather) { cb(data) }
            override fun onError(e: Exception) { cb(null) }
        })
    }

    fun fetchForecast(adcode: String, cb: (List<Cast>) -> Unit) {
        GaodeWeatherApi.getForecastWeather(adcode, object : GaodeWeatherApi.ApiCallback<List<Cast>> {
            override fun onSuccess(data: List<Cast>) { cb(data) }
            override fun onError(e: Exception) { cb(emptyList()) }
        })
    }
}
