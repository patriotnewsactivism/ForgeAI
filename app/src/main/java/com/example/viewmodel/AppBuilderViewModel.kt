package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.generator.AutonomousAppEngine
import com.example.data.generator.DiffEngine
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.repository.ProjectRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class StudioTab(val title: String, val icon: String) {
    AGENT("Agent Plan", "agent"),
    VOICE("Voice Architect", "voice"),
    COMPOSER("Cursor Composer", "composer"),
    SCHEMA("Database ERD", "schema"),
    API_STUDIO("API Playground", "api"),
    CODE("Code & Diffs", "code"),
    PREVIEW("Live Sandbox", "preview"),
    DEPLOY("Cloud Deploy", "deploy"),
    CLOUD_SYNC("Cloud & Team", "cloud"),
    TERMINAL("Console & Logs", "terminal")
}

data class StudioUiState(
    val projects: List<ProjectEntity> = emptyList(),
    val currentProject: ProjectEntity? = null,
    val files: List<ProjectFileEntity> = emptyList(),
    val activeFile: ProjectFileEntity? = null,
    val planSteps: List<PlanStepEntity> = emptyList(),
    val chatMessages: List<ChatMessageEntity> = emptyList(),
    val deployments: List<DeploymentEntity> = emptyList(),
    val currentTab: StudioTab = StudioTab.AGENT,
    val selectedModel: GeminiModelChoice = GeminiModelChoice.GEMINI_3_5_FLASH,
    val isRunningAutonomousBuild: Boolean = false,
    val isComposerLoading: Boolean = false,
    val isDeploying: Boolean = false,
    val composerPrompt: String = "",
    val referencedFiles: List<String> = emptyList(),
    val consoleLogs: List<ConsoleLogItem> = emptyList(),
    val networkLogs: List<NetworkRequestLog> = emptyList(),
    val previewDevice: String = "MOBILE", // MOBILE, TABLET, DESKTOP
    val previewDarkMode: Boolean = true,
    val showNewProjectDialog: Boolean = false,
    val showEnvVarsDialog: Boolean = false,
    val showExportDialog: Boolean = false,
    val notificationMessage: String? = null
)

class AppBuilderViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProjectRepository(AppDatabase.getDatabase(application))

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    init {
        loadProjects()
    }

    private fun loadProjects() {
        viewModelScope.launch {
            repository.allProjects.collect { projectList ->
                _uiState.update { state ->
                    val current = if (state.currentProject != null) {
                        projectList.find { it.id == state.currentProject.id } ?: projectList.firstOrNull()
                    } else {
                        projectList.firstOrNull()
                    }
                    state.copy(projects = projectList, currentProject = current)
                }

                if (projectList.isEmpty()) {
                    // Seed initial demo project if empty
                    createDefaultProject()
                } else if (_uiState.value.currentProject != null) {
                    observeCurrentProjectData(_uiState.value.currentProject!!.id)
                }
            }
        }
    }

    private fun createDefaultProject() {
        viewModelScope.launch {
            val id = repository.createProject(
                title = "Autonomous SaaS Studio",
                prompt = "Build a modern full-stack SaaS platform with Next.js 15, Prisma ORM, real-time analytics dashboard, and Docker container",
                framework = TechFramework.NEXTJS,
                target = DeploymentTarget.CLOUD_RUN
            )
            selectProject(id)
        }
    }

    fun selectProject(projectId: Long) {
        val proj = _uiState.value.projects.find { it.id == projectId }
        _uiState.update { it.copy(currentProject = proj) }
        observeCurrentProjectData(projectId)
    }

    private var filesJob: kotlinx.coroutines.Job? = null
    private var stepsJob: kotlinx.coroutines.Job? = null
    private var chatJob: kotlinx.coroutines.Job? = null
    private var deployJob: kotlinx.coroutines.Job? = null

    private fun observeCurrentProjectData(projectId: Long) {
        filesJob?.cancel()
        stepsJob?.cancel()
        chatJob?.cancel()
        deployJob?.cancel()

        filesJob = viewModelScope.launch {
            repository.getFiles(projectId).collect { filesList ->
                _uiState.update { state ->
                    val active = if (state.activeFile != null) {
                        filesList.find { it.id == state.activeFile.id } ?: filesList.firstOrNull()
                    } else {
                        filesList.firstOrNull()
                    }
                    state.copy(files = filesList, activeFile = active)
                }
            }
        }

        stepsJob = viewModelScope.launch {
            repository.getSteps(projectId).collect { stepsList ->
                _uiState.update { it.copy(planSteps = stepsList) }
            }
        }

        chatJob = viewModelScope.launch {
            repository.getMessages(projectId).collect { msgList ->
                _uiState.update { it.copy(chatMessages = msgList) }
            }
        }

        deployJob = viewModelScope.launch {
            repository.getDeployments(projectId).collect { deployList ->
                _uiState.update { it.copy(deployments = deployList) }
            }
        }
    }

    fun setTab(tab: StudioTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun selectActiveFile(file: ProjectFileEntity) {
        _uiState.update { it.copy(activeFile = file) }
    }

    fun setPreviewDevice(device: String) {
        _uiState.update { it.copy(previewDevice = device) }
    }

    fun togglePreviewDarkMode() {
        _uiState.update { it.copy(previewDarkMode = !it.previewDarkMode) }
    }

    fun updateComposerPrompt(prompt: String) {
        _uiState.update { it.copy(composerPrompt = prompt) }
    }

    fun toggleReferencedFile(filePath: String) {
        _uiState.update { state ->
            val list = state.referencedFiles.toMutableList()
            if (list.contains(filePath)) list.remove(filePath) else list.add(filePath)
            state.copy(referencedFiles = list)
        }
    }

    fun addConsoleLog(source: String, message: String, level: LogLevel = LogLevel.INFO) {
        val item = ConsoleLogItem(source = source, message = message, level = level)
        _uiState.update { it.copy(consoleLogs = it.consoleLogs + item) }
    }

    fun addNetworkLog(method: String, endpoint: String, status: Int, duration: Long, req: String?, res: String?) {
        val log = NetworkRequestLog(
            id = "req_${System.currentTimeMillis()}",
            method = method,
            endpoint = endpoint,
            statusCode = status,
            durationMs = duration,
            requestPayload = req,
            responsePayload = res
        )
        _uiState.update { it.copy(networkLogs = it.networkLogs + log) }
    }

    fun runAutonomousBuild() {
        val project = _uiState.value.currentProject ?: return
        if (_uiState.value.isRunningAutonomousBuild) return

        _uiState.update { it.copy(isRunningAutonomousBuild = true) }
        addConsoleLog("AgentRunner", "Starting Autonomous App Engine for '${project.title}'...", LogLevel.INFO)

        viewModelScope.launch {
            try {
                repository.executeAutonomousPipeline(
                    projectId = project.id,
                    onStepUpdated = { step ->
                        addConsoleLog(
                            source = "AgentTool",
                            message = "[${step.phase.name}] ${step.title} (${step.status.name})",
                            level = if (step.status == StepStatus.COMPLETED) LogLevel.SUCCESS else LogLevel.INFO
                        )
                    },
                    onConsoleLog = { logText ->
                        addConsoleLog("DevServer", logText, LogLevel.COMMAND)
                    }
                )
                _uiState.update {
                    it.copy(
                        isRunningAutonomousBuild = false,
                        notificationMessage = "Autonomous Pipeline Completed! App Ready & Live."
                    )
                }
            } catch (e: Exception) {
                addConsoleLog("AgentRunner", "Error during build: ${e.message}", LogLevel.ERROR)
                _uiState.update {
                    it.copy(
                        isRunningAutonomousBuild = false,
                        notificationMessage = "Build encountered an issue: ${e.message}"
                    )
                }
            }
        }
    }

    fun sendComposerPrompt() {
        val project = _uiState.value.currentProject ?: return
        val prompt = _uiState.value.composerPrompt.trim()
        if (prompt.isBlank() || _uiState.value.isComposerLoading) return

        val referenced = _uiState.value.referencedFiles
        _uiState.update { it.copy(isComposerLoading = true, composerPrompt = "", referencedFiles = emptyList()) }
        addConsoleLog("CursorComposer", "Executing multi-file prompt: '$prompt'", LogLevel.COMMAND)

        viewModelScope.launch {
            try {
                val model = _uiState.value.selectedModel
                val result = repository.sendComposerMessage(project.id, prompt, referenced, model)
                addConsoleLog("CursorComposer", "Diff synthesized by ${model.displayName} across ${result.modifiedFiles.size} files.", LogLevel.SUCCESS)
                _uiState.update {
                    it.copy(
                        isComposerLoading = false,
                        notificationMessage = "Applied changes to ${result.modifiedFiles.size} files. Review diffs in Code tab."
                    )
                }
            } catch (e: Exception) {
                addConsoleLog("CursorComposer", "Error: ${e.message}", LogLevel.ERROR)
                _uiState.update {
                    it.copy(
                        isComposerLoading = false,
                        notificationMessage = "Composer error: ${e.message}"
                    )
                }
            }
        }
    }

    fun setSelectedModel(model: GeminiModelChoice) {
        _uiState.update { it.copy(selectedModel = model) }
        addConsoleLog("GeminiEngine", "Switched active AI model to ${model.displayName}", LogLevel.INFO)
    }

    fun applyMigrationToFile(path: String, content: String) {
        val proj = _uiState.value.currentProject ?: return
        viewModelScope.launch {
            val existing = _uiState.value.files.firstOrNull { it.filePath == path }
            if (existing != null) {
                repository.saveFileContent(existing, content)
            } else {
                val newFile = ProjectFileEntity(
                    projectId = proj.id,
                    filePath = path,
                    language = if (path.endsWith(".prisma")) "prisma" else "sql",
                    content = content,
                    originalContent = "",
                    diffStatus = DiffStatus.CREATED,
                    isDirty = true
                )
                repository.saveFileContent(newFile, content)
            }
            addConsoleLog("MigrationEngine", "Synchronized database schema to $path", LogLevel.SUCCESS)
            _uiState.update { it.copy(notificationMessage = "Applied database schema to $path") }
        }
    }

    fun logNetworkRequest(method: String, url: String, status: Int, duration: Long, reqBody: String?, resBody: String?) {
        addNetworkLog(method, url, status, duration, reqBody, resBody)
        addConsoleLog("ApiPlayground", "$method $url $status OK (${duration}ms)", LogLevel.SUCCESS)
    }

    fun quickAction(actionType: String) {
        val active = _uiState.value.activeFile ?: return
        val prompt = when (actionType) {
            "EXPLAIN" -> "Explain the architecture and data flow in @${active.filePath}"
            "TESTS" -> "Generate comprehensive automated unit tests for @${active.filePath}"
            "REFACTOR" -> "Refactor @${active.filePath} for maximum performance, type safety, and clean code"
            "FIX" -> "Detect and autonomously fix any diagnostics, edge-case crashes, or warnings in @${active.filePath}"
            "OPTIMIZE" -> "Optimize database queries and payload efficiency in @${active.filePath}"
            else -> "Review @${active.filePath}"
        }
        _uiState.update { it.copy(composerPrompt = prompt, currentTab = StudioTab.COMPOSER) }
    }

    fun acceptDiff(file: ProjectFileEntity) {
        viewModelScope.launch {
            repository.acceptDiffForFile(file)
            addConsoleLog("GitDiff", "Accepted changes for ${file.filePath}", LogLevel.SUCCESS)
            _uiState.update { it.copy(notificationMessage = "Diff accepted for ${file.filePath}") }
        }
    }

    fun rejectDiff(file: ProjectFileEntity) {
        viewModelScope.launch {
            repository.rejectDiffForFile(file)
            addConsoleLog("GitDiff", "Reverted changes for ${file.filePath}", LogLevel.WARNING)
            _uiState.update { it.copy(notificationMessage = "Diff discarded for ${file.filePath}") }
        }
    }

    fun acceptAllDiffs() {
        val dirtyFiles = _uiState.value.files.filter { it.diffStatus != DiffStatus.UNCHANGED }
        viewModelScope.launch {
            dirtyFiles.forEach { repository.acceptDiffForFile(it) }
            addConsoleLog("GitDiff", "Accepted all diffs across ${dirtyFiles.size} files", LogLevel.SUCCESS)
            _uiState.update { it.copy(notificationMessage = "Accepted all ${dirtyFiles.size} file diffs.") }
        }
    }

    fun saveActiveFileContent(newContent: String) {
        val active = _uiState.value.activeFile ?: return
        viewModelScope.launch {
            repository.saveFileContent(active, newContent)
        }
    }

    fun createNewProject(title: String, prompt: String, framework: TechFramework, target: DeploymentTarget) {
        viewModelScope.launch {
            val id = repository.createProject(title, prompt, framework, target)
            _uiState.update { it.copy(showNewProjectDialog = false) }
            selectProject(id)
            addConsoleLog("ProjectInit", "Created new autonomous project '$title'", LogLevel.SUCCESS)
        }
    }

    fun deleteCurrentProject() {
        val proj = _uiState.value.currentProject ?: return
        viewModelScope.launch {
            repository.deleteProject(proj.id)
            addConsoleLog("ProjectManager", "Deleted project '${proj.title}'", LogLevel.WARNING)
        }
    }

    fun triggerCloudDeployment(target: DeploymentTarget) {
        val proj = _uiState.value.currentProject ?: return
        if (_uiState.value.isDeploying) return

        _uiState.update { it.copy(isDeploying = true) }
        addConsoleLog("DeployEngine", "Triggering build and edge release on ${target.displayName}...", LogLevel.COMMAND)

        viewModelScope.launch {
            try {
                val url = repository.triggerCloudDeploy(proj.id, target)
                addConsoleLog("DeployEngine", "Deployed successfully! SSL Domain live: $url", LogLevel.SUCCESS)
                _uiState.update {
                    it.copy(
                        isDeploying = false,
                        notificationMessage = "Deployed to ${target.displayName}! Live at $url"
                    )
                }
            } catch (e: Exception) {
                addConsoleLog("DeployEngine", "Deploy failed: ${e.message}", LogLevel.ERROR)
                _uiState.update {
                    it.copy(
                        isDeploying = false,
                        notificationMessage = "Deployment error: ${e.message}"
                    )
                }
            }
        }
    }

    fun toggleNewProjectDialog(show: Boolean) {
        _uiState.update { it.copy(showNewProjectDialog = show) }
    }

    fun toggleEnvVarsDialog(show: Boolean) {
        _uiState.update { it.copy(showEnvVarsDialog = show) }
    }

    fun toggleExportDialog(show: Boolean) {
        _uiState.update { it.copy(showExportDialog = show) }
    }

    fun clearNotification() {
        _uiState.update { it.copy(notificationMessage = null) }
    }

    fun triggerSimulatedApi(endpoint: String, method: String = "GET") {
        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            kotlinx.coroutines.delay(120)
            val duration = System.currentTimeMillis() - startTime + (15..45).random()
            val sampleResponse = when (endpoint) {
                "/api/metrics" -> "{\"activeUsers\": 14890, \"monthlyRevenue\": 84250, \"status\": \"HEALTHY\"}"
                "/api/checkout" -> "{\"checkoutUrl\": \"https://checkout.stripe.com/pay/cs_live_99\", \"status\": \"SUCCESS\"}"
                "/api/agents/execute" -> "{\"plan\": [\"Discovery\", \"CodeSynthesizer\"], \"status\": \"OK\"}"
                else -> "{\"status\": \"OK\", \"timestamp\": \"${System.currentTimeMillis()}\"}"
            }
            addNetworkLog(method, endpoint, 200, duration, null, sampleResponse)
            addConsoleLog("Network", "$method $endpoint 200 OK (${duration}ms)", LogLevel.SUCCESS)
        }
    }
}
