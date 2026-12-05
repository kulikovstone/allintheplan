package com.allintheplan.feature.item.api.repository

import com.allintheplan.feature.item.api.model.ItemChangeScope
import com.allintheplan.feature.item.api.model.ItemOccurrenceId
import com.allintheplan.feature.item.api.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface ITaskRepository : IItemRepository<Task> {
    val tasks: Flow<List<Task>>

    suspend fun save(task: Task): Boolean

    suspend fun setCompleted(id: Int, completed: Boolean)

    /** A completed occurrence moves individually, even if it was completed after the calendar requested a scope. */
    suspend fun moveCalendarOccurrence(
        id: Int,
        occurrence: ItemOccurrenceId,
        expectedDate: LocalDate?,
        date: LocalDate,
        scope: ItemChangeScope,
    ): TaskMoveResult

    override fun observeCalendar(from: LocalDate, through: LocalDate): Flow<List<Task>> = tasks

    fun observeTaskList(today: LocalDate): Flow<List<Task>> = tasks

    suspend fun saveOccurrence(task: Task, scope: ItemChangeScope): Boolean {
        return if (task.occurrenceId == null) save(task = task) else false
    }

    suspend fun setOccurrenceCompleted(id: Int, occurrence: ItemOccurrenceId?, completed: Boolean): Boolean {
        if (occurrence != null) return false
        setCompleted(id = id, completed = completed)
        return true
    }

    suspend fun quickDeleteOccurrence(
        id: Int,
        occurrence: ItemOccurrenceId,
        expectedDate: LocalDate,
    ): Boolean = false

    /** Skips unfinished occurrences of these tasks whose effective due date is the given past day. */
    suspend fun deleteOverdueOccurrences(date: LocalDate, taskIds: Set<Int>)
}
