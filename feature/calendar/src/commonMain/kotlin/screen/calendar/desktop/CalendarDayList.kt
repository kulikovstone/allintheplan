package com.allintheplan.feature.calendar.screen.calendar.desktop

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.allintheplan.feature.calendar.resources.*
import com.allintheplan.feature.calendar.screen.calendar.CalendarIntent
import com.allintheplan.feature.calendar.screen.calendar.CalendarItem
import com.allintheplan.feature.calendar.screen.calendar.CalendarState
import com.allintheplan.ui.component.AppEditorButton
import com.allintheplan.ui.component.AppVerticalScrollbar
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.theme.AppTheme
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val calendarSidebarContentPadding = PaddingValues(horizontal = 24.dp)
private val calendarSidebarTaskPadding = PaddingValues(start = 24.dp, end = 12.dp)

internal fun calendarSidebarItemPadding(item: CalendarItem): PaddingValues = when (item) {
    is CalendarItem.TaskItem -> calendarSidebarTaskPadding
    else -> calendarSidebarContentPadding
}

@Composable
internal fun calendarItemCount(taskCount: Int, eventCount: Int, holidayCount: Int = 0): String = buildList {
    if (taskCount > 0 || eventCount == 0 && holidayCount == 0)
        add(element = pluralStringResource(Res.plurals.task_count, taskCount, taskCount))
    if (eventCount > 0) add(element = pluralStringResource(Res.plurals.event_count, eventCount, eventCount))
    if (holidayCount > 0) add(element = pluralStringResource(Res.plurals.holiday_count, holidayCount, holidayCount))
}.joinToString(separator = " · ")

@Composable
internal fun CalendarDayContext(state: CalendarState, modifier: Modifier = Modifier) {
    val tasks = state.sidebarItems
    val date = state.selectedDate
    val taskCount = tasks.count { item -> item is CalendarItem.TaskItem }
    val eventCount = tasks.count(predicate = CalendarItem::isEvent)
    val holidayCount = tasks.count(predicate = CalendarItem::isHoliday)
    val count = calendarItemCount(taskCount = taskCount, eventCount = eventCount, holidayCount = holidayCount)
    val context = if (date == null) {
        count
    } else {
        stringResource(
            if (date == state.today) Res.string.today_context else Res.string.day_context,
            AppTheme.dates.weekday.format(value = date),
            count,
        )
    }
    Text(
        text = context,
        modifier = modifier,
        style = AppTheme.typography.small.copy(
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
        ),
        color = AppTheme.colors.muted,
    )
}

