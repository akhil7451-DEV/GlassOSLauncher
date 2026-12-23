package com.glassos.launcher.data

import androidx.compose.ui.graphics.ImageBitmap

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val sectionKey: Char
)

data class AppFolderModel(
    val id: String,
    val name: String,
    val packageNames: List<String>
)

enum class IconFrameStyle(val label: String) {
    FROSTED("Frosted"),
    CRYSTAL("Crystal"),
    TINTED("Tinted"),
    NONE("Pure")
}

data class LauncherSettings(
    val wallpaperId: String = "sky-aurora",
    val iconFrameStyle: IconFrameStyle = IconFrameStyle.FROSTED,
    val dockCount: Int = 5,
    val showLabels: Boolean = true,
    val highBlurEnabled: Boolean = true
)
