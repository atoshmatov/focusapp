package uz.toshmatov.focus

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

/** True on iOS: lets shared UI pick iOS-style chrome (top bar) vs Material. */
expect val isIosPlatform: Boolean
