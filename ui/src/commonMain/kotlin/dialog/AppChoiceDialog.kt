package com.allintheplan.ui.dialog

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.allintheplan.ui.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppChoiceDialog(title: String, message: String, choices: List<AppDialogChoice>, onDismiss: () -> Unit) {
    AppDialogPanel(
        title = title,
        message = message,
        onDismiss = onDismiss,
        actionSpacing = 0.dp,
        actions = { AppDialogAction(label = stringResource(resource = Res.string.cancel), onClick = onDismiss) },
    ) {
        if (choices.isNotEmpty()) {
            Spacer(modifier = Modifier.height(height = 12.dp))
        }
        choices.forEach { choice ->
            AppDialogAction(
                label = choice.label,
                onClick = choice.onClick,
                modifier = Modifier.fillMaxWidth(),
                destructive = choice.destructive,
            )
        }
    }
}
