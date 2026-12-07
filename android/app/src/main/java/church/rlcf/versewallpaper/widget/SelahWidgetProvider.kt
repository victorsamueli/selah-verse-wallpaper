package church.rlcf.versewallpaper.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import church.rlcf.versewallpaper.MainActivity
import church.rlcf.versewallpaper.R
import church.rlcf.versewallpaper.data.OutputMode
import church.rlcf.versewallpaper.data.UserPreferences
import church.rlcf.versewallpaper.data.VerseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class SelahWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                UserPreferences(appContext).setWasWidgetPlaced(true)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferences(appContext)
                val current = prefs.current()
                prefs.setOutputMode(
                    OutputMode.fromFlags(
                        wallpaperEnabled = current.outputMode.isWallpaperEnabled,
                        widgetEnabled = false,
                    ),
                )
                prefs.setWasWidgetPlaced(false)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        suspend fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, SelahWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                updateWidgets(context, manager, ids)
            }
        }

        fun hasPlacedWidgets(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context)
            return manager.getAppWidgetIds(ComponentName(context, SelahWidgetProvider::class.java))
                .isNotEmpty()
        }

        fun requestPinWidget(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, SelahWidgetProvider::class.java)
            return manager.requestPinAppWidget(provider, null, null)
        }

        private suspend fun updateWidgets(
            context: Context,
            manager: AppWidgetManager,
            appWidgetIds: IntArray,
        ) {
            val prefs = UserPreferences(context)
            val state = prefs.current()
            if (appWidgetIds.isNotEmpty() && !state.wasWidgetPlaced) {
                prefs.setWasWidgetPlaced(true)
            }
            val repo = VerseRepository(context)
            val verse = repo.getActiveVerse(
                listId = state.selectedListId,
                pinnedVerseId = state.pinnedVerseId,
                cadence = state.scheduleConfig.cadence,
            )

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val clickPending = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val density = context.resources.displayMetrics.density
            for (widgetId in appWidgetIds) {
                val options = manager.getAppWidgetOptions(widgetId)
                val maxWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 300)
                val maxHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 160)
                val wPx = (maxWidthDp * density).roundToInt().coerceIn(480, 960)
                val hPx = (maxHeightDp * density).roundToInt().coerceIn(260, 620)

                val effectiveStyle = if (state.outputMode == OutputMode.WALLPAPER_ONLY) {
                    state.style.copy(widgetCardOpacity = state.style.widgetCardOpacity)
                } else {
                    state.style
                }

                val bitmap = VerseWidgetRenderer.renderWidgetBitmap(
                    context = context,
                    verse = verse,
                    style = effectiveStyle,
                    cadence = state.scheduleConfig.cadence,
                    widthPx = wPx,
                    heightPx = hPx,
                )
                try {
                    val views = RemoteViews(context.packageName, R.layout.widget_selah).apply {
                        setImageViewBitmap(R.id.widget_image, bitmap)
                        setOnClickPendingIntent(R.id.widget_root, clickPending)
                        setContentDescription(R.id.widget_image, "${verse.reference}: ${verse.text}")
                    }
                    manager.updateAppWidget(widgetId, views)
                } finally {
                    bitmap.recycle()
                }
            }
        }
    }
}
