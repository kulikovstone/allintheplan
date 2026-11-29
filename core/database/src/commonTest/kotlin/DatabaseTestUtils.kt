package com.allintheplan.core.database

internal inline fun <T> AppDatabase.useDatabase(block: (AppDatabase) -> T): T {
    return try {
        block(this)
    } finally {
        close()
    }
}
