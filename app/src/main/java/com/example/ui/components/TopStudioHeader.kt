package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ProjectEntity
import com.example.data.model.ProjectStatus
import com.example.ui.theme.*

@Composable
fun TopStudioHeader(
    project: ProjectEntity?,
    projects: List<ProjectEntity>,
    onSelectProject: (Long) -> Unit,
    onNewProject: () -> Unit,
    onRunAutonomousBuild: () -> Unit,
    isRunningBuild: Boolean,
    onOpenEnvVars: () -> Unit,
    onOpenExport: () -> Unit,
    onDeleteProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showProjectDropdown by remember { mutableStateOf(false) }

    Surface(
        color = ObsidianSurface,
        modifier = modifier
            .fillMaxWidth()
            .testTag("top_studio_header")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Logo & Project Switcher
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(ElectricCyan, NeonIndigo)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = "AutoBuilder Logo",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showProjectDropdown = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("project_selector_button")
                        ) {
                            Column {
                                Text(
                                    text = project?.title ?: "Select Project",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 15.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = project?.framework?.displayName ?: "No framework",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = ElectricCyanLight,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Switch Project",
                                tint = Color(0xFF94A3B8)
                            )
                        }

                        DropdownMenu(
                            expanded = showProjectDropdown,
                            onDismissRequest = { showProjectDropdown = false },
                            modifier = Modifier
                                .background(ObsidianSurfaceVariant)
                                .widthIn(min = 220.dp)
                        ) {
                            Text(
                                text = "WORKSPACES",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                            projects.forEach { p ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = p.title,
                                                color = if (p.id == project?.id) ElectricCyan else Color.White,
                                                fontWeight = if (p.id == project?.id) FontWeight.Bold else FontWeight.Normal
                                            )
                                            Text(
                                                text = p.framework.displayName,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = Color(0xFF64748B),
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    },
                                    onClick = {
                                        onSelectProject(p.id)
                                        showProjectDropdown = false
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (p.id == project?.id) Icons.Default.Check else Icons.Default.Folder,
                                            contentDescription = null,
                                            tint = if (p.id == project?.id) ElectricCyan else Color(0xFF64748B)
                                        )
                                    }
                                )
                            }
                            HorizontalDivider(color = ObsidianBorder)
                            DropdownMenuItem(
                                text = { Text("+ New Autonomous Project", color = ElectricCyanLight) },
                                onClick = {
                                    showProjectDropdown = false
                                    onNewProject()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = ElectricCyanLight)
                                }
                            )
                        }
                    }
                }

                // Right: Action Buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Autonomous Run Button
                    Button(
                        onClick = onRunAutonomousBuild,
                        enabled = !isRunningBuild,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunningBuild) ObsidianSurfaceVariant else NeonIndigo,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("run_autonomous_build_button")
                    ) {
                        if (isRunningBuild) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = ElectricCyan,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Synthesizing...", fontSize = 12.sp)
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Run Build",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Auto-Build", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Env Vars Button
                    IconButton(
                        onClick = onOpenEnvVars,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ObsidianSurfaceVariant)
                            .testTag("env_vars_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Key,
                            contentDescription = "Environment Secrets",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Export Button
                    IconButton(
                        onClick = onOpenExport,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ObsidianSurfaceVariant)
                            .testTag("export_project_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = "Export Code",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // New Project Button
                    IconButton(
                        onClick = onNewProject,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricCyan.copy(alpha = 0.15f))
                            .testTag("new_project_header_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Create Project",
                            tint = ElectricCyanLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Sub-status line
            if (project != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when (project.status) {
                                    ProjectStatus.READY -> EmeraldSuccess
                                    ProjectStatus.GENERATING, ProjectStatus.PLANNING, ProjectStatus.DEPLOYING -> AmberWarning
                                    ProjectStatus.FAILED -> CrimsonError
                                    else -> ElectricCyan
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Status: ${project.status.name}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Branch: ${project.activeBranch}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF64748B),
                            fontSize = 11.sp
                        )
                    )
                    if (project.deployedUrl.isNotBlank()) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Live SSL Active",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = EmeraldSuccess,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
