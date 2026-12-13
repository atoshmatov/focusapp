package uz.toshmatov.focus.core.design.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Stratis UI Figma Icons set (Free Community Figma Set: 101:3439).
 * Implemented natively as Compose Multiplatform ImageVectors with zero external dependencies.
 * Clean, lightweight, scalable 24dp vectors with consistent stroke and geometry.
 */
object FocusIcons {

    private fun icon24(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            paths.forEach { pathData ->
                addPath(
                    pathData = PathParser().parsePathString(pathData).toNodes(),
                    fill = SolidColor(Color.Black)
                )
            }
        }.build()

    private fun strokeIcon24(name: String, vararg paths: String, strokeWidth: Float = 2f): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            paths.forEach { pathData ->
                addPath(
                    pathData = PathParser().parsePathString(pathData).toNodes(),
                    fill = null,
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = strokeWidth,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                )
            }
        }.build()

    // 1. Timer / Stopwatch (Stratis UI stopwatch-03 node 101:4964)
    val Timer: ImageVector by lazy {
        strokeIcon24(
            "Timer",
            "M12 21a8 8 0 1 0 0-16 8 8 0 0 0 0 16z",
            "M12 9v4l2.5 2.5",
            "M10 2h4"
        )
    }

    val TimerFilled: ImageVector by lazy {
        icon24(
            "TimerFilled",
            "M12 4a9 9 0 1 0 9 9 9.01 9.01 0 0 0-9-9zm1 9.414V8a1 1 0 0 0-2 0v6a1 1 0 0 0 .293.707l3 3a1 1 0 0 0 1.414-1.414zM9 2h6a1 1 0 0 0 0-2H9a1 1 0 0 0 0 2z"
        )
    }

    // 2. Tasks / Checklist (Stratis UI task-01)
    val Tasks: ImageVector by lazy {
        strokeIcon24(
            "Tasks",
            "M9 11l3 3L22 4",
            "M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"
        )
    }

    val TasksFilled: ImageVector by lazy {
        icon24(
            "TasksFilled",
            "M19 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2zm-8.293 12.707a1 1 0 0 1-1.414 0l-3-3a1 1 0 0 1 1.414-1.414L10 13.586l6.293-6.293a1 1 0 0 1 1.414 1.414z"
        )
    }

    // 3. Shield / App Blocking (Stratis UI shield-01 node 101:3328)
    val Shield: ImageVector by lazy {
        strokeIcon24(
            "Shield",
            "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z",
            "M9 12l2 2 4-4"
        )
    }

    val ShieldFilled: ImageVector by lazy {
        icon24(
            "ShieldFilled",
            "M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5zm-2 15l-4-4 1.41-1.41L10 13.17l6.59-6.59L18 8z"
        )
    }

    // 4. Analytics / Bar Chart (Stratis UI bar-chart-01 node 101:3936)
    val Analytics: ImageVector by lazy {
        strokeIcon24(
            "Analytics",
            "M18 20V10",
            "M12 20V4",
            "M6 20v-6",
            "M3 20h18"
        )
    }

    val AnalyticsFilled: ImageVector by lazy {
        icon24(
            "AnalyticsFilled",
            "M4 20h16a1 1 0 0 0 1-1V5a1 1 0 0 0-1-1H4a1 1 0 0 0-1 1v14a1 1 0 0 0 1 1zm3-7a1 1 0 0 1 1 1v3H6v-3a1 1 0 0 1 1-1zm5-6a1 1 0 0 1 1 1v9h-2V8a1 1 0 0 1 1-1zm5 4a1 1 0 0 1 1 1v5h-2v-5a1 1 0 0 1 1-1z"
        )
    }

    // 5. Settings / Controls (Stratis UI sliders-01)
    val Settings: ImageVector by lazy {
        strokeIcon24(
            "Settings",
            "M4 21v-7",
            "M4 10V3",
            "M12 21v-9",
            "M12 8V3",
            "M20 21v-5",
            "M20 12V3",
            "M1 14h6",
            "M9 8h6",
            "M17 16h6"
        )
    }

    val SettingsFilled: ImageVector by lazy {
        icon24(
            "SettingsFilled",
            "M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58a.49.49 0 0 0 .12-.61l-1.92-3.32a.488.488 0 0 0-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54A.484.484 0 0 0 14 2h-4c-.25 0-.46.18-.49.42l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.63 8.47a.49.49 0 0 0 .12.61l2.03 1.58c-.05.3-.07.63-.07.94s.02.64.07.94l-2.03 1.58a.49.49 0 0 0-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h4c.25 0 .46-.18.49-.42l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32a.49.49 0 0 0-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"
        )
    }

    // 6. Action Controls: Play, Pause, Refresh, Stop, SkipNext
    val Play: ImageVector by lazy {
        icon24(
            "Play",
            "M8.5 6.2c-.8-.5-1.8.1-1.8 1.1v9.4c0 1 1 1.6 1.8 1.1l8.1-4.7c.8-.5.8-1.7 0-2.2L8.5 6.2z"
        )
    }

    val Pause: ImageVector by lazy {
        icon24(
            "Pause",
            "M7 6.5C7 5.7 7.7 5 8.5 5S10 5.7 10 6.5v11c0 .8-.7 1.5-1.5 1.5S7 18.3 7 17.5v-11zm7 0C14 5.7 14.7 5 15.5 5S17 5.7 17 6.5v11c0 .8-.7 1.5-1.5 1.5S14 18.3 14 17.5v-11z"
        )
    }

    val SkipNext: ImageVector by lazy {
        strokeIcon24(
            "SkipNext",
            "M5 6l9 6-9 6V6z",
            "M19 6v12",
            strokeWidth = 2.2f
        )
    }

    val Refresh: ImageVector by lazy {
        strokeIcon24(
            "Refresh",
            "M21 12a9 9 0 1 1-3.32-6.93L21 8",
            "M21 3v5h-5"
        )
    }

    val Stop: ImageVector by lazy {
        strokeIcon24("Stop", "M6 6h12v12H6z")
    }

    val Book: ImageVector by lazy {
        strokeIcon24(
            "Book",
            "M4 19.5A2.5 2.5 0 0 1 6.5 17H20",
            "M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"
        )
    }

    val Code: ImageVector by lazy {
        strokeIcon24(
            "Code",
            "M16 18l6-6-6-6",
            "M8 6l-6 6 6 6"
        )
    }

    val Heart: ImageVector by lazy {
        strokeIcon24(
            "Heart",
            "M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"
        )
    }

    // 7. General UI Icons: Add, Close, Trash, Back, ChevronRight, Check
    val Add: ImageVector by lazy {
        strokeIcon24("Add", "M12 5v14", "M5 12h14")
    }

    val Minus: ImageVector by lazy {
        strokeIcon24("Minus", "M5 12h14")
    }

    val Close: ImageVector by lazy {
        strokeIcon24("Close", "M18 6L6 18", "M6 6l12 12")
    }

    val Back: ImageVector by lazy {
        strokeIcon24("Back", "M19 12H5", "M12 19l-7-7 7-7")
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon24("ChevronRight", "M9 18l6-6-6-6")
    }

    val ChevronLeft: ImageVector by lazy {
        strokeIcon24("ChevronLeft", "M15 18l-6-6 6-6")
    }

    val Check: ImageVector by lazy {
        strokeIcon24("Check", "M20 6L9 17l-5-5")
    }

    val Trash: ImageVector by lazy {
        strokeIcon24(
            "Trash",
            "M3 6h18",
            "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2",
            "M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6",
            "M10 11v6",
            "M14 11v6"
        )
    }

    val Edit: ImageVector by lazy {
        strokeIcon24(
            "Edit",
            "M12 20h9",
            "M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"
        )
    }

    val Sparkle: ImageVector by lazy {
        strokeIcon24(
            "Sparkle",
            "M12 3l2.5 6.5L21 12l-6.5 2.5L12 21l-2.5-6.5L3 12l6.5-2.5z"
        )
    }

    val Flame: ImageVector by lazy {
        strokeIcon24(
            "Flame",
            "M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.07-2.14-.22-4.05 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.15.43-2.29 1-3a2.5 2.5 0 0 0 2.5 2.5z"
        )
    }

    val Clock: ImageVector by lazy {
        strokeIcon24(
            "Clock",
            "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18z",
            "M12 7v5l3 2"
        )
    }

    val Leaf: ImageVector by lazy {
        strokeIcon24(
            "Leaf",
            "M11 20A7 7 0 0 1 4 13c0-6 6-9 16-9 0 10-3 16-9 16z",
            "M4 20c3-6 6-9 10-11"
        )
    }

    val CalendarCheck: ImageVector by lazy {
        strokeIcon24(
            "CalendarCheck",
            "M16 2v4",
            "M8 2v4",
            "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
            "M3 10h18",
            "M9 16l2 2 4-4"
        )
    }

    val Lock: ImageVector by lazy {
        strokeIcon24(
            "Lock",
            "M7 11V7a5 5 0 0 1 10 0v4",
            "M5 11h14a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2z"
        )
    }

    val Globe: ImageVector by lazy {
        strokeIcon24(
            "Globe",
            "M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20z",
            "M2 12h20",
            "M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"
        )
    }

    val Sun: ImageVector by lazy {
        strokeIcon24(
            "Sun",
            "M12 17a5 5 0 1 0 0-10 5 5 0 0 0 0 10z",
            "M12 1v2",
            "M12 21v2",
            "M4.22 4.22l1.42 1.42",
            "M18.36 18.36l1.42 1.42",
            "M1 12h2",
            "M21 12h2",
            "M4.22 19.78l1.42-1.42",
            "M18.36 5.64l1.42-1.42"
        )
    }

    val Moon: ImageVector by lazy {
        strokeIcon24(
            "Moon",
            "M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"
        )
    }

    val DeviceSystem: ImageVector by lazy {
        strokeIcon24(
            "DeviceSystem",
            "M4 4h16a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
            "M12 18v3",
            "M8 21h8"
        )
    }

    val Search: ImageVector by lazy {
        strokeIcon24(
            "Search",
            "M11 19a8 8 0 1 0 0-16 8 8 0 0 0 0 16z",
            "M21 21l-4.35-4.35"
        )
    }

    val Bell: ImageVector by lazy {
        strokeIcon24(
            "Bell",
            "M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9",
            "M13.73 21a2 2 0 0 1-3.46 0"
        )
    }

    val Volume: ImageVector by lazy {
        strokeIcon24(
            "Volume",
            "M11 5L6 9H2v6h4l5 4V5z",
            "M19.07 4.93a10 10 0 0 1 0 14.14",
            "M15.54 8.46a5 5 0 0 1 0 7.07"
        )
    }

    /** [Volume] with the waves replaced by a cross: the sound is muted. */
    val VolumeOff: ImageVector by lazy {
        strokeIcon24(
            "VolumeOff",
            "M11 5L6 9H2v6h4l5 4V5z",
            "M22 9l-6 6",
            "M16 9l6 6"
        )
    }

    val Vibrate: ImageVector by lazy {
        strokeIcon24(
            "Vibrate",
            "M7 5h10a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z",
            "M2 8v8",
            "M22 8v8"
        )
    }

    val EmptyBox: ImageVector by lazy {
        strokeIcon24(
            "EmptyBox",
            "M21 8v13H3V8",
            "M1 3h22v5H1z",
            "M10 12h4"
        )
    }

    val EnergyLow: ImageVector by lazy {
        strokeIcon24(
            "EnergyLow",
            "M12 21a9 9 0 0 1-9-9c0-4.97 4.03-9 9-9 2.5 0 4.75 1.01 6.36 2.64",
            "M12 7v5l3 3"
        )
    }

    val EnergyNormal: ImageVector by lazy {
        strokeIcon24(
            "EnergyNormal",
            "M13 2L3 14h9l-1 8 10-12h-9l1-8z"
        )
    }

    val EnergyHigh: ImageVector by lazy {
        strokeIcon24(
            "EnergyHigh",
            "M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.07-2.14-.22-4.05 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.15.43-2.29 1-3a2.5 2.5 0 0 0 2.5 2.5z",
            "M12 11v5"
        )
    }
}
