package com.allintheplan.feature.calendar.screen.calendar.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.allintheplan.feature.calendar.resources.*
import com.allintheplan.feature.calendar.screen.calendar.CalendarDeleteConfirmation
import com.allintheplan.feature.calendar.screen.calendar.CalendarIntent
import com.allintheplan.feature.calendar.screen.calendar.CalendarItem
import com.allintheplan.feature.calendar.screen.calendar.CalendarState
import com.allintheplan.feature.calendar.screen.calendar.countTasksByGroup
import com.allintheplan.feature.calendar.screen.calendar.directoryTasks
import com.allintheplan.feature.calendar.screen.calendar.noGroupFilterId
import com.allintheplan.feature.item.api.ItemEditorRoute
import com.allintheplan.feature.item.api.model.TaskFilter
import com.allintheplan.ui.component.AppLoadError
import com.allintheplan.ui.dialog.AppConfirmationDialog
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.theme.AppTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource

private const val CALENDAR_SIDEBAR_WIDTH_DP = 340

@Composable
internal fun CalendarDesktopScreen(
    state: CalendarState,
    onIntent: (CalendarIntent) -> Unit,
    onOpenGroups: () -> Unit,
    onOpenSettings: () -> Unit,
    onCreateItem: (ItemEditorRoute) -> Unit,
    onOpenItem: (CalendarItem) -> Unit,
) {
    val query = rememberTextFieldState()
    var filter by rememberSaveable { mutableStateOf<TaskFilter?>(value = null) }
    var groupId by rememberSaveable { mutableStateOf<Int?>(value = null) }
    var showFilters by rememberSaveable { mutableStateOf(value = false) }
    val group = state.groups.find { group -> group.id == groupId }
    val activeGroupId = if (groupId == noGroupFilterId) groupId else group?.id
    val calendarAction: (CalendarIntent) -> Unit = { intent ->
        when (intent) {
            is CalendarIntent.SelectDay -> {
                filter = null
                groupId = null
            }
            CalendarIntent.Today, is CalendarIntent.FilterByDate -> filter = null
            else -> Unit
        }
        onIntent(intent)
    }
    val createItem = {
        val date = state.selectedDate ?: when (filter) {
            TaskFilter.Today -> state.today
            TaskFilter.Tomorrow -> state.today.plus(value = 1, unit = DateTimeUnit.DAY)
            else -> null
        }
        onCreateItem(
            ItemEditorRoute(
                initialDate = date,
                initialGroupId = group?.id,
                useLastSelectedGroup = activeGroupId == null,
                initialName = query.text.toString(),
            )
        )
    }
    CalendarLoadingLayout(
        isLoading = state.isContentLoading,
        hasMonthGrid = state.loadError == null,
    ) { onMonthPrepared ->
        CalendarWorkspace(state = state, onIntent = onIntent, onCreateItem = createItem) { drag ->
            CalendarLayout(
                topBar = { besideSidebar ->
                    CalendarTopBar(
                        state = state,
                        onIntent = calendarAction,
                        onOpenGroups = onOpenGroups,
                        onOpenSettings = onOpenSettings,
                        besideSidebar = besideSidebar,
                    )
                },
                sidebar = {
                    CalendarSidebar(
                        state = state,
                        query = query,
                        filter = filter,
                        groupId = activeGroupId,
                        group = group,
                        drag = drag,
                        onIntent = calendarAction,
                        onFilterByGroup = { id -> groupId = id },
                        onOpenItem = onOpenItem,
                        onOpenFilters = { showFilters = true },
                        onClearFilter = { filter = null },
                        onClearGroup = { groupId = null },
                        onCreateItem = createItem,
                        modifier = Modifier
                            .width(width = CALENDAR_SIDEBAR_WIDTH_DP.dp)
                            .fillMaxHeight(),
                    )
                },
            ) {
                if (state.loadError != null) {
                    AppLoadError(
                        message = stringResource(resource = state.loadError),
                        onRetry = { onIntent(CalendarIntent.RetryLoad) },
                    )
                } else {
                    CalendarMonthGrid(
                        state = state,
                        drag = drag,
                        onIntent = calendarAction,
                        onOpenTask = onOpenItem,
                        onPrepared = onMonthPrepared,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        if (showFilters) {
            CalendarFiltersDialog(
                groups = state.groups,
                groupCounts = state.directoryTasks().countTasksByGroup(),
                filter = filter,
                groupId = activeGroupId,
                onDismiss = { showFilters = false },
                onApply = { selectedFilter, selectedGroup ->
                    filter = selectedFilter
                    groupId = selectedGroup
                    if (selectedFilter != null) onIntent(CalendarIntent.ShowUnscheduled)
                    showFilters = false
                },
            )
        }
        state.deleteConfirmation?.let { confirmation ->
            CalendarDeleteDialog(
                confirmation = confirmation,
                onConfirm = { onIntent(CalendarIntent.ConfirmDelete) },
                onDismiss = { onIntent(CalendarIntent.DismissDelete) },
            )
        }
    }
}

@Composable
private fun CalendarDeleteDialog(
    confirmation: CalendarDeleteConfirmation,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dates = AppTheme.dates.dateWithYear
    when (confirmation) {
        is CalendarDeleteConfirmation.Single -> {
            val task = confirmation.task
            val date = task.dueDate ?: return
            AppConfirmationDialog(
                title = stringResource(resource = Res.string.delete_task_occurrence),
                message = stringResource(Res.string.delete_occurrence_message, task.name, dates.format(value = date)),
                confirmText = stringResource(resource = Res.string.delete),
                onConfirm = onConfirm,
                onDismiss = onDismiss,
            )
        }
        is CalendarDeleteConfirmation.AllOverdue -> AppConfirmationDialog(
            title = stringResource(resource = Res.string.delete_all_title),
            message = stringResource(Res.string.delete_all_message, dates.format(value = confirmation.date)),
            confirmText = stringResource(resource = Res.string.delete_all),
            onConfirm = onConfirm,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun CalendarLayout(
    topBar: @Composable (besideSidebar: Boolean) -> Unit,
    sidebar: @Composable () -> Unit,
    month: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().testTag(tag = "calendar-screen")) {
        val wide = maxWidth >= 840.dp
        Column(modifier = Modifier.fillMaxSize()) {
            if (!wide) topBar(false)
            Row(modifier = Modifier.fillMaxSize()) {
                sidebar()
                Column(modifier = Modifier.weight(weight = 1f).fillMaxHeight()) {
                    if (wide) topBar(true)
                    month()
                }
            }
        }
    }
}

@Composable
private fun CalendarTopBar(
    state: CalendarState,
    onIntent: (CalendarIntent) -> Unit,
    onOpenGroups: () -> Unit,
    onOpenSettings: () -> Unit,
    besideSidebar: Boolean,
) {
    val colors = AppTheme.colors
    Box(modifier = Modifier.fillMaxWidth().height(height = 70.dp)) {
        if (besideSidebar) {
            Spacer(modifier = Modifier.fillMaxHeight().width(width = 1.dp).background(color = colors.border))
        }
        val startPadding = if (besideSidebar) 32.dp else 16.dp
        Row(
            modifier = Modifier.fillMaxSize().padding(start = startPadding, end = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(weight = 1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(space = 24.dp),
            ) {
                Text(
                    text = AppTheme.dates.monthWithYear.format(value = state.month),
                    modifier = Modifier.weight(weight = 1f, fill = false).padding(bottom = 4.dp),
                    style = AppTheme.typography.display,
                    color = colors.heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                CalendarDateNavigation(onIntent = onIntent)
            }
            IconButton(onClick = onOpenGroups, modifier = Modifier.size(size = 48.dp)) {
                Icon(
                    imageVector = AppIcons.Folder,
                    contentDescription = stringResource(resource = Res.string.groups),
                    tint = colors.accent,
                )
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(size = 48.dp)) {
                Icon(
                    imageVector = AppIcons.Settings,
                    contentDescription = stringResource(resource = Res.string.settings),
                    tint = colors.accent,
                )
            }
        }
    }
}

@Preview(name = "Calendar – selected day", widthDp = 1900, heightDp = 1180)
@Composable
private fun CalendarDesktopScreenPreview() {
    AppTheme(darkTheme = false) {
        val state = timedCalendarPreviewState()
        CalendarDesktopScreen(
            state = state.copy(taskList = state.tasks),
            onIntent = {},
            onOpenGroups = {},
            onOpenSettings = {},
            onCreateItem = {},
            onOpenItem = {},
        )
    }
}
