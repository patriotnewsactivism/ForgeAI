package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DiffStatus
import com.example.ui.components.*
import com.example.ui.theme.ObsidianBg
import com.example.viewmodel.AppBuilderViewModel
import com.example.viewmodel.StudioTab

@Composable
fun StudioScreen(
    viewModel: AppBuilderViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.notificationMessage) {
        uiState.notificationMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearNotification()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopStudioHeader(
                project = uiState.currentProject,
                projects = uiState.projects,
                onSelectProject = { viewModel.selectProject(it) },
                onNewProject = { viewModel.toggleNewProjectDialog(true) },
                onRunAutonomousBuild = { viewModel.runAutonomousBuild() },
                isRunningBuild = uiState.isRunningAutonomousBuild,
                onOpenEnvVars = { viewModel.toggleEnvVarsDialog(true) },
                onOpenExport = { viewModel.toggleExportDialog(true) },
                onDeleteProject = { viewModel.deleteCurrentProject() }
            )
        },
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("studio_main_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val dirtyCount = uiState.files.count { it.diffStatus != DiffStatus.UNCHANGED }

            StudioTabBar(
                selectedTab = uiState.currentTab,
                onTabSelected = { viewModel.setTab(it) },
                dirtyFilesCount = dirtyCount
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (uiState.currentTab) {
                    StudioTab.AGENT -> {
                        AgentPlanView(
                            project = uiState.currentProject,
                            steps = uiState.planSteps,
                            onRunAutonomousBuild = { viewModel.runAutonomousBuild() },
                            isRunning = uiState.isRunningAutonomousBuild
                        )
                    }
                    StudioTab.VOICE -> {
                        VoiceArchitectView(
                            onSendToComposer = { prompt ->
                                viewModel.updateComposerPrompt(prompt)
                                viewModel.setTab(StudioTab.COMPOSER)
                            },
                            onExecuteAutonomousBuild = { viewModel.runAutonomousBuild() }
                        )
                    }
                    StudioTab.COMPOSER -> {
                        CursorComposerView(
                            messages = uiState.chatMessages,
                            files = uiState.files,
                            promptText = uiState.composerPrompt,
                            onPromptChange = { viewModel.updateComposerPrompt(it) },
                            onSendMessage = { viewModel.sendComposerPrompt() },
                            isLoading = uiState.isComposerLoading,
                            referencedFiles = uiState.referencedFiles,
                            onToggleReferencedFile = { viewModel.toggleReferencedFile(it) },
                            onQuickAction = { viewModel.quickAction(it) },
                            selectedModel = uiState.selectedModel,
                            onSelectModel = { viewModel.setSelectedModel(it) }
                        )
                    }
                    StudioTab.SCHEMA -> {
                        DatabaseErdView(
                            project = uiState.currentProject,
                            onApplyMigrationToFile = { path, code ->
                                viewModel.applyMigrationToFile(path, code)
                            },
                            onNotification = { msg ->
                                viewModel.clearNotification()
                                viewModel.addConsoleLog("MigrationEngine", msg, com.example.data.model.LogLevel.SUCCESS)
                            }
                        )
                    }
                    StudioTab.API_STUDIO -> {
                        ApiPlaygroundView(
                            project = uiState.currentProject,
                            onLogNetwork = { method, url, status, duration, reqBody, resBody ->
                                viewModel.logNetworkRequest(method, url, status, duration, reqBody, resBody)
                            },
                            onNotification = { msg ->
                                viewModel.addConsoleLog("ApiPlayground", msg, com.example.data.model.LogLevel.INFO)
                            }
                        )
                    }
                    StudioTab.CODE -> {
                        CodeEditorView(
                            files = uiState.files,
                            activeFile = uiState.activeFile,
                            onSelectFile = { viewModel.selectActiveFile(it) },
                            onSaveFile = { viewModel.saveActiveFileContent(it) },
                            onAcceptDiff = { viewModel.acceptDiff(it) },
                            onRejectDiff = { viewModel.rejectDiff(it) },
                            onAcceptAllDiffs = { viewModel.acceptAllDiffs() }
                        )
                    }
                    StudioTab.PREVIEW -> {
                        LivePreviewSandboxView(
                            project = uiState.currentProject,
                            previewDevice = uiState.previewDevice,
                            onDeviceChanged = { viewModel.setPreviewDevice(it) },
                            isDarkMode = uiState.previewDarkMode,
                            onToggleDarkMode = { viewModel.togglePreviewDarkMode() },
                            networkLogs = uiState.networkLogs,
                            onTriggerApi = { ep, method -> viewModel.triggerSimulatedApi(ep, method) }
                        )
                    }
                    StudioTab.DEPLOY -> {
                        CloudDeployView(
                            project = uiState.currentProject,
                            deployments = uiState.deployments,
                            onTriggerDeploy = { viewModel.triggerCloudDeployment(it) },
                            isDeploying = uiState.isDeploying
                        )
                    }
                    StudioTab.CLOUD_SYNC -> {
                        CloudTeamView(
                            project = uiState.currentProject,
                            files = uiState.files,
                            onNotification = { msg ->
                                viewModel.addConsoleLog("CloudFirestore", msg, com.example.data.model.LogLevel.SUCCESS)
                            }
                        )
                    }
                    StudioTab.TERMINAL -> {
                        TerminalLogsView(
                            logs = uiState.consoleLogs,
                            onRunCommand = { cmd ->
                                viewModel.addConsoleLog("UserShell", "$ cmd", com.example.data.model.LogLevel.COMMAND)
                                viewModel.triggerSimulatedApi("/api/cmd", "EXEC")
                            }
                        )
                    }
                }
            }
        }
    }

    // Modals
    if (uiState.showNewProjectDialog) {
        NewProjectDialog(
            onDismiss = { viewModel.toggleNewProjectDialog(false) },
            onCreate = { title, prompt, fw, target ->
                viewModel.createNewProject(title, prompt, fw, target)
            }
        )
    }

    if (uiState.showEnvVarsDialog) {
        EnvVarsDialog(
            project = uiState.currentProject,
            onDismiss = { viewModel.toggleEnvVarsDialog(false) }
        )
    }

    if (uiState.showExportDialog) {
        ExportDialog(
            project = uiState.currentProject,
            files = uiState.files,
            onDismiss = { viewModel.toggleExportDialog(false) }
        )
    }
}