@Composable
internal fun CalendarDayList(
    state: CalendarState,
    onIntent: (CalendarIntent) -> Unit,
    onOpenTask: (CalendarItem) -> Unit,
    onFilterByGroup: (Int) -> Unit,
    modifier: Modifier = Modifier,
    drag: CalendarDragState,
) {
    val tasks = state.sidebarItems
    val date = state.selectedDate
    val recurring = state.sidebarRecurringItems
    val events = state.sidebarEventItems
    val mainTasks = state.sidebarMainTaskItems
    val completed = state.sidebarCompletedItems
    val isDayCompleted = state.isSelectedDayCompleted
    val entry: @Composable (CalendarItem) -> Unit = { item ->
        CalendarDayEntry(
            item = item,
            state = state,
            drag = drag,
            onIntent = onIntent,
            onOpenTask = onOpenTask,
            onFilterByGroup = onFilterByGroup,
        )
    }
    val sectionGap = 16.dp
    var recurringExpanded by remember(key1 = date) { mutableStateOf(value = true) }
    var eventsExpanded by remember(key1 = date) { mutableStateOf(value = true) }
    var tasksExpanded by remember(key1 = date) { mutableStateOf(value = true) }
    var completedExpanded by remember(key1 = date) { mutableStateOf(value = true) }
    val colors = AppTheme.colors
    Column(modifier = modifier) {
        if (tasks.isEmpty())
            Text(
                text = stringResource(resource = Res.string.day_empty),
                modifier = Modifier.padding(paddingValues = calendarSidebarContentPadding),
                color = colors.muted,
                style = AppTheme.typography.body,
            )
        val scroll = rememberLazyListState()
        LaunchedEffect(key1 = date) { scroll.scrollToItem(index = 0) }
        LaunchedEffect(key1 = isDayCompleted) {
            if (isDayCompleted) scroll.scrollToItem(index = 0)
        }
        Row(modifier = Modifier.weight(weight = 1f).fillMaxWidth()) {
            LazyColumn(
                state = scroll,
                modifier = Modifier.weight(weight = 1f).fillMaxHeight().testTag(tag = "calendar-sidebar-list"),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                if (isDayCompleted)
                    item(key = "day-completed") {
                        CalendarDayCompleted(
                            modifier = Modifier
                                .padding(paddingValues = calendarSidebarContentPadding)
                                .padding(bottom = 24.dp)
                        )
                    }
                if (recurring.isNotEmpty())
                    item(key = "recurring-heading") {
                        CalendarSidebarSectionHeader(
                            title = stringResource(Res.string.recurring_count, recurring.size),
                            expanded = recurringExpanded,
                            onToggle = { recurringExpanded = !recurringExpanded },
                            modifier = Modifier
                                .padding(paddingValues = calendarSidebarContentPadding)
                                .testTag(tag = "calendar-sidebar-recurring-heading"),
                        )
                        if (recurringExpanded) Spacer(modifier = Modifier.height(height = 8.dp))
                    }
                if (recurringExpanded) {
                    calendarDayEntries(entries = recurring, entry = entry)
                    val overdueTaskIds = state.overdueRecurringTaskIds
                    if (date != null && overdueTaskIds.isNotEmpty()) {
                        item(key = "delete-all-overdue") {
                            AppEditorButton(
                                label = stringResource(resource = Res.string.delete_all),
                                icon = AppIcons.Delete,
                                onClick = { onIntent(CalendarIntent.PrepareDeleteAllOverdue(date = date)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentWidth(align = Alignment.End),
                                enabled = state.canDeleteOverdueOccurrences(taskIds = overdueTaskIds),
                                destructive = true,
                            )
                        }
                    }
                }
                if (events.isNotEmpty())
                    item(key = "events-heading") {
                        if (recurring.isNotEmpty()) Spacer(modifier = Modifier.height(height = sectionGap))
                        CalendarSidebarSectionHeader(
                            title = stringResource(Res.string.events_count, events.size),
                            expanded = eventsExpanded,
                            onToggle = { eventsExpanded = !eventsExpanded },
                            modifier = Modifier
                                .padding(paddingValues = calendarSidebarContentPadding)
                                .testTag(tag = "calendar-sidebar-events-heading"),
                        )
                        if (eventsExpanded) Spacer(modifier = Modifier.height(height = 4.dp))
                    }
                if (eventsExpanded)
                    calendarDayEntries(entries = events, entry = entry, eventSpacing = true)
                if (mainTasks.isNotEmpty())
                    item(key = "tasks-heading") {
                        if (events.isNotEmpty()) {
                            val gap = if (eventsExpanded) sectionGap - 4.dp else sectionGap
                            Spacer(modifier = Modifier.height(height = gap))
                        } else if (recurring.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(height = sectionGap))
                        }
                        CalendarSidebarSectionHeader(
                            title = stringResource(Res.string.tasks_count, mainTasks.size),
                            expanded = tasksExpanded,
                            onToggle = { tasksExpanded = !tasksExpanded },
                            modifier = Modifier
                                .padding(paddingValues = calendarSidebarContentPadding)
                                .testTag(tag = "calendar-sidebar-tasks-heading"),
                        )
                        if (tasksExpanded) Spacer(modifier = Modifier.height(height = 8.dp))
                    }
                if (tasksExpanded)
                    calendarDayEntries(entries = mainTasks, entry = entry)
                if (completed.isNotEmpty())
                    item(key = "completed-heading") {
                        if (mainTasks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(height = sectionGap))
                        } else if (events.isNotEmpty()) {
                            val gap = if (eventsExpanded) sectionGap - 4.dp else sectionGap
                            Spacer(modifier = Modifier.height(height = gap))
                        } else if (recurring.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(height = sectionGap))
                        }
                        CalendarSidebarSectionHeader(
                            title = stringResource(Res.string.completed_count, completed.size),
                            expanded = completedExpanded,
                            onToggle = { completedExpanded = !completedExpanded },
                            modifier = Modifier
                                .padding(paddingValues = calendarSidebarContentPadding)
                                .testTag(tag = "calendar-sidebar-completed-heading"),
                        )
                        if (completedExpanded) Spacer(modifier = Modifier.height(height = 8.dp))
                    }
                if (completedExpanded)
                    calendarDayEntries(entries = completed, entry = entry)
            }
            if (scroll.canScrollForward || scroll.canScrollBackward)
                AppVerticalScrollbar(state = scroll, modifier = Modifier.fillMaxHeight())
        }
    }
}

