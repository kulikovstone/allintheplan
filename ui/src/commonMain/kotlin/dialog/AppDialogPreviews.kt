package com.allintheplan.ui.dialog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.allintheplan.ui.theme.AppTheme

@Preview(name = "Confirmation dialog", widthDp = 460, heightDp = 208)
@Composable
private fun AppConfirmationDialogPreview() {
    AppDialogPreview(darkTheme = false) {
        AppConfirmationDialog(
            title = "Delete group",
            message = "The group will be deleted. Its tasks will be kept.",
            confirmText = "Delete",
            onConfirm = {},
            onDismiss = {},
        )
    }
}

@Preview(name = "Choice dialog", widthDp = 460, heightDp = 304)
@Composable
private fun AppChoiceDialogPreview() {
    AppDialogPreview(darkTheme = false) {
        AppChoiceDialog(
            title = "Move repeating event",
            message = "Choose which occurrences to move.",
            choices = listOf(
                AppDialogChoice(label = "Only this event", onClick = {}),
                AppDialogChoice(label = "This and following events", onClick = {}),
            ),
            onDismiss = {},
        )
    }
}

@Preview(name = "Destructive choice – compact", widthDp = 320, heightDp = 408)
@Composable
private fun AppDestructiveChoiceDialogPreview() {
    AppDialogPreview(darkTheme = true) {
        AppChoiceDialog(
            title = "Delete repeating task",
            message = "Choose which events to delete. Deleting the entire task also removes its completed history.",
            choices = listOf(
                AppDialogChoice(label = "Only this event", onClick = {}, destructive = true),
                AppDialogChoice(label = "This and following events", onClick = {}, destructive = true),
                AppDialogChoice(label = "Entire task and all events", onClick = {}, destructive = true),
            ),
            onDismiss = {},
        )
    }
}

@Composable
private fun AppDialogPreview(darkTheme: Boolean, content: @Composable () -> Unit) {
    AppTheme(darkTheme = darkTheme) {
        Surface(color = AppTheme.colors.subtle) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}
