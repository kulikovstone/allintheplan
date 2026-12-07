package com.allintheplan.feature.calendar.screen.calendar.desktop

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.allintheplan.feature.calendar.resources.*
import com.allintheplan.feature.calendar.screen.calendar.CalendarItem
import com.allintheplan.feature.group.api.model.Group
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.theme.AppTheme
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

internal val calendarTaskPadding = 2.dp
internal val calendarTaskCheckboxSize = 20.dp
internal val calendarTaskTitleGap = 6.dp
internal val calendarTaskTitleInset = calendarTaskPadding + calendarTaskCheckboxSize + calendarTaskTitleGap

internal fun calendarSidebarTaskTitleGap(task: CalendarItem) = if (task.isRecurring) 4.dp else 6.dp

@Composable
internal fun calendarTaskTitleStyle(dense: Boolean): TextStyle {
    return (if (dense) {
        AppTheme.typography.button.copy(lineHeight = 17.sp)
    } else {
        AppTheme.typography.body.copy(lineHeight = 18.sp)
    })
        .copy(
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            )
        )
}

@Composable
internal fun CalendarTaskTitle(text: String, isCompleted: Boolean, style: TextStyle, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    Text(
        text = text,
        modifier = modifier,
        // Desktop paints the strikethrough with the foreground color from the text style.
        style = style.copy(
            color = if (isCompleted) colors.completedText else colors.text,
            textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
        ),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun CalendarTaskHeader(
    taskName: String,
    enabled: Boolean,
    onQuickDelete: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(weight = 1f), verticalArrangement = Arrangement.spacedBy(space = 2.dp)) {
            content()
        }
        if (onQuickDelete != null) {
            CalendarQuickDeleteButton(taskName = taskName, enabled = enabled, onClick = onQuickDelete)
        }
    }
}

