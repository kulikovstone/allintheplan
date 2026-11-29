package com.allintheplan.feature.group.di

import com.allintheplan.core.database.AppDatabase
import com.allintheplan.core.navigation.INavEntry
import com.allintheplan.feature.group.api.repository.IGroupRepository
import com.allintheplan.feature.group.navigation.GroupNavEntry
import com.allintheplan.feature.group.repository.GroupRepository
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

fun groupModule(): Module = module {
    single { GroupRepository(dao = lazy { get<AppDatabase>().groupDao() }) } bind IGroupRepository::class
    single<INavEntry>(qualifier = named<GroupNavEntry>()) { GroupNavEntry() }
}
