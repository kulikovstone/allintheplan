package com.mkulikov.taskb.feature.group.screen.groups.phone

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mkulikov.taskb.feature.group.preview.previewGroups
import com.mkulikov.taskb.feature.group.resources.*
import com.mkulikov.taskb.feature.group.screen.groups.GroupFilter
import com.mkulikov.taskb.feature.group.screen.groups.GroupSort
import com.mkulikov.taskb.feature.group.screen.groups.GroupsState
import com.mkulikov.taskb.feature.group.screen.groups.filterLabels
import com.mkulikov.taskb.feature.group.screen.groups.summary
import com.mkulikov.taskb.ui.component.TaskBTextField
import com.mkulikov.taskb.ui.component.TaskBTopAppBar
import com.mkulikov.taskb.ui.icon.TaskBIcons
import com.mkulikov.taskb.ui.theme.TaskBColors
import com.mkulikov.taskb.ui.theme.TaskBTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupsPhoneScreen(
    state: GroupsState,
    colors: TaskBColors,
    onFilter: (GroupFilter) -> Unit,
    onSort: (GroupSort) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onCreateGroup: () -> Unit,
    onEditGroup: (Int) -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TaskBTopAppBar(
                title = stringResource(resource = Res.string.groups),
                onBack = onBack,
                titleSpacing = 4.dp,
                subtitle = { GroupsSummary(summary = state.summary, colors = colors) },
            ) {
                IconButton(onClick = onCreateGroup) {
                    Icon(
                        imageVector = TaskBIcons.Add,
                        contentDescription = stringResource(resource = Res.string.add_group),
                        tint = colors.accent,
                    )
                }
            }
            Column(modifier = Modifier.weight(weight = 1f).padding(top = 12.dp)) {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    TaskBTextField(
                        state = state.query,
                        description = stringResource(resource = Res.string.search_groups),
                        placeholder = stringResource(resource = Res.string.search_groups),
                        search = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(height = 8.dp))
                    GroupsFilters(
                        filters = state.filterLabels,
                        selectedFilter = state.filter,
                        colors = colors,
                        onFilter = onFilter,
                    )
                }
                Spacer(modifier = Modifier.height(height = 8.dp))
                GroupsDirectory(
                    state = state,
                    colors = colors,
                    onSort = onSort,
                    onRetry = onRetry,
                    onOpenGroup = onEditGroup,
                    modifier = Modifier.weight(weight = 1f).fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun GroupsSummary(summary: String, colors: TaskBColors) {
    Text(
        text = summary,
        color = colors.muted,
        style = TaskBTheme.typography.small,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(name = "Groups – compact", widthDp = 400, heightDp = 720)
@Composable
private fun GroupsPhonePreview() {
    val state = remember {
        GroupsState(
            groups = previewGroups,
            isLoading = false,
            filter = GroupFilter.WithTasks,
            sort = GroupSort.Name,
        )
    }
    TaskBTheme(darkTheme = true) {
        GroupsPhoneScreen(
            state = state,
            colors = TaskBTheme.colors,
            onFilter = {},
            onSort = {},
            onRetry = {},
            onBack = {},
            onCreateGroup = {},
            onEditGroup = {},
        )
    }
}
