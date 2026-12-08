package com.freetime.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/** Host-owned preferences; no persistence or platform-setting detection. */
@Immutable
data class DesignAccessibilitySettings(
    val reduceTransparency: Boolean = false,
    val reduceMotion: Boolean = false,
    val highContrast: Boolean = false,
) {
    /** Reduced motion also avoids changing refraction and backdrop sampling. */
    val glassEffectsEnabled: Boolean
        get() = !reduceTransparency && !reduceMotion && !highContrast
}

val LocalDesignAccessibilitySettings = staticCompositionLocalOf {
    DesignAccessibilitySettings()
}

@Composable
fun ProvideDesignAccessibility(
    settings: DesignAccessibilitySettings,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalDesignAccessibilitySettings provides settings,
        content = content,
    )
}
