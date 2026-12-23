package com.glassos.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassos.launcher.data.AppEntry
import com.glassos.launcher.data.IconFrameStyle
import com.glassos.launcher.ui.theme.GlassTokens
import com.glassos.launcher.ui.theme.liquidGlassSurface
import kotlinx.coroutines.launch

@Composable
fun AppDrawerSheet(
    apps: List<AppEntry>,
    frameStyle: IconFrameStyle,
    onAppClick: (AppEntry) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }

    val letters = remember(filtered) {
        filtered.map { it.sectionKey }.distinct().sorted()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.24f))
            .statusBarsPadding()
            .padding(top = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .liquidGlassSurface(
                    shape = GlassTokens.SquircleSheet,
                    elevation = 20.dp,
                    alphaBoost = 0.80f
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Grab handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(GlassTokens.InkPrimary.copy(alpha = 0.2f))
                    .clickable(onClick = onDismiss)
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Instant search field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.72f))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = GlassTokens.InkSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search ${apps.size} apps…",
                            fontSize = 14.sp,
                            color = GlassTokens.InkSecondary
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 14.sp, color = GlassTokens.InkPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                IconButton(onClick = { if (query.isNotEmpty()) query = "" else onDismiss() }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = GlassTokens.InkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.weight(1f)) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = filtered,
                        key = { "${it.packageName}/${it.activityName}" }
                    ) { app ->
                        GlassIconTile(
                            app = app,
                            frameStyle = frameStyle,
                            showLabel = true,
                            iconSize = 54.dp,
                            onClick = {
                                onAppClick(app)
                                onDismiss()
                            }
                        )
                    }
                }

                // Alphabetical index rail
                Column(
                    modifier = Modifier
                        .width(20.dp)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    letters.forEach { ch ->
                        Text(
                            text = ch.toString(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GlassTokens.AccentBlue,
                            modifier = Modifier.clickable {
                                val index = filtered.indexOfFirst { it.sectionKey == ch }
                                if (index >= 0) {
                                    scope.launch { gridState.animateScrollToItem(index) }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
