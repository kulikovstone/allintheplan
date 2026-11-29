package com.allintheplan.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.allintheplan.ui.theme.AppTheme

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AppOptionSwitch(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    minHeight: Dp = 48.dp,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = minHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(weight = 1f),
            style = AppTheme.typography.body,
            color = AppTheme.colors.text,
        )
        CompositionLocalProvider(value = LocalMinimumInteractiveComponentEnforcement provides false) {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.semantics { contentDescription = label },
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = AppTheme.colors.accent,
                    checkedTrackColor = AppTheme.colors.accent,
                    uncheckedThumbColor = AppTheme.colors.muted,
                    uncheckedTrackColor = AppTheme.colors.muted,
                ),
            )
        }
    }
}
