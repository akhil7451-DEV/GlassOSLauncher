package com.glassos.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassos.launcher.data.AppEntry
import com.glassos.launcher.data.AppRepository
import com.glassos.launcher.data.LauncherPreferences
import com.glassos.launcher.ui.components.*
import com.glassos.launcher.ui.theme.BuiltInWallpapers
import com.glassos.launcher.ui.theme.GlassOSTheme
import com.glassos.launcher.ui.theme.GlassTokens
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var repository: AppRepository
    private lateinit var preferences: LauncherPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        repository = AppRepository(this)
        preferences = LauncherPreferences(this)

        setContent {
            GlassOSTheme {
                var settings by remember { mutableStateOf(preferences.loadSettings()) }
                var installedApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
                var batteryLevel by remember { mutableIntStateOf(86) }
                var isCharging by remember { mutableStateOf(false) }

                var showDrawer by remember { mutableStateOf(false) }
                var showControlPanel by remember { mutableStateOf(false) }
                var showWallpaperPicker by remember { mutableStateOf(false) }
                var brightness by remember { mutableFloatStateOf(0.82f) }

                val scope = rememberCoroutineScope()

                // Apply live window brightness
                LaunchedEffect(brightness) {
                    val params = window.attributes
                    params.screenBrightness = brightness.coerceIn(0.1f, 1.0f)
                    window.attributes = params
                }

                // Dynamic installed apps + live updates on install/uninstall
                LaunchedEffect(Unit) {
                    installedApps = repository.loadInstalledApps()
                }

                DisposableEffect(Unit) {
                    val pkgReceiver = object : BroadcastReceiver() {
                        override fun onReceive(context: Context?, intent: Intent?) {
                            scope.launch { installedApps = repository.loadInstalledApps() }
                        }
                    }
                    val pkgFilter = IntentFilter().apply {
                        addAction(Intent.ACTION_PACKAGE_ADDED)
                        addAction(Intent.ACTION_PACKAGE_REMOVED)
                        addAction(Intent.ACTION_PACKAGE_CHANGED)
                        addDataScheme("package")
                    }
                    registerReceiver(pkgReceiver, pkgFilter)

                    val batteryReceiver = object : BroadcastReceiver() {
                        override fun onReceive(context: Context?, intent: Intent?) {
                            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                            if (level >= 0 && scale > 0) {
                                batteryLevel = (level * 100) / scale
                            }
                            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                                status == BatteryManager.BATTERY_STATUS_FULL
                        }
                    }
                    registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

                    onDispose {
                        unregisterReceiver(pkgReceiver)
                        unregisterReceiver(batteryReceiver)
                    }
                }

                BackHandler(enabled = showDrawer || showControlPanel || showWallpaperPicker) {
                    showDrawer = false
                    showControlPanel = false
                    showWallpaperPicker = false
                }

                val wallpaper = BuiltInWallpapers.find { it.id == settings.wallpaperId }
                    ?: BuiltInWallpapers.first()

                val dockApps = installedApps.take(settings.dockCount)
                val homeGridApps = installedApps.drop(settings.dockCount).take(12)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(wallpaper.colors))
                        .pointerInput(Unit) {
                            var dragSum = 0f
                            detectVerticalDragGestures(
                                onDragStart = { dragSum = 0f },
                                onVerticalDrag = { _, dragAmount -> dragSum += dragAmount },
                                onDragEnd = {
                                    if (dragSum < -110f) showDrawer = true
                                    else if (dragSum > 110f) showControlPanel = true
                                }
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        TopGlassWidgets(
                            batteryLevel = batteryLevel,
                            isCharging = isCharging,
                            onSearchClick = { showDrawer = true }
                        )

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 22.dp)
                        ) {
                            items(
                                items = homeGridApps,
                                key = { "${it.packageName}/${it.activityName}" }
                            ) { app ->
                                GlassIconTile(
                                    app = app,
                                    frameStyle = settings.iconFrameStyle,
                                    showLabel = settings.showLabels,
                                    onClick = { repository.launchApp(app) }
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Swipe up for apps · Swipe down for controls",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = GlassTokens.InkSecondary.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showDrawer = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            GlassDock(
                                apps = dockApps,
                                frameStyle = settings.iconFrameStyle,
                                onAppClick = { repository.launchApp(it) }
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = showDrawer,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut()
                    ) {
                        AppDrawerSheet(
                            apps = installedApps,
                            frameStyle = settings.iconFrameStyle,
                            onAppClick = { repository.launchApp(it) },
                            onDismiss = { showDrawer = false }
                        )
                    }

                    AnimatedVisibility(
                        visible = showControlPanel,
                        enter = slideInVertically { -it } + fadeIn(),
                        exit = slideOutVertically { -it } + fadeOut()
                    ) {
                        ControlPanelSheet(
                            brightness = brightness,
                            onBrightnessChange = { brightness = it },
                            onOpenWallpaperPicker = { showWallpaperPicker = true },
                            onDismiss = { showControlPanel = false }
                        )
                    }

                    AnimatedVisibility(
                        visible = showWallpaperPicker,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut()
                    ) {
                        WallpaperPickerSheet(
                            settings = settings,
                            onUpdateSettings = { updated ->
                                settings = updated
                                preferences.saveSettings(updated)
                            },
                            onDismiss = { showWallpaperPicker = false }
                        )
                    }
                }
            }
        }
    }
}
