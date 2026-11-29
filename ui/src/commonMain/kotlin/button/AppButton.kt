package com.allintheplan.ui.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.allintheplan.ui.theme.AppTheme

@Composable
fun AppButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minWidth = 58.dp, minHeight = 40.dp),
        enabled = enabled,
        shape = CircleShape,
        elevation = null,
        colors = ButtonDefaults.buttonColors(
            backgroundColor = AppTheme.colors.actionFill,
            contentColor = AppTheme.colors.onAction,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.button.copy(lineHeight = 20.sp, letterSpacing = 0.1.sp),
        )
    }
}

@Preview(name = "Light", group = "AppButton")
@Composable
private fun AppButtonLightPreview() {
    AppButtonPreview(darkTheme = false)
}

@Preview(name = "Dark", group = "AppButton")
@Composable
private fun AppButtonDarkPreview() {
    AppButtonPreview(darkTheme = true)
}

@Composable
private fun AppButtonPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface(color = AppTheme.colors.surface) {
            Row(
                modifier = Modifier.padding(all = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(space = 16.dp),
            ) {
                AppButton(label = "Create", onClick = {})
                AppButton(label = "Create", onClick = {}, enabled = false)
            }
        }
    }
}
