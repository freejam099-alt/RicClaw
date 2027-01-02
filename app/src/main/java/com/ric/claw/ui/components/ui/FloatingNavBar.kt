package com.ric.claw.ui.components.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ric.claw.Screen
import com.ric.claw.lib.ui.icon.ClayIcon
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.BubbleChat
import me.rerere.hugeicons.stroke.Database02
import me.rerere.hugeicons.stroke.McpServer
import me.rerere.hugeicons.stroke.Settings03
import me.rerere.hugeicons.stroke.SlidersHorizontal

private class NavTab(val label: String, val icon: ImageVector, val screen: Screen?)

// screen == null berarti tab Chat (akar back stack)
private val tabs = listOf(
    NavTab("Chat", HugeIcons.BubbleChat, null),
    NavTab("MCP", HugeIcons.McpServer, Screen.SettingMcp),
    NavTab("Backup", HugeIcons.Database02, Screen.Backup),
    NavTab("Preferensi", HugeIcons.SlidersHorizontal, Screen.SettingPreferences),
    NavTab("Settings", HugeIcons.Settings03, Screen.Setting),
)

fun isNavBarScreen(screen: Any?) = screen is Screen.Chat || tabs.any { it.screen != null && it.screen == screen }

@Composable
fun FloatingNavBar(current: Any?, onSelect: (Screen?) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            // inset sistem: otomatis beda antara navigasi 3 tombol dan gesture
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .widthIn(max = 480.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 8.dp,
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(64.dp).padding(5.dp)) {
            val itemWidth = maxWidth / tabs.size
            val itemPx = with(LocalDensity.current) { itemWidth.toPx() }
            val selectedIndex = tabs.indexOfFirst {
                if (it.screen == null) current is Screen.Chat else current == it.screen
            }.coerceAtLeast(0)
            var dragX by remember { mutableStateOf<Float?>(null) }
            val hovered = dragX?.let { (it / itemPx).toInt().coerceIn(0, tabs.lastIndex) } ?: selectedIndex
            val pillX by animateDpAsState(
                itemWidth * hovered,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "pill",
            )
            val select by rememberUpdatedState(onSelect)
            val selectedNow by rememberUpdatedState(selectedIndex)

            Box(
                Modifier
                    .offset(x = pillX)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
            )
            Row(
                Modifier
                    .fillMaxSize()
                    // geser jari di navbar: pill mengikuti, halaman pindah saat dilepas
                    .pointerInput(itemPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragX = it.x },
                            onDragCancel = { dragX = null },
                            onDragEnd = {
                                val index = dragX?.let { (it / itemPx).toInt().coerceIn(0, tabs.lastIndex) }
                                dragX = null
                                if (index != null && index != selectedNow) select(tabs[index].screen)
                            },
                        ) { change, _ -> dragX = change.position.x }
                    },
            ) {
                tabs.forEachIndexed { index, tab ->
                    val scale by animateFloatAsState(
                        if (index == hovered) 1.12f else 1f,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "icon",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .selectable(selected = index == selectedIndex, role = Role.Tab) { onSelect(tab.screen) },
                        contentAlignment = Alignment.Center,
                    ) {
                        ClayIcon(tab.icon, tab.label, Modifier.size(34.dp).scale(scale))
                    }
                }
            }
        }
    }
}
