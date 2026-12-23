package com.glassos.launcher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassos.launcher.ui.theme.GlassTokens
import com.glassos.launcher.ui.theme.liquidGlassSurface
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TopGlassWidgets(
    batteryLevel: Int,
    isCharging: Boolean,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timeText = remember(now) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now))
    }
    val dateText = remember(now) {
        SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(Date(now))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Digital Clock + Date glass card
            Column(
                modifier = Modifier
                    .weight(1f)
                    .liquidGlassSurface(shape = RoundedCornerShape(24.dp), alphaBoost = 0.58f)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Text(
                    text = timeText,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-1).sp,
                    color = GlassTokens.InkPrimary
                )
                Text(
                    text = dateText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = GlassTokens.InkSecondary
                )
            }

            // Battery percentage pill
            Column(
                modifier = Modifier
                    .liquidGlassSurface(shape = RoundedCornerShape(24.dp), alphaBoost = 0.58f)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = "Battery",
                    tint = if (isCharging) Color(0xFF0E9F6E) else GlassTokens.AccentBlue,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "$batteryLevel%",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GlassTokens.InkPrimary
                )
            }
        }

        // Quick Search frosted glass bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .liquidGlassSurface(shape = RoundedCornerShape(18.dp), alphaBoost = 0.60f)
                .clickable(onClick = onSearchClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = GlassTokens.InkSecondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Search apps on Vivo V23e…",
                fontSize = 14.sp,
                color = GlassTokens.InkSecondary
            )
        }
    }
}
