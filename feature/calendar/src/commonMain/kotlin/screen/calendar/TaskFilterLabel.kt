package com.mkulikov.taskb.feature.calendar.screen.calendar

import com.mkulikov.taskb.feature.calendar.resources.*
import com.mkulikov.taskb.feature.item.api.model.TaskFilter
import org.jetbrains.compose.resources.StringResource

internal val TaskFilter.labelResource: StringResource
    get() = when (this) {
        TaskFilter.Scheduled -> Res.string.filter_scheduled
        TaskFilter.Overdue -> Res.string.filter_overdue
        TaskFilter.Today -> Res.string.filter_today
        TaskFilter.Tomorrow -> Res.string.filter_tomorrow
        TaskFilter.OtherDates -> Res.string.filter_other_dates
        TaskFilter.NoDate -> Res.string.filter_no_date
        TaskFilter.Completed -> Res.string.filter_completed
    }
