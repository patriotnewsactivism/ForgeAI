package com.example.data.model

import com.example.data.local.ProjectFileEntity

enum class TechFramework(val displayName: String, val iconName: String, val defaultPort: Int, val description: String) {
    NEXTJS("Next.js 15 Full-Stack", "react", 3000, "React 19, App Router, Server Actions, Tailwind CSS, Prisma ORM"),
    KOTLIN_ANDROID("Jetpack Compose Android", "android", 8080, "Kotlin 2.2, Modern M3 UI, Room DB, Coroutines & Flow"),
    FASTAPI_VUE("FastAPI + Vue 3", "python", 8000, "Python 3.12, Async SQLAlchemy, Vue 3 Pinia, Vite"),
    GO_HTMX("Go Fiber + HTMX", "go", 8080, "Go 1.23, Templ, HTMX, Tailwind, SQLite Embedded"),
    REACT_NATIVE("Expo React Native", "mobile", 8081, "Cross-platform iOS/Android, Expo Router, NativeWind"),
    SPANNERS_REST("Cloud Spanner REST API", "cloud", 5000, "Node.js / Express, Google Cloud Spanner, OpenAPI 3.0")
}

enum class ProjectStatus {
    IDLE,
    PLANNING,
    SCAFFOLDING,
    GENERATING,
    SELF_HEALING,
    TESTING,
    DEPLOYING,
    READY,
    FAILED
}

enum class StepPhase {
    SPEC_DISCOVERY,
    ARCHITECTURE_PLAN,
    SCHEMA_MIGRATION,
    BACKEND_API,
    FRONTEND_COMPONENTS,
    STATE_INTEGRATION,
    CI_CD_TESTS,
    CLOUD_DEPLOYMENT
}

enum class StepStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    FAILED,
    SKIPPED
}

enum class DiffStatus {
    UNCHANGED,
    CREATED,
    MODIFIED,
    DELETED
}

enum class DeploymentTarget(val displayName: String, val defaultProvider: String, val badgeColorHex: Long) {
    CLOUD_RUN("Google Cloud Run", "GCP", 0xFF4285F4),
    VERCEL("Vercel Edge", "Vercel", 0xFF000000),
    RAILWAY("Railway Cloud", "Railway", 0xFF8B5CF6),
    DOCKER("Docker Container", "Docker", 0xFF0284C7),
    FLY_IO("Fly.io Cluster", "Fly.io", 0xFF6366F1)
}

enum class DeploymentStatus {
    QUEUED,
    BUILDING,
    PROVISIONING_SSL,
    HEALTH_CHECK,
    LIVE,
    FAILED,
    ROLLBACK
}

data class DiffLine(
    val type: DiffLineType,
    val oldLineNumber: Int?,
    val newLineNumber: Int?,
    val text: String
)

enum class DiffLineType {
    SAME,
    ADDED,
    REMOVED
}

data class ConsoleLogItem(
    val timestamp: Long = System.currentTimeMillis(),
    val level: LogLevel = LogLevel.INFO,
    val source: String,
    val message: String
)

enum class LogLevel {
    INFO,
    SUCCESS,
    WARNING,
    ERROR,
    COMMAND
}

data class NetworkRequestLog(
    val id: String,
    val method: String,
    val endpoint: String,
    val statusCode: Int,
    val durationMs: Long,
    val requestPayload: String?,
    val responsePayload: String?,
    val timestamp: Long = System.currentTimeMillis()
)

data class StepResult(
    val output: String,
    val executionTimeMs: Long,
    val deployedUrl: String? = null
)

data class ComposerEditResult(
    val reasoning: String,
    val modifiedFiles: List<ProjectFileEntity>
)

enum class GeminiModelChoice(val modelId: String, val displayName: String, val tag: String) {
    GEMINI_3_5_FLASH("gemini-3.5-flash", "Gemini 3.5 Flash", "Ultra-fast"),
    GEMINI_3_1_PRO("gemini-3.1-pro-preview", "Gemini 3.1 Pro", "Deep Reasoning"),
    GEMINI_3_7_FLASH("gemini-3.7-flash", "Gemini 3.7 Flash", "Hybrid Live")
}

// --- Visual Database Schema & ERD Models ---
enum class ColumnType(val typeName: String, val colorHex: Long) {
    UUID("UUID", 0xFF6366F1),
    STRING("VARCHAR(255)", 0xFF06B6D4),
    TEXT("TEXT", 0xFF0EA5E9),
    INT("INTEGER", 0xFF10B981),
    BIGINT("BIGINT", 0xFF059669),
    BOOLEAN("BOOLEAN", 0xFFF59E0B),
    TIMESTAMP("TIMESTAMP", 0xFFEC4899),
    JSONB("JSONB", 0xFF8B5CF6),
    ENUM("ENUM", 0xFFF43F5E)
}

data class ErdColumn(
    val name: String,
    val type: ColumnType,
    val isPrimaryKey: Boolean = false,
    val isNullable: Boolean = false,
    val isUnique: Boolean = false,
    val defaultValue: String? = null,
    val foreignKeyRef: String? = null // e.g. "User.id"
)

data class ErdEntity(
    val id: String,
    val name: String,
    val tableName: String,
    val description: String,
    val columns: List<ErdColumn>,
    val positionX: Float = 0f,
    val positionY: Float = 0f
)

data class ErdRelation(
    val sourceEntity: String,
    val sourceColumn: String,
    val targetEntity: String,
    val targetColumn: String,
    val relationType: String // "1:N", "1:1", "N:M"
)

// --- API Playground Models ---
enum class HttpMethod(val colorHex: Long) {
    GET(0xFF10B981),
    POST(0xFF3B82F6),
    PUT(0xFFF59E0B),
    PATCH(0xFF8B5CF6),
    DELETE(0xFFEF4444)
}

data class ApiHeaderItem(
    val key: String,
    val value: String,
    val enabled: Boolean = true
)

data class ApiRequestModel(
    val id: String = "req_${System.currentTimeMillis()}",
    val name: String,
    val method: HttpMethod = HttpMethod.GET,
    val url: String,
    val headers: List<ApiHeaderItem> = emptyList(),
    val body: String = "",
    val authBearer: String = ""
)

data class ApiResponseModel(
    val statusCode: Int,
    val statusText: String,
    val latencyMs: Long,
    val responseBody: String,
    val headers: Map<String, String> = emptyMap(),
    val sizeBytes: Long = 0,
    val timestamp: Long = System.currentTimeMillis()
)

// --- Voice Architect Models ---
enum class VoiceState {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING
}

data class VoiceTranscriptItem(
    val id: String = "vt_${System.currentTimeMillis()}_${(1000..9999).random()}",
    val speaker: String, // "YOU", "GEMINI_ARCHITECT"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actionSuggested: String? = null // e.g. "SCAFFOLD_ROUTE", "OPTIMIZE_SCHEMA"
)

// --- Cloud User & Sync Models ---
data class CloudUser(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val isAnonymous: Boolean = false
)

enum class CloudSyncState {
    LOCAL_ONLY,
    SYNCING,
    SYNCED,
    ERROR
}

data class TeamMember(
    val email: String,
    val role: String, // "Owner", "Architect", "Reviewer"
    val avatarColor: Long
)

