package com.mkulikov.taskb.feature.item.screen.item_editor.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mkulikov.taskb.core.utils.time.DateLabels
import com.mkulikov.taskb.feature.item.api.model.ItemRecurrence
import com.mkulikov.taskb.feature.item.api.model.ItemRecurrence.Companion.MAX_INTERVAL
import com.mkulikov.taskb.feature.item.api.model.ItemRecurrence.Companion.MAX_OCCURRENCE_COUNT
import com.mkulikov.taskb.feature.item.api.model.RecurrenceFrequency
import com.mkulikov.taskb.feature.item.resources.*
import com.mkulikov.taskb.feature.item.screen.item_editor.DEFAULT_REPEAT_COUNT
import com.mkulikov.taskb.feature.item.screen.item_editor.ScheduleDraft
import com.mkulikov.taskb.ui.button.TaskBSelectionButton
import com.mkulikov.taskb.ui.component.TaskBTextField
import com.mkulikov.taskb.ui.icon.TaskBIcons
import com.mkulikov.taskb.ui.input.digitsOnlyInputTransformation
import com.mkulikov.taskb.ui.theme.TaskBTheme
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val RecurrenceFrequency.periodResource: PluralStringResource
    get() = when (this) {
        RecurrenceFrequency.Daily -> Res.plurals.repeat_period_day
        RecurrenceFrequency.Weekly -> Res.plurals.repeat_period_week
        RecurrenceFrequency.Monthly -> Res.plurals.repeat_period_month
        RecurrenceFrequency.Yearly -> Res.plurals.repeat_period_year
    }

private val RecurrenceFrequency.everyResource: PluralStringResource
    get() = when (this) {
        RecurrenceFrequency.Daily -> Res.plurals.repeat_every_day
        RecurrenceFrequency.Weekly -> Res.plurals.repeat_every_week
        RecurrenceFrequency.Monthly -> Res.plurals.repeat_every_month
        RecurrenceFrequency.Yearly -> Res.plurals.repeat_every_year
    }

private val RecurrenceFrequency.frequencyResource: StringResource
    get() = when (this) {
        RecurrenceFrequency.Daily -> Res.string.repeat_daily
        RecurrenceFrequency.Weekly -> Res.string.repeat_weekly
        RecurrenceFrequency.Monthly -> Res.string.repeat_monthly
        RecurrenceFrequency.Yearly -> Res.string.repeat_yearly
    }

@Composable
private fun ItemRecurrence.description(): String {
    val every = pluralStringResource(frequency.everyResource, interval, interval)
    val dates = TaskBTheme.dates
    return when (frequency) {
        RecurrenceFrequency.Daily -> every
        RecurrenceFrequency.Weekly -> {
            val days = weekdays.sortedBy(
                selector = DayOfWeek::ordinal,
            ).map { day -> dates.shortWeekdays.names[day.ordinal] }
            val names = if (days.size < 2) {
                days.joinToString()
            } else {
                stringResource(Res.string.repeat_days_and, days.dropLast(n = 1).joinToString(), days.last())
            }
            stringResource(Res.string.repeat_week_summary, every, names)
        }
        RecurrenceFrequency.Monthly -> stringResource(Res.string.repeat_month_summary, every, dayOfMonth)
        RecurrenceFrequency.Yearly -> stringResource(
            Res.string.repeat_year_summary,
            every,
            dates.months.names[month - 1],
            dayOfMonth,
        )
    }
}

