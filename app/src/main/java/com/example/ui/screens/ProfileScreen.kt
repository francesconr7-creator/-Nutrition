package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NutritionEngine
import com.example.model.*
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.*
import com.example.viewmodel.CourtFuelUiState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    state: CourtFuelUiState,
    userEmail: String?,
    onUpdateProfile: (AthleteProfile) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccountData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val profile = state.profile
    val targets = state.targets

    var editedName by remember(profile.name) { mutableStateOf(profile.name) }
    var editedContext by remember(profile.tournamentContextIt) { mutableStateOf(profile.tournamentContextIt) }
    var draftWeight by remember(profile.weightKg) { mutableFloatStateOf(profile.weightKg) }
    var draftHeight by remember(profile.heightCm) { mutableIntStateOf(profile.heightCm) }
    var draftBf by remember(profile.bodyFatPct) { mutableFloatStateOf(profile.bodyFatPct) }
    var draftNeat by remember(profile.neatKcal) { mutableIntStateOf(profile.neatKcal) }
    var draftTemp by remember(profile.ambientTempC) { mutableIntStateOf(profile.ambientTempC) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = GlassCardElevated,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(if (lang == AppLanguage.IT) "Eliminare i dati atleta?" else "Delete athlete data?")
            },
            text = {
                Text(
                    if (lang == AppLanguage.IT) {
                        "Tutti i tuoi dati biometrici, piani e log giornalieri salvati su Cloud verranno rimossi permanentemente. Potrai reinserirli in seguito."
                    } else {
                        "All your cloud biometric data, plans, and daily logs will be permanently removed. You can set up a fresh profile anytime."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccountData()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAlert,
                        contentColor = TextPrimary
                    )
                ) {
                    Text(if (lang == AppLanguage.IT) "Elimina" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(if (lang == AppLanguage.IT) "Annulla" else "Cancel", color = TextSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = if (lang == AppLanguage.IT) "MODULO A · BIOMETRIA & METABOLISMO" else "MODULE A · BIOMETRICS & METABOLISM",
                title = if (lang == AppLanguage.IT) "Profilo Atleta Pro" else "Pro Athlete Configurator"
            )
        }

        // Athlete Identity & Calculated Katch-McArdle Metabolic Readout
        item {
            GlassmorphicCard(highlighted = true, accentColor = OpticLime) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_athlete_marco),
                        contentDescription = profile.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(2.dp, OpticLime, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${profile.weightKg.toInt()} kg · ${profile.heightCm} cm · ${String.format(Locale.US, "%.1f", profile.bodyFatPct)}% BF",
                            style = MonoMetricSmall,
                            color = OpticLime
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetabolicStatBox("BMR (Katch)", "${targets.bmrKcal} kcal", TextPrimary, Modifier.weight(1f))
                    MetabolicStatBox(
                        if (lang == AppLanguage.IT) "Sodio / Ora" else "Sodium / Hr",
                        "${targets.sodiumMgPerHour} mg",
                        HydrationCyan,
                        Modifier.weight(1f)
                    )
                    MetabolicStatBox(
                        if (lang == AppLanguage.IT) "Target CHO" else "CHO Target",
                        "${targets.carbsGKg} g/kg",
                        OpticLime,
                        Modifier.weight(1f)
                    )
                }
            }
        }

        // Editable Identity & Tournament Context
        item {
            GlassmorphicCard {
                Text(
                    text = if (lang == AppLanguage.IT) "IDENTITÀ & CONTESTO TORNEO" else "IDENTITY & TOURNAMENT CONTEXT",
                    style = MaterialTheme.typography.labelSmall,
                    color = OpticLime
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { if (it.length <= 60) editedName = it },
                    label = { Text(if (lang == AppLanguage.IT) "Nome Atleta" else "Athlete Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OpticLime,
                        unfocusedBorderColor = GlassBorderStrong,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = OpticLime,
                        unfocusedLabelColor = TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = editedContext,
                    onValueChange = { if (it.length <= 100) editedContext = it },
                    label = { Text(if (lang == AppLanguage.IT) "Torneo / Fase Attuale" else "Tournament / Phase") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_context_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OpticLime,
                        unfocusedBorderColor = GlassBorderStrong,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = OpticLime,
                        unfocusedLabelColor = TextSecondary
                    )
                )
                val hasTextChanges = editedName.trim() != profile.name || editedContext.trim() != profile.tournamentContextIt
                if (hasTextChanges) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (editedName.trim().length >= 2 && editedContext.trim().length >= 2) {
                                onUpdateProfile(
                                    profile.copy(
                                        name = editedName.trim(),
                                        tournamentContextIt = editedContext.trim(),
                                        tournamentContextEn = editedContext.trim()
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OpticLime,
                            contentColor = OnOpticLime
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("profile_save_identity_btn")
                    ) {
                        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.IT) "Salva Anagrafica" else "Save Details")
                    }
                }
            }
        }

        // Anthropometrics & Thermal Sliders (commit on release for smooth Firestore sync)
        item {
            GlassmorphicCard {
                Text(
                    text = if (lang == AppLanguage.IT) "ANTROPOMETRIA & AMBIENTE" else "ANTHROPOMETRICS & CLIMATE",
                    style = MaterialTheme.typography.labelSmall,
                    color = OpticLime
                )
                Spacer(modifier = Modifier.height(12.dp))

                BiometricSlider(
                    label = if (lang == AppLanguage.IT) "Peso Corporeo" else "Body Weight",
                    valueText = "${String.format(Locale.US, "%.1f", draftWeight)} kg",
                    value = draftWeight,
                    range = 45f..115f,
                    onValueChange = { draftWeight = (it * 2).roundToInt() / 2f },
                    onValueChangeFinished = { onUpdateProfile(profile.copy(weightKg = draftWeight)) },
                    testTag = "slider_weight"
                )
                BiometricSlider(
                    label = if (lang == AppLanguage.IT) "Altezza" else "Height",
                    valueText = "$draftHeight cm",
                    value = draftHeight.toFloat(),
                    range = 150f..215f,
                    onValueChange = { draftHeight = it.roundToInt() },
                    onValueChangeFinished = { onUpdateProfile(profile.copy(heightCm = draftHeight)) },
                    testTag = "slider_height"
                )
                BiometricSlider(
                    label = if (lang == AppLanguage.IT) "Massa Grassa (BF%)" else "Body Fat %",
                    valueText = "${String.format(Locale.US, "%.1f", draftBf)}%",
                    value = draftBf,
                    range = 5f..30f,
                    onValueChange = { draftBf = (it * 2).roundToInt() / 2f },
                    onValueChangeFinished = { onUpdateProfile(profile.copy(bodyFatPct = draftBf)) },
                    testTag = "slider_bf"
                )
                BiometricSlider(
                    label = "NEAT",
                    valueText = "$draftNeat kcal",
                    value = draftNeat.toFloat(),
                    range = 200f..1000f,
                    onValueChange = { draftNeat = (it / 20f).roundToInt() * 20 },
                    onValueChangeFinished = { onUpdateProfile(profile.copy(neatKcal = draftNeat)) },
                    testTag = "slider_neat"
                )
                BiometricSlider(
                    label = if (lang == AppLanguage.IT) "Temperatura Campo" else "Court Temperature",
                    valueText = "${draftTemp}°C",
                    value = draftTemp.toFloat(),
                    range = 10f..42f,
                    onValueChange = { draftTemp = it.roundToInt() },
                    onValueChangeFinished = { onUpdateProfile(profile.copy(ambientTempC = draftTemp)) },
                    testTag = "slider_temp"
                )
            }
        }

        // Playing Style
        item {
            SelectorSectionCard(
                title = if (lang == AppLanguage.IT) "STILE DI GIOCO" else "PLAYING STYLE",
                options = PlayingStyle.entries,
                selected = profile.playingStyle,
                labelProvider = { if (lang == AppLanguage.IT) it.labelIt else it.labelEn },
                subProvider = { if (lang == AppLanguage.IT) it.descIt else it.descEn },
                onSelect = { onUpdateProfile(profile.copy(playingStyle = it)) }
            )
        }

        // Court Surface
        item {
            SelectorSectionCard(
                title = if (lang == AppLanguage.IT) "SUPERFICIE DI GIOCO" else "COURT SURFACE",
                options = CourtSurface.entries,
                selected = profile.courtSurface,
                labelProvider = { if (lang == AppLanguage.IT) it.labelIt else it.labelEn },
                subProvider = { "+${(it.carbBoost * 10).roundToInt() / 10.0} g/kg CHO" },
                onSelect = { onUpdateProfile(profile.copy(courtSurface = it)) }
            )
        }

        // Sweat & Sodium Profile
        item {
            SelectorSectionCard(
                title = if (lang == AppLanguage.IT) "PROFILO SUDORAZIONE & SODIO" else "SWEAT & SODIUM PROFILE",
                options = SweatProfile.entries,
                selected = profile.sweatProfile,
                labelProvider = { if (lang == AppLanguage.IT) it.labelIt else it.labelEn },
                subProvider = { "${it.sodiumMgPerLiter} mg Na/L · ${it.fluidLitersPerHour} L/h" },
                onSelect = { onUpdateProfile(profile.copy(sweatProfile = it)) }
            )
        }

        // GI Sensitivity
        item {
            SelectorSectionCard(
                title = if (lang == AppLanguage.IT) "SENSIBILITÀ GASTROINTESTINALE" else "GI SENSITIVITY",
                options = GiSensitivity.entries,
                selected = profile.giSensitivity,
                labelProvider = { if (lang == AppLanguage.IT) it.labelIt else it.labelEn },
                subProvider = {
                    if (lang == AppLanguage.IT) "Tetto fibre pre-match: ${it.maxFiberMatchDayG}g" else "Pre-match fiber cap: ${it.maxFiberMatchDayG}g"
                },
                onSelect = { onUpdateProfile(profile.copy(giSensitivity = it)) }
            )
        }

        // Sleep Clock Adjuster
        item {
            GlassmorphicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (lang == AppLanguage.IT) "ORARIO SONNO TARGET" else "TARGET SLEEP TIME",
                            style = MaterialTheme.typography.labelSmall,
                            color = HydrationCyan
                        )
                        Text(
                            text = NutritionEngine.formatClock(profile.sleepHour * 60 + profile.sleepMinute),
                            style = MonoMetricLarge,
                            color = TextPrimary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val next = (((profile.sleepHour * 60 + profile.sleepMinute - 30) % 1440) + 1440) % 1440
                                onUpdateProfile(profile.copy(sleepHour = next / 60, sleepMinute = next % 60))
                            },
                            border = BorderStroke(1.dp, GlassBorderStrong),
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                        ) {
                            Text("-30m", style = MonoMetricSmall, color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = {
                                val next = (((profile.sleepHour * 60 + profile.sleepMinute + 30) % 1440) + 1440) % 1440
                                onUpdateProfile(profile.copy(sleepHour = next / 60, sleepMinute = next % 60))
                            },
                            border = BorderStroke(1.dp, GlassBorderStrong),
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                        ) {
                            Text("+30m", style = MonoMetricSmall, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Account & Privacy Controls (Required for publishable apps)
        item {
            GlassmorphicCard {
                Text(
                    text = if (lang == AppLanguage.IT) "ACCOUNT & PRIVACY CLOUD" else "CLOUD ACCOUNT & PRIVACY",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                if (!userEmail.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = userEmail,
                        style = MonoMetricSmall,
                        color = HydrationCyan
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, GlassBorderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_sign_out_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.IT) "Esci" else "Sign Out", color = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        border = BorderStroke(1.dp, CrimsonAlert.copy(0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_delete_data_btn")
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.IT) "Elimina Dati" else "Delete Data", color = CrimsonAlert)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(84.dp)) }
    }
}

@Composable
private fun MetabolicStatBox(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp), color = TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, style = MonoMetricMedium.copy(fontSize = 14.sp), color = color)
    }
}

@Composable
private fun BiometricSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(text = valueText, style = MonoMetricMedium.copy(fontSize = 14.sp), color = OpticLime)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = OpticLime,
                activeTrackColor = OpticLime,
                inactiveTrackColor = GlassBorderStrong
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun <T : Enum<T>> SelectorSectionCard(
    title: String,
    options: List<T>,
    selected: T,
    labelProvider: (T) -> String,
    subProvider: (T) -> String,
    onSelect: (T) -> Unit
) {
    GlassmorphicCard {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = OpticLime
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                val isSelected = option == selected
                Surface(
                    onClick = { onSelect(option) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) OpticLimeDim else GlassSurfaceSubtle,
                    border = BorderStroke(1.dp, if (isSelected) OpticLime else GlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("selector_${option.name}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = labelProvider(option),
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = if (isSelected) OpticLime else TextPrimary
                            )
                            Text(
                                text = subProvider(option),
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
