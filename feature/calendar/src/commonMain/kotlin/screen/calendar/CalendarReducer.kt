package com.allintheplan.feature.calendar.screen.calendar

import com.allintheplan.feature.calendar.resources.*
import com.allintheplan.feature.group.api.model.Group
import com.allintheplan.feature.holiday.api.model.HolidayCalendar
import com.allintheplan.feature.item.api.model.Event
import com.allintheplan.feature.item.api.model.ItemChangeScope
import com.allintheplan.feature.item.api.model.ItemOccurrenceId
import com.allintheplan.feature.item.api.model.ItemType
import com.allintheplan.feature.item.api.model.Task
import com.allintheplan.feature.weather.api.model.WeatherForecast
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth
import org.jetbrains.compose.resources.StringResource

internal sealed interface CalendarMessage {
    data class TaskListLoaded(val tasks: List<Task>) : CalendarMessage

    data object TaskListLoading : CalendarMessage

    data object TaskListLoadFailed : CalendarMessage

    data class Holidays(
        val month: YearMonth,
        val selectedMonth: YearMonth?,
        val value: HolidayCalendar,
    ) : CalendarMessage

    data class Weather(val value: WeatherForecast) : CalendarMessage

    data class MoveChoice(val value: CalendarMove?) : CalendarMessage

    data object Loading : CalendarMessage

    data object LoadFailed : CalendarMessage

    data object DismissError : CalendarMessage

    data class Loaded(
        val tasks: List<Task>,
        val groups: List<Group>,
        val now: Instant,
        val events: List<Event> = emptyList(),
    ) : CalendarMessage

    data class Month(val value: YearMonth) : CalendarMessage

    data class SelectedDate(val value: LocalDate?, val showMonth: Boolean = false) : CalendarMessage

    data class Today(val value: LocalDate, val now: Instant) : CalendarMessage

    data class Moving(val id: Int, val undoing: Boolean = false) : CalendarMessage

    data class Moved(val move: CalendarMove, val undoing: Boolean, val error: StringResource? = null) : CalendarMessage

    data class ExpireUndo(val token: Long) : CalendarMessage

    data class UpdatingTask(val id: Int) : CalendarMessage

    data class Completed(val id: Int, val failed: Boolean) : CalendarMessage

    data class DeleteConfirmation(val value: CalendarDeleteConfirmation?) : CalendarMessage

    data class DeletingOverdue(val taskIds: Set<Int>) : CalendarMessage

    data class OverdueDeleted(val taskIds: Set<Int>, val failed: Boolean) : CalendarMessage

    data class QuickDeleteFinished(
        val id: Int,
        val occurrenceId: ItemOccurrenceId,
        val failed: Boolean,
    ) : CalendarMessage
}

internal fun reduceCalendar(state: CalendarState, message: CalendarMessage): CalendarState {
    return when (message) {
        is CalendarMessage.TaskListLoaded -> state.copy(taskList = message.tasks, taskListLoadError = null)
        CalendarMessage.TaskListLoading -> state.copy(taskList = null, taskListLoadError = null)
        CalendarMessage.TaskListLoadFailed -> state.copy(
            taskListLoadError = Res.string.tasks_load_error,
        )
        is CalendarMessage.Holidays -> if (
            message.month != state.month ||
                message.selectedMonth != state.selectedDate?.yearMonth?.takeUnless { month -> month == state.month }
        ) {
            state
        } else {
            state.copy(holidayCalendar = message.value)
        }
        is CalendarMessage.Weather -> state.copy(weather = message.value)
        is CalendarMessage.MoveChoice -> state.copy(moveChoice = message.value)
        CalendarMessage.Loading -> state.copy(isLoading = true, loadError = null)
        CalendarMessage.LoadFailed -> state.copy(
            isLoading = false,
            loadError = Res.string.calendar_load_error,
        )
        CalendarMessage.DismissError -> state.copy(error = null)
        is CalendarMessage.Loaded -> state.copy(
            tasks = message.tasks,
            events = message.events,
            groups = message.groups,
            now = message.now,
            isLoading = false,
            loadError = null,
        )
        is CalendarMessage.Month -> state.copy(month = message.value)
        is CalendarMessage.SelectedDate -> state.copy(
            selectedDate = message.value,
            month = if (message.showMonth && message.value != null) message.value.yearMonth else state.month,
        )
        is CalendarMessage.Today -> state.copy(today = message.value, now = message.now)
        is CalendarMessage.Moving -> state.copy(
            pendingMove = message.id,
            undo = if (message.undoing) null else state.undo,
        )
        is CalendarMessage.Moved -> state.copy(
            pendingMove = null,
            error = message.error,
            undo = if (message.undoing || message.move.scope == ItemChangeScope.ThisAndFollowing) {
                null
            } else if (message.error == null) {
                message.move
            } else {
                state.undo
            },
            tasks = if (
                message.move.type != ItemType.Task ||
                    message.error != null ||
                    message.move.scope == ItemChangeScope.ThisAndFollowing
            ) {
                state.tasks
            } else {
                state.tasks.map { task ->
                    if (task.id == message.move.itemId && task.occurrenceId == message.move.occurrenceId) {
                        task.copy(
                            dueDate = if (message.undoing) message.move.previousDate else message.move.date
                        )
                    } else {
                        task
                    }
                }
            },
            events = if (
                message.move.type != ItemType.Event ||
                    message.error != null ||
                    message.move.scope == ItemChangeScope.ThisAndFollowing
            ) {
                state.events
            } else {
                state.events.map { event ->
                    if (
                        event.id == message.move.itemId &&
                            event.occurrenceId == message.move.occurrenceId
                    ) {
                        event.copy(
                            dueDate = if (message.undoing) message.move.previousDate else message.move.date
                        )
                    } else {
                        event
                    }
                }
            },
        )
        is CalendarMessage.ExpireUndo -> if (state.undo?.token == message.token) state.copy(undo = null) else state
        is CalendarMessage.UpdatingTask -> state.copy(pendingTaskUpdates = state.pendingTaskUpdates + message.id)
        is CalendarMessage.Completed -> state.copy(
            pendingTaskUpdates = state.pendingTaskUpdates - message.id,
            error = if (message.failed) Res.string.task_update_error else state.error,
        )
        is CalendarMessage.DeleteConfirmation -> state.copy(deleteConfirmation = message.value)
        is CalendarMessage.DeletingOverdue -> state.copy(
            pendingTaskUpdates = state.pendingTaskUpdates + message.taskIds,
        )
        is CalendarMessage.OverdueDeleted -> state.copy(
            pendingTaskUpdates = state.pendingTaskUpdates - message.taskIds,
            error = if (message.failed) Res.string.overdue_delete_error else state.error,
        )
        is CalendarMessage.QuickDeleteFinished -> {
            val pending = state.pendingTaskUpdates - message.id
            if (message.failed) {
                state.copy(pendingTaskUpdates = pending, error = Res.string.occurrence_delete_error)
            } else {
                val keepTask = { task: Task -> task.id != message.id || task.occurrenceId != message.occurrenceId }
                state.copy(
                    pendingTaskUpdates = pending,
                    tasks = state.tasks.filter(predicate = keepTask),
                    taskList = state.taskList?.filter(predicate = keepTask),
                )
            }
        }
    }
}
