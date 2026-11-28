package com.mkulikov.taskb.feature.calendar.screen.calendar.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mkulikov.taskb.feature.calendar.resources.*
import com.mkulikov.taskb.feature.holiday.api.model.PublicHoliday
import com.mkulikov.taskb.ui.theme.Palette
import com.mkulikov.taskb.ui.theme.TaskBTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

internal val calendarHolidayMarkerWidth = 5.dp

/** Public holidays are informational: no editor, completion control, or drag gesture. */
@Composable
internal fun CalendarHolidayRow(
    holiday: PublicHoliday,
    modifier: Modifier = Modifier,
    dense: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(all = 0.dp),
    today: LocalDate,
) {
    val colors = TaskBTheme.colors
    val description = stringResource(Res.string.holiday_description, holiday.name)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(intrinsicSize = IntrinsicSize.Min)
            .semantics { contentDescription = description }
            .padding(paddingValues = contentPadding)
            .padding(top = 4.dp, bottom = 4.dp, end = if (dense) 0.dp else 8.dp),
        horizontalArrangement = Arrangement.spacedBy(space = if (dense) 4.dp else 10.dp),
    ) {
        Box(
            modifier = Modifier
                .width(width = calendarHolidayMarkerWidth)
                .fillMaxHeight()
                .then(other = if (dense) Modifier else Modifier.padding(vertical = 3.dp))
                .background(color = Palette.Green.s800)
                .testTag(tag = "calendar-holiday-marker-${holiday.id}")
        )
        Text(
            text = holiday.name,
            modifier = Modifier.weight(weight = 1f).testTag(tag = "calendar-holiday-title-${holiday.id}"),
            color = if (dense && holiday.date < today) colors.completedText else colors.text,
            style = calendarTaskTitleStyle(dense = dense),
            maxLines = if (dense) 1 else 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
