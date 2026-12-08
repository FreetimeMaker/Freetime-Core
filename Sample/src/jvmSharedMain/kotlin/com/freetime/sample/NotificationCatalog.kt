package com.freetime.sample

import com.freetime.notifications.NotificationConfiguration

internal actual fun notificationCatalogPreview(): String {
    val configuration = NotificationConfiguration()
    return "Local configuration: ${configuration.sources.size} sources, " +
        "${configuration.checkIntervalMinutes} minute interval; not scheduled or started"
}
