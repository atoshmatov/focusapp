package uz.toshmatov.focus.platform

import uz.toshmatov.focus.domain.widget.HomeWidgetSink
import uz.toshmatov.focus.domain.widget.HomeWidgetSnapshot

/** Saves the snapshot next to the rest of the app data; [AndroidPlatformContext.homeWidgetRefresher] redraws the Glance widget. */
class AndroidHomeWidgetSink : HomeWidgetSink {
    override fun publish(snapshot: HomeWidgetSnapshot) {
        createPlatformKeyValueStorage().putString(HomeWidgetSnapshot.STORAGE_KEY, snapshot.toJson())
        AndroidPlatformContext.homeWidgetRefresher?.invoke()
    }
}

actual fun createPlatformHomeWidgetSink(): HomeWidgetSink = AndroidHomeWidgetSink()
