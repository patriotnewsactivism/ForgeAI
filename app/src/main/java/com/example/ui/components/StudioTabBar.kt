package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.StudioTab

@Composable
fun StudioTabBar(
    selectedTab: StudioTab,
    onTabSelected: (StudioTab) -> Unit,
    dirtyFilesCount: Int = 0,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianBg,
        modifier = modifier
            .fillMaxWidth()
            .testTag("studio_tab_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioTab.values().forEach { tab ->
                val isSelected = tab == selectedTab
                val icon: ImageVector = when (tab) {
                    StudioTab.AGENT -> Icons.Default.AutoFixHigh
                    StudioTab.VOICE -> Icons.Default.GraphicEq
                    StudioTab.COMPOSER -> Icons.Default.SmartToy
                    StudioTab.SCHEMA -> Icons.Default.TableChart
                    StudioTab.API_STUDIO -> Icons.Default.Http
                    StudioTab.CODE -> Icons.Default.Code
                    StudioTab.PREVIEW -> Icons.Default.Visibility
                    StudioTab.DEPLOY -> Icons.Default.CloudUpload
                    StudioTab.CLOUD_SYNC -> Icons.Default.Group
                    StudioTab.TERMINAL -> Icons.Default.Terminal
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) ObsidianSurfaceVariant else Color.Transparent
                        )
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.title,
                            tint = if (isSelected) ElectricCyan else Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        )
                        if (tab == StudioTab.CODE && dirtyFilesCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AmberWarning)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "$dirtyFilesCount diff",
                                    color = Color.Black,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
