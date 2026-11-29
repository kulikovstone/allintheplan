package com.allintheplan.feature.weather.api.repository

import com.allintheplan.feature.weather.api.model.WeatherForecast
import kotlinx.coroutines.flow.Flow

interface IWeatherRepository {
    fun observeForecast(): Flow<WeatherForecast>
}
