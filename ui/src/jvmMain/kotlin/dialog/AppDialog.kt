package com.allintheplan.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.allintheplan.ui.theme.AppTheme

@Composable
actual fun AppDialog(onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false, scrimColor = AppTheme.colors.scrim),
        content = content,
    )
}