@Composable
internal fun ItemRepeatPattern(
    state: ScheduleDraft,
    onChange: (ItemRecurrence?) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val date = state.dueDate ?: return
    val rule = state.editedRecurrence
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(resource = Res.string.repeat),
            modifier = Modifier.height(height = 18.dp),
            style = TaskBTheme.typography.label,
            color = TaskBTheme.colors.text,
        )
        Spacer(modifier = Modifier.height(height = 8.dp))
        ItemSelectionField(
            label = rule?.description() ?: stringResource(resource = Res.string.does_not_repeat),
            icon = TaskBIcons.Repeat,
            tint = TaskBTheme.colors.muted,
            placeholder = rule == null,
            description = stringResource(resource = Res.string.choose_repeat_pattern),
            enabled = enabled,
            onClick = { if (rule == null) onChange(ItemRecurrence.monthly(date = date)) },
            onClear = rule?.let { { onChange(null) } },
            clearDescription = stringResource(resource = Res.string.clear_repeat_pattern),
        )
        if (rule != null) {
            Spacer(modifier = Modifier.height(height = 12.dp))
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(space = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                ) {
                    RecurrenceFrequency.entries.forEach { frequency ->
                        TaskBSelectionButton(
                            label = stringResource(resource = frequency.frequencyResource),
                            selected = rule.frequency == frequency,
                            onClick = {
                                onChange(
                                    rule.copy(
                                        frequency = frequency,
                                        weekdays = rule.weekdays.ifEmpty { setOf(element = date.dayOfWeek) },
                                        dayOfMonth = if (rule.frequency == frequency) rule.dayOfMonth else date.day,
                                        month = if (rule.frequency == frequency) rule.month else date.month.ordinal + 1,
                                    )
                                )
                            },
                            modifier = Modifier.weight(weight = 1f),
                            enabled = enabled,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                ) {
                    Text(
                        text = stringResource(resource = Res.string.every),
                        modifier = Modifier.width(width = 46.dp),
                        style = TaskBTheme.typography.body,
                        color = TaskBTheme.colors.text,
                    )
                    RepeatNumber(
                        state = state.repeatInterval,
                        description = stringResource(resource = Res.string.repeat_interval),
                        maxLength = 4,
                        enabled = enabled,
                    )
                    Text(
                        text = pluralStringResource(resource = rule.frequency.periodResource, quantity = rule.interval),
                        style = TaskBTheme.typography.body,
                        color = TaskBTheme.colors.text,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ItemRepeatOn(
    state: ScheduleDraft,
    onChange: (ItemRecurrence?) -> Unit,
    enabled: Boolean,
    wide: Boolean,
    modifier: Modifier = Modifier,
    showHeading: Boolean = false,
) {
    val rule = state.editedRecurrence ?: return
    Column(modifier = modifier.fillMaxWidth()) {
        if (showHeading && (rule.frequency == RecurrenceFrequency.Monthly ||
                rule.frequency == RecurrenceFrequency.Yearly)
        ) {
            Text(
                text = stringResource(resource = Res.string.repeat_on),
                modifier = Modifier.height(height = 18.dp),
                style = TaskBTheme.typography.label,
                color = TaskBTheme.colors.text,
            )
            Spacer(modifier = Modifier.height(height = 8.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(space = 16.dp)) {
            when (rule.frequency) {
                RecurrenceFrequency.Weekly -> Column(verticalArrangement = Arrangement.spacedBy(space = 8.dp)) {
                    Text(
                        text = stringResource(resource = Res.string.repeat_on),
                        style = TaskBTheme.typography.label,
                        color = TaskBTheme.colors.text,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(space = if (wide) 8.dp else 4.dp),
                    ) {
                        DayOfWeek.entries.forEach { day ->
                            TaskBSelectionButton(
                                label = TaskBTheme.dates.shortWeekdays.names[day.ordinal],
                                selected = day in rule.weekdays,
                                onClick = {
                                    val next = if (day in rule.weekdays) {
                                        rule.weekdays - day
                                    } else {
                                        rule.weekdays + day
                                    }
                                    if (next.isNotEmpty()) onChange(rule.copy(weekdays = next))
                                },
                                modifier = Modifier.weight(weight = 1f),
                                enabled = enabled,
                            )
                        }
                    }
                }
                RecurrenceFrequency.Monthly,
                RecurrenceFrequency.Yearly -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                    ) {
                        Text(
                            text = stringResource(resource = Res.string.on),
                            modifier = Modifier.width(width = 46.dp),
                            style = TaskBTheme.typography.body,
                            color = TaskBTheme.colors.text,
                        )
                        if (rule.frequency == RecurrenceFrequency.Yearly)
                            RepeatMonth(
                                month = rule.month,
                                enabled = enabled,
                                onChoose = { month -> onChange(rule.copy(month = month)) },
                                modifier =
                                    if (wide) Modifier.width(width = 180.dp) else Modifier.weight(weight = 1f),
                            )
                        RepeatNumber(
                            state = state.repeatDay,
                            description = stringResource(resource = Res.string.repeat_day),
                            maxLength = 2,
                            enabled = enabled,
                        )
                        if (rule.frequency == RecurrenceFrequency.Monthly)
                            Text(
                                text = stringResource(resource = Res.string.of_the_month),
                                style = TaskBTheme.typography.body,
                                color = TaskBTheme.colors.text,
                            )
                    }
                    if (rule.dayOfMonth > 28)
                        Text(
                            text = stringResource(resource = Res.string.repeat_missing_date_hint),
                            style = TaskBTheme.typography.small,
                            color = TaskBTheme.colors.muted,
                        )
                }
                RecurrenceFrequency.Daily -> Unit
            }
            val dates = state.upcomingDates
            Text(
                text = if (dates.isEmpty()) {
                    stringResource(resource = Res.string.repeat_no_occurrences)
                } else {
                    stringResource(
                        Res.string.upcoming,
                        upcomingLabel(dates = dates, frequency = rule.frequency, labels = TaskBTheme.dates),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = TaskBTheme.colors.selected, shape = RoundedCornerShape(size = 8.dp))
                    .padding(all = 12.dp),
                style = TaskBTheme.typography.small,
                color = TaskBTheme.colors.secondary,
            )
        }
        state.recurrenceError?.let { message ->
            Text(
                text = when (message) {
                    Res.string.invalid_repeat_interval -> stringResource(message, MAX_INTERVAL)
                    Res.string.invalid_repeat_count -> stringResource(message, MAX_OCCURRENCE_COUNT)
                    else -> stringResource(resource = message)
                },
                style = TaskBTheme.typography.small,
                color = TaskBTheme.colors.danger,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
internal fun ItemRepeatEnd(
    state: ScheduleDraft,
    onChange: (ItemRecurrence?) -> Unit,
    onChooseEndDate: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val rule = state.editedRecurrence ?: return
    val date = state.dueDate ?: return
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(resource = Res.string.repeat_ends),
            modifier = Modifier.height(height = 18.dp),
            style = TaskBTheme.typography.label,
            color = TaskBTheme.colors.text,
        )
        Spacer(modifier = Modifier.height(height = 8.dp))
        val end = when {
            rule.endDate != null -> Res.string.repeat_end_on_date
            rule.occurrenceCount != null -> Res.string.repeat_end_after
            else -> Res.string.repeat_end_never
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(space = 8.dp)) {
            listOf(
                Res.string.repeat_end_never,
                Res.string.repeat_end_on_date,
                Res.string.repeat_end_after,
            ).forEach { label ->
                TaskBSelectionButton(
                    label = stringResource(resource = label),
                    selected = end == label,
                    onClick = {
                        onChange(
                            rule.copy(
                                endDate = if (label == Res.string.repeat_end_on_date) rule.endDate ?: date else null,
                                occurrenceCount = if (label == Res.string.repeat_end_after) {
                                    rule.occurrenceCount ?: DEFAULT_REPEAT_COUNT
                                } else {
                                    null
                                },
                            )
                        )
                    },
                    modifier = Modifier.weight(weight = 1f),
                    enabled = enabled,
                )
            }
        }
        val endDate = rule.endDate
        if (endDate != null) {
            Spacer(modifier = Modifier.height(height = 8.dp))
            ItemSelectionField(
                label = TaskBTheme.dates.dateWithYear.format(value = endDate),
                icon = TaskBIcons.Calendar,
                tint = TaskBTheme.colors.muted,
                placeholder = false,
                description = stringResource(resource = Res.string.choose_repeat_end_date),
                enabled = enabled,
                onClick = onChooseEndDate,
                onClear = null,
                clearDescription = "",
            )
        } else if (rule.occurrenceCount != null) {
            Spacer(modifier = Modifier.height(height = 8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
            ) {
                RepeatNumber(
                    state = state.repeatCount,
                    description = stringResource(resource = Res.string.repeat_occurrence_count),
                    maxLength = 7,
                    enabled = enabled,
                )
                Text(
                    text = stringResource(resource = Res.string.occurrences),
                    style = TaskBTheme.typography.body,
                    color = TaskBTheme.colors.text,
                )
            }
            Text(
                text = stringResource(resource = Res.string.repeat_includes_first),
                style = TaskBTheme.typography.small,
                color = TaskBTheme.colors.muted,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun RepeatNumber(state: TextFieldState, description: String, maxLength: Int, enabled: Boolean) {
    val transformation = remember(key1 = maxLength) { digitsOnlyInputTransformation(maxLength = maxLength) }
    TaskBTextField(
        state = state,
        description = description,
        modifier = Modifier.width(width = 72.dp),
        enabled = enabled,
        showClear = false,
        keyboardType = KeyboardType.Number,
        inputTransformation = transformation,
    )
}

@Composable
private fun RepeatMonth(month: Int, enabled: Boolean, onChoose: (Int) -> Unit, modifier: Modifier) {
    var open by remember { mutableStateOf(value = false) }
    Box(modifier = modifier) {
        val shape = RoundedCornerShape(size = 8.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height = 44.dp)
                .clip(shape = shape)
                .border(width = 1.dp, color = TaskBTheme.colors.border, shape = shape)
                .clickable(enabled = enabled, role = Role.Button) { open = true }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = TaskBTheme.dates.months.names[month - 1],
                modifier = Modifier.weight(weight = 1f),
                style = TaskBTheme.typography.body,
                color = TaskBTheme.colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = TaskBIcons.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(size = 18.dp),
                tint = TaskBTheme.colors.muted,
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            TaskBTheme.dates.months.names.forEachIndexed { index, name ->
                DropdownMenuItem(
                    onClick = {
                        open = false
                        onChoose(index + 1)
                    }
                ) {
                    Text(text = name)
                }
            }
        }
    }
}

private fun upcomingLabel(dates: List<LocalDate>, frequency: RecurrenceFrequency, labels: DateLabels): String {
    if (frequency == RecurrenceFrequency.Yearly || dates.map(transform = LocalDate::year).distinct().size > 1)
        return dates.joinToString(separator = " · ", transform = labels.dateWithYear::format)
    return dates
        .mapIndexed { index, date ->
            if (index > 0 && dates[index - 1].month == date.month) {
                date.day.toString()
            } else {
                labels.shortDate.format(value = date)
            }
        }
        .joinToString(separator = ", ")
}
