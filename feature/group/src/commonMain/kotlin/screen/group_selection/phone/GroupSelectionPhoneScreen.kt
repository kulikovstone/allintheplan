package com.mkulikov.taskb.feature.group.screen.group_selection.phone

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mkulikov.taskb.feature.group.api.model.Group
import com.mkulikov.taskb.feature.group.preview.previewGroups
import com.mkulikov.taskb.feature.group.resources.*
import com.mkulikov.taskb.feature.group.screen.group_selection.GroupSelectionState
import com.mkulikov.taskb.ui.component.TaskBLoadError
import com.mkulikov.taskb.ui.component.TaskBLoading
import com.mkulikov.taskb.ui.component.TaskBSelectionRow
import com.mkulikov.taskb.ui.component.TaskBTextField
import com.mkulikov.taskb.ui.component.TaskBTopAppBar
import com.mkulikov.taskb.ui.component.TaskBVerticalScrollbar
import com.mkulikov.taskb.ui.icon.TaskBIcons
import com.mkulikov.taskb.ui.theme.TaskBColors
import com.mkulikov.taskb.ui.theme.TaskBTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupSelectionPhoneScreen(
    state: GroupSelectionState,
    groups: List<Group>,
    emptyMessage: String?,
    colors: TaskBColors,
    onSelectGroup: (Int?) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onCreateGroup: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TaskBTopAppBar(
                title = stringResource(resource = Res.string.choose_group),
                onBack = onBack,
                titleSpacing = 4.dp,
            ) {
                IconButton(onClick = onCreateGroup) {
                    Icon(
                        imageVector = TaskBIcons.Add,
                        contentDescription = stringResource(resource = Res.string.add_group),
                        tint = colors.accent,
                    )
                }
            }
            Box(modifier = Modifier.weight(weight = 1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(modifier = Modifier.widthIn(max = 768.dp).fillMaxSize().padding(all = 24.dp)) {
                    TaskBTextField(
                        state = state.query,
                        description = stringResource(resource = Res.string.search_groups),
                        placeholder = stringResource(resource = Res.string.search_groups),
                        search = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(height = 16.dp))
                    val modifier = Modifier.weight(weight = 1f).fillMaxWidth()
                    when {
                        state.isLoading -> TaskBLoading(modifier = modifier)
                        state.loadError != null -> TaskBLoadError(
                            message = stringResource(resource = state.loadError),
                            onRetry = onRetry,
                            modifier = modifier,
                        )
                        else -> GroupSelectionList(
                            state = state,
                            groups = groups,
                            emptyMessage = emptyMessage,
                            colors = colors,
                            onSelectGroup = onSelectGroup,
                            modifier = modifier,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupSelectionList(
    state: GroupSelectionState,
    groups: List<Group>,
    emptyMessage: String?,
    colors: TaskBColors,
    onSelectGroup: (Int?) -> Unit,
    modifier: Modifier,
) {
    val scroll = rememberLazyListState()
    val scrollbar = scroll.canScrollForward || scroll.canScrollBackward
    Box(modifier = modifier.selectableGroup()) {
        LazyColumn(
            state = scroll,
            modifier = Modifier.fillMaxSize().padding(end = if (scrollbar) 20.dp else 0.dp),
        ) {
            if (state.isNoGroupVisible)
                item(key = "none") {
                    TaskBSelectionRow(
                        label = state.noGroupLabel(),
                        selected = state.noGroupSelected,
                        onClick = { onSelectGroup(null) },
                        reserveGroupIconSpace = true,
                    )
                }
            items(items = groups, key = Group::id) { group ->
                val taskCount = group.tasks.planned
                TaskBSelectionRow(
                    label = group.name,
                    selected = state.selectedGroupId == group.id,
                    onClick = { onSelectGroup(group.id) },
                    groupColor = group.color.color,
                    trailingText = if (taskCount > 0) taskCount.toString() else null,
                    checkAfterLabel = true,
                )
            }
            if (emptyMessage != null)
                item {
                    Text(
                        text = emptyMessage,
                        color = colors.muted,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
        }
        if (scrollbar)
            TaskBVerticalScrollbar(
                state = scroll,
                modifier = Modifier.align(alignment = Alignment.CenterEnd).fillMaxHeight(),
            )
    }
}

@Preview(name = "Choose group – compact", widthDp = 400, heightDp = 720)
@Composable
private fun GroupSelectionPhonePreview() {
    val noGroupLabel = stringResource(resource = Res.string.no_group)
    val state = remember(key1 = noGroupLabel) {
        GroupSelectionState(
            noGroupLabel = { noGroupLabel },
            selectedGroupId = previewGroups.first().id,
            showNoGroup = true,
            groups = previewGroups,
            isLoading = false,
        )
    }
    TaskBTheme(darkTheme = false) {
        GroupSelectionPhoneScreen(
            state = state,
            groups = state.matchingGroups,
            emptyMessage = null,
            colors = TaskBTheme.colors,
            onSelectGroup = {},
            onRetry = {},
            onBack = {},
            onCreateGroup = {},
        )
    }
}
