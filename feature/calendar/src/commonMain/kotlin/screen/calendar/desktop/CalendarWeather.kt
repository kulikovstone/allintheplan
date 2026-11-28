package com.mkulikov.taskb.feature.calendar.screen.calendar.desktop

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
import com.mkulikov.taskb.feature.calendar.resources.*
import com.mkulikov.taskb.feature.weather.api.model.DailyWeather
import com.mkulikov.taskb.feature.weather.api.model.WeatherCondition
import com.mkulikov.taskb.ui.icon.TaskBIcons
import com.mkulikov.taskb.ui.theme.TaskBTheme
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CalendarWeatherSummary(weather: DailyWeather, modifier: Modifier = Modifier) {
    val colors = TaskBTheme.colors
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
        WeatherCondition.Clear -> TaskBIcons.Sunny
        WeatherCondition.PartlyCloudy -> TaskBIcons.PartlyCloudy
        WeatherCondition.Cloudy -> TaskBIcons.Cloudy
        WeatherCondition.Fog -> TaskBIcons.Fog
        WeatherCondition.Drizzle -> TaskBIcons.Drizzle
        WeatherCondition.Rain -> TaskBIcons.Rain
        WeatherCondition.HeavyRain -> TaskBIcons.HeavyRain
        WeatherCondition.Snow -> TaskBIcons.Snow
        WeatherCondition.Thunderstorm -> TaskBIcons.Thunderstorm
        WeatherCondition.Unknown -> TaskBIcons.UnknownWeather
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
                style = TaskBTheme.typography.small,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
