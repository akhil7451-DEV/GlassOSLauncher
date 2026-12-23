package com.glassos.launcher.data

import android.content.Context

class LauncherPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("glassos_launcher_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): LauncherSettings {
        val frameName = prefs.getString(KEY_ICON_FRAME, IconFrameStyle.FROSTED.name)
            ?: IconFrameStyle.FROSTED.name
        val frameStyle = runCatching { IconFrameStyle.valueOf(frameName) }
            .getOrDefault(IconFrameStyle.FROSTED)

        return LauncherSettings(
            wallpaperId = prefs.getString(KEY_WALLPAPER, "sky-aurora") ?: "sky-aurora",
            iconFrameStyle = frameStyle,
            dockCount = prefs.getInt(KEY_DOCK_COUNT, 5).coerceIn(4, 5),
            showLabels = prefs.getBoolean(KEY_SHOW_LABELS, true),
            highBlurEnabled = prefs.getBoolean(KEY_HIGH_BLUR, true)
        )
    }

    fun saveSettings(settings: LauncherSettings) {
        prefs.edit()
            .putString(KEY_WALLPAPER, settings.wallpaperId)
            .putString(KEY_ICON_FRAME, settings.iconFrameStyle.name)
            .putInt(KEY_DOCK_COUNT, settings.dockCount.coerceIn(4, 5))
            .putBoolean(KEY_SHOW_LABELS, settings.showLabels)
            .putBoolean(KEY_HIGH_BLUR, settings.highBlurEnabled)
            .apply()
    }

    companion object {
        private const val KEY_WALLPAPER = "wallpaper_id"
        private const val KEY_ICON_FRAME = "icon_frame_style"
        private const val KEY_DOCK_COUNT = "dock_count"
        private const val KEY_SHOW_LABELS = "show_labels"
        private const val KEY_HIGH_BLUR = "high_blur_enabled"
    }
}
