package com.glassos.launcher.ui.components

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassos.launcher.ui.theme.GlassTokens
import com.glassos.launcher.ui.theme.liquidGlassSurface

@Composable
fun ControlPanelSheet(
    brightness: Float,
    onBrightnessChange: (Float) -> Unit,
    onOpenWallpaperPicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    val maxVol = remember {
        audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    }
    var volume by remember {
        mutableFloatStateOf(
            audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVol
        )
    }
    var flashlightOn by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.22f))
            .clickable(onClick = onDismiss)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(
                    shape = RoundedCornerShape(30.dp),
                    elevation = 18.dp,
                    alphaBoost = 0.80f
                )
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Control Center",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GlassTokens.InkPrimary
                )
                Text(
                    text = "Done",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = GlassTokens.AccentBlue,
                    modifier = Modifier.clickable(onClick = onDismiss)
                )
            }

            // Quick shortcut tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickTile(
                    icon = Icons.Rounded.Wifi,
                    label = "Wi-Fi",
                    active = false,
                    onClick = { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) },
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.Rounded.Bluetooth,
                    label = "Bluetooth",
                    active = false,
                    onClick = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickTile(
                    icon = if (flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    label = "Flashlight",
                    active = flashlightOn,
                    onClick = {
                        flashlightOn = !flashlightOn
                        toggleTorch(context, flashlightOn)
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.Rounded.Wallpaper,
                    label = "Wallpapers",
                    active = false,
                    onClick = {
                        onDismiss()
                        onOpenWallpaperPicker()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Brightness slider
            GlassSliderRow(
                icon = Icons.Rounded.LightMode,
                label = "Brightness",
                value = brightness,
                onValueChange = onBrightnessChange
            )

            // Media Volume slider
            GlassSliderRow(
                icon = Icons.Rounded.VolumeUp,
                label = "Volume",
                value = volume,
                onValueChange = { next ->
                    volume = next
                    val target = (next * maxVol).toInt().coerceIn(0, maxVol)
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                }
            )

            // System Settings shortcut
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.65f))
                    .clickable { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = GlassTokens.InkPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Android & Vivo Settings",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = GlassTokens.InkPrimary
                )
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (active) GlassTokens.AccentBlue else Color.White.copy(alpha = 0.72f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) Color.White else GlassTokens.AccentBlue,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (active) Color.White else GlassTokens.InkPrimary
        )
    }
}

@Composable
private fun GlassSliderRow(
    icon: ImageVector,
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = GlassTokens.InkSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = GlassTokens.InkSecondary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = GlassTokens.AccentBlue,
                inactiveTrackColor = GlassTokens.InkPrimary.copy(alpha = 0.12f)
            )
        )
    }
}

private fun toggleTorch(context: Context, enabled: Boolean) {
    val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
    runCatching {
        val rearCameraId = cameraManager.cameraIdList.firstOrNull() ?: return
        cameraManager.setTorchMode(rearCameraId, enabled)
    }
}
