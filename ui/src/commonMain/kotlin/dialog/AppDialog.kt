package com.allintheplan.ui.dialog

import androidx.compose.runtime.Composable

@Composable expect fun AppDialog(onDismissRequest: () -> Unit, content: @Composable () -> Unit)
