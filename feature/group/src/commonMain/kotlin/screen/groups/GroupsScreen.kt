package com.mkulikov.taskb.feature.group.screen.groups

import androidx.compose.runtime.Composable
import com.mkulikov.taskb.feature.group.resources.*
import com.mkulikov.taskb.feature.group.screen.groups.desktop.GroupsDesktopScreen
import com.mkulikov.taskb.feature.group.screen.groups.phone.GroupsPhoneScreen
import com.mkulikov.taskb.ui.layout.DeviceLayout
import com.mkulikov.taskb.ui.theme.TaskBTheme
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupsScreen(
    state: GroupsState,
    onIntent: (GroupsIntent) -> Unit,
    onBack: () -> Unit,
    onCreateGroup: () -> Unit,
    onEditGroup: (Int) -> Unit,
) {
    val colors = TaskBTheme.colors
    val onFilter: (GroupFilter) -> Unit = { filter -> onIntent(GroupsIntent.Filter(filter = filter)) }
    val onSort: (GroupSort) -> Unit = { sort -> onIntent(GroupsIntent.Sort(sort = sort)) }
    val onRetry = { onIntent(GroupsIntent.RetryLoad) }

    DeviceLayout(
        desktop = {
            GroupsDesktopScreen(
                state = state,
                colors = colors,
                onFilter = onFilter,
                onSort = onSort,
                onRetry = onRetry,
                onBack = onBack,
                onCreateGroup = onCreateGroup,
                onEditGroup = onEditGroup,
            )
        },
        phone = {
            GroupsPhoneScreen(
                state = state,
                colors = colors,
                onFilter = onFilter,
                onSort = onSort,
                onRetry = onRetry,
                onBack = onBack,
                onCreateGroup = onCreateGroup,
                onEditGroup = onEditGroup,
            )
        },
    )
}

internal val GroupsState.filterLabels: List<Pair<GroupFilter, String>>
    @Composable
    get() = listOf(
        GroupFilter.All to stringResource(resource = Res.string.all),
        GroupFilter.WithTasks to stringResource(Res.string.with_tasks, withTasksCount),
        GroupFilter.Empty to stringResource(Res.string.empty, emptyCount),
    )

internal val GroupsState.emptyMessage: String
    @Composable
    get() = stringResource(resource = if (groups.isEmpty()) Res.string.no_groups_yet else Res.string.group_filter_empty)

internal val GroupsState.summary: String
    @Composable
    get() {
        val count = filteredCount
        return if (count == null) {
            pluralStringResource(Res.plurals.group_count, groups.size, groups.size)
        } else {
            stringResource(Res.string.filtered_group_count, count, groups.size)
        }
    }
