package com.mkulikov.taskb.core.utils.time

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.minus
import kotlinx.datetime.plus

class DateLabels(
    val months: MonthNames,
    val shortMonths: MonthNames,
    val weekdays: DayOfWeekNames,
    val shortWeekdays: DayOfWeekNames,
    private val yesterdayLabel: String,
    private val todayLabel: String,
    private val tomorrowLabel: String,
) {
    val monthWithYear = YearMonth.Format {
        monthName(names = months)
        chars(value = " ")
        year()
    }

    val monthWithDay = LocalDate.Format {
        monthName(names = months)
        chars(value = " ")
        day(padding = Padding.NONE)
    }

    val shortMonth = LocalDate.Format { monthName(names = shortMonths) }

    val weekday = LocalDate.Format { dayOfWeek(names = weekdays) }

    val dayWithShortMonth = LocalDate.Format {
        day(padding = Padding.NONE)
        chars(value = " ")
        monthName(names = shortMonths)
    }

    val fullDate = LocalDate.Format {
        monthName(names = months)
        chars(value = " ")
        day(padding = Padding.NONE)
        chars(value = ", ")
        year()
    }

    val shortDate = LocalDate.Format {
        monthName(names = shortMonths)
        chars(value = " ")
        day(padding = Padding.NONE)
    }

    val dateWithYear = LocalDate.Format {
        monthName(names = shortMonths)
        chars(value = " ")
        day(padding = Padding.NONE)
        chars(value = ", ")
        year()
    }

    val dateWithWeekday = LocalDate.Format {
        dayOfWeek(names = shortWeekdays)
        chars(value = ", ")
        monthName(names = shortMonths)
        chars(value = " ")
        day(padding = Padding.NONE)
    }

    fun dateLabel(date: LocalDate, today: LocalDate, includeDate: Boolean = false): String {
        val relative = when (date) {
            today.minus(value = 1, unit = DateTimeUnit.DAY) -> yesterdayLabel
            today -> todayLabel
            today.plus(value = 1, unit = DateTimeUnit.DAY) -> tomorrowLabel
            else -> null
        }
        val formatted = (if (date.year != today.year) dateWithYear else shortDate).format(value = date)
        return if (relative != null) {
            if (includeDate) "$relative, $formatted" else relative
        } else if (includeDate || date.year != today.year) {
            formatted
        } else {
            dateWithWeekday.format(value = date)
        }
    }
}
