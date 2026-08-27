package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.example.data.generator.ErdEngine
import com.example.data.local.ProjectEntity
import com.example.data.model.ColumnType
import com.example.data.model.ErdColumn
import com.example.data.model.ErdEntity
import com.example.data.model.TechFramework
import com.example.ui.theme.*

enum class SchemaViewMode {
    VISUAL_ERD,
    PRISMA_CODE,
    SQL_DDL
}

@Composable
fun DatabaseErdView(
    project: ProjectEntity?,
    onApplyMigrationToFile: (String, String) -> Unit,
    onNotification: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val framework = project?.framework ?: TechFramework.NEXTJS

    var viewMode by remember { mutableStateOf(SchemaViewMode.VISUAL_ERD) }
    var entities by remember(project?.id) { mutableStateOf(ErdEngine.getDefaultSchemaFor(framework)) }
    var showAddEntityDialog by remember { mutableStateOf(false) }
    var selectedEntityForColumn by remember { mutableStateOf<ErdEntity?>(null) }

    val relations = remember(entities) { ErdEngine.getRelationsFor(entities) }
    val prismaCode = remember(entities) { ErdEngine.exportToPrisma(entities) }
    val sqlDdlCode = remember(entities) { ErdEngine.exportToSql(entities) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(14.dp)
            .testTag("database_erd_view")
    ) {
        // Top Toolbar
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianCard),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // View Mode Tabs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SchemaViewTab(
                        title = "Visual ERD",
                        isSelected = viewMode == SchemaViewMode.VISUAL_ERD,
                        onClick = { viewMode = SchemaViewMode.VISUAL_ERD }
                    )
                    SchemaViewTab(
                        title = "Prisma",
                        isSelected = viewMode == SchemaViewMode.PRISMA_CODE,
                        onClick = { viewMode = SchemaViewMode.PRISMA_CODE }
                    )
                    SchemaViewTab(
                        title = "SQL DDL",
                        isSelected = viewMode == SchemaViewMode.SQL_DDL,
                        onClick = { viewMode = SchemaViewMode.SQL_DDL }
                    )
                }

                // Add Entity & Sync Migration Actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showAddEntityDialog = true },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ObsidianSurfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Entity",
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Button(
                        onClick = {
                            val code = if (framework == TechFramework.KOTLIN_ANDROID) sqlDdlCode else prismaCode
                            val targetPath = if (framework == TechFramework.KOTLIN_ANDROID) "db/schema.sql" else "prisma/schema.prisma"
                            onApplyMigrationToFile(targetPath, code)
                            onNotification("Applied schema migration to $targetPath")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("apply_migration_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Migrate",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Apply Migration", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Content Area
        when (viewMode) {
            SchemaViewMode.VISUAL_ERD -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        // Relations Summary Pill
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${entities.size} Entities • ${relations.size} Relational Foreign Keys",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 11.sp
                                    )
                                )
                                Text(
                                    text = "PostgreSQL / Prisma Engine",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ElectricCyan,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    items(entities, key = { it.id }) { entity ->
                        ErdEntityCard(
                            entity = entity,
                            onAddColumnClick = { selectedEntityForColumn = entity },
                            onDeleteEntity = {
                                entities = entities.filter { it.id != entity.id }
                                onNotification("Removed entity '${entity.name}'")
                            }
                        )
                    }
                }
            }

            SchemaViewMode.PRISMA_CODE -> {
                SchemaCodeViewer(
                    code = prismaCode,
                    language = "prisma",
                    onCopy = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Prisma Schema", prismaCode)
                        clipboard.setPrimaryClip(clip)
                        onNotification("Copied Prisma schema to clipboard!")
                    }
                )
            }

            SchemaViewMode.SQL_DDL -> {
                SchemaCodeViewer(
                    code = sqlDdlCode,
                    language = "sql",
                    onCopy = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("SQL DDL", sqlDdlCode)
                        clipboard.setPrimaryClip(clip)
                        onNotification("Copied SQL DDL to clipboard!")
                    }
                )
            }
        }
    }

    // Add Entity Dialog
    if (showAddEntityDialog) {
        var newEntityName by remember { mutableStateOf("") }
        var newTableName by remember { mutableStateOf("") }
        var newEntityDesc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddEntityDialog = false },
            title = { Text("Add Database Entity / Table", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newEntityName,
                        onValueChange = {
                            newEntityName = it
                            if (newTableName.isBlank()) newTableName = it.lowercase() + "s"
                        },
                        label = { Text("Entity Name (e.g. Invoice, Subscription)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newTableName,
                        onValueChange = { newTableName = it },
                        label = { Text("Database Table (e.g. invoices)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newEntityDesc,
                        onValueChange = { newEntityDesc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newEntityName.isNotBlank()) {
                            val newEnt = ErdEntity(
                                id = "ent_${System.currentTimeMillis()}",
                                name = newEntityName.trim(),
                                tableName = if (newTableName.isNotBlank()) newTableName.trim() else newEntityName.lowercase() + "s",
                                description = newEntityDesc.ifBlank { "User-defined schema table" },
                                columns = listOf(
                                    ErdColumn("id", ColumnType.UUID, isPrimaryKey = true),
                                    ErdColumn("createdAt", ColumnType.TIMESTAMP, defaultValue = "NOW()")
                                )
                            )
                            entities = entities + newEnt
                            showAddEntityDialog = false
                            onNotification("Added entity '$newEntityName'")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                ) {
                    Text("Create Entity", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEntityDialog = false }) {
                    Text("Cancel", color = Color(0xFF94A3B8))
                }
            },
            containerColor = ObsidianCard
        )
    }

    // Add Column Dialog
    if (selectedEntityForColumn != null) {
        val targetEntity = selectedEntityForColumn!!
        var colName by remember { mutableStateOf("") }
        var colType by remember { mutableStateOf(ColumnType.STRING) }
        var isNullable by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { selectedEntityForColumn = null },
            title = { Text("Add Column to '${targetEntity.name}'", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = colName,
                        onValueChange = { colName = it },
                        label = { Text("Column Name (e.g. status, amount)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Data Type:", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ColumnType.values().forEach { type ->
                            FilterChip(
                                selected = colType == type,
                                onClick = { colType = type },
                                label = { Text(type.typeName, fontSize = 10.sp) }
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = isNullable,
                            onCheckedChange = { isNullable = it }
                        )
                        Text("Nullable Column", color = Color.White, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (colName.isNotBlank()) {
                            val newCol = ErdColumn(
                                name = colName.trim(),
                                type = colType,
                                isNullable = isNullable
                            )
                            entities = entities.map { ent ->
                                if (ent.id == targetEntity.id) {
                                    ent.copy(columns = ent.columns + newCol)
                                } else ent
                            }
                            selectedEntityForColumn = null
                            onNotification("Added column '$colName' to ${targetEntity.name}")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                ) {
                    Text("Add Column", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedEntityForColumn = null }) {
                    Text("Cancel", color = Color(0xFF94A3B8))
                }
            },
            containerColor = ObsidianCard
        )
    }
}

@Composable
fun ErdEntityCard(
    entity: ErdEntity,
    onAddColumnClick: () -> Unit,
    onDeleteEntity: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF334155)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header: Entity Name + Table Name + Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TableChart,
                            contentDescription = "Table",
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = entity.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )
                        Text(
                            text = "table: ${entity.tableName}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onAddColumnClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircleOutline,
                            contentDescription = "Add Column",
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDeleteEntity,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Table",
                            tint = CrimsonError.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Columns List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianSurfaceVariant)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                entity.columns.forEach { col ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (col.isPrimaryKey) {
                                Icon(
                                    imageVector = Icons.Default.VpnKey,
                                    contentDescription = "Primary Key",
                                    tint = AmberWarning,
                                    modifier = Modifier.size(12.dp)
                                )
                            } else if (!col.foreignKeyRef.isNullOrBlank()) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = "Foreign Key",
                                    tint = NeonPurple,
                                    modifier = Modifier.size(12.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.size(12.dp))
                            }

                            Text(
                                text = col.name,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (col.isPrimaryKey) AmberWarning else Color.White,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = if (col.isPrimaryKey) FontWeight.Bold else FontWeight.Normal
                                )
                            )

                            if (!col.foreignKeyRef.isNullOrBlank()) {
                                Text(
                                    text = "→ ${col.foreignKeyRef}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = NeonPurple,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }

                        // Type Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(col.type.colorHex).copy(alpha = 0.2f))
                                .border(1.dp, Color(col.type.colorHex).copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = col.type.typeName,
                                color = Color(col.type.colorHex),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SchemaViewTab(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) ObsidianSurfaceVariant else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isSelected) ElectricCyan else Color(0xFF94A3B8),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp
            )
        )
    }
}

@Composable
fun SchemaCodeViewer(
    code: String,
    language: String,
    onCopy: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AUTO-GENERATED ${language.uppercase()} SPECIFICATION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianCodeEditor)
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = ElectricCyan,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                )
            }
        }
    }
}
