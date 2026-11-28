package com.mkulikov.taskb.ui.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mkulikov.taskb.ui.resources.*
import com.mkulikov.taskb.ui.theme.TaskBTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MissingDeviceLayout() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = TaskBTheme.colors.surface)
            .padding(all = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(resource = Res.string.missing_device_layout),
            color = TaskBTheme.colors.secondary,
            style = TaskBTheme.typography.body,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(widthDp = 400, heightDp = 720)
@Composable
private fun MissingDeviceLayoutPreview() {
    TaskBTheme { MissingDeviceLayout() }
}
