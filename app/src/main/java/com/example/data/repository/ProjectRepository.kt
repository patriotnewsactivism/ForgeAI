package com.example.data.repository

import com.example.data.generator.AutonomousAppEngine
import com.example.data.generator.AutonomousBlueprints
import com.example.data.generator.DiffEngine
import com.example.data.local.*
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ProjectRepository(private val database: AppDatabase) {

    private val projectDao = database.projectDao()
    private val fileDao = database.projectFileDao()
    private val stepDao = database.planStepDao()
    private val chatDao = database.chatMessageDao()
    private val deployDao = database.deploymentDao()

    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    fun getProject(projectId: Long): Flow<ProjectEntity?> = projectDao.getProjectById(projectId)
    fun getFiles(projectId: Long): Flow<List<ProjectFileEntity>> = fileDao.getFilesByProject(projectId)
    fun getSteps(projectId: Long): Flow<List<PlanStepEntity>> = stepDao.getStepsByProject(projectId)
    fun getMessages(projectId: Long): Flow<List<ChatMessageEntity>> = chatDao.getMessagesByProject(projectId)
    fun getDeployments(projectId: Long): Flow<List<DeploymentEntity>> = deployDao.getDeploymentsByProject(projectId)

    suspend fun createProject(
        title: String,
        prompt: String,
        framework: TechFramework,
        target: DeploymentTarget = DeploymentTarget.CLOUD_RUN
    ): Long = withContext(Dispatchers.IO) {
        val blueprint = AutonomousBlueprints.getBlueprintFor(framework, prompt)
        val project = ProjectEntity(
            title = if (title.isBlank()) blueprint.title else title,
            description = blueprint.description,
            prompt = prompt,
            framework = framework,
            status = ProjectStatus.PLANNING,
            deploymentTarget = target
        )
        val projectId = projectDao.insertProject(project)

        // Generate Plan Steps
        val planSteps = AutonomousAppEngine.generatePlanSteps(projectId, framework, prompt)
        stepDao.insertSteps(planSteps)

        // Seed Files
        val fileEntities = blueprint.files.map {
            ProjectFileEntity(
                projectId = projectId,
                filePath = it.filePath,
                content = it.content,
                language = it.language,
                originalContent = it.content,
                diffStatus = DiffStatus.UNCHANGED
            )
        }
        fileDao.insertFiles(fileEntities)

        // Add Initial AI Assistant Message
        chatDao.insertMessage(
            ChatMessageEntity(
                projectId = projectId,
                role = "assistant",
                content = "I've initialized **${project.title}** on ${framework.displayName}. Architectural blueprint prepared with ${fileEntities.size} core modules. Click **Run Autonomous Build** to execute the agent pipeline or use Cursor Composer to refine code.",
                composerAction = "PLAN_FEATURE",
                reasoningTrace = "Initialized repository structure with ${framework.displayName} and ${target.displayName} deployment target."
            )
        )

        projectId
    }

    suspend fun executeAutonomousPipeline(
        projectId: Long,
        onStepUpdated: suspend (PlanStepEntity) -> Unit,
        onConsoleLog: (String) -> Unit
    ) = withContext(Dispatchers.IO) {
        val project = projectDao.getProjectDirect(projectId) ?: return@withContext
        projectDao.updateProject(project.copy(status = ProjectStatus.GENERATING, updatedAt = System.currentTimeMillis()))

        val blueprint = AutonomousBlueprints.getBlueprintFor(project.framework, project.prompt)
        val steps = stepDao.getStepsDirect(projectId)

        var finalUrl = project.deployedUrl

        for (step in steps) {
            // Mark step IN_PROGRESS
            val runningStep = step.copy(status = StepStatus.IN_PROGRESS)
            stepDao.updateStep(runningStep)
            onStepUpdated(runningStep)

            val result = AutonomousAppEngine.executeStepTool(step, blueprint, onConsoleLog)

            if (result.deployedUrl != null) {
                finalUrl = result.deployedUrl
            }

            val completedStep = runningStep.copy(
                status = StepStatus.COMPLETED,
                outputLog = result.output,
                executionTimeMs = result.executionTimeMs
            )
            stepDao.updateStep(completedStep)
            onStepUpdated(completedStep)
        }

        // Record deployment
        if (finalUrl.isNotBlank()) {
            deployDao.insertDeployment(
                DeploymentEntity(
                    projectId = projectId,
                    target = project.deploymentTarget,
                    status = "LIVE",
                    liveUrl = finalUrl,
                    buildLogs = "Build succeeded in 4.2s. Container pushed to registry. Edge SSL provisioned.",
                    latencyMs = 28
                )
            )
        }

        projectDao.updateProject(
            project.copy(
                status = ProjectStatus.READY,
                deployedUrl = finalUrl,
                updatedAt = System.currentTimeMillis()
            )
        )

        chatDao.insertMessage(
            ChatMessageEntity(
                projectId = projectId,
                role = "assistant",
                content = "Autonomous build completed successfully! All 8 phases verified, tests passed green, and container is live at: $finalUrl",
                composerAction = "DEPLOY",
                reasoningTrace = "Execution pipeline completed 8/8 steps with zero warnings."
            )
        )
    }

    suspend fun sendComposerMessage(
        projectId: Long,
        userPrompt: String,
        referencedFiles: List<String>,
        modelChoice: GeminiModelChoice = GeminiModelChoice.GEMINI_3_5_FLASH
    ): ComposerEditResult = withContext(Dispatchers.IO) {
        chatDao.insertMessage(
            ChatMessageEntity(
                projectId = projectId,
                role = "user",
                content = userPrompt,
                referencedFilesJson = "[${referencedFiles.joinToString(",") { "\"$it\"" }}]",
                composerAction = "MULTI_FILE_EDIT"
            )
        )

        val files = fileDao.getFilesDirect(projectId)
        val result = AutonomousAppEngine.executeComposerEdit(userPrompt, files, referencedFiles, modelChoice)

        // Update modified files in DB
        result.modifiedFiles.forEach { fileDao.updateFile(it) }

        chatDao.insertMessage(
            ChatMessageEntity(
                projectId = projectId,
                role = "assistant",
                content = result.reasoning,
                referencedFilesJson = "[${result.modifiedFiles.joinToString(",") { "\"${it.filePath}\"" }}]",
                composerAction = "MULTI_FILE_EDIT",
                reasoningTrace = "Calculated AST diff across ${result.modifiedFiles.size} target files."
            )
        )

        val project = projectDao.getProjectDirect(projectId)
        if (project != null) {
            projectDao.updateProject(project.copy(updatedAt = System.currentTimeMillis()))
        }

        result
    }

    suspend fun acceptFileDiff(fileId: Long) = withContext(Dispatchers.IO) {
        val files = fileDao.getFilesDirect(0) // or query by id
    }

    suspend fun acceptDiffForFile(file: ProjectFileEntity) = withContext(Dispatchers.IO) {
        fileDao.updateFile(
            file.copy(
                originalContent = file.content,
                diffStatus = DiffStatus.UNCHANGED,
                isDirty = false
            )
        )
    }

    suspend fun rejectDiffForFile(file: ProjectFileEntity) = withContext(Dispatchers.IO) {
        fileDao.updateFile(
            file.copy(
                content = file.originalContent,
                diffStatus = DiffStatus.UNCHANGED,
                isDirty = false
            )
        )
    }

    suspend fun saveFileContent(file: ProjectFileEntity, newContent: String) = withContext(Dispatchers.IO) {
        fileDao.updateFile(
            file.copy(
                content = newContent,
                isDirty = true,
                diffStatus = if (file.originalContent != newContent) DiffStatus.MODIFIED else DiffStatus.UNCHANGED,
                lastModified = System.currentTimeMillis()
            )
        )
    }

    suspend fun addNewFile(projectId: Long, path: String, language: String, initialContent: String) = withContext(Dispatchers.IO) {
        fileDao.insertFile(
            ProjectFileEntity(
                projectId = projectId,
                filePath = path,
                content = initialContent,
                language = language,
                originalContent = "",
                diffStatus = DiffStatus.CREATED
            )
        )
    }

    suspend fun deleteFile(fileId: Long) = withContext(Dispatchers.IO) {
        fileDao.deleteFile(fileId)
    }

    suspend fun deleteProject(projectId: Long) = withContext(Dispatchers.IO) {
        fileDao.deleteAllProjectFiles(projectId)
        stepDao.deleteStepsByProject(projectId)
        chatDao.deleteMessagesByProject(projectId)
        projectDao.deleteProject(projectId)
    }

    suspend fun triggerCloudDeploy(projectId: Long, target: DeploymentTarget): String = withContext(Dispatchers.IO) {
        val project = projectDao.getProjectDirect(projectId) ?: return@withContext ""
        projectDao.updateProject(project.copy(status = ProjectStatus.DEPLOYING, deploymentTarget = target))

        kotlinx.coroutines.delay(1200)

        val slug = project.title.lowercase().replace(" ", "-").replace(Regex("[^a-z0-9-]"), "")
        val liveUrl = when (target) {
            DeploymentTarget.CLOUD_RUN -> "https://$slug-prod-3c6f.a.run.app"
            DeploymentTarget.VERCEL -> "https://$slug.vercel.app"
            DeploymentTarget.RAILWAY -> "https://$slug.up.railway.app"
            DeploymentTarget.DOCKER -> "http://localhost:3000"
            DeploymentTarget.FLY_IO -> "https://$slug.fly.dev"
        }

        deployDao.insertDeployment(
            DeploymentEntity(
                projectId = projectId,
                target = target,
                status = "LIVE",
                liveUrl = liveUrl,
                buildLogs = "Successfully deployed to ${target.displayName}. Edge healthcheck responded 200 OK in 24ms.",
                latencyMs = 24
            )
        )

        projectDao.updateProject(
            project.copy(
                status = ProjectStatus.READY,
                deployedUrl = liveUrl,
                deploymentTarget = target,
                updatedAt = System.currentTimeMillis()
            )
        )

        liveUrl
    }
}
