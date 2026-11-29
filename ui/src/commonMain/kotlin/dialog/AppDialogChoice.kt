package com.allintheplan.ui.dialog

data class AppDialogChoice(val label: String, val onClick: () -> Unit, val destructive: Boolean = false)
