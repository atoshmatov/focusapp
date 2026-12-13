package uz.toshmatov.focus.platform

import kotlinx.serialization.json.Json
import platform.Foundation.NSUserDefaults
import uz.toshmatov.focus.domain.widget.HomeWidgetSink
import uz.toshmatov.focus.domain.widget.HomeWidgetSnapshot

/**
 * Called from Swift (iOSApp.init) with `{ WidgetCenter.shared.reloadAllTimelines() }`: WidgetKit is Swift-only
 * for Kotlin here, so the redraw request goes through this hook.
 */
internal var homeWidgetReloader: (() -> Unit)? = null
    private set

fun registerHomeWidgetReloader(reload: () -> Unit) {
    homeWidgetReloader = reload
}

/**
 * Writes the snapshot JSON into the App Group UserDefaults suite the widget extension reads. Without the App Group
 * capability the suite cannot be opened ([NSUserDefaults] returns null) and the widget simply stays empty.
 */
class IosHomeWidgetSink : HomeWidgetSink {
    override fun publish(snapshot: HomeWidgetSnapshot) {
        val suite = NSUserDefaults(suiteName = HomeWidgetSnapshot.IOS_APP_GROUP)
        suite.setObject(snapshot.toJson(), forKey = HomeWidgetSnapshot.STORAGE_KEY)
        homeWidgetReloader?.invoke()
    }

    /** Ids the widget's tick button queued (JSON array of strings in the App Group); cleared once read. */
    override fun takePendingCompletions(): List<String> {
        val suite = NSUserDefaults(suiteName = HomeWidgetSnapshot.IOS_APP_GROUP)
        val raw = suite.stringForKey(HomeWidgetSnapshot.PENDING_KEY) ?: return emptyList()
        suite.removeObjectForKey(HomeWidgetSnapshot.PENDING_KEY)
        return runCatching { Json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
    }
}

actual fun createPlatformHomeWidgetSink(): HomeWidgetSink = IosHomeWidgetSink()
