package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NutritionEngine
import com.example.model.*
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun OnboardingScreen(
    initialDisplayName: String,
    language: AppLanguage,
    isSaving: Boolean,
    errorMessage: String?,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit,
    onSubmitProfile: (AthleteProfile, TrainingLoadType) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf(initialDisplayName.take(60)) }
    var tournamentContext by remember { mutableStateOf("") }
    var weightKg by remember { mutableFloatStateOf(72.0f) }
    var heightCm by remember { mutableIntStateOf(180) }
    var bodyFatPct by remember { mutableFloatStateOf(11.0f) }
    var neatKcal by remember { mutableIntStateOf(480) }
    var ambientTempC by remember { mutableIntStateOf(24) }
    var playingStyle by remember { mutableStateOf(PlayingStyle.AGGRESSIVE_BASELINER) }
    var courtSurface by remember { mutableStateOf(CourtSurface.RED_CLAY) }
    var sweatProfile by remember { mutableStateOf(SweatProfile.MODERATE) }
    var giSensitivity by remember { mutableStateOf(GiSensitivity.MODERATE) }
    var trainingLoad by remember { mutableStateOf(TrainingLoadType.SINGLE_TECHNICAL) }
    var matchMinutes by remember { mutableIntStateOf(15 * 60 + 30) }
    var sleepMinutes by remember { mutableIntStateOf(23 * 60) }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    val previewProfile = AthleteProfile(
        name = name.ifBlank { "Atleta" },
        tournamentContextIt = tournamentContext.ifBlank { "Preparazione" },
        tournamentContextEn = tournamentContext.ifBlank { "Training Block" },
        weightKg = weightKg,
        heightCm = heightCm,
        bodyFatPct = bodyFatPct,
        neatKcal = neatKcal,
        ambientTempC = ambientTempC,
        playingStyle = playingStyle,
        courtSurface = courtSurface,
        sweatProfile = sweatProfile,
        giSensitivity = giSensitivity,
        matchHour = matchMinutes / 60,
        matchMinute = matchMinutes % 60,
        sleepHour = sleepMinutes / 60,
        sleepMinute = sleepMinutes % 60
    )
    val previewTargets = NutritionEngine.calculateTargets(previewProfile, trainingLoad, 0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "COURT FUEL PRO · SETUP",
                    style = MaterialTheme.typography.labelSmall,
                    color = OpticLime
                )
                Text(
                    text = if (language == AppLanguage.IT) "Inserisci i Tuoi Dati Atleta" else "Enter Your Athlete Data",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onToggleLanguage,
                    shape = RoundedCornerShape(50),
                    color = GlassCardElevated,
                    border = BorderStroke(1.dp, GlassBorderStrong),
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = if (language == AppLanguage.IT) "IT · EN" else "EN · IT",
                            style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .size(44.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("onboarding_sign_out_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = if (language == AppLanguage.IT) "Esci" else "Sign out",
                        tint = TextSecondary
                    )
                }
            }
        }

        // Live preview of calculated Katch-McArdle targets
        GlassmorphicCard(highlighted = true, accentColor = OpticLime) {
            Text(
                text = if (language == AppLanguage.IT) "ANTEPRIMA TARGET METABOLICO" else "LIVE METABOLIC PREVIEW",
                style = MaterialTheme.typography.labelSmall,
                color = OpticLime
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("${previewTargets.targetKcal} kcal", style = MonoMetricLarge, color = TextPrimary)
                    Text("BMR ${previewTargets.bmrKcal} kcal", style = MonoMetricSmall, color = TextMuted)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${previewTargets.carbsGKg} g/kg CHO", style = MonoMetricMedium, color = OpticLime)
                    Text("${previewTargets.sodiumMgPerHour} mg Na/h", style = MonoMetricSmall, color = HydrationCyan)
                }
            }
        }

        // Step 1: Identity & Tournament Context (Required user input)
        GlassmorphicCard {
            SectionHeader(
                eyebrow = if (language == AppLanguage.IT) "1 · IDENTITÀ & CONTESTO" else "1 · IDENTITY & CONTEXT",
                title = if (language == AppLanguage.IT) "Dati Personali" else "Athlete Details"
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 60) name = it },
                label = { Text(if (language == AppLanguage.IT) "Nome e Cognome *" else "Full Name *") },
                placeholder = { Text(if (language == AppLanguage.IT) "Es. Giulia Conti" else "E.g. Alex Morgan") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input"),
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
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = tournamentContext,
                onValueChange = { if (it.length <= 100) tournamentContext = it },
                label = { Text(if (language == AppLanguage.IT) "Torneo o Fase Stagionale *" else "Tournament / Training Block *") },
                placeholder = { Text(if (language == AppLanguage.IT) "Es. Open Terra Rossa / Settimana Carico" else "E.g. Clay Challenger Week") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_context_input"),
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
        }

        // Step 2: Biometrics & Schedule
        GlassmorphicCard {
            Text(
                text = if (language == AppLanguage.IT) "2 · ANTROPOMETRIA & ORARI" else "2 · BIOMETRICS & SCHEDULE",
                style = MaterialTheme.typography.labelSmall,
                color = OpticLime
            )
            Spacer(modifier = Modifier.height(10.dp))

            OnboardingSlider(
                label = if (language == AppLanguage.IT) "Peso Corporeo" else "Body Weight",
                valueText = "${String.format(Locale.US, "%.1f", weightKg)} kg",
                value = weightKg,
                range = 45f..115f,
                onValueChange = { weightKg = (it * 2).roundToInt() / 2f }
            )
            OnboardingSlider(
                label = if (language == AppLanguage.IT) "Altezza" else "Height",
                valueText = "$heightCm cm",
                value = heightCm.toFloat(),
                range = 150f..215f,
                onValueChange = { heightCm = it.roundToInt() }
            )
            OnboardingSlider(
                label = if (language == AppLanguage.IT) "Massa Grassa (BF%)" else "Body Fat %",
                valueText = "${String.format(Locale.US, "%.1f", bodyFatPct)}%",
                value = bodyFatPct,
                range = 5f..30f,
                onValueChange = { bodyFatPct = (it * 2).roundToInt() / 2f }
            )
            OnboardingSlider(
                label = "NEAT",
                valueText = "$neatKcal kcal",
                value = neatKcal.toFloat(),
                range = 200f..1000f,
                onValueChange = { neatKcal = (it / 20f).roundToInt() * 20 }
            )
            OnboardingSlider(
                label = if (language == AppLanguage.IT) "Temperatura Campo" else "Court Temp",
                valueText = "${ambientTempC}°C",
                value = ambientTempC.toFloat(),
                range = 10f..42f,
                onValueChange = { ambientTempC = it.roundToInt() }
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TimeStepperBox(
                    label = if (language == AppLanguage.IT) "ORARIO MATCH" else "MATCH START",
                    timeText = NutritionEngine.formatClock(matchMinutes),
                    onMinus = { matchMinutes = (((matchMinutes - 30) % 1440) + 1440) % 1440 },
                    onPlus = { matchMinutes = (matchMinutes + 30) % 1440 },
                    modifier = Modifier.weight(1f)
                )
                TimeStepperBox(
                    label = if (language == AppLanguage.IT) "SONNO TARGET" else "TARGET SLEEP",
                    timeText = NutritionEngine.formatClock(sleepMinutes),
                    onMinus = { sleepMinutes = (((sleepMinutes - 30) % 1440) + 1440) % 1440 },
                    onPlus = { sleepMinutes = (sleepMinutes + 30) % 1440 },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Step 3: Tennis & Physiological Profile
        OnboardingEnumSelector(
            title = if (language == AppLanguage.IT) "3 · STILE DI GIOCO" else "3 · PLAYING STYLE",
            options = PlayingStyle.entries,
            selected = playingStyle,
            label = { if (language == AppLanguage.IT) it.labelIt else it.labelEn },
            onSelect = { playingStyle = it }
        )
        OnboardingEnumSelector(
            title = if (language == AppLanguage.IT) "4 · SUPERFICIE & CARICO ODIERNO" else "4 · SURFACE & TODAY'S LOAD",
            options = CourtSurface.entries,
            selected = courtSurface,
            label = { if (language == AppLanguage.IT) it.labelIt else it.labelEn },
            onSelect = { courtSurface = it }
        )
        OnboardingEnumSelector(
            title = if (language == AppLanguage.IT) "CARICO ODIERNO INIZIALE" else "INITIAL DAILY LOAD",
            options = TrainingLoadType.entries,
            selected = trainingLoad,
            label = { if (language == AppLanguage.IT) it.labelIt else it.labelEn },
            onSelect = { trainingLoad = it }
        )
        OnboardingEnumSelector(
            title = if (language == AppLanguage.IT) "5 · SUDORAZIONE & SENSIBILITÀ GI" else "5 · SWEAT & GI SENSITIVITY",
            options = SweatProfile.entries,
            selected = sweatProfile,
            label = { if (language == AppLanguage.IT) "${it.labelIt} (${it.sodiumMgPerLiter}mg/L)" else "${it.labelEn} (${it.sodiumMgPerLiter}mg/L)" },
            onSelect = { sweatProfile = it }
        )
        OnboardingEnumSelector(
            title = if (language == AppLanguage.IT) "SENSIBILITÀ GASTROINTESTINALE" else "GI SENSITIVITY",
            options = GiSensitivity.entries,
            selected = giSensitivity,
            label = { if (language == AppLanguage.IT) it.labelIt else it.labelEn },
            onSelect = { giSensitivity = it }
        )

        val shownError = localValidationError ?: errorMessage
        if (shownError != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CrimsonAlertDim,
                border = BorderStroke(1.dp, CrimsonAlert.copy(0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = shownError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrimsonAlert,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Button(
            onClick = {
                val trimmedName = name.trim()
                val trimmedCtx = tournamentContext.trim()
                when {
                    trimmedName.length < 2 -> {
                        localValidationError = if (language == AppLanguage.IT) {
                            "Inserisci il tuo nome (almeno 2 caratteri)."
                        } else {
                            "Please enter your full name (min 2 characters)."
                        }
                    }
                    trimmedCtx.length < 2 -> {
                        localValidationError = if (language == AppLanguage.IT) {
                            "Inserisci il contesto torneo o fase di allenamento."
                        } else {
                            "Please enter your tournament or training block context."
                        }
                    }
                    else -> {
                        localValidationError = null
                        onSubmitProfile(
                            AthleteProfile(
                                name = trimmedName,
                                tournamentContextIt = trimmedCtx,
                                tournamentContextEn = trimmedCtx,
                                weightKg = weightKg,
                                heightCm = heightCm,
                                bodyFatPct = bodyFatPct,
                                neatKcal = neatKcal,
                                ambientTempC = ambientTempC,
                                playingStyle = playingStyle,
                                courtSurface = courtSurface,
                                sweatProfile = sweatProfile,
                                giSensitivity = giSensitivity,
                                matchHour = matchMinutes / 60,
                                matchMinute = matchMinutes % 60,
                                sleepHour = sleepMinutes / 60,
                                sleepMinute = sleepMinutes % 60
                            ),
                            trainingLoad
                        )
                    }
                }
            },
            enabled = !isSaving,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OpticLime,
                contentColor = OnOpticLime
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("onboarding_submit_btn")
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    color = OnOpticLime,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = if (language == AppLanguage.IT) "Salva e Attiva Protocollo" else "Save & Activate Protocol",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun OnboardingSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(valueText, style = MonoMetricMedium.copy(fontSize = 14.sp), color = OpticLime)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = OpticLime,
                activeTrackColor = OpticLime,
                inactiveTrackColor = GlassBorderStrong
            )
        )
    }
}

@Composable
private fun TimeStepperBox(
    label: String,
    timeText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = GlassSurfaceSubtle,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(10.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(timeText, style = MonoMetricLarge.copy(fontSize = 20.sp), color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onMinus,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    border = BorderStroke(1.dp, GlassBorderStrong),
                    modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 36.dp)
                ) {
                    Text("-30m", style = MonoMetricSmall, color = TextPrimary)
                }
                OutlinedButton(
                    onClick = onPlus,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    border = BorderStroke(1.dp, GlassBorderStrong),
                    modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 36.dp)
                ) {
                    Text("+30m", style = MonoMetricSmall, color = TextPrimary)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T : Enum<T>> OnboardingEnumSelector(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    GlassmorphicCard {
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = OpticLime)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(option) },
                    label = { Text(label(option), style = MaterialTheme.typography.labelLarge) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OpticLime,
                        selectedLabelColor = OnOpticLime,
                        containerColor = GlassSurfaceSubtle,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = GlassBorderStrong,
                        selectedBorderColor = OpticLime
                    )
                )
            }
        }
    }
}
