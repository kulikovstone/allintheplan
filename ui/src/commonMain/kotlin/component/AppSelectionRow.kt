package com.allintheplan.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.theme.AppTheme

@Composable
fun AppSelectionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    groupColor: androidx.compose.ui.graphics.Color? = null,
    reserveGroupIconSpace: Boolean = false,
    trailingText: String? = null,
    checkAfterLabel: Boolean = false,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height = 63.dp)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .padding(start = 20.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
        ) {
            if (groupColor != null || reserveGroupIconSpace)
                Box(modifier = Modifier.size(size = 28.dp), contentAlignment = Alignment.Center) {
                    if (groupColor != null)
                        Icon(
                            imageVector = AppIcons.FolderFilled,
                            contentDescription = null,
                            tint = groupColor,
                            modifier = Modifier.size(size = 24.dp),
                        )
                }
            Row(
                modifier = Modifier.weight(weight = 1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
            ) {
                Text(
                    text = label,
                    style = AppTheme.typography.section,
                    color = AppTheme.colors.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(weight = 1f, fill = false),
                )
                if (selected && checkAfterLabel) {
                    SelectionCheck()
                }
            }
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    color = AppTheme.colors.muted,
                    style = AppTheme.typography.body,
                    maxLines = 1,
                )
            }
            if (selected && !checkAfterLabel) {
                SelectionCheck()
            }
        }
        Divider(color = AppTheme.colors.border)
    }
}

@Composable
private fun SelectionCheck() {
    Icon(
        imageVector = AppIcons.Done,
        contentDescription = null,
        tint = AppTheme.colors.accent,
        modifier = Modifier.size(size = 24.dp),
    )
}
