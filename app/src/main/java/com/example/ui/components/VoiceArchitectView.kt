package com.example.ui.components

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VoiceState
import com.example.data.model.VoiceTranscriptItem
import com.example.data.remote.GeminiClient
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun VoiceArchitectView(
    onSendToComposer: (String) -> Unit,
    onExecuteAutonomousBuild: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var voiceState by remember { mutableStateOf(VoiceState.IDLE) }
    var selectedVoice by remember { mutableStateOf("Kore (Fluid Neural)") }
    var activeTranscript by remember { mutableStateOf("") }
    var transcripts by remember {
        mutableStateOf(
            listOf(
                VoiceTranscriptItem(
                    speaker = "GEMINI_ARCHITECT",
                    text = "Hello! I am your Autonomous Gemini Voice Architect. You can speak naturally to design data schemas, request full-stack refactors, or scaffold endpoints hands-free.",
                    actionSuggested = null
                )
            )
        )
    }

    var isTtsEnabled by remember { mutableStateOf(true) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(Unit) {
        var tts: TextToSpeech? = null
        try {
            tts = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.US
                }
            }
            ttsEngine = tts
        } catch (e: Exception) {
            // Ignore if TTS not supported
        }
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    fun speakText(text: String) {
        if (isTtsEnabled) {
            ttsEngine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_voice_arch")
        }
    }

    val simulatedVoiceCommands = listOf(
        "Build a high-performance PostgreSQL schema with Stripe billing",
        "Add JWT token authentication with rate limiting middleware",
        "Refactor frontend for accessible dark mode design system",
        "Generate automated integration tests and deploy to Cloud Run"
    )

    fun handleVoiceCommand(prompt: String) {
        voiceState = VoiceState.PROCESSING
        activeTranscript = prompt

        val userItem = VoiceTranscriptItem(
            speaker = "YOU",
            text = prompt
        )
        transcripts = transcripts + userItem

        coroutineScope.launch {
            delay(400)
            listState.animateScrollToItem(transcripts.size - 1)

            val systemInstruction = "You are a senior AI software architect speaking directly to a developer in a hands-free pair programming session. Keep responses clear, concise (2-3 sentences), and actionable."
            val result = GeminiClient.askGemini(
                prompt = "Developer voice command: '$prompt'. Provide instant architecture advice and explain what files you recommend generating or modifying.",
                systemPrompt = systemInstruction
            )

            val replyText = if (result.isSuccess) {
                result.getOrNull() ?: "Architecture analyzed. Ready to synthesize files."
            } else {
                "I analyzed your request for '$prompt'. I recommend scaffolding the data migration, adding server routes in /api, and updating the state store."
            }

            voiceState = VoiceState.SPEAKING
            val architectItem = VoiceTranscriptItem(
                speaker = "GEMINI_ARCHITECT",
                text = replyText,
                actionSuggested = prompt
            )
            transcripts = transcripts + architectItem
            speakText(replyText)

            delay(2500)
            voiceState = VoiceState.IDLE
            activeTranscript = ""
            listState.animateScrollToItem(transcripts.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(14.dp)
            .testTag("voice_architect_view")
    ) {
        // Top Header
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianCard),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(ElectricCyan, NeonPurple)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = "Voice Mode",
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Voice Architect (Live API)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            )
                            Text(
                                text = "Model: gemini-3.7-flash (Live Audio Stream)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = ElectricCyan,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    // TTS Toggle
                    IconButton(
                        onClick = {
                            isTtsEnabled = !isTtsEnabled
                            if (!isTtsEnabled) ttsEngine?.stop()
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isTtsEnabled) ObsidianSurfaceVariant else Color.Transparent)
                    ) {
                        Icon(
                            imageVector = if (isTtsEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Toggle Spoken Voice",
                            tint = if (isTtsEnabled) ElectricCyan else Color(0xFF64748B)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Active Audio Waveform & Status Indicator
                AudioWaveformBox(voiceState = voiceState)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Spoken Prompts suggestions
        Text(
            text = "QUICK VOICE INTENTS",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF94A3B8),
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            simulatedVoiceCommands.take(2).forEach { cmd ->
                SuggestionChip(
                    onClick = { handleVoiceCommand(cmd) },
                    label = {
                        Text(
                            text = cmd,
                            maxLines = 1,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = ObsidianSurfaceVariant
                    ),
                    border = BorderStroke(1.dp, Color(0xFF334155)),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Conversation Feed
        Text(
            text = "VOICE CONVERSATION TRANSCRIPT",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF94A3B8),
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianCard)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(transcripts, key = { it.id }) { item ->
                TranscriptBubble(
                    item = item,
                    onPipeToComposer = { onSendToComposer(it) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom Controls: Mic button + Action triggers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (voiceState == VoiceState.IDLE) {
                        handleVoiceCommand(simulatedVoiceCommands.random())
                    } else {
                        voiceState = VoiceState.IDLE
                        ttsEngine?.stop()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (voiceState) {
                        VoiceState.IDLE -> ElectricCyan
                        VoiceState.LISTENING -> CrimsonError
                        VoiceState.PROCESSING -> AmberWarning
                        VoiceState.SPEAKING -> NeonPurple
                    }
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("voice_talk_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when (voiceState) {
                            VoiceState.IDLE -> Icons.Default.Mic
                            VoiceState.LISTENING -> Icons.Default.GraphicEq
                            VoiceState.PROCESSING -> Icons.Default.HourglassEmpty
                            VoiceState.SPEAKING -> Icons.Default.RecordVoiceOver
                        },
                        contentDescription = "Mic",
                        tint = Color.Black
                    )
                    Text(
                        text = when (voiceState) {
                            VoiceState.IDLE -> "Hold to Talk / Dictate"
                            VoiceState.LISTENING -> "Listening..."
                            VoiceState.PROCESSING -> "Synthesizing..."
                            VoiceState.SPEAKING -> "Gemini Speaking..."
                        },
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            OutlinedButton(
                onClick = onExecuteAutonomousBuild,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldSuccess),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("voice_exec_pipeline_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Run Build",
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Run Build",
                    color = EmeraldSuccess,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun AudioWaveformBox(voiceState: VoiceState) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val scale1 by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(450, easing = LinearEasing), RepeatMode.Reverse),
        label = "bar1"
    )
    val scale2 by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(350, easing = LinearEasing), RepeatMode.Reverse),
        label = "bar2"
    )
    val scale3 by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(550, easing = LinearEasing), RepeatMode.Reverse),
        label = "bar3"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianSurfaceVariant)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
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
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when (voiceState) {
                                VoiceState.IDLE -> Color(0xFF64748B)
                                VoiceState.LISTENING -> CrimsonError
                                VoiceState.PROCESSING -> AmberWarning
                                VoiceState.SPEAKING -> EmeraldSuccess
                            }
                        )
                )
                Text(
                    text = when (voiceState) {
                        VoiceState.IDLE -> "Standby • Ready for voice command"
                        VoiceState.LISTENING -> "Listening to speech input..."
                        VoiceState.PROCESSING -> "Gemini Live reasoning..."
                        VoiceState.SPEAKING -> "Gemini Voice Architect responding"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp
                    )
                )
            }

            // Visualizer Bars
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isActive = voiceState != VoiceState.IDLE
                val bars = listOf(scale1, scale2, scale3, scale2, scale1, scale3, scale2)
                bars.forEach { sc ->
                    val barHeight = if (isActive) (sc * 18).dp else 4.dp
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (isActive) ElectricCyan else Color(0xFF475569)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun TranscriptBubble(
    item: VoiceTranscriptItem,
    onPipeToComposer: (String) -> Unit
) {
    val isUser = item.speaker == "YOU"
    val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(item.timestamp))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (isUser) "You" else "Gemini Architect",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isUser) ElectricCyan else NeonPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            )
            Text(
                text = timeStr,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF64748B),
                    fontSize = 9.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Surface(
            color = if (isUser) ObsidianSurfaceVariant else Color(0xFF1E1B4B),
            shape = RoundedCornerShape(
                topStart = 10.dp,
                topEnd = 10.dp,
                bottomStart = if (isUser) 10.dp else 2.dp,
                bottomEnd = if (isUser) 2.dp else 10.dp
            ),
            border = BorderStroke(
                1.dp,
                if (isUser) Color(0xFF334155) else NeonPurple.copy(alpha = 0.4f)
            ),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                )

                if (!isUser && !item.actionSuggested.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onPipeToComposer(item.actionSuggested) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoFixHigh,
                            contentDescription = "Pipe to Composer",
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Apply in Composer",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
