package com.mkulikov.taskb.feature.group.screen.groups

import androidx.compose.runtime.Composable
import com.mkulikov.taskb.feature.group.screen.groups.desktop.GroupsDesktopScreen
import com.mkulikov.taskb.feature.group.screen.groups.phone.GroupsPhoneScreen
import com.mkulikov.taskb.ui.layout.DeviceLayout
import com.mkulikov.taskb.ui.theme.TaskBTheme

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
