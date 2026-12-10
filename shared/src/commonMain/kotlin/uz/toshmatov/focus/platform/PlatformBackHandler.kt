package uz.toshmatov.focus.platform

import androidx.compose.runtime.Composable

/** System Back interception. No-op on iOS (no hardware/system back button). */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
