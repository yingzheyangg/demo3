package com.example.demo3.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.demo3.R
import com.example.demo3.data.model.Cast
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ForecastAdapter : RecyclerView.Adapter<ForecastVH>() {
    private var items: List<Cast> = emptyList()
    fun submit(list: List<Cast>) { items = list; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForecastVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_forecast_day, parent, false)
        return ForecastVH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ForecastVH, position: Int) {
        val cast = items[position]
        holder.tvDayTitle.text = buildTitle(cast, position)
        holder.tvDayStatus.text = cast.dayweather ?: "--"
        holder.tvDayTemp.text = (cast.daytemp ?: "--") + "°"
        holder.tvDayWind.text = "${cast.daywind ?: "--"} ${cast.daypower ?: "--"}级"
    }

    private fun buildTitle(cast: Cast, position: Int): String {
        val dateStr = cast.date
        val date = parseDate(dateStr)
        if (date != null) {
            val diff = daysDiffFromToday(date)
            val leading = when (diff) {
                0 -> "今天"
                1 -> "明天"
                else -> weekdayLabel(date)
            }
            return leading + "  " + SimpleDateFormat("yyyy.MM.dd", Locale.CHINA).format(date)
        }
        val fallbackLeading = when (position) {
            0 -> "今天"
            1 -> "明天"
            else -> cast.date ?: ""
        }
        return fallbackLeading
    }

    private fun parseDate(s: String?): Date? {
        if (s.isNullOrBlank()) return null
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        fmt.isLenient = false
        return try { fmt.parse(s) } catch (_: ParseException) { null }
    }

    private fun daysDiffFromToday(date: Date): Int {
        val calToday = Calendar.getInstance()
        truncateToMidnight(calToday)
        val calOther = Calendar.getInstance()
        calOther.time = date
        truncateToMidnight(calOther)
        val millisPerDay = 24L * 60L * 60L * 1000L
        return ((calOther.timeInMillis - calToday.timeInMillis) / millisPerDay).toInt()
    }

    private fun truncateToMidnight(cal: Calendar) {
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
    }

    private fun weekdayLabel(date: Date): String {
        val c = Calendar.getInstance()
        c.time = date
        return when (c.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "周一"
            Calendar.TUESDAY -> "周二"
            Calendar.WEDNESDAY -> "周三"
            Calendar.THURSDAY -> "周四"
            Calendar.FRIDAY -> "周五"
            Calendar.SATURDAY -> "周六"
            Calendar.SUNDAY -> "周日"
            else -> ""
        }
    }
}

class ForecastVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val tvDayTitle: TextView = itemView.findViewById(R.id.tvDayTitle)
    val tvDayStatus: TextView = itemView.findViewById(R.id.tvDayStatus)
    val tvDayTemp: TextView = itemView.findViewById(R.id.tvDayTemp)
    val tvDayWind: TextView = itemView.findViewById(R.id.tvDayWind)
}
