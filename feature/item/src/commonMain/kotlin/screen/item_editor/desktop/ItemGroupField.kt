package com.allintheplan.feature.item.screen.item_editor.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.allintheplan.feature.group.api.model.Group
import com.allintheplan.feature.item.resources.*
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ItemGroupField(
    group: Group?,
    enabled: Boolean,
    onChooseGroup: () -> Unit,
    onClearGroup: (() -> Unit)?,
    description: String,
    clearDescription: String,
) {
    val groupIcon = if (group == null) AppIcons.Folder else AppIcons.FolderFilled
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(resource = Res.string.group),
            style = AppTheme.typography.label,
            color = AppTheme.colors.text,
            modifier = Modifier.height(height = 18.dp),
        )
        Spacer(modifier = Modifier.height(height = 8.dp))
        ItemSelectionField(
            label = group?.name ?: stringResource(resource = Res.string.no_group),
            icon = groupIcon,
            tint = group?.color?.color ?: AppTheme.colors.muted,
            placeholder = group == null,
            description = description,
            enabled = enabled,
            onClick = onChooseGroup,
            onClear = onClearGroup,
            clearDescription = clearDescription,
            height = 44.dp,
        )
    }
}
