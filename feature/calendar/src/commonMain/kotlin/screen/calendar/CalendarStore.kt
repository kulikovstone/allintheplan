package com.allintheplan.feature.calendar.screen.calendar

import com.allintheplan.core.mvi.CoroutineStore
import com.allintheplan.core.utils.time.currentDate
import com.allintheplan.feature.calendar.resources.*
import com.allintheplan.feature.group.api.repository.IGroupRepository
import com.allintheplan.feature.holiday.api.model.HolidayCalendar
import com.allintheplan.feature.holiday.api.repository.IHolidayRepository
import com.allintheplan.feature.item.api.model.Event
import com.allintheplan.feature.item.api.model.ItemChangeScope
import com.allintheplan.feature.item.api.model.ItemOccurrenceId
import com.allintheplan.feature.item.api.model.ItemType
import com.allintheplan.feature.item.api.model.Task
import com.allintheplan.feature.item.api.repository.IEventRepository
import com.allintheplan.feature.item.api.repository.ITaskRepository
import com.allintheplan.feature.item.api.repository.TaskMoveResult
import com.allintheplan.feature.weather.api.model.WeatherForecast
import com.allintheplan.feature.weather.api.repository.IWeatherRepository
import kotlin.time.Clock
import kotlin.time.Duration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minusMonth
import kotlinx.datetime.minusYear
import kotlinx.datetime.plus
import kotlinx.datetime.plusMonth
import kotlinx.datetime.plusYear
import kotlinx.datetime.yearMonth

