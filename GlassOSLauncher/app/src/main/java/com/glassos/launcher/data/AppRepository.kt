package com.glassos.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    suspend fun loadInstalledApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = packageManager.queryIntentActivities(
            launcherIntent,
            PackageManager.MATCH_ALL
        )

        val selfPackage = context.packageName
        val densityPx = (context.resources.displayMetrics.density * 56).toInt().coerceIn(96, 192)

        resolveInfos
            .filter { it.activityInfo.packageName != selfPackage }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val label = info.loadLabel(packageManager).toString().trim()
                val rawIcon = runCatching { info.loadIcon(packageManager) }.getOrNull()
                val bitmap = rawIcon?.toImageBitmap(densityPx)
                val first = label.firstOrNull()?.uppercaseChar() ?: '#'
                val section = if (first in 'A'..'Z') first else '#'

                AppEntry(
                    packageName = info.activityInfo.packageName,
                    activityName = info.activityInfo.name,
                    label = label.ifEmpty { info.activityInfo.packageName },
                    icon = bitmap,
                    sectionKey = section
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun launchApp(entry: AppEntry): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(entry.packageName, entry.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            val fallback = packageManager.getLaunchIntentForPackage(entry.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(fallback); true }.getOrDefault(false)
            } else {
                false
            }
        }
    }

    private fun Drawable.toImageBitmap(sizePx: Int): ImageBitmap {
        if (this is BitmapDrawable && bitmap != null && bitmap.width <= sizePx * 2) {
            return bitmap.asImageBitmap()
        }
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return output.asImageBitmap()
    }
}
