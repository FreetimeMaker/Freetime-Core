package com.freetime.updater

sealed interface UpdateCheck {
    data class Available(
        val versionCode: Long,
        val versionName: String?,
        val downloadUrl: String?,
    ) : UpdateCheck

    data class UpToDate(val latestVersionCode: Long) : UpdateCheck

    data object PackageMismatch : UpdateCheck

    data object MissingVersionCode : UpdateCheck
}

/**
 * Release metadata supplied by a source. A download URL is optional and is not
 * fetched.
 */
data class AndroidRelease(
    val packageName: String?,
    val versionCode: Long?,
    val versionName: String? = null,
    val downloadUrl: String? = null,
)

fun interface AndroidReleaseSource {
    /** Resolve the latest Android release for a provider-specific ID. */
    suspend fun latestRelease(appId: String): AndroidRelease
}

/**
 * Compares Android version codes independently of where release metadata comes
 * from.
 */
class AppUpdater(private val source: AndroidReleaseSource) {
    /**
     * Source errors propagate to the caller; they do not mean the app is up to
     * date.
     */
    suspend fun check(
        appId: String,
        packageName: String,
        installedVersionCode: Long,
    ): UpdateCheck {
        require(appId.isNotBlank()) { "An app ID is required" }
        require(packageName.isNotBlank()) { "A package name is required" }
        require(installedVersionCode > 0) {
            "The installed version code must be positive"
        }

        val release = source.latestRelease(appId)
        if (release.packageName != packageName)
            return UpdateCheck.PackageMismatch
        val latest =
            release.versionCode?.takeIf { it > 0 }
                ?: return UpdateCheck.MissingVersionCode
        return if (latest > installedVersionCode) {
            UpdateCheck.Available(
                latest,
                release.versionName,
                release.downloadUrl,
            )
        } else {
            UpdateCheck.UpToDate(latest)
        }
    }
}
