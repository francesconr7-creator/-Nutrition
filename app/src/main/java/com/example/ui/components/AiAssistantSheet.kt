package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AiPromptMode
import com.example.model.AppLanguage
import com.example.ui.theme.*
import com.example.viewmodel.AiUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantSheet(
    isOpen: Boolean,
    activeMode: AiPromptMode,
    aiState: AiUiState,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSelectModeAndRun: (AiPromptMode) -> Unit,
    onSendCustomQuery: (String) -> Unit
) {
    if (!isOpen) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var queryInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassCard,
        contentColor = TextPrimary,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = TextMuted)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = OpticLimeDim,
                        border = BorderStroke(1.dp, OpticLime.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = OpticLime,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (language == AppLanguage.IT) "HEAD PERFORMANCE NUTRITIONIST AI" else "HEAD PERFORMANCE NUTRITIONIST AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = OpticLime
                        )
                        Text(
                            text = if (language == AppLanguage.IT) "Motore Clinico ATP / WTA · Gemini" else "ATP / WTA Clinical Engine · Gemini",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (language == AppLanguage.IT) "Chiudi" else "Close",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Embedded Clinical Prompts + Direct Mode Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiPromptMode.entries.forEach { mode ->
                    val selected = mode == activeMode
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectModeAndRun(mode) },
                        label = {
                            Text(
                                text = if (language == AppLanguage.IT) mode.titleIt else mode.titleEn,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OpticLime,
                            selectedLabelColor = OnOpticLime,
                            containerColor = GlassCardElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorderStrong,
                            selectedBorderColor = OpticLime
                        ),
                        modifier = Modifier.testTag("ai_mode_${mode.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Streaming / Output Container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianCanvas)
                    .padding(14.dp)
            ) {
                when (aiState) {
                    AiUiState.Idle -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = OpticLime,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (language == AppLanguage.IT) {
                                    "Seleziona un protocollo clinico sopra o invia una domanda tecnica su macro, idratazione o integratori."
                                } else {
                                    "Select a clinical protocol above or send a performance query on macros, hydration, or supplements."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    AiUiState.Loading -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = OpticLime)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (language == AppLanguage.IT) {
                                    "Elaborazione biochimica in tempo reale..."
                                } else {
                                    "Computing real-time biochemical protocol..."
                                },
                                style = MonoMetricSmall,
                                color = HydrationCyan
                            )
                        }
                    }
                    is AiUiState.Streaming -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    color = OpticLime,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.IT) "STREAMING CLINICO LIVE" else "LIVE CLINICAL STREAM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OpticLime
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = aiState.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                        }
                    }
                    is AiUiState.Success -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (language == AppLanguage.IT) "PROTOCOLLO VALIDATO" else "VALIDATED PROTOCOL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HydrationCyan
                                )
                                TextButton(onClick = { onSelectModeAndRun(activeMode) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = null,
                                        tint = OpticLime,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (language == AppLanguage.IT) "Rigenera" else "Regenerate",
                                        color = OpticLime
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = aiState.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                        }
                    }
                    is AiUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = CrimsonAlert,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrimsonAlert
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onSelectModeAndRun(activeMode) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OpticLime,
                                    contentColor = OnOpticLime
                                )
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (language == AppLanguage.IT) "Riprova Connessione" else "Retry Generation")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = queryInput,
                    onValueChange = { queryInput = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_query_input"),
                    placeholder = {
                        Text(
                            text = if (language == AppLanguage.IT) {
                                "Es: Crampi al 3° set su terra battuta, cosa modifico?"
                            } else {
                                "E.g.: Set 3 cramps on red clay, what should I adjust?"
                            },
                            color = TextMuted,
                            maxLines = 1
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OpticLime,
                        unfocusedBorderColor = GlassBorderStrong,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianCanvas,
                        unfocusedContainerColor = ObsidianCanvas
                    )
                )

                Surface(
                    onClick = {
                        if (queryInput.isNotBlank()) {
                            val prompt = queryInput.trim()
                            queryInput = ""
                            onSendCustomQuery(prompt)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = OpticLime,
                    modifier = Modifier
                        .size(52.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("ai_send_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = if (language == AppLanguage.IT) "Invia" else "Send",
                            tint = OnOpticLime
                        )
                    }
                }
            }
        }
    }
}
