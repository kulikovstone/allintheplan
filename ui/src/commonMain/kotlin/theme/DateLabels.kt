package com.mkulikov.taskb.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.mkulikov.taskb.core.utils.time.DateLabels
import com.mkulikov.taskb.ui.resources.*
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

internal val LocalDateLabels = staticCompositionLocalOf<DateLabels> { error(message = "TaskBTheme is not present") }

@Composable
internal fun rememberDateLabels(): DateLabels? {
    val months = stringArrayResource(resource = Res.array.month_names)
    val shortMonths = stringArrayResource(resource = Res.array.short_month_names)
    val weekdays = stringArrayResource(resource = Res.array.weekday_names)
    val shortWeekdays = stringArrayResource(resource = Res.array.short_weekday_names)
    val yesterday = stringResource(resource = Res.string.yesterday)
    val today = stringResource(resource = Res.string.today)
    val tomorrow = stringResource(resource = Res.string.tomorrow)
    if (months.isEmpty() || shortMonths.isEmpty() || weekdays.isEmpty() || shortWeekdays.isEmpty()) return null
    return remember(months, shortMonths, weekdays, shortWeekdays, yesterday, today, tomorrow) {
        DateLabels(
            months = MonthNames(names = months),
            shortMonths = MonthNames(names = shortMonths),
            weekdays = DayOfWeekNames(names = weekdays),
            shortWeekdays = DayOfWeekNames(names = shortWeekdays),
            yesterdayLabel = yesterday,
            todayLabel = today,
            tomorrowLabel = tomorrow,
        )
    }
}
