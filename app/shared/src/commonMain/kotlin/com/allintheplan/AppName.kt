package com.allintheplan

import androidx.compose.runtime.Composable
import com.allintheplan.app.shared.resources.*
import org.jetbrains.compose.resources.stringResource

val appName: String
    @Composable get() = stringResource(resource = Res.string.app_name)
