package com.glassos.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassos.launcher.data.AppEntry
import com.glassos.launcher.data.IconFrameStyle
import com.glassos.launcher.ui.theme.GlassTokens

@Composable
fun GlassIconTile(
    app: AppEntry,
    frameStyle: IconFrameStyle,
    showLabel: Boolean,
    onClick: () -> Unit,
    iconSize: Dp = 58.dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val frameModifier = when (frameStyle) {
            IconFrameStyle.FROSTED -> Modifier
                .clip(GlassTokens.SquircleIcon)
                .background(Color.White.copy(alpha = 0.62f))
                .border(1.dp, Color.White.copy(alpha = 0.88f), GlassTokens.SquircleIcon)
                .padding(5.dp)

            IconFrameStyle.CRYSTAL -> Modifier
                .clip(GlassTokens.SquircleIcon)
                .background(Color.White.copy(alpha = 0.25f))
                .border(
                    1.2.dp,
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.96f), Color.White.copy(alpha = 0.4f))
                    ),
                    GlassTokens.SquircleIcon
                )
                .padding(4.dp)

            IconFrameStyle.TINTED -> Modifier
                .clip(GlassTokens.SquircleIcon)
                .background(Color(0x55DCEBFF))
                .border(1.dp, Color.White.copy(alpha = 0.82f), GlassTokens.SquircleIcon)
                .padding(5.dp)

            IconFrameStyle.NONE -> Modifier
        }

        Box(
            modifier = Modifier
                .size(iconSize)
                .then(frameModifier),
            contentAlignment = Alignment.Center
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.label,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(GlassTokens.SquircleIcon)
                )
            } else {
                Text(
                    text = app.label.take(1).uppercase(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GlassTokens.InkPrimary
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Medium,
                color = GlassTokens.InkPrimary.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 72.dp)
            )
        }
    }
}
