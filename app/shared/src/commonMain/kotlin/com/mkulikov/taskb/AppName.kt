package com.mkulikov.taskb

import androidx.compose.runtime.Composable
import com.mkulikov.taskb.app.shared.resources.*
import org.jetbrains.compose.resources.stringResource

val appName: String
    @Composable get() = stringResource(resource = Res.string.taskb)
