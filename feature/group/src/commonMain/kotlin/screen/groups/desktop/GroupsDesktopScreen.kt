package com.mkulikov.taskb.feature.group.screen.groups.desktop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
import com.mkulikov.taskb.ui.component.TaskBEditorButton
import com.mkulikov.taskb.ui.component.TaskBTextField
import com.mkulikov.taskb.ui.icon.TaskBIcons
import com.mkulikov.taskb.ui.theme.TaskBColors
import com.mkulikov.taskb.ui.theme.TaskBTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupsDesktopScreen(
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
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space = 32.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height = 70.dp)
                    .padding(start = 16.dp, end = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = TaskBIcons.Back,
                        contentDescription = stringResource(resource = Res.string.back),
                        tint = colors.heading,
                    )
                }
                Spacer(modifier = Modifier.width(width = 8.dp))
                Text(
                    text = stringResource(resource = Res.string.groups),
                    modifier = Modifier.offset(y = (-2).dp),
                    style = TaskBTheme.typography.display,
                    color = colors.heading,
                )
                Spacer(modifier = Modifier.width(width = 16.dp))
                GroupsSummary(summary = state.summary, colors = colors)
                Spacer(modifier = Modifier.weight(weight = 1f))
                TaskBEditorButton(
                    label = stringResource(resource = Res.string.new_group),
                    icon = TaskBIcons.Add,
                    onClick = onCreateGroup,
                )
            }
            Column(
                modifier = Modifier
                    .weight(weight = 1f)
                    .widthIn(max = 724.dp)
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height = 44.dp)
                        .padding(horizontal = 32.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(space = 24.dp),
                ) {
                    TaskBTextField(
                        state = state.query,
                        description = stringResource(resource = Res.string.search_groups),
                        placeholder = stringResource(resource = Res.string.search_groups),
                        search = true,
                        modifier = Modifier.width(width = 300.dp),
                    )
                    GroupsFilters(
                        filters = state.filterLabels,
                        selectedFilter = state.filter,
                        colors = colors,
                        onFilter = onFilter,
                    )
                }
                Spacer(modifier = Modifier.height(height = 12.dp))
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
        style = TaskBTheme.typography.body,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(name = "Groups – wide", widthDp = 1900, heightDp = 1180)
@Composable
private fun GroupsDesktopPreview() {
    val state = remember {
        GroupsState(
            groups = previewGroups,
            isLoading = false,
            filter = GroupFilter.All,
            sort = GroupSort.Tasks,
        )
    }
    TaskBTheme(darkTheme = false) {
        GroupsDesktopScreen(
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
