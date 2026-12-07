package com.allintheplan.feature.group.api.repository

import com.allintheplan.feature.group.api.model.Group
import com.allintheplan.feature.group.api.model.GroupColor
import kotlinx.coroutines.flow.Flow

interface IGroupRepository {
    val groups: Flow<List<Group>>

    /** Most tasks created in the past month first, breaking ties by case-insensitive name, then ID. */
    fun observeGroupsByUsage(): Flow<List<Group>>

    suspend fun getById(id: Int): Group?

    suspend fun add(name: String, color: GroupColor): GroupWriteResult

    suspend fun update(group: Group): GroupWriteResult

    suspend fun delete(id: Int)
}
