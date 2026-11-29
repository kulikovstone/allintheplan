package com.allintheplan.feature.calendar.screen.calendar.desktop

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.allintheplan.feature.calendar.resources.*
import com.allintheplan.feature.weather.api.model.DailyWeather
import com.allintheplan.feature.weather.api.model.WeatherCondition
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.theme.AppTheme
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CalendarWeatherSummary(weather: DailyWeather, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val description = when (weather.condition) {
        WeatherCondition.Clear -> stringResource(resource = Res.string.clear_sky)
        WeatherCondition.PartlyCloudy -> stringResource(resource = Res.string.partly_cloudy)
        WeatherCondition.Cloudy -> stringResource(resource = Res.string.cloudy)
        WeatherCondition.Fog -> stringResource(resource = Res.string.fog)
        WeatherCondition.Drizzle -> stringResource(resource = Res.string.drizzle)
        WeatherCondition.Rain -> stringResource(resource = Res.string.rain)
        WeatherCondition.HeavyRain -> stringResource(resource = Res.string.heavy_rain)
        WeatherCondition.Snow -> stringResource(resource = Res.string.snow)
        WeatherCondition.Thunderstorm -> stringResource(resource = Res.string.thunderstorm)
        WeatherCondition.Unknown -> stringResource(resource = Res.string.unknown_conditions)
    }
    val icon = when (weather.condition) {
        WeatherCondition.Clear -> AppIcons.Sunny
        WeatherCondition.PartlyCloudy -> AppIcons.PartlyCloudy
        WeatherCondition.Cloudy -> AppIcons.Cloudy
        WeatherCondition.Fog -> AppIcons.Fog
        WeatherCondition.Drizzle -> AppIcons.Drizzle
        WeatherCondition.Rain -> AppIcons.Rain
        WeatherCondition.HeavyRain -> AppIcons.HeavyRain
        WeatherCondition.Snow -> AppIcons.Snow
        WeatherCondition.Thunderstorm -> AppIcons.Thunderstorm
        WeatherCondition.Unknown -> AppIcons.UnknownWeather
    }
    val low = weather.minimumCelsius.roundToInt()
    val high = weather.maximumCelsius.roundToInt()
    val weatherDescription = stringResource(Res.string.weather_description, description, low, high)
    BoxWithConstraints(
        modifier = modifier
            .testTag(tag = "calendar-weather-${weather.date}")
            .semantics(mergeDescendants = true) {
                contentDescription = weatherDescription
            }
    ) {
        val temperature = if (maxWidth < 74.dp) {
            stringResource(Res.string.temperature, high)
        } else {
            stringResource(Res.string.temperature_range, low, high)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = 2.dp),
        ) {
            Image(
                painter = painterResource(resource = icon),
                contentDescription = null,
                modifier = Modifier.size(size = 20.dp).testTag(tag = "calendar-weather-icon-${weather.date}"),
            )
            Text(
                text = temperature,
                style = AppTheme.typography.small,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
