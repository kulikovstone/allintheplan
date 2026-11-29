package com.allintheplan.feature.group.screen.group_selection

import androidx.compose.runtime.Composable
import com.allintheplan.feature.group.resources.*
import com.allintheplan.feature.group.screen.group_selection.desktop.GroupSelectionDesktopScreen
import com.allintheplan.feature.group.screen.group_selection.phone.GroupSelectionPhoneScreen
import com.allintheplan.ui.layout.DeviceLayout
import com.allintheplan.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupSelectionScreen(
    state: GroupSelectionState,
    onIntent: (GroupSelectionIntent) -> Unit,
    onBack: () -> Unit,
    onCreateGroup: () -> Unit,
) {
    val colors = AppTheme.colors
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
