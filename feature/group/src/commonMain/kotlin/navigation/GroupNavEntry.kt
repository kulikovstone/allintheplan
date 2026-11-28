package com.mkulikov.taskb.feature.group.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.mkulikov.taskb.core.navigation.IAppNavigator
import com.mkulikov.taskb.core.navigation.INavEntry
import com.mkulikov.taskb.core.navigation.rememberNavEntryResource
import com.mkulikov.taskb.feature.group.api.GroupEditorRoute
import com.mkulikov.taskb.feature.group.api.GroupSelectionRoute
import com.mkulikov.taskb.feature.group.api.GroupsRoute
import com.mkulikov.taskb.feature.group.api.repository.IGroupRepository
import com.mkulikov.taskb.feature.group.repository.GroupRepository
import com.mkulikov.taskb.feature.group.resources.*
import com.mkulikov.taskb.feature.group.screen.group_editor.GroupEditorScreen
import com.mkulikov.taskb.feature.group.screen.group_editor.GroupEditorStore
import com.mkulikov.taskb.feature.group.screen.group_selection.GroupSelectionScreen
import com.mkulikov.taskb.feature.group.screen.group_selection.GroupSelectionStore
import com.mkulikov.taskb.feature.group.screen.groups.GroupsScreen
import com.mkulikov.taskb.feature.group.screen.groups.GroupsStore
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

internal class GroupNavEntry : INavEntry {
    override fun register(scope: EntryProviderScope<NavKey>, navigator: IAppNavigator) {
        scope.entry<GroupSelectionRoute> { route ->
            val repository = koinInject<GroupRepository>()
            val noGroupLabel = rememberUpdatedState(newValue = stringResource(resource = Res.string.no_group))
            val store = rememberNavEntryResource(key = "group-selection") {
                GroupSelectionStore(
                    noGroupLabel = noGroupLabel::value,
                    groupsByUsage = repository.observeGroupsByUsage(),
                    selectedGroupId = route.selectedGroupId,
                    showNoGroup = route.showNoGroup,
                    noGroupSelected = route.noGroupSelected,
                )
            }
            val state by store.state.collectAsState()
            LaunchedEffect(key1 = state.result) {
                state.result?.let { result -> navigator.backWithResult(key = route.resultKey, result = result) }
            }
            GroupSelectionScreen(
                state = state,
                onIntent = store::accept,
                onBack = navigator::back,
                onCreateGroup = { navigator.navigate(key = GroupEditorRoute.Create) },
            )
        }
        scope.entry<GroupsRoute> {
            val repository = koinInject<IGroupRepository>()
            val store = rememberNavEntryResource(key = "task-groups") { GroupsStore(repository = repository) }
            val state by store.state.collectAsState()
            GroupsScreen(
                state = state,
                onIntent = store::accept,
                onBack = navigator::back,
                onCreateGroup = { navigator.navigate(key = GroupEditorRoute.Create) },
                onEditGroup = { groupId -> navigator.navigate(key = GroupEditorRoute.Edit(groupId = groupId)) },
            )
        }
        scope.entry<GroupEditorRoute.Create> { GroupEditorEntry(groupId = null, onBack = navigator::back) }
        scope.entry<GroupEditorRoute.Edit> { route ->
            GroupEditorEntry(groupId = route.groupId, onBack = navigator::back)
        }
    }
}

@Composable
private fun GroupEditorEntry(groupId: Int?, onBack: () -> Unit) {
    val repository = koinInject<IGroupRepository>()
    val store = rememberNavEntryResource(key = "group-editor") {
        GroupEditorStore(repository = repository, groupId = groupId)
    }
    val state by store.state.collectAsState()
    LaunchedEffect(key1 = store, key2 = state.isFinished) {
        if (state.isFinished) onBack()
    }
    GroupEditorScreen(state = state, onIntent = store::accept, onBack = onBack)
}
