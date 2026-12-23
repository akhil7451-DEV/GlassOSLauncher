package com.glassos.launcher.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.glassos.launcher.data.AppEntry
import com.glassos.launcher.data.IconFrameStyle
import com.glassos.launcher.ui.theme.GlassTokens
import com.glassos.launcher.ui.theme.liquidGlassSurface

@Composable
fun GlassDock(
    apps: List<AppEntry>,
    frameStyle: IconFrameStyle,
    onAppClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = GlassTokens.SquircleDock,
                elevation = 14.dp,
                alphaBoost = 0.62f
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        apps.forEach { app ->
            GlassIconTile(
                app = app,
                frameStyle = frameStyle,
                showLabel = false,
                iconSize = 54.dp,
                onClick = { onAppClick(app) }
            )
        }
    }
}
