package com.allintheplan.feature.hello.api

import androidx.navigation3.runtime.NavKey

data class HelloRoute(val version: String, val initialError: String? = null) : NavKey
