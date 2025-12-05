package com.example.demo3.network

import android.util.Log
import com.example.demo3.data.model.Cast
import com.example.demo3.data.model.ForecastResponse
import com.example.demo3.data.model.LiveWeather
import com.example.demo3.data.model.LiveWeatherResponse
import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Call
import okhttp3.Callback
import java.io.IOException
import android.os.Handler
import android.os.Looper

// 根据课上示例代码进行修改，更换API及代码逻辑
object GaodeWeatherApi {
    private const val TAG = "GaodeWeatherApi"
    private const val BASE_URL = "https://restapi.amap.com/v3/weather/weatherInfo"
    private const val API_KEY: String = "f6ecb106315f15afd3f74a02d75687b3"

    private val client = OkHttpClient.Builder()
        .addInterceptor(TimingInterceptor())
        .build()

    private val gson = Gson()
    private val mainHandler = Handler(Looper.getMainLooper())

    private class TimingInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val startTime = System.currentTimeMillis()
            Log.d(TAG, "开始请求: ${request.url}")
            try {
                val response = chain.proceed(request)
                val duration = System.currentTimeMillis() - startTime
                Log.d(
                    TAG,
                    "请求完成: ${request.url} | 耗时: ${duration}ms | 状态码: ${response.code}"
                )
                return response
            } catch (e: Exception) {
                val duration = System.currentTimeMillis() - startTime
                Log.e(TAG, "请求失败: ${request.url} | 耗时: ${duration}ms | 错误: ${e.message}")
                throw e
            }
        }
    }

    fun getLiveWeather(adcode: String, callback: ApiCallback<LiveWeather>) {
        val apiKey = API_KEY
        if (apiKey.isEmpty()) {
            mainHandler.post { callback.onError(Exception("缺少 API_KEY")) }
            return
        }

        val url = "$BASE_URL?extensions=base&city=$adcode&key=$apiKey"
        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { callback.onError(e) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful || response.body == null) {
                    mainHandler.post { callback.onError(IOException("HTTP ${response.code}")) }
                    return
                }
                try {
                    val body = response.body!!.string()
                    val resp = gson.fromJson(body, LiveWeatherResponse::class.java)
                    val live = resp.lives?.firstOrNull()
                    if (resp.status == "1" && live != null) {
                        mainHandler.post { callback.onSuccess(live) }
                    } else {
                        mainHandler.post { callback.onError(Exception("接口返回空或错误")) }
                    }
                } catch (e: Exception) {
                    mainHandler.post { callback.onError(e) }
                }
            }
        })
    }

    fun getForecastWeather(adcode: String, callback: ApiCallback<List<Cast>>) {
        val apiKey = API_KEY
        if (apiKey.isEmpty()) {
            mainHandler.post { callback.onError(Exception("缺少 API_KEY")) }
            return
        }

        val url = "$BASE_URL?extensions=all&city=$adcode&key=$apiKey"
        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { callback.onError(e) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful || response.body == null) {
                    mainHandler.post { callback.onError(IOException("HTTP ${response.code}")) }
                    return
                }
                try {
                    val body = response.body!!.string()
                    val resp = gson.fromJson(body, ForecastResponse::class.java)
                    val casts = resp.forecasts?.firstOrNull()?.casts
                    if (resp.status == "1" && casts != null) {
                        mainHandler.post { callback.onSuccess(casts) }
                    } else {
                        mainHandler.post { callback.onError(Exception("接口返回空或错误")) }
                    }
                } catch (e: Exception) {
                    mainHandler.post { callback.onError(e) }
                }
            }
        })
    }

    interface ApiCallback<T> {
        fun onSuccess(data: T)
        fun onError(e: Exception)
    }
}
