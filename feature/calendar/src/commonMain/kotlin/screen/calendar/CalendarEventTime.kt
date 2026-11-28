package com.mkulikov.taskb.feature.calendar.screen.calendar

import com.mkulikov.taskb.feature.calendar.resources.*
import com.mkulikov.taskb.feature.item.api.model.Event
import com.mkulikov.taskb.feature.item.api.model.endDateTime
import com.mkulikov.taskb.feature.item.api.model.startDateTime
import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.PluralStringResource

internal fun LocalTime.calendarTimeLabel(): String {
    return hour.toString().padStart(length = 2, padChar = '0') +
        ":" +
        minute.toString().padStart(length = 2, padChar = '0')
}

internal val Event.calendarLastDate: LocalDate?
    get() {
        val end = endDateTime ?: return endDate
        return if (end.time == LocalTime(hour = 0, minute = 0)) {
            end.date.minus(value = 1, unit = DateTimeUnit.DAY)
        } else {
            end.date
        }
    }

internal val Event.isMultiDayCalendarEvent: Boolean
    get() = calendarLastDate?.let { date -> date > requireNotNull(value = dueDate) } == true

internal fun Event.isPastCalendarEvent(
    now: Instant,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): Boolean {
    return (endDateTime ?: startDateTime)?.let { dateTime ->
        dateTime <= now.toLocalDateTime(timeZone = timeZone)
    } == true
}

internal fun Event.isPastCalendarEntry(
    date: LocalDate?,
    now: Instant,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): Boolean {
    return date?.let { date -> date < now.toLocalDateTime(timeZone = timeZone).date } == true ||
        isPastCalendarEvent(now = now, timeZone = timeZone)
}

internal fun calendarMonthEventText(task: Event, date: LocalDate?, endTimeFirst: Boolean = false): String {
    val start = task.startDateTime ?: return task.name
    if (!task.isMultiDayCalendarEvent || date == null || date == start.date) {
        return "${start.time.calendarTimeLabel()} ${task.name}"
    }
    if (date == task.calendarLastDate) {
        val end = requireNotNull(value = task.endDateTime)
        val time = if (end.time == LocalTime(hour = 0, minute = 0)) "24:00" else end.time.calendarTimeLabel()
        return if (endTimeFirst) "$time ${task.name}" else "${task.name} $time"
    }
    return task.name
}

internal inline fun calendarEventDuration(minutes: Int, format: (PluralStringResource, Int) -> String): String {
    val days = minutes / 1440
    val hours = minutes % 1440 / 60
    val remainder = minutes % 60
    return buildList {
        if (days > 0) add(element = format(Res.plurals.duration_days, days))
        if (hours > 0) {
            val unit = if (minutes == 60) Res.plurals.duration_whole_hours else Res.plurals.duration_hours
            add(element = format(unit, hours))
        }
        if (remainder > 0) add(element = format(Res.plurals.duration_minutes, remainder))
    }.joinToString(separator = " ")
}
