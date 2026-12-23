package com.glassos.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassos.launcher.data.IconFrameStyle
import com.glassos.launcher.data.LauncherSettings
import com.glassos.launcher.ui.theme.BuiltInWallpapers
import com.glassos.launcher.ui.theme.GlassTokens
import com.glassos.launcher.ui.theme.liquidGlassSurface

@Composable
fun WallpaperPickerSheet(
    settings: LauncherSettings,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.28f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(
                    shape = GlassTokens.SquircleSheet,
                    elevation = 20.dp,
                    alphaBoost = 0.86f
                )
                .clickable(enabled = false) {}
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Launcher Appearance",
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

            Text(
                text = "Pastel & Sky Wallpapers",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = GlassTokens.InkSecondary
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.height(210.dp)
            ) {
                items(BuiltInWallpapers, key = { it.id }) { wp ->
                    val selected = wp.id == settings.wallpaperId
                    Box(
                        modifier = Modifier
                            .height(96.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.verticalGradient(wp.colors))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) wp.accent else Color.White.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onUpdateSettings(settings.copy(wallpaperId = wp.id)) }
                            .padding(10.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            text = wp.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GlassTokens.InkPrimary
                        )
                    }
                }
            }

            Text(
                text = "Icon Glass Frame",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = GlassTokens.InkSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconFrameStyle.entries.forEach { style ->
                    val selected = style == settings.iconFrameStyle
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) GlassTokens.AccentBlue else Color.White.copy(alpha = 0.72f)
                            )
                            .clickable { onUpdateSettings(settings.copy(iconFrameStyle = style)) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = style.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selected) Color.White else GlassTokens.InkPrimary
                        )
                    }
                }
            }
        }
    }
}
