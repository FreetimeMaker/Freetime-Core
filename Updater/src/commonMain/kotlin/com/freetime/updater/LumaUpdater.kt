package com.freetime.updater

import com.freetime.store.LumaStoreApp
import com.freetime.store.LumaStoreClient

/** Checks Android releases from the public Luma Store catalog. */
class LumaUpdater
internal constructor(
    private val getAndroidApp: suspend (String) -> LumaStoreApp,
) {
    constructor() :
        this(
            LumaStoreClient().let { store ->
                { id -> store.getApp(id, platform = "android") }
            },
        )

    private val updater = AppUpdater { id ->
        val app = getAndroidApp(id)
        AndroidRelease(
            app.packageName,
            app.versionCode,
            app.versionName,
            app.downloadUrl,
        )
    }

    /**
     * Network and API errors propagate to the caller; they do not mean the app
     * is up to date.
     */
    suspend fun check(
        storeId: String,
        packageName: String,
        installedVersionCode: Long,
    ): UpdateCheck {
        return updater.check(storeId, packageName, installedVersionCode)
    }
}
