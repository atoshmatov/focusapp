package uz.toshmatov.focus.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import uz.toshmatov.focus.domain.widget.HomeWidgetHabitActions
import uz.toshmatov.focus.domain.widget.HomeWidgetSnapshot
import uz.toshmatov.focus.platform.AndroidPlatformContext

/** Tick (or untick) one habit straight from the widget; works with the app process cold, then redraws every widget. */
class ToggleHabitAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val habitId = parameters[HabitIdKey] ?: return
        AndroidPlatformContext.init(context)
        val wasDone = HomeWidgetSnapshot.loadForToday()?.habits?.firstOrNull { it.id == habitId }?.done ?: false
        HomeWidgetHabitActions.setDone(habitId, done = !wasDone)
        refreshHomeWidgets(context)
    }

    companion object {
        val HabitIdKey = ActionParameters.Key<String>("habitId")
    }
}
