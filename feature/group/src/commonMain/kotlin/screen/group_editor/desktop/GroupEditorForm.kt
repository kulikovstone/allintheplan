package com.allintheplan.feature.group.screen.group_editor.desktop

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.allintheplan.feature.group.resources.*
import com.allintheplan.feature.group.screen.group_editor.GroupEditorActions
import com.allintheplan.feature.group.screen.group_editor.GroupEditorState
import com.allintheplan.ui.component.AppLoadError
import com.allintheplan.ui.component.AppLoading
import com.allintheplan.ui.component.AppTextField
import com.allintheplan.ui.theme.AppColors
import com.allintheplan.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupEditorForm(
    state: GroupEditorState,
    colors: AppColors,
    actions: GroupEditorActions,
    modifier: Modifier,
) {
    when {
        state.isLoading -> AppLoading(modifier = modifier)
        state.loadError != null -> AppLoadError(
            message = stringResource(resource = state.loadError),
            onRetry = actions::retryLoad,
            modifier = modifier,
        )
        else -> Column(
            modifier = modifier
                .verticalScroll(state = rememberScrollState())
                .padding(vertical = 32.dp)
        ) {
            if (!state.isNew) {
                GroupStatistics(statistics = state.statistics, colors = colors)
                Spacer(modifier = Modifier.height(height = 24.dp))
            }
            Text(
                text = stringResource(resource = Res.string.group_name),
                modifier = Modifier.height(height = 18.dp),
                style = AppTheme.typography.label,
                color = colors.text,
            )
            Spacer(modifier = Modifier.height(height = 8.dp))
            AppTextField(
                state = state.name,
                description = stringResource(resource = Res.string.group_name),
                placeholder = stringResource(resource = Res.string.enter_group_name),
                enabled = state.canEdit,
                modifier = Modifier.fillMaxWidth(),
                autoFocus = true,
                onDone = actions::save,
            )
            Spacer(modifier = Modifier.height(height = 24.dp))
            GroupColorPicker(
                selected = state.color,
                colors = colors,
                onSelect = actions::changeColor,
                enabled = state.canEdit,
            )
            if (state.isWriting)
                Text(
                    text = stringResource(resource = if (state.isDeleting) Res.string.deleting else Res.string.saving),
                    style = AppTheme.typography.small,
                    color = colors.muted,
                )
        }
    }
}
