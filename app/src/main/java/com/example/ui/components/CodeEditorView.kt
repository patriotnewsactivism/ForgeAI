package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.generator.DiffEngine
import com.example.data.local.ProjectFileEntity
import com.example.data.model.DiffLineType
import com.example.data.model.DiffStatus
import com.example.ui.theme.*

@Composable
fun CodeEditorView(
    files: List<ProjectFileEntity>,
    activeFile: ProjectFileEntity?,
    onSelectFile: (ProjectFileEntity) -> Unit,
    onSaveFile: (String) -> Unit,
    onAcceptDiff: (ProjectFileEntity) -> Unit,
    onRejectDiff: (ProjectFileEntity) -> Unit,
    onAcceptAllDiffs: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditingMode by remember { mutableStateOf(false) }
    var editableCode by remember(activeFile?.id, activeFile?.content) {
        mutableStateOf(activeFile?.content ?: "")
    }

    val dirtyFiles = files.filter { it.diffStatus != DiffStatus.UNCHANGED }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("code_editor_view")
    ) {
        // File Tabs Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            files.forEach { file ->
                val isSelected = file.id == activeFile?.id
                val fileName = file.filePath.substringAfterLast('/')
                val isModified = file.diffStatus != DiffStatus.UNCHANGED

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) ObsidianSurfaceVariant else Color.Transparent)
                        .clickable {
                            isEditingMode = false
                            onSelectFile(file)
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("file_tab_${file.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                file.filePath.endsWith(".tsx") || file.filePath.endsWith(".ts") -> Icons.Default.Code
                                file.filePath.endsWith(".py") -> Icons.Default.Terminal
                                file.filePath.endsWith(".kt") -> Icons.Default.Android
                                file.filePath.endsWith(".prisma") || file.filePath.endsWith(".sql") -> Icons.Default.Storage
                                file.filePath.endsWith(".yml") || file.filePath.endsWith(".yaml") -> Icons.Default.Settings
                                else -> Icons.Default.Description
                            },
                            contentDescription = null,
                            tint = if (isSelected) ElectricCyan else Color(0xFF64748B),
                            modifier = Modifier.size(14.dp)
                        )

                        Text(
                            text = fileName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        )

                        if (isModified) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(AmberWarning)
                            )
                        }
                    }
                }
            }
        }

        // Diff Acceptance Banner (if active file has diff)
        if (activeFile != null && activeFile.diffStatus != DiffStatus.UNCHANGED) {
            Surface(
                color = ObsidianSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Difference,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cursor AI Diff Proposed",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = AmberWarning,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { onRejectDiff(activeFile) },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonError.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Reject", color = CrimsonError, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onAcceptDiff(activeFile) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Accept Diff", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Editor Toolbar (FilePath Breadcrumb & Edit/Save toggle)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = activeFile?.filePath ?: "No file open",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF94A3B8),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (dirtyFiles.size > 1) {
                    TextButton(
                        onClick = onAcceptAllDiffs,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Accept All (${dirtyFiles.size})", color = EmeraldSuccess, fontSize = 11.sp)
                    }
                }

                if (isEditingMode) {
                    Button(
                        onClick = {
                            onSaveFile(editableCode)
                            isEditingMode = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Save File", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = { isEditingMode = true },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(12.dp), tint = ElectricCyanLight)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit Code", fontSize = 11.sp, color = ElectricCyanLight)
                    }
                }
            }
        }

        HorizontalDivider(color = ObsidianBorder)

        // Code Editor Canvas
        if (activeFile != null) {
            if (isEditingMode) {
                OutlinedTextField(
                    value = editableCode,
                    onValueChange = { editableCode = it },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color(0xFFF1F5F9),
                        unfocusedTextColor = Color(0xFFF1F5F9),
                        cursorColor = ElectricCyan
                    ),
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            } else if (activeFile.diffStatus != DiffStatus.UNCHANGED && activeFile.originalContent.isNotBlank()) {
                // Render Inline Diff View
                val diffLines = DiffEngine.computeDiff(activeFile.originalContent, activeFile.content)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 4.dp)
                ) {
                    itemsIndexed(diffLines) { idx, line ->
                        val bg = when (line.type) {
                            DiffLineType.ADDED -> DiffAddBg
                            DiffLineType.REMOVED -> DiffRemoveBg
                            DiffLineType.SAME -> Color.Transparent
                        }
                        val textColor = when (line.type) {
                            DiffLineType.ADDED -> DiffAddText
                            DiffLineType.REMOVED -> DiffRemoveText
                            DiffLineType.SAME -> Color(0xFFE2E8F0)
                        }
                        val prefix = when (line.type) {
                            DiffLineType.ADDED -> "+ "
                            DiffLineType.REMOVED -> "- "
                            DiffLineType.SAME -> "  "
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bg)
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${line.newLineNumber ?: line.oldLineNumber ?: idx + 1}".padStart(3, ' '),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF64748B),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.width(32.dp)
                            )
                            Text(
                                text = prefix + line.text,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = textColor,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                            )
                        }
                    }
                }
            } else {
                // Syntax Highlighted View
                val lines = activeFile.content.lines()
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 4.dp)
                ) {
                    itemsIndexed(lines) { idx, line ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 1.5.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${idx + 1}".padStart(3, ' '),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF475569),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier.width(32.dp)
                            )
                            Text(
                                text = highlightSyntax(line),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

fun highlightSyntax(line: String): AnnotatedString {
    return buildAnnotatedString {
        var cursor = 0
        val trimmed = line.trimStart()

        if (trimmed.startsWith("//") || trimmed.startsWith("#") || trimmed.startsWith("/*")) {
            append(line)
            addStyle(SpanStyle(color = SyntaxComment), 0, line.length)
            return@buildAnnotatedString
        }

        val keywords = listOf(
            "import", "export", "default", "function", "const", "let", "var", "return", "class", "async", "await",
            "if", "else", "from", "package", "val", "data", "model", "datasource", "generator", "def"
        )

        val words = line.split(Regex("(?<=\\s)|(?=\\s)|(?<=[(),{}:;.])|(?=[(),{}:;.])"))

        words.forEach { token ->
            val start = length
            append(token)
            val end = length

            when {
                token in keywords -> addStyle(SpanStyle(color = SyntaxKeyword, fontWeight = FontWeight.Bold), start, end)
                token.startsWith("\"") || token.startsWith("'") || token.startsWith("`") -> addStyle(SpanStyle(color = SyntaxString), start, end)
                token.toIntOrNull() != null -> addStyle(SpanStyle(color = SyntaxNumber), start, end)
                token.all { it.isUpperCase() } && token.length > 2 -> addStyle(SpanStyle(color = SyntaxType), start, end)
                token.endsWith("()") -> addStyle(SpanStyle(color = SyntaxFunction), start, end)
                else -> addStyle(SpanStyle(color = Color(0xFFF1F5F9)), start, end)
            }
        }
    }
}