private fun LazyListScope.calendarDayEntries(
    entries: List<CalendarItem>,
    entry: @Composable (CalendarItem) -> Unit,
    eventSpacing: Boolean = false,
) {
    items(items = entries, key = CalendarItem::key) { item ->
        entry(item)
        if (eventSpacing) {
            Spacer(modifier = Modifier.height(height = 4.dp))
        }
    }
}

@Composable
internal fun CalendarDayEntry(
    item: CalendarItem,
    state: CalendarState,
    drag: CalendarDragState,
    onIntent: (CalendarIntent) -> Unit,
    onOpenTask: (CalendarItem) -> Unit,
    onFilterByGroup: (Int) -> Unit,
) {
    val date = state.selectedDate ?: item.dueDate
    val quickDelete = (item as? CalendarItem.TaskItem)?.task?.quickDeleteIntent()
    val enabled = !item.isHoliday &&
        (item.isEvent || item.id !in state.pendingTaskUpdates) &&
        state.pendingMove == null
    val tag = if (item is CalendarItem.TaskItem) "calendar-task-${item.key}" else "calendar-${item.key}"
    CalendarTaskRow(
        task = item,
        group = state.groups.find { group -> group.id == item.groupId },
        onOpenTask = { onOpenTask(item) },
        onFilterByGroup = onFilterByGroup,
        onFilterByDate = { selected -> onIntent(CalendarIntent.FilterByDate(date = selected)) },
        onToggle = { taskId ->
            onIntent(CalendarIntent.ToggleCompleted(id = taskId, occurrenceId = item.occurrenceId))
        },
        modifier = Modifier
            .testTag(tag = tag)
            .calendarTaskDrag(task = item, dragState = drag, enabled = enabled, sourceDate = date) { _, target ->
                onIntent(item.moveTo(date = target))
            },
        enabled = enabled,
        dragging = drag.item?.key == item.key,
        date = date,
        now = state.now,
        today = state.today,
        contentPadding = calendarSidebarItemPadding(item = item),
        onQuickDelete = quickDelete?.let { intent -> { onIntent(intent) } },
    )
}

@Composable
private fun CalendarSidebarSectionHeader(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sectionState = stringResource(resource = if (expanded) Res.string.expanded else Res.string.collapsed)
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .height(height = 18.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = stringResource(resource = if (expanded) Res.string.collapse else Res.string.expand),
                onClick = onToggle,
            )
            .semantics {
                heading()
                stateDescription = sectionState
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = 4.dp),
    ) {
        Icon(
            imageVector = AppIcons.ChevronRight,
            contentDescription = null,
            tint = AppTheme.colors.muted,
            modifier = Modifier.size(size = 16.dp).rotate(degrees = if (expanded) 90f else 0f),
        )
        Text(
            text = title,
            color = AppTheme.colors.muted,
            style = AppTheme.typography.label.copy(
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.None,
                )
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