@Composable
internal fun CalendarTaskRow(
    task: CalendarItem,
    group: Group?,
    onOpenTask: (Int) -> Unit,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    dense: Boolean = false,
    inTaskList: Boolean = false,
    enabled: Boolean = true,
    dragging: Boolean = false,
    date: LocalDate? = task.dueDate,
    now: Instant = Clock.System.now(),
    today: LocalDate = now.toLocalDateTime(timeZone = TimeZone.currentSystemDefault()).date,
    contentPadding: PaddingValues = PaddingValues(all = 0.dp),
    onQuickDelete: (() -> Unit)? = null,
    onFilterByGroup: ((Int) -> Unit)? = null,
    onFilterByDate: ((LocalDate) -> Unit)? = null,
) {
    if (task is CalendarItem.HolidayItem) {
        CalendarHolidayRow(
            holiday = task.holiday,
            modifier = modifier,
            dense = dense,
            contentPadding = contentPadding,
            today = today,
        )
        return
    }
    if (task is CalendarItem.EventItem) {
        CalendarEventRow(
            event = task.event,
            group = group,
            onOpenEvent = onOpenTask,
            onFilterByGroup = onFilterByGroup,
            onFilterByDate = onFilterByDate,
            modifier = modifier,
            dense = dense,
            enabled = enabled,
            dragging = dragging,
            date = date,
            now = now,
            contentPadding = contentPadding,
        )
        return
    }
    val completionDescription = stringResource(
        if (task.isCompleted) Res.string.mark_incomplete else Res.string.complete_task,
        task.name,
    )
    val colors = AppTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    )
    val titleStyle = calendarTaskTitleStyle(dense = dense)
    val overdue = !task.isCompleted && task.dueDate?.let { date -> date < today } == true
    val dueDate = if (inTaskList && !task.isCompleted) task.dueDate else null
    val openTask = Modifier.clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        role = Role.Button,
    ) { onOpenTask(task.id) }
    val openTitle = Modifier.fillMaxWidth().then(other = if (inTaskList) Modifier else openTask)
    Column(
        modifier = modifier
            .graphicsLayer { alpha = if (dragging) 0.25f else 1f }
            .then(other = if (inTaskList) openTask else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape = if (dense) RoundedCornerShape(size = 8.dp) else RectangleShape)
                .then(
                    other = if (overdue && !inTaskList) {
                        Modifier.background(color = colors.overdueTaskBackground)
                    } else {
                        Modifier
                    }
                )
                .hoverable(interactionSource = interactionSource, enabled = enabled)
                .indication(interactionSource = interactionSource, indication = LocalIndication.current)
                .padding(paddingValues = contentPadding)
                .then(
                    other = if (dense) {
                        Modifier.padding(all = calendarTaskPadding)
                    } else {
                        Modifier.padding(vertical = 4.dp)
                    }
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                space = when {
                    dense -> calendarTaskTitleGap
                    else -> calendarSidebarTaskTitleGap(task = task)
                }
            ),
        ) {
            Box(
                modifier =
                    (if (dense) {
                        Modifier.size(size = calendarTaskCheckboxSize)
                    } else {
                        Modifier.width(width = 24.dp)
                    })
                        .toggleable(
                            value = task.isCompleted,
                            interactionSource = interactionSource,
                            indication = null,
                            enabled = enabled,
                            role = Role.Checkbox,
                            onValueChange = { onToggle(task.id) },
                        )
                        .semantics { contentDescription = completionDescription }
                        .then(other = if (dense) Modifier else Modifier.padding(vertical = 6.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (task.isCompleted) AppIcons.Checked else AppIcons.Unchecked,
                    contentDescription = null,
                    tint = if (dense && group != null) {
                        group.color.color
                    } else if (task.isCompleted) {
                        colors.accent
                    } else {
                        colors.muted
                    },
                    // Crop the icon's empty 3 dp margins without scaling its 18 dp glyph.
                    modifier = when {
                        dense -> Modifier.size(size = calendarTaskCheckboxSize)
                        else -> Modifier
                            .size(width = 24.dp, height = 18.dp)
                            .clipToBounds()
                            .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                            .requiredSize(size = 24.dp)
                            .offset(x = (-3).dp, y = (-3).dp)
                    },
                )
            }
            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(
                    space = when {
                        dense -> 4.dp
                        else -> 2.dp
                    },
                ),
            ) {
                CalendarTaskHeader(taskName = task.name, enabled = enabled, onQuickDelete = onQuickDelete) {
                    CalendarTaskTitle(
                        text = task.name,
                        isCompleted = task.isCompleted,
                        style = titleStyle,
                        modifier = openTitle,
                    )
                    if (!dense && task.description.isNotBlank()) {
                        Text(
                            text = task.description,
                            modifier = openTitle,
                            color = colors.muted,
                            style = AppTheme.typography.small.copy(lineHeightStyle = lineHeightStyle),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (!dense && (group != null || dueDate != null)) {
                    val style = AppTheme.typography.small.copy(lineHeightStyle = lineHeightStyle)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                    ) {
                        Box(modifier = Modifier.weight(weight = 1f)) {
                            if (group != null) {
                                CalendarGroupLabel(
                                    group = group,
                                    enabled = enabled,
                                    onFilterByGroup = onFilterByGroup,
                                    style = style,
                                )
                            }
                        }
                        if (dueDate != null) {
                            Text(
                                text = if (dueDate.year == today.year) {
                                    AppTheme.dates.dateWithWeekday.format(value = dueDate)
                                } else {
                                    AppTheme.dates.dateWithYear.format(value = dueDate)
                                },
                                modifier = Modifier.quickFilterClick(
                                    enabled = enabled && onFilterByDate != null,
                                    onClickLabel = stringResource(resource = Res.string.filter_by_date),
                                ) { onFilterByDate?.invoke(dueDate) },
                                color = if (overdue) colors.danger else colors.muted,
                                style = style,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
