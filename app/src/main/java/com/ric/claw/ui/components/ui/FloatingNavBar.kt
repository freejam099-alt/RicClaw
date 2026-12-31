package com.ric.claw.ui.components.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.BubbleChat
import me.rerere.hugeicons.stroke.Database02
import me.rerere.hugeicons.stroke.McpServer
import me.rerere.hugeicons.stroke.Settings03
import me.rerere.hugeicons.stroke.SlidersHorizontal
import com.ric.claw.Screen
import com.ric.claw.lib.ui.icon.ClayIcon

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
        Row(
            modifier = Modifier.fillMaxWidth().height(60.dp).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            tabs.forEach { tab ->
                val selected = if (tab.screen == null) current is Screen.Chat else current == tab.screen
                val pill by animateColorAsState(
                    if (selected) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
                    label = "pill",
                )
                val scale by animateFloatAsState(
                    if (selected) 1.12f else 1f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "icon",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(CircleShape)
                        .selectable(selected = selected, role = Role.Tab) { onSelect(tab.screen) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(color = pill, shape = CircleShape) {
                        ClayIcon(tab.icon, null, Modifier.padding(horizontal = 12.dp, vertical = 2.dp).size(24.dp).scale(scale))
                    }
                    Text(
                        text = tab.label,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
