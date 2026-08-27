package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectFileEntity
import com.example.data.model.DeploymentTarget
import com.example.data.model.TechFramework
import com.example.ui.theme.*

@Composable
fun NewProjectDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, prompt: String, framework: TechFramework, target: DeploymentTarget) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var selectedFramework by remember { mutableStateOf(TechFramework.NEXTJS) }
    var selectedTarget by remember { mutableStateOf(DeploymentTarget.CLOUD_RUN) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("new_project_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "New Autonomous App",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Title Input
                Text("Project Name", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)))
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("e.g. AI Workflow Canvas", color = Color(0xFF64748B)) },
                    modifier = Modifier.fillMaxWidth().testTag("new_project_name_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Prompt Input
                Text("Autonomous Prompt Specification", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)))
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text("Describe the full-stack architecture, APIs, UI layout, and database...", color = Color(0xFF64748B), fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("new_project_prompt_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Prompt Presets
                Text("PRESET INSPIRATIONS:", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 10.sp))
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PresetChip("🚀 E-Commerce Store") {
                        title = "Next.js E-Commerce Hub"
                        prompt = "Build an autonomous E-Commerce storefront with Stripe Checkout, cart state, inventory DB, and Docker deploy"
                        selectedFramework = TechFramework.NEXTJS
                    }
                    PresetChip("⚡ AI Agent Graph") {
                        title = "Multi-Agent Workflow Studio"
                        prompt = "Create a multi-agent autonomous graph orchestrator with Gemini model routing and FastAPI"
                        selectedFramework = TechFramework.FASTAPI_VUE
                    }
                    PresetChip("📱 Jetpack Fitness") {
                        title = "Fitness Tracker Mobile"
                        prompt = "Build a modern Jetpack Compose Android fitness tracker with Room DB persistence and daily progress metrics"
                        selectedFramework = TechFramework.KOTLIN_ANDROID
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tech Framework Selector
                Text("Tech Stack Framework", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)))
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TechFramework.values().forEach { fw ->
                        val isSelected = fw == selectedFramework
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) NeonIndigo.copy(alpha = 0.25f) else ObsidianSurfaceVariant)
                                .clickable { selectedFramework = fw }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedFramework = fw },
                                colors = RadioButtonDefaults.colors(selectedColor = ElectricCyan)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(fw.displayName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(fw.description, color = Color(0xFF94A3B8), fontSize = 10.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        onCreate(title, prompt, selectedFramework, selectedTarget)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("create_project_confirm_button")
                ) {
                    Text("Initialize Autonomous Project", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PresetChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianSurfaceVariant)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(label, color = ElectricCyanLight, fontSize = 11.sp)
    }
}

@Composable
fun EnvVarsDialog(
    project: ProjectEntity?,
    onDismiss: () -> Unit
) {
    val secrets = listOf(
        Pair("GEMINI_API_KEY", "AI Studio Secret Injected (Active)"),
        Pair("DATABASE_URL", "postgresql://postgres:***@db:5432/app"),
        Pair("JWT_SECRET", "autobuilder-prod-token-99"),
        Pair("NODE_ENV", "production"),
        Pair("PORT", "3000")
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Environment Secrets (.env)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Environment variables configured securely via AI Studio Secrets Gradle & container runtime.", color = Color(0xFF94A3B8), fontSize = 11.sp)

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    secrets.forEach { (k, v) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ObsidianSurfaceVariant)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(k, color = ElectricCyanLight, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(v, color = Color(0xFFCBD5E1), fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonIndigo),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Close Secrets Inspector")
                }
            }
        }
    }
}

@Composable
fun ExportDialog(
    project: ProjectEntity?,
    files: List<ProjectFileEntity>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    val gitCliScript = """
# Clone and run Autonomous App:
git clone https://github.com/autobuilder-ai/${project?.title?.lowercase()?.replace(" ", "-") ?: "app"}.git
cd ${project?.title?.lowercase()?.replace(" ", "-") ?: "app"}
npm install
npm run dev
# Live at http://localhost:3000
""".trimIndent()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Workspace Code", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Total Files: ${files.size} modules compiled and ready for production packaging.", color = Color(0xFFCBD5E1), fontSize = 12.sp)

                Spacer(modifier = Modifier.height(14.dp))

                Text("GITHUB CLI LAUNCH SCRIPT:", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold, fontSize = 10.sp))
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF060910))
                        .padding(10.dp)
                ) {
                    Text(gitCliScript, color = EmeraldSuccess, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val fullCode = files.joinToString("\n\n// ===== FILE: ") { it.filePath + " =====\n" + it.content }
                            clipboard.setPrimaryClip(ClipData.newPlainText("Project Code", fullCode))
                            copied = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonIndigo),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (copied) "✓ Code Copied!" else "Copy All Code", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Done", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
