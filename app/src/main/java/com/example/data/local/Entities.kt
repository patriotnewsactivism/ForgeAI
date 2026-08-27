package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.DeploymentTarget
import com.example.data.model.DiffStatus
import com.example.data.model.ProjectStatus
import com.example.data.model.StepPhase
import com.example.data.model.StepStatus
import com.example.data.model.TechFramework

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val prompt: String,
    val framework: TechFramework,
    val status: ProjectStatus = ProjectStatus.IDLE,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val activeBranch: String = "main",
    val deployedUrl: String = "",
    val deploymentTarget: DeploymentTarget = DeploymentTarget.CLOUD_RUN,
    val envVariablesJson: String = "{\"NODE_ENV\":\"production\",\"PORT\":\"3000\"}"
)

@Entity(tableName = "project_files")
data class ProjectFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val filePath: String,
    val content: String,
    val language: String,
    val isDirty: Boolean = false,
    val lastModified: Long = System.currentTimeMillis(),
    val originalContent: String = "",
    val diffStatus: DiffStatus = DiffStatus.UNCHANGED
)

@Entity(tableName = "plan_steps")
data class PlanStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val stepIndex: Int,
    val phase: StepPhase,
    val title: String,
    val description: String,
    val status: StepStatus = StepStatus.PENDING,
    val toolCall: String = "",
    val outputLog: String = "",
    val executionTimeMs: Long = 0
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val role: String, // "user", "assistant", "system", "tool"
    val content: String,
    val referencedFilesJson: String = "[]",
    val composerAction: String = "PLAN_FEATURE",
    val reasoningTrace: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "deployments")
data class DeploymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val target: DeploymentTarget,
    val status: String, // "LIVE", "BUILDING", "PROVISIONING", "FAILED"
    val liveUrl: String,
    val buildLogs: String,
    val latencyMs: Long,
    val sslStatus: String = "Active (TLS 1.3)",
    val memoryUsage: String = "128MB / 512MB",
    val deployedAt: Long = System.currentTimeMillis()
)
