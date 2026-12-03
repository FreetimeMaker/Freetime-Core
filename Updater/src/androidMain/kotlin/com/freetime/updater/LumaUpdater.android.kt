package com.freetime.updater

import android.content.Context
import android.os.Build

/**
 * Checks the installed host app, using its actual package name and version
 * code.
 */
suspend fun LumaUpdater.checkInstalledApp(
    context: Context,
    storeId: String,
): UpdateCheck =
    check(storeId, context.packageName, context.installedVersionCode())

/** Checks the installed host app against the configured release source. */
suspend fun AppUpdater.checkInstalledApp(
    context: Context,
    appId: String,
): UpdateCheck =
    check(appId, context.packageName, context.installedVersionCode())

@Suppress("DEPRECATION")
private fun Context.installedVersionCode(): Long {
    val info = packageManager.getPackageInfo(packageName, 0)
    return if (Build.VERSION.SDK_INT >= 28) info.longVersionCode
    else info.versionCode.toLong()
}
