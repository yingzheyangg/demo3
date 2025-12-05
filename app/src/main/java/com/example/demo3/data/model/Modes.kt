package com.example.demo3.data.model

import com.google.gson.annotations.SerializedName

// 根据调用API接口的数据类型描述数据类
data class LiveWeatherResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("lives") val lives: List<LiveWeather>?
)

data class LiveWeather(
    @SerializedName("province") val province: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("adcode") val adcode: String?,
    @SerializedName("weather") val weather: String?,
    @SerializedName("temperature") val temperature: String?,
    @SerializedName("winddirection") val winddirection: String?,
    @SerializedName("windpower") val windpower: String?,
    @SerializedName("humidity") val humidity: String?,
    @SerializedName("reporttime") val reporttime: String?
)

data class ForecastResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("forecasts") val forecasts: List<Forecast>?
)

data class Forecast(
    @SerializedName("city") val city: String?,
    @SerializedName("adcode") val adcode: String?,
    @SerializedName("province") val province: String?,
    @SerializedName("reporttime") val reporttime: String?,
    @SerializedName("casts") val casts: List<Cast>?
)

data class Cast(
    @SerializedName("date") val date: String?,
    @SerializedName("week") val week: String?,
    @SerializedName("dayweather") val dayweather: String?,
    @SerializedName("nightweather") val nightweather: String?,
    @SerializedName("daytemp") val daytemp: String?,
    @SerializedName("nighttemp") val nighttemp: String?,
    @SerializedName("daywind") val daywind: String?,
    @SerializedName("nightwind") val nightwind: String?,
    @SerializedName("daypower") val daypower: String?,
    @SerializedName("nightpower") val nightpower: String?
)
