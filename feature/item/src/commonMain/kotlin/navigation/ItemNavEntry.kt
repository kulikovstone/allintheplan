package com.allintheplan.feature.item.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.allintheplan.core.navigation.IAppNavigator
import com.allintheplan.core.navigation.INavEntry
import com.allintheplan.core.navigation.rememberNavEntryResource
import com.allintheplan.feature.group.api.GroupSelectionResult
import com.allintheplan.feature.group.api.GroupSelectionRoute
import com.allintheplan.feature.group.api.repository.IGroupRepository
import com.allintheplan.feature.item.api.ItemEditorRoute
import com.allintheplan.feature.item.api.repository.IEventRepository
import com.allintheplan.feature.item.api.repository.ITaskRepository
import com.allintheplan.feature.item.screen.item_editor.ItemEditorIntent
import com.allintheplan.feature.item.screen.item_editor.ItemEditorScreen
import com.allintheplan.feature.item.screen.item_editor.ItemEditorStore
import com.allintheplan.feature.settings.api.IItemGroupSettings
import org.koin.compose.koinInject

internal class ItemNavEntry : INavEntry {
    override fun register(scope: EntryProviderScope<NavKey>, navigator: IAppNavigator) {
        scope.entry<ItemEditorRoute> { route ->
            val groupResults = rememberNavEntryResource(key = "group-result") {
                navigator.createResultReceiver<GroupSelectionResult>()
            }
            val tasks = koinInject<ITaskRepository>()
            val events = koinInject<IEventRepository>()
            val groups = koinInject<IGroupRepository>()
            val groupSettings = koinInject<IItemGroupSettings>()
            val store = rememberNavEntryResource(key = ItemEditorStore::class) {
                ItemEditorStore(
                    tasks = tasks,
                    events = events,
                    groups = groups,
                    route = route,
                    lastSelectedGroupId = groupSettings::lastSelectedGroupId,
                )
            }
            val state by store.state.collectAsState()
            LaunchedEffect(key1 = store, key2 = state.isFinished) {
                if (state.isFinished) navigator.back()
            }
            LaunchedEffect(key1 = store, key2 = groupResults) {
                groupResults.results.collect { result ->
                    store.accept(intent = ItemEditorIntent.GroupChanged(id = result.groupId))
                }
            }
            ItemEditorScreen(
                state = state,
                onIntent = store::accept,
                onBack = navigator::back,
                onChooseGroup = {
                    navigator.navigate(
                        key = GroupSelectionRoute(
                            resultKey = groupResults.key,
                            selectedGroupId = state.groupId,
                            showNoGroup = false,
                        ),
                    )
                },
            )
        }
    }
}
