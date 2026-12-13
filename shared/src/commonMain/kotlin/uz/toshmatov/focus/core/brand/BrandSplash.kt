package uz.toshmatov.focus.core.brand

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Launch-screen green (matches Android windowSplashScreenBackground and the iOS LaunchBackground colour). */
val BrandSplashBackground = Color(0xFF244035)

/**
 * First in-app frame while the stored start screen is still being read (a few milliseconds).
 * Deliberately STATIC: it must look exactly like the system launch screen (same colour, same mark size,
 * centred) so there is no jump; the Grow animation plays afterwards on the onboarding greeting.
 * Never delays the app: it disappears the moment the start destination is known.
 */
@Composable
fun BrandSplash(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(BrandSplashBackground), contentAlignment = Alignment.Center) {
        // 170dp mark == iOS launch-logo (161x180pt image) == Android 288dp splash icon's visible mark.
        TomatreeMark(size = 170.dp)
    }
}
