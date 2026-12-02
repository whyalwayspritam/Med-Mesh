package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.VoiceRecorderHelper
import com.example.model.VoiceQueryResult
import com.example.ui.theme.*
import com.example.viewmodel.AiLoadState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceAskBottomSheet(
    voiceInputText: String,
    isRecording: Boolean,
    voiceState: AiLoadState<VoiceQueryResult>,
    onInputChange: (String) -> Unit,
    onRecordingChanged: (Boolean) -> Unit,
    onSubmitQuery: (String, java.io.File?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { VoiceRecorderHelper(context) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (recorder.startRecording(scope)) {
                onRecordingChanged(true)
            }
        } else {
            onSubmitQuery("Can I take Dolo 650 with Telma 40 for fever?", null)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (isRecording) {
                recorder.stopAndSaveWav()
                onRecordingChanged(false)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Voice Ask • Groq Whisper v3 + gpt-oss-20b",
                style = MaterialTheme.typography.titleMedium,
                color = ElectricCyan
            )
            Text(
                text = "Tap the mic to speak in Hindi, Gujarati, Marathi, or English—or pick a quick clinical voice prompt below.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                FilledIconButton(
                    onClick = {
                        if (isRecording) {
                            val wav = recorder.stopAndSaveWav()
                            onRecordingChanged(false)
                            onSubmitQuery(voiceInputText.ifBlank { "Voice query recorded" }, wav)
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                if (recorder.startRecording(scope)) {
                                    onRecordingChanged(true)
                                } else {
                                    onSubmitQuery("Can I take Dolo 650 with Telma 40?", null)
                                }
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier
                        .size(72.dp)
                        .testTag("voice_record_button"),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isRecording) CrimsonCoral else BioluminescentEmerald,
                        contentColor = ObsidianCanvas
                    )
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = if (isRecording) "Stop recording" else "Start voice recording",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            if (isRecording) {
                Text(
                    text = "Listening via AudioRecord (16kHz PCM)... Tap Stop to transcribe with Whisper v3 Turbo.",
                    style = MaterialTheme.typography.labelMedium,
                    color = CrimsonCoral
                )
            }

            // Quick voice prompt pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Dolo 650 generic?", "Telma 40 missed dose?", "Sugar tablet timing?").forEach { prompt ->
                    AssistChip(
                        onClick = { onSubmitQuery(prompt, null) },
                        label = { Text(prompt, style = MaterialTheme.typography.labelSmall) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = SurfaceGlass,
                            labelColor = TextPrimary
                        )
                    )
                }
            }

            OutlinedTextField(
                value = voiceInputText,
                onValueChange = onInputChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Or type your medicine question") },
                trailingIcon = {
                    IconButton(onClick = { onSubmitQuery(voiceInputText, null) }) {
                        Icon(Icons.Filled.Send, contentDescription = "Ask Groq", tint = BioluminescentEmerald)
                    }
                },
                singleLine = true
            )

            when (voiceState) {
                is AiLoadState.Loading -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = ElectricCyan)
                }
                is AiLoadState.Success -> {
                    GlassCard(containerColor = SurfaceGlass, borderColor = BioluminescentEmerald.copy(alpha = 0.5f)) {
                        Text(
                            text = "Transcript: ${voiceState.data.transcript}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = voiceState.data.answer,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = BioluminescentEmerald, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${voiceState.data.engineLabel} • ${voiceState.data.latencyMs}ms",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BioluminescentEmerald
                            )
                        }
                    }
                }
                is AiLoadState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CrimsonDim,
                        border = BorderStroke(1.dp, CrimsonCoral)
                    ) {
                        Text(
                            text = voiceState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                AiLoadState.Idle -> Unit
            }
        }
    }
}
