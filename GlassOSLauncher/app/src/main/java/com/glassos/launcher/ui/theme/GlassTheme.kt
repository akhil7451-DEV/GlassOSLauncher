package com.glassos.launcher.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object GlassTokens {
    val InkPrimary = Color(0xFF0F172A)
    val InkSecondary = Color(0xFF475569)
    val AccentBlue = Color(0xFF0071E3)
    val GlassWhiteHigh = Color(0xB8FFFFFF)
    val GlassWhiteMid = Color(0x88FFFFFF)
    val GlassWhiteSoft = Color(0x5CEBF4FF)
    val BorderGlossTop = Color(0xEBFFFFFF)
    val BorderGlossBottom = Color(0x66FFFFFF)
    val ShadowTint = Color(0x241E3A5F)

    val SquircleIcon: Shape = RoundedCornerShape(percent = 26)
    val SquircleCard: Shape = RoundedCornerShape(24.dp)
    val SquircleDock: Shape = RoundedCornerShape(30.dp)
    val SquircleSheet: Shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
}

data class PastelWallpaper(
    val id: String,
    val title: String,
    val subtitle: String,
    val colors: List<Color>,
    val accent: Color
)

val BuiltInWallpapers = listOf(
    PastelWallpaper(
        id = "sky-aurora",
        title = "Sky Aurora",
        subtitle = "Glacier blue & pearl",
        colors = listOf(Color(0xFFF1F7FF), Color(0xFFCFE6FF), Color(0xFFBDEAF0)),
        accent = Color(0xFF0071E3)
    ),
    PastelWallpaper(
        id = "peach-cloud",
        title = "Peach Cloud",
        subtitle = "Warm cream & lavender",
        colors = listOf(Color(0xFFFFF6ED), Color(0xFFFDE1CD), Color(0xFFE7DAF8)),
        accent = Color(0xFFC95C2E)
    ),
    PastelWallpaper(
        id = "mint-breeze",
        title = "Mint Breeze",
        subtitle = "Seafoam & alabaster",
        colors = listOf(Color(0xFFF2FCF8), Color(0xFFC9EFE2), Color(0xFFD6E6F2)),
        accent = Color(0xFF127A66)
    ),
    PastelWallpaper(
        id = "iris-mist",
        title = "Iris Mist",
        subtitle = "Periwinkle & blush",
        colors = listOf(Color(0xFFF4F2FF), Color(0xFFDFDFFD), Color(0xFFF8DDE7)),
        accent = Color(0xFF4C57C5)
    ),
    PastelWallpaper(
        id = "morning-dew",
        title = "Morning Dew",
        subtitle = "Crisp sky wash",
        colors = listOf(Color(0xFFF7FAFF), Color(0xFFE1EEFC), Color(0xFFD8F0EB)),
        accent = Color(0xFF1D6EC2)
    ),
    PastelWallpaper(
        id = "champagne-air",
        title = "Champagne Air",
        subtitle = "Sunlight & rose mist",
        colors = listOf(Color(0xFFFDFBF6), Color(0xFFF9E9EC), Color(0xFFEAF0FA)),
        accent = Color(0xFF8D5B34)
    )
)

/**
 * Applies a frosted translucent Light Apple Liquid Glass card surface.
 * On Android 12+ (API 31+) hardware blur can be paired on background layers;
 * on API 26–30 it falls back cleanly to a layered specular translucent fill.
 */
fun Modifier.liquidGlassSurface(
    shape: Shape = GlassTokens.SquircleCard,
    elevation: Dp = 10.dp,
    alphaBoost: Float = 0.68f
): Modifier = this
    .shadow(elevation, shape, ambientColor = GlassTokens.ShadowTint, spotColor = GlassTokens.ShadowTint)
    .clip(shape)
    .background(
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = (alphaBoost + 0.14f).coerceAtMost(0.92f)),
                Color.White.copy(alpha = alphaBoost.coerceIn(0.32f, 0.85f))
            )
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            colors = listOf(GlassTokens.BorderGlossTop, GlassTokens.BorderGlossBottom)
        ),
        shape = shape
    )

fun Modifier.safeGlassBlur(radius: Dp, enabled: Boolean): Modifier =
    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.blur(radius)
    } else {
        this
    }

private val GlassLightColors = lightColorScheme(
    primary = GlassTokens.AccentBlue,
    onPrimary = Color.White,
    background = Color(0xFFF2F6FC),
    onBackground = GlassTokens.InkPrimary,
    surface = Color.White,
    onSurface = GlassTokens.InkPrimary
)

@Composable
fun GlassOSTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GlassLightColors,
        content = content
    )
}
