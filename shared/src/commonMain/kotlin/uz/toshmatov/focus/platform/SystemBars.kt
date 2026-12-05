package uz.toshmatov.focus.platform

import androidx.compose.runtime.Composable

/**
 * Platform effect to synchronize system status bars and navigation bars
 * transparently across Android and iOS, enabling edge-to-edge full screen experience.
 */
@Composable
expect fun SystemBarsEffect(isDark: Boolean, followSystem: Boolean)