@OptIn(ExperimentalCoroutinesApi::class)
internal class CalendarStore(
    private val repository: ITaskRepository,
    private val groups: IGroupRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val today: () -> LocalDate = ::currentDate,
    private val clock: Clock = Clock.System,
    private val eventRepository: IEventRepository? = null,
    private val weatherRepository: Lazy<IWeatherRepository>? = null,
    private val holidayRepository: Lazy<IHolidayRepository>? = null,
) : CoroutineStore<CalendarIntent, CalendarState, CalendarMessage>(
    initialState = CalendarState(today = today(), now = clock.now()),
    reducer = ::reduceCalendar,
    context = dispatcher,
) {
    private var observation: Job? = null
    private var taskListObservation: Job? = null
    private var weatherObservation: Job? = null
    private var holidayObservation: Job? = null
    private var nextMoveToken = 0L

    init {
        accept(intent = CalendarIntent.RetryLoad)
        accept(intent = CalendarIntent.RetryWeather)
        accept(intent = CalendarIntent.RetryHolidays)
        accept(intent = CalendarIntent.RetryTaskList)
        collectEffect(
            messages = flow {
                while (true) {
                    delay(timeMillis = 60_000)
                    emit(value = CalendarMessage.Today(value = today(), now = clock.now()))
                }
            }
        )
        collectEffect(
            messages = state
                .map { state -> state.nextCompletionExpiry }
                .distinctUntilChanged()
                .flatMapLatest { expiresAt ->
                    flow {
                        if (expiresAt != null) {
                            delay(
                                duration = (expiresAt - clock.now()).coerceAtLeast(minimumValue = Duration.ZERO)
                            )
                            emit(value = CalendarMessage.Today(value = today(), now = clock.now()))
                        }
                    }
                }
        )
    }

    override fun handleIntent(intent: CalendarIntent) {
        when (intent) {
            CalendarIntent.RetryTaskList -> observeTaskList()
            CalendarIntent.RetryHolidays -> observeHolidays()
            CalendarIntent.RetryWeather -> {
                weatherObservation?.cancel()
                weatherObservation = weatherRepository?.let { repository ->
                    collectEffect(
                        messages = flow { emitAll(flow = repository.value.observeForecast()) }
                            .map<WeatherForecast, CalendarMessage> { forecast ->
                                CalendarMessage.Weather(value = forecast)
                            }
                            .catch { exception ->
                                if (exception is CancellationException) throw exception
                                emit(
                                    value = CalendarMessage.Weather(
                                        value = WeatherForecast(
                                            error = "Couldn't load weather. Please try again."
                                        )
                                    )
                                )
                            }
                    )
                }
            }
            CalendarIntent.PreviousMonth -> reduce(
                message = CalendarMessage.Month(value = state.value.month.minusMonth()),
            )
            CalendarIntent.NextMonth -> reduce(message = CalendarMessage.Month(value = state.value.month.plusMonth()))
            CalendarIntent.PreviousYear -> reduce(
                message = CalendarMessage.Month(value = state.value.month.minusYear()),
            )
            CalendarIntent.NextYear -> reduce(message = CalendarMessage.Month(value = state.value.month.plusYear()))
            CalendarIntent.Today -> {
                val date = today()
                reduce(message = CalendarMessage.Today(value = date, now = clock.now()))
                reduce(message = CalendarMessage.SelectedDate(value = date, showMonth = true))
            }
            is CalendarIntent.SelectDay -> reduce(message = CalendarMessage.SelectedDate(value = intent.date))
            is CalendarIntent.FilterByDate -> reduce(
                message = CalendarMessage.SelectedDate(value = intent.date, showMonth = true)
            )
            CalendarIntent.ShowUnscheduled -> reduce(message = CalendarMessage.SelectedDate(value = null))
            CalendarIntent.DismissError -> reduce(message = CalendarMessage.DismissError)
            CalendarIntent.DismissMoveChoice -> reduce(message = CalendarMessage.MoveChoice(value = null))
            is CalendarIntent.ConfirmMove -> {
                val choice = state.value.moveChoice ?: return
                reduce(message = CalendarMessage.MoveChoice(value = null))
                move(move = choice.copy(scope = intent.scope), undoing = false)
            }
            CalendarIntent.RetryLoad -> if (observation?.isActive != true) {
                reduce(message = CalendarMessage.Loading)
                val range = state
                    .map { state ->
                        val days = state.days
                        val from = days.first()
                        val through = days.last()
                        Triple(
                            first = from,
                            second = through,
                            third = state.selectedDate?.takeUnless { date -> date in from..through },
                        )
                    }
                    .distinctUntilChanged()
                val events = range
                    .flatMapLatest { (from, through, selectedDate) ->
                        val calendar = repository.observeCalendar(from = from, through = through)
                        if (selectedDate == null) {
                            calendar
                        } else {
                            combine(
                                flow = calendar,
                                flow2 = repository.observeCalendar(from = selectedDate, through = selectedDate),
                            ) { visibleTasks, selectedTasks ->
                                (visibleTasks + selectedTasks).distinctBy(selector = Task::key)
                            }
                        }
                    }
                val calendarEvents = range
                    .flatMapLatest { (from, through, selectedDate) ->
                        val calendar = eventRepository?.observeCalendar(from = from, through = through)
                            ?: flowOf(value = emptyList())
                        if (selectedDate == null || eventRepository == null) {
                            calendar
                        } else {
                            combine(
                                flow = calendar,
                                flow2 = eventRepository.observeCalendar(
                                    from = selectedDate,
                                    through = selectedDate,
                                ),
                            ) { visible, selected ->
                                (visible + selected).distinctBy(selector = Event::key)
                            }
                        }
                    }
                val groupsByUsage = state
                    .map { state -> state.today }
                    .distinctUntilChanged()
                    .flatMapLatest { groups.observeGroupsByUsage() }
                observation = collectEffect(
                    messages = combine(flow = events, flow2 = groupsByUsage, flow3 = calendarEvents) {
                            tasks,
                            groups,
                            savedEvents ->
                            CalendarMessage.Loaded(
                                tasks = tasks,
                                groups = groups,
                                now = clock.now(),
                                events = savedEvents,
                            ) as CalendarMessage
                        }
                        .catch { exception ->
                            if (exception is CancellationException) throw exception
                            emit(value = CalendarMessage.LoadFailed)
                        }
                )
            }
            is CalendarIntent.MoveItem -> {
                val current = state.value
                if (current.pendingMove != null || current.moveChoice != null) return
                val item = when (intent.type) {
                    ItemType.Task -> {
                        if (intent.id in current.pendingTaskUpdates) return
                        findTask(id = intent.id, occurrenceId = intent.occurrenceId)
                    }
                    ItemType.Event -> current.events.find { event ->
                        event.id == intent.id && event.occurrenceId == intent.occurrenceId
                    }
                } ?: return
                if (item.dueDate == intent.date) return
                val request = CalendarMove(
                    token = ++nextMoveToken,
                    itemId = item.id,
                    type = item.type,
                    previousDate = item.dueDate,
                    date = intent.date,
                    occurrenceId = item.occurrenceId,
                )
                if (item.occurrenceId == null || item is Task && item.isCompleted) {
                    move(move = request, undoing = false)
                } else {
                    reduce(message = CalendarMessage.MoveChoice(value = request))
                }
            }
            CalendarIntent.UndoMove -> {
                val move = state.value.undo ?: return
                if (!state.value.canUndo(move = move)) return
                move(move = move, undoing = true)
            }
            is CalendarIntent.ToggleCompleted -> {
                val task = findTask(id = intent.id, occurrenceId = intent.occurrenceId) ?: return
                if (task.id == state.value.pendingMove || task.id in state.value.pendingTaskUpdates) return
                reduce(message = CalendarMessage.UpdatingTask(id = task.id))
                launchEffect {
                    try {
                        CalendarMessage.Completed(
                            id = task.id,
                            failed =
                                !repository.setOccurrenceCompleted(
                                    id = task.id,
                                    occurrence = task.occurrenceId,
                                    completed = !task.isCompleted,
                                ),
                        )
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        CalendarMessage.Completed(id = task.id, failed = true)
                    }
                }
            }
            is CalendarIntent.PrepareQuickDelete -> {
                val current = state.value
                val task = findTask(id = intent.id, occurrenceId = intent.occurrenceId) ?: return
                if (
                    !task.canQuickDelete ||
                        current.pendingMove != null ||
                        current.moveChoice != null ||
                        current.deleteConfirmation != null ||
                        task.id in current.pendingTaskUpdates
                ) return
                val confirmation = CalendarDeleteConfirmation.Single(task = task)
                reduce(message = CalendarMessage.DeleteConfirmation(value = confirmation))
            }
            is CalendarIntent.PrepareDeleteAllOverdue -> {
                val current = state.value
                if (current.deleteConfirmation != null || current.selectedDate != intent.date) return
                if (current.canDeleteOverdueOccurrences(taskIds = current.overdueRecurringTaskIds)) {
                    val confirmation = CalendarDeleteConfirmation.AllOverdue(date = intent.date)
                    reduce(message = CalendarMessage.DeleteConfirmation(value = confirmation))
                }
            }
            CalendarIntent.DismissDelete -> reduce(message = CalendarMessage.DeleteConfirmation(value = null))
            CalendarIntent.ConfirmDelete -> {
                val confirmation = state.value.deleteConfirmation ?: return
                reduce(message = CalendarMessage.DeleteConfirmation(value = null))
                when (confirmation) {
                    is CalendarDeleteConfirmation.Single -> quickDelete(task = confirmation.task)
                    is CalendarDeleteConfirmation.AllOverdue -> deleteOverdueOccurrences(date = confirmation.date)
                }
            }
        }
    }

    private fun quickDelete(task: Task) {
        val occurrence = task.occurrenceId ?: return
        val date = task.dueDate ?: return
        reduce(message = CalendarMessage.UpdatingTask(id = task.id))
        launchEffect {
            val deleted = try {
                repository.quickDeleteOccurrence(id = task.id, occurrence = occurrence, expectedDate = date)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                false
            }
            CalendarMessage.QuickDeleteFinished(id = task.id, occurrenceId = occurrence, failed = !deleted)
        }
    }

    private fun deleteOverdueOccurrences(date: LocalDate) {
        val current = state.value
        val taskIds = current.overdueRecurringTaskIds
        if (date != current.selectedDate || !current.canDeleteOverdueOccurrences(taskIds = taskIds)) return
        reduce(message = CalendarMessage.DeletingOverdue(taskIds = taskIds))
        launchEffect {
            try {
                repository.deleteOverdueOccurrences(date = date, taskIds = taskIds)
                CalendarMessage.OverdueDeleted(taskIds = taskIds, failed = false)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                CalendarMessage.OverdueDeleted(taskIds = taskIds, failed = true)
            }
        }
    }

    private fun findTask(id: Int, occurrenceId: ItemOccurrenceId?): Task? {
        val current = state.value
        return (current.tasks.asSequence() + current.taskList.orEmpty()).firstOrNull { task ->
            task.id == id && task.occurrenceId == occurrenceId
        }
    }

    private fun observeTaskList() {
        if (taskListObservation?.isActive == true) return
        reduce(message = CalendarMessage.TaskListLoading)
        taskListObservation = collectEffect(
            messages = state
                .map { state -> state.today }
                .distinctUntilChanged()
                .flatMapLatest(transform = repository::observeTaskList)
                .map<List<Task>, CalendarMessage>(transform = CalendarMessage::TaskListLoaded)
                .catch { exception ->
                    if (exception is CancellationException) throw exception
                    emit(value = CalendarMessage.TaskListLoadFailed)
                },
        )
    }

    private fun observeHolidays() {
        if (holidayRepository == null) return
        holidayObservation?.cancel()
        holidayObservation = collectEffect(
            messages = state
                .map { value ->
                    value.month to value.selectedDate?.yearMonth?.takeUnless { month -> month == value.month }
                }
                .distinctUntilChanged()
                .flatMapLatest { (month, selectedMonth) ->
                    val repository = holidayRepository.value
                    val visible = repository.observeHolidays(
                        from = month.firstDay,
                        through = month.firstDay.plus(
                            value = month.numberOfDays - 1,
                            unit = DateTimeUnit.DAY,
                        ),
                    )
                    val calendars = if (selectedMonth == null) {
                        visible
                    } else {
                        combine(
                            flow = visible,
                            flow2 = repository.observeHolidays(
                                from = selectedMonth.firstDay,
                                through = selectedMonth.firstDay.plus(
                                    value = selectedMonth.numberOfDays - 1,
                                    unit = DateTimeUnit.DAY,
                                ),
                            ),
                        ) { main, selected ->
                            if (main.location != selected.location) {
                                main.copy(holidays = emptyList(), isLoading = true)
                            } else {
                                main.copy(
                                    holidays = (main.holidays + selected.holidays).distinctBy { holiday -> holiday.id },
                                    isLoading = main.isLoading || selected.isLoading,
                                    error = listOfNotNull(main.error, selected.error)
                                        .distinct()
                                        .joinToString(separator = " ")
                                        .takeIf(predicate = String::isNotBlank),
                                )
                            }
                        }
                    }
                    calendars.map<HolidayCalendar, CalendarMessage> { calendar ->
                        CalendarMessage.Holidays(month = month, selectedMonth = selectedMonth, value = calendar)
                    }
                }
                .catch { exception ->
                    if (exception is CancellationException) throw exception
                    val value = state.value
                    emit(
                        value = CalendarMessage.Holidays(
                            month = value.month,
                            selectedMonth = value.selectedDate?.yearMonth?.takeUnless { month ->
                                month == value.month
                            },
                            value = HolidayCalendar(
                                error = "Couldn't load public holidays. Please try again."
                            ),
                        )
                    )
                }
        )
    }

    private fun move(move: CalendarMove, undoing: Boolean) {
        reduce(message = CalendarMessage.Moving(id = move.itemId, undoing = undoing))
        collectEffect(
            messages = flow {
                val result = try {
                    persistMove(move = move, undoing = undoing)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    val error = if (undoing) {
                        Res.string.undo_move_error
                    } else {
                        if (move.type == ItemType.Task) Res.string.task_move_error else Res.string.event_move_error
                    }
                    CalendarMessage.Moved(move = move, undoing = undoing, error = error)
                }
                emit(value = result)
                if (result.error == null && !undoing) {
                    delay(timeMillis = 3_000)
                    emit(value = CalendarMessage.ExpireUndo(token = move.token))
                }
            }
        )
    }

    private suspend fun persistMove(move: CalendarMove, undoing: Boolean): CalendarMessage.Moved {
        val expectedDate = if (undoing) move.date else move.previousDate
        val date = if (undoing) move.previousDate else move.date
        val moved = CalendarMessage.Moved(move = move, undoing = undoing)
        if (move.type == ItemType.Task && move.occurrenceId != null) {
            val result = repository.moveCalendarOccurrence(
                id = move.itemId,
                occurrence = move.occurrenceId,
                expectedDate = expectedDate,
                date = requireNotNull(value = date),
                scope = move.scope,
            )
            return when (result) {
                TaskMoveResult.MovedOccurrence -> moved.copy(move = move.copy(scope = ItemChangeScope.ThisOccurrence))
                TaskMoveResult.MovedFollowing -> moved
                TaskMoveResult.CompletedOnDate -> moved.copy(error = Res.string.completed_occurrence_on_date)
                TaskMoveResult.Conflict -> moved.copy(
                    error = if (move.scope == ItemChangeScope.ThisAndFollowing) {
                        Res.string.move_history_conflict
                    } else {
                        Res.string.task_move_conflict
                    },
                )
            }
        }
        val items = if (move.type == ItemType.Task) repository else requireNotNull(value = eventRepository)
        val updated = if (move.occurrenceId == null) {
            items.reschedule(id = move.itemId, expectedDate = expectedDate, date = date)
        } else {
            items.moveOccurrence(
                id = move.itemId,
                occurrence = move.occurrenceId,
                expectedDate = expectedDate,
                date = requireNotNull(value = date),
                scope = move.scope,
            )
        }
        if (updated) return moved
        val error = if (move.type == ItemType.Task) Res.string.task_move_conflict else Res.string.event_move_conflict
        return moved.copy(error = error)
    }
}
