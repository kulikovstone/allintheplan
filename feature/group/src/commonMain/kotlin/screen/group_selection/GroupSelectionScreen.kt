package com.mkulikov.taskb.feature.group.screen.group_selection

import androidx.compose.runtime.Composable
import com.mkulikov.taskb.feature.group.resources.*
import com.mkulikov.taskb.feature.group.screen.group_selection.desktop.GroupSelectionDesktopScreen
import com.mkulikov.taskb.feature.group.screen.group_selection.phone.GroupSelectionPhoneScreen
import com.mkulikov.taskb.ui.layout.DeviceLayout
import com.mkulikov.taskb.ui.theme.TaskBTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupSelectionScreen(
    state: GroupSelectionState,
    onIntent: (GroupSelectionIntent) -> Unit,
    onBack: () -> Unit,
    onCreateGroup: () -> Unit,
) {
    val colors = TaskBTheme.colors
    val groups = state.matchingGroups
    val emptyMessage = when {
        groups.isNotEmpty() || state.isNoGroupVisible -> null
        state.query.text.isBlank() -> stringResource(resource = Res.string.no_groups_yet)
        else -> stringResource(resource = Res.string.group_search_empty)
    }
    val onSelectGroup: (Int?) -> Unit = { groupId -> onIntent(GroupSelectionIntent.Select(groupId = groupId)) }
    val onRetry = { onIntent(GroupSelectionIntent.RetryLoad) }

    DeviceLayout(
        desktop = {
            GroupSelectionDesktopScreen(
                state = state,
                groups = groups,
                emptyMessage = emptyMessage,
                colors = colors,
                onSelectGroup = onSelectGroup,
                onRetry = onRetry,
                onBack = onBack,
                onCreateGroup = onCreateGroup,
            )
        },
        phone = {
            GroupSelectionPhoneScreen(
                state = state,
                groups = groups,
                emptyMessage = emptyMessage,
                colors = colors,
                onSelectGroup = onSelectGroup,
                onRetry = onRetry,
                onBack = onBack,
                onCreateGroup = onCreateGroup,
            )
        },
    )
}
