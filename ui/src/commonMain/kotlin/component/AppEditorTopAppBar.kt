package com.allintheplan.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.resources.*
import com.allintheplan.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppEditorTopAppBar(
    title: String,
    onBack: () -> Unit,
    backEnabled: Boolean,
    height: Dp = 96.dp,
    actions: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(height = height).padding(start = 16.dp, end = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, enabled = backEnabled) {
            Icon(
                imageVector = AppIcons.Back,
                contentDescription = stringResource(resource = Res.string.back),
                tint = AppTheme.colors.heading,
            )
        }
        Spacer(modifier = Modifier.width(width = 8.dp))
        Text(
            text = title,
            modifier = Modifier.weight(weight = 1f).offset(y = (-2).dp),
            style = AppTheme.typography.display,
            color = AppTheme.colors.heading,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}
