package com.example.demo3.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.demo3.R
import com.example.demo3.ui.adapter.ForecastAdapter
import com.example.demo3.viewmodel.CityViewModel

class ForecastFragment : Fragment() {
    private lateinit var tvForecastCity: TextView
    private lateinit var rvForecast: RecyclerView
    private val viewModel: CityViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_forecast, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        tvForecastCity = view.findViewById(R.id.tvForecastCity)
        rvForecast = view.findViewById(R.id.rvForecast)
        rvForecast.layoutManager = LinearLayoutManager(requireContext())
        rvForecast.adapter = ForecastAdapter()

        viewModel.selectedCity.observe(viewLifecycleOwner, Observer { name ->
            tvForecastCity.text = name
        })
        viewModel.forecast.observe(viewLifecycleOwner, Observer { list ->
            (rvForecast.adapter as ForecastAdapter).submit(list)
        })
    }
}
