package com.allintheplan.feature.group.screen.groups.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.allintheplan.feature.group.api.model.Group
import com.allintheplan.feature.group.resources.*
import com.allintheplan.feature.group.screen.groups.GroupFilter
import com.allintheplan.feature.group.screen.groups.GroupSort
import com.allintheplan.feature.group.screen.groups.GroupsState
import com.allintheplan.feature.group.screen.groups.emptyMessage
import com.allintheplan.ui.component.AppLoadError
import com.allintheplan.ui.component.AppLoading
import com.allintheplan.ui.component.AppSortHeader
import com.allintheplan.ui.component.AppVerticalScrollbar
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.theme.AppColors
import com.allintheplan.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

private const val GroupNameWeight = 0.6f
private const val GroupCountWeight = 0.2f
private val GroupIconSize = 20.dp
private val GroupRowStartPadding = 20.dp
private val GroupNamePadding = 12.dp
private val GroupCountPadding = 8.dp

@Composable
internal fun GroupsFilters(
    filters: List<Pair<GroupFilter, String>>,
    selectedFilter: GroupFilter,
    colors: AppColors,
    onFilter: (GroupFilter) -> Unit,
) {
    Row(
        modifier = Modifier.horizontalScroll(state = rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(space = 4.dp),
    ) {
        filters.forEach { (filter, label) ->
            val selected = selectedFilter == filter
            Column(
                modifier = Modifier
                    .width(intrinsicSize = IntrinsicSize.Max)
                    .height(height = 40.dp)
                    .selectable(
                        selected = selected,
                        role = Role.Tab,
                        onClick = { onFilter(filter) },
                    )
            ) {
                Box(
                    modifier = Modifier.weight(weight = 1f).padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (selected) colors.accent else colors.secondary,
                        style = AppTheme.typography.label,
                        maxLines = 1,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height = 2.dp)
                        .background(color = if (selected) colors.accent else colors.surface)
                )
            }
        }
    }
}

@Composable
internal fun GroupsDirectory(
    state: GroupsState,
    colors: AppColors,
    onSort: (GroupSort) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenGroup: (Int) -> Unit,
) {
    val groups = state.visibleGroups
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().height(height = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GroupColumnHeading(
                label = stringResource(resource = Res.string.name),
                sort = GroupSort.Name,
                state = state,
                onSort = onSort,
                modifier = Modifier
                    .weight(weight = GroupNameWeight)
                    .padding(start = GroupRowStartPadding + GroupIconSize + GroupNamePadding),
            )
            GroupColumnHeading(
                label = stringResource(resource = Res.string.tasks),
                sort = GroupSort.Tasks,
                state = state,
                onSort = onSort,
                modifier = Modifier
                    .weight(weight = GroupCountWeight)
                    .padding(start = GroupCountPadding),
            )
            GroupColumnHeading(
                label = stringResource(resource = Res.string.events),
                sort = GroupSort.Events,
                state = state,
                onSort = onSort,
                modifier = Modifier
                    .weight(weight = GroupCountWeight)
                    .padding(start = GroupCountPadding),
            )
        }
        Divider(color = colors.border)
        when {
            state.isLoading -> AppLoading(modifier = Modifier.weight(weight = 1f))
            state.loadError != null -> AppLoadError(
                message = stringResource(resource = state.loadError),
                onRetry = onRetry,
            )
            groups.isEmpty() -> Box(
                modifier = Modifier.fillMaxSize().padding(all = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.emptyMessage,
                    style = AppTheme.typography.body,
                    color = colors.muted,
                )
            }
            else -> {
                val scroll = rememberLazyListState()
                Box(modifier = Modifier.weight(weight = 1f).fillMaxWidth()) {
                    LazyColumn(state = scroll, modifier = Modifier.fillMaxSize()) {
                        items(items = groups, key = Group::id) { group ->
                            GroupRow(group = group, colors = colors, onClick = { onOpenGroup(group.id) })
                        }
                    }
                    if (scroll.canScrollForward || scroll.canScrollBackward) {
                        AppVerticalScrollbar(
                            state = scroll,
                            modifier = Modifier
                                .align(alignment = Alignment.CenterEnd)
                                .fillMaxHeight()
                                .testTag(tag = "group-list-scrollbar"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupColumnHeading(
    label: String,
    sort: GroupSort,
    state: GroupsState,
    onSort: (GroupSort) -> Unit,
    modifier: Modifier,
) {
    AppSortHeader(
        label = label,
        isActive = state.sort == sort,
        reverseSort = state.reverseSort,
        onClick = { onSort(sort) },
        modifier = modifier.fillMaxHeight(),
    )
}

@Composable
private fun GroupRow(group: Group, colors: AppColors, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .background(color = colors.surface)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(weight = GroupNameWeight)
                .padding(start = GroupRowStartPadding, end = GroupNamePadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = GroupNamePadding),
        ) {
            Icon(
                imageVector = AppIcons.FolderFilled,
                contentDescription = null,
                tint = group.color.color,
                modifier = Modifier.size(size = GroupIconSize),
            )
            Text(
                text = group.name,
                color = colors.text,
                style = AppTheme.typography.body,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = group.tasks.planned.toString(),
            modifier = Modifier
                .weight(weight = GroupCountWeight)
                .padding(start = GroupCountPadding),
            color = colors.muted,
            style = AppTheme.typography.body,
            textAlign = TextAlign.Start,
        )
        Text(
            text = group.eventCount.toString(),
            modifier = Modifier
                .weight(weight = GroupCountWeight)
                .padding(start = GroupCountPadding),
            color = colors.muted,
            style = AppTheme.typography.body,
            textAlign = TextAlign.Start,
        )
    }
}
