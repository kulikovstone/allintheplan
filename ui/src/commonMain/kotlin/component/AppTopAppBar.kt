package com.allintheplan.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.resources.*
import com.allintheplan.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppTopAppBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backEnabled: Boolean = true,
    backIcon: ImageVector = AppIcons.Back,
    backContentDescription: String = stringResource(resource = Res.string.back),
    titleSpacing: Dp? = null,
    subtitle: @Composable (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 4.dp),
    contentAlpha: Float = ContentAlpha.high,
    actions: @Composable RowScope.() -> Unit = {},
) {
    if (titleSpacing == null) {
        TopAppBar(
            modifier = modifier.height(height = 64.dp),
            backgroundColor = AppTheme.colors.surface,
            contentColor = AppTheme.colors.heading,
            elevation = 0.dp,
            title = {
                Column {
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.h6.copy(fontSize = 22.sp, fontWeight = FontWeight.Normal),
                    )
                    subtitle?.invoke()
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, enabled = backEnabled) {
                    Icon(imageVector = backIcon, contentDescription = backContentDescription)
                }
            },
            actions = actions,
        )
        return
    }
    TopAppBar(
        modifier = modifier.height(height = 64.dp),
        backgroundColor = AppTheme.colors.surface,
        contentColor = AppTheme.colors.heading,
        elevation = 0.dp,
        contentPadding = contentPadding,
    ) {
        CompositionLocalProvider(value = LocalContentAlpha provides contentAlpha) {
            IconButton(onClick = onBack, enabled = backEnabled) {
                Icon(imageVector = backIcon, contentDescription = backContentDescription)
            }
            Spacer(modifier = Modifier.width(width = titleSpacing))
            Column(modifier = Modifier.weight(weight = 1f)) {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.h6.copy(fontSize = 22.sp, fontWeight = FontWeight.Normal),
                )
                subtitle?.invoke()
            }
            actions()
        }
    }
}
