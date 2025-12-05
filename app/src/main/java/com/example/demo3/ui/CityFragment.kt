package com.example.demo3.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import com.example.demo3.R
import com.example.demo3.viewmodel.CityViewModel
import com.google.android.material.button.MaterialButton

class CityFragment : Fragment() {
    private lateinit var tvCityTitle: TextView
    private lateinit var tvCurrentTemp: TextView
    private lateinit var tvTempRange: TextView
    private lateinit var tvDayStatus: TextView
    private lateinit var tvDayTemp: TextView
    private lateinit var tvDayWind: TextView
    private lateinit var tvNightStatus: TextView
    private lateinit var tvNightTemp: TextView
    private lateinit var tvNightWind: TextView
    private lateinit var btnBeijing: MaterialButton
    private lateinit var btnShanghai: MaterialButton
    private lateinit var btnGuangzhou: MaterialButton
    private lateinit var btnShenzhen: MaterialButton

    private val viewModel: CityViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_city, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        tvCityTitle = view.findViewById(R.id.tvCityTitle)
        tvCurrentTemp = view.findViewById(R.id.tvCurrentTemp)
        tvTempRange = view.findViewById(R.id.tvTempRange)
        tvDayStatus = view.findViewById(R.id.tvDayStatus)
        tvDayTemp = view.findViewById(R.id.tvDayTemp)
        tvDayWind = view.findViewById(R.id.tvDayWind)
        tvNightStatus = view.findViewById(R.id.tvNightStatus)
        tvNightTemp = view.findViewById(R.id.tvNightTemp)
        tvNightWind = view.findViewById(R.id.tvNightWind)
        btnBeijing = view.findViewById(R.id.btnBeijing)
        btnShanghai = view.findViewById(R.id.btnShanghai)
        btnGuangzhou = view.findViewById(R.id.btnGuangzhou)
        btnShenzhen = view.findViewById(R.id.btnShenzhen)

        listOf(
            btnBeijing to "北京",
            btnShanghai to "上海",
            btnGuangzhou to "广州",
            btnShenzhen to "深圳"
        ).forEach { (btn, name) ->
            btn.setOnClickListener { viewModel.setCity(name) }
        }

        viewModel.selectedCity.observe(viewLifecycleOwner, Observer { name ->
            tvCityTitle.text = name
            updateCityButtons(name)
        })
        viewModel.liveWeather.observe(viewLifecycleOwner, Observer { w ->
            tvCurrentTemp.text = ((w?.temperature) ?: "--") + "°"
        })
        viewModel.forecast.observe(viewLifecycleOwner, Observer { list ->
            val today = list.firstOrNull()
            if (today != null) {
                tvTempRange.text = "最高：${today.daytemp ?: "--"}° 最低：${today.nighttemp ?: "--"}°"
                tvDayStatus.text = today.dayweather ?: "--"
                tvDayTemp.text = (today.daytemp ?: "--")
                tvDayWind.text = "${today.daywind ?: "--"} ${today.daypower ?: "--"}级"
                tvNightStatus.text = today.nightweather ?: "--"
                tvNightTemp.text = (today.nighttemp ?: "--")
                tvNightWind.text = "${today.nightwind ?: "--"} ${today.nightpower ?: "--"}级"
            }
        })
    }

    private fun updateCityButtons(selected: String) {
        fun tint(btn: MaterialButton, active: Boolean) {
            val colorRes = if (active) android.R.color.holo_blue_light else android.R.color.darker_gray
            btn.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), colorRes))
            btn.setTextColor(Color.WHITE)
        }
        tint(btnBeijing, selected == "北京")
        tint(btnShanghai, selected == "上海")
        tint(btnGuangzhou, selected == "广州")
        tint(btnShenzhen, selected == "深圳")
    }
}
