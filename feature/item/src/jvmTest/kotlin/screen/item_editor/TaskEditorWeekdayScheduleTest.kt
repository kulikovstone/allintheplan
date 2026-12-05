package com.allintheplan.feature.item.screen.item_editor

import com.allintheplan.core.database.AppDatabase
import com.allintheplan.core.database.open
import com.allintheplan.feature.item.api.ItemEditorRoute
import com.allintheplan.feature.item.api.model.ItemChangeScope
import com.allintheplan.feature.item.api.model.ItemRecurrence
import com.allintheplan.feature.item.api.model.RecurrenceFrequency
import com.allintheplan.feature.item.api.model.Task
import com.allintheplan.feature.item.repository.TaskRepository
import com.allintheplan.feature.item.testing.FakeEventRepository
import com.allintheplan.feature.item.testing.FakeGroupRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.DayOfWeek.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.junit.Rule
import org.junit.rules.TemporaryFolder

class TaskEditorWeekdayScheduleTest {
    @get:Rule val folder = TemporaryFolder()
    private val start = LocalDate(year = 2026, month = 10, day = 1)
    private val today = LocalDate(year = 2026, month = 11, day = 2)
    private val through = LocalDate(year = 2026, month = 11, day = 15)
    private val daily = ItemRecurrence(frequency = RecurrenceFrequency.Daily)
    private val weekdays = ItemRecurrence(
        frequency = RecurrenceFrequency.Weekly,
        weekdays = setOf(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY),
    )
    private var now = Instant.parse(input = "2026-10-01T09:00:00Z")
    private val clock = object : Clock {
        override fun now() = now
    }

    @Test
    fun `editing a pending Sunday preserves the daily history and schedules Monday next`() {
        val sunday = LocalDate(year = 2026, month = 11, day = 1)
        verifyWeekdayEdit(openedDate = sunday, revisionStart = sunday)
    }

    @Test
    fun `editing a completed Saturday protects later completions before switching to weekdays`() {
        verifyWeekdayEdit(
            openedDate = LocalDate(year = 2026, month = 10, day = 24),
            revisionStart = LocalDate(year = 2026, month = 10, day = 30),
        )
    }

    @Test
    fun `editing the series starts weekdays today without duplicating earlier pending days`() {
        verifyWeekdayEdit(openedDate = null, revisionStart = today)
    }

    private fun verifyWeekdayEdit(openedDate: LocalDate?, revisionStart: LocalDate) = runBlocking {
        val history = withRepository { repository ->
            val before = seedDailyHistory(repository = repository)
            val occurrence = openedDate?.let { date ->
                assertNotNull(actual = before.single { task -> task.dueDate == date }.occurrenceId)
            }
            val route = ItemEditorRoute(itemId = before.first().id, occurrenceId = occurrence)
            ItemEditorStore(
                tasks = repository,
                events = FakeEventRepository(),
                groups = FakeGroupRepository(),
                route = route,
                lastSelectedGroupId = { null },
                today = { today },
            ).use { editor ->
                withTimeout(timeMillis = 10_000) {
                    val loaded = editor.state.first { state -> state.enabled || state.loadError != null }
                    assertEquals(expected = daily, actual = loaded.schedule.recurrence)
                    editor.accept(intent = ItemEditorIntent.RecurrenceChanged(recurrence = weekdays))
                    editor.accept(intent = ItemEditorIntent.Save)
                    val result = editor.state.first { state -> state.isFinished || state.dialog != null }
                    assertTrue(actual = result.isFinished, message = result.dialog.toString())
                }
            }
            before.filter { task -> requireNotNull(value = task.dueDate) < revisionStart }
                .sortedBy(selector = Task::key)
        }

        withRepository { reopened ->
            val tasks = reopened.observeCalendar(from = start, through = through).first()
            val (past, future) = tasks.partition { task -> requireNotNull(value = task.dueDate) < revisionStart }
            assertEquals(expected = history, actual = past.sortedBy(selector = Task::key))
            val expectedDates = (revisionStart.toEpochDays()..through.toEpochDays())
                .map(transform = LocalDate::fromEpochDays)
                .filter { date -> date.dayOfWeek in weekdays.weekdays }
            assertEquals(expected = expectedDates, actual = future.mapNotNull(transform = Task::dueDate).sorted())
            assertTrue(actual = future.all { task -> task.recurrence == weekdays && !task.isCompleted })
            assertEquals(
                expected = listOf(element = history.first().id),
                actual = tasks.map(transform = Task::id).distinct(),
            )
        }
    }

    private suspend fun seedDailyHistory(repository: TaskRepository): List<Task> {
        assertTrue(actual = repository.save(task = Task(name = "Daily walk", dueDate = start, recurrence = daily)))
        now = Instant.parse(input = "2026-11-02T09:00:00Z")
        val lastCompleted = LocalDate(year = 2026, month = 10, day = 29)
        val skipped = LocalDate(year = 2026, month = 10, day = 12)
        val moved = LocalDate(year = 2026, month = 10, day = 10)
        for (task in repository.observeCalendar(from = start, through = lastCompleted).first()) {
            val occurrence = assertNotNull(actual = task.occurrenceId)
            if (task.dueDate == moved) {
                assertTrue(
                    actual = repository.moveOccurrence(
                        id = task.id,
                        occurrence = occurrence,
                        expectedDate = moved,
                        date = LocalDate(year = 2026, month = 10, day = 11),
                        scope = ItemChangeScope.ThisOccurrence,
                    )
                )
            }
            if (task.dueDate == skipped) {
                assertTrue(
                    actual = repository.deleteOccurrence(
                        id = task.id,
                        occurrence = occurrence,
                        scope = ItemChangeScope.ThisOccurrence,
                    )
                )
            } else {
                assertTrue(
                    actual = repository.setOccurrenceCompleted(id = task.id, occurrence = occurrence, completed = true)
                )
            }
        }
        val tasks = repository.observeCalendar(from = start, through = through).first()
        assertEquals(expected = 28, actual = tasks.count(predicate = Task::isCompleted))
        assertTrue(actual = tasks.none { task -> task.dueDate == skipped })
        return tasks
    }

    private suspend fun <T> withRepository(block: suspend (TaskRepository) -> T): T {
        val database = AppDatabase.open(file = folder.root.toPath().resolve("routine.db"))
        try {
            return block(TaskRepository(database = lazy { database }, clock = clock, timeZone = { TimeZone.UTC }))
        } finally {
            database.close()
        }
    }
}
