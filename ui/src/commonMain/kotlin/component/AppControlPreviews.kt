package com.allintheplan.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.allintheplan.ui.button.AppActionButton
import com.allintheplan.ui.button.AppSelectionButton
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.theme.Palette
import com.allintheplan.ui.theme.AppTheme

@Preview(name = "Action and selection controls", widthDp = 400)
@Composable
private fun AppButtonControlsPreview() {
    AppTheme(darkTheme = false) {
        Surface(color = AppTheme.colors.surface) {
            Column(
                modifier = Modifier.padding(all = 16.dp),
                verticalArrangement = Arrangement.spacedBy(space = 12.dp),
            ) {
                AppActionButton(label = "Add task", icon = AppIcons.Add, onClick = {})
                Row(horizontalArrangement = Arrangement.spacedBy(space = 8.dp)) {
                    AppSelectionButton(
                        label = "Today",
                        selected = true,
                        onClick = {},
                        modifier = Modifier.weight(weight = 1f),
                    )
                    AppSelectionButton(
                        label = "Tomorrow",
                        selected = false,
                        onClick = {},
                        modifier = Modifier.weight(weight = 1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(space = 8.dp)) {
                    ColorSelector(label = "Blue", color = Palette.Blue.s400, selected = true, onClick = {})
                    ColorSelector(label = "Green", color = Palette.Green.s400, selected = false, onClick = {})
                }
            }
        }
    }
}

@Preview(name = "Selection rows", widthDp = 360)
@Composable
private fun AppSelectionRowsPreview() {
    AppTheme(darkTheme = false) {
        Surface(color = AppTheme.colors.surface) {
            Column {
                AppSelectionRow(
                    label = "Work",
                    selected = true,
                    onClick = {},
                    groupColor = Palette.Blue.s400,
                    trailingText = "8",
                    checkAfterLabel = true,
                )
                AppSelectionRow(
                    label = "No group",
                    selected = false,
                    onClick = {},
                    reserveGroupIconSpace = true,
                )
                AppSelectionRow(label = "Today", selected = true, onClick = {})
            }
        }
    }
}

@Preview(name = "Text area – empty and filled", widthDp = 400)
@Composable
private fun AppTextAreaPreview() {
    val empty = remember { TextFieldState() }
    val filled = remember {
        TextFieldState(initialText = "Review the release notes.\nCheck that the screenshots show the new design.")
    }
    AppTheme(darkTheme = true) {
        Surface(color = AppTheme.colors.surface) {
            Column(
                modifier = Modifier.padding(all = 16.dp),
                verticalArrangement = Arrangement.spacedBy(space = 12.dp),
            ) {
                AppTextArea(
                    state = empty,
                    description = "Description",
                    placeholder = "Add a description",
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
                AppTextArea(
                    state = filled,
                    description = "Description",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(name = "Editor toolbar", widthDp = 840)
@Composable
private fun AppEditorTopAppBarPreview() {
    AppTheme(darkTheme = false) {
        Surface(color = AppTheme.colors.surface) {
            Column {
                AppEditorTopAppBar(title = "Edit task", onBack = {}, backEnabled = true) {
                    AppEditorButton(label = "Delete", icon = AppIcons.Delete, onClick = {}, destructive = true)
                    AppEditorButton(label = "Save changes", icon = AppIcons.Done, onClick = {})
                }
                Divider(color = AppTheme.colors.border)
                AppEditorTopAppBar(title = "New task", onBack = {}, backEnabled = true) {
                    AppEditorButton(label = "Create task", icon = AppIcons.Add, onClick = {}, enabled = false)
                }
            }
        }
    }
}

@Preview(name = "Compact toolbars", widthDp = 400)
@Composable
private fun AppTopAppBarPreview() {
    AppTheme(darkTheme = false) {
        Surface(color = AppTheme.colors.surface) {
            Column {
                AppTopAppBar(title = "Settings", onBack = {})
                Divider(color = AppTheme.colors.border)
                AppTopAppBar(
                    title = "Tasks",
                    onBack = {},
                    titleSpacing = 4.dp,
                    subtitle = {
                        Text(text = "4 tasks", style = AppTheme.typography.small, color = AppTheme.colors.muted)
                    },
                ) {
                    IconButton(onClick = {}) {
                        Icon(imageVector = AppIcons.Add, contentDescription = "Add task")
                    }
                }
            }
        }
    }
}

@Preview(name = "Loading and retry states", widthDp = 360)
@Composable
private fun AppFeedbackPreview() {
    AppTheme(darkTheme = false) {
        Surface(color = AppTheme.colors.surface) {
            Column {
                AppLoading(modifier = Modifier.height(height = 104.dp))
                Divider(color = AppTheme.colors.border)
                AppLoadError(message = "Couldn't load tasks.", onRetry = {})
            }
        }
    }
}
