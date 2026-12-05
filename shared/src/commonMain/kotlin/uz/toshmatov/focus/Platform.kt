package uz.toshmatov.focus

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
