package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.*
import com.example.viewmodel.CourtFuelUiState
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    state: CourtFuelUiState,
    onSelectLoad: (TrainingLoadType) -> Unit,
    onToggleMealCheck: (String) -> Unit,
    onToggleMealSwap: (String) -> Unit,
    onRegeneratePlanAi: () -> Unit,
    onOpenMatchTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val profile = state.profile
    val targets = state.targets

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Clay Court Athlete Banner
            item {
                HeroAthleteCard(
                    state = state,
                    onOpenMatchTab = onOpenMatchTab
                )
            }

            // Module B: Training-Periodized Nutrition Engine
            item {
                SectionHeader(
                    eyebrow = if (lang == AppLanguage.IT) "MODULO B · PERIODIZZAZIONE CARICO" else "MODULE B · LOAD PERIODIZATION",
                    title = if (lang == AppLanguage.IT) "Motore Carico Giornaliero" else "Daily Load Nutrition Engine",
                    actionLabel = if (lang == AppLanguage.IT) "Rigenera AI" else "Regenerate AI",
                    onActionClick = onRegeneratePlanAi,
                    actionTestTag = "ai_regenerate_load_btn"
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrainingLoadType.entries.forEach { load ->
                        val selected = load == state.trainingLoad
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectLoad(load) },
                            label = {
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(
                                        text = if (lang == AppLanguage.IT) load.shortIt else load.shortEn,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = load.rpeTarget,
                                        style = MonoMetricSmall.copy(fontSize = 10.sp),
                                        color = if (selected) OnOpticLime.copy(alpha = 0.8f) else TextMuted
                                    )
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OpticLime,
                                selectedLabelColor = OnOpticLime,
                                containerColor = GlassCard,
                                labelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = GlassBorder,
                                selectedBorderColor = OpticLime
                            ),
                            modifier = Modifier.testTag("load_chip_${load.name}")
                        )
                    }
                }
            }

            // Active Load Focus Note
            item {
                GlassmorphicCard(highlighted = true, accentColor = OpticLime) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == AppLanguage.IT) state.trainingLoad.labelIt else state.trainingLoad.labelEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (lang == AppLanguage.IT) state.trainingLoad.focusIt else state.trainingLoad.focusEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${targets.targetKcal}",
                                style = MonoMetricLarge,
                                color = OpticLime
                            )
                            Text(
                                text = "KCAL TARGET",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // Bento Macro Rings + Glycogen Curve
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        MacroRingsCard(state = state, modifier = Modifier.weight(1f))
                        GlycogenCurveCard(state = state, modifier = Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        MacroRingsCard(state = state)
                        GlycogenCurveCard(state = state)
                    }
                }
            }

            // Daily Periodized Meal Schedule
            item {
                val checkedCount = state.dailyMeals.count { it.id in state.checkedMealIds }
                SectionHeader(
                    eyebrow = if (lang == AppLanguage.IT) {
                        "PIANO PASTI PERIODIZZATO · $checkedCount/${state.dailyMeals.size} COMPLETATI"
                    } else {
                        "PERIODIZED MEAL PLAN · $checkedCount/${state.dailyMeals.size} COMPLETED"
                    },
                    title = if (lang == AppLanguage.IT) "Grammature & Biochimica" else "Grammage & Biochemistry"
                )
            }

            items(state.dailyMeals, key = { it.id }) { meal ->
                InteractiveMealCard(
                    meal = meal,
                    isChecked = meal.id in state.checkedMealIds,
                    isSwapped = meal.id in state.swappedMealIds,
                    language = lang,
                    onToggleCheck = { onToggleMealCheck(meal.id) },
                    onToggleSwap = { onToggleMealSwap(meal.id) }
                )
            }

            item { Spacer(modifier = Modifier.height(84.dp)) }
        }
    }
}

@Composable
private fun HeroAthleteCard(
    state: CourtFuelUiState,
    onOpenMatchTab: () -> Unit
) {
    val lang = state.language
    val profile = state.profile
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, GlassBorderStrong, shape)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_clay_court_hero),
            contentDescription = if (lang == AppLanguage.IT) "Campo in terra rossa" else "Red clay tennis court",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianCanvas.copy(alpha = 0.55f),
                            ObsidianCanvas.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_athlete_marco),
                        contentDescription = profile.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .border(2.dp, OpticLime, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (lang == AppLanguage.IT) profile.tournamentContextIt else profile.tournamentContextEn,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = OpticLime,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = onOpenMatchTab,
                    shape = RoundedCornerShape(12.dp),
                    color = GlassCard.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, if (state.delayMinutes > 0) CortisolAmber else OpticLime.copy(0.45f)),
                    modifier = Modifier.testTag("hero_match_countdown_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = if (state.delayMinutes > 0) CortisolAmber else OpticLime,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = state.delayBridge.effectiveMatchTime,
                            style = MonoMetricMedium.copy(fontSize = 14.sp),
                            color = if (state.delayMinutes > 0) CortisolAmber else TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Biometric telemetry strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryPill("${profile.weightKg.toInt()} kg · ${profile.bodyFatPct.toInt()}% BF", Modifier.weight(1f))
                TelemetryPill(
                    if (lang == AppLanguage.IT) profile.courtSurface.labelIt else profile.courtSurface.labelEn,
                    Modifier.weight(1f)
                )
                TelemetryPill("${profile.ambientTempC}°C", Modifier.weight(0.7f))
            }
        }
    }
}

@Composable
private fun TelemetryPill(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = GlassCard.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
        ) {
            Text(
                text = text,
                style = MonoMetricSmall.copy(fontSize = 11.sp),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MacroRingsCard(
    state: CourtFuelUiState,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val targets = state.targets

    GlassmorphicCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (lang == AppLanguage.IT) "RIPARTIZIONE MACRONUTRIENTI" else "MACRONUTRIENT TARGETS",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = "BMR ${targets.bmrKcal} · TDEE ${targets.tdeeKcal}",
                style = MonoMetricSmall,
                color = TextMuted
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            AnimatedMacroRing(
                label = if (lang == AppLanguage.IT) "Carboidrati" else "Carbs",
                grams = targets.carbsGrams,
                gPerKg = targets.carbsGKg,
                progress = (targets.carbsGKg / 10.0).toFloat(),
                ringColor = OpticLime
            )
            AnimatedMacroRing(
                label = if (lang == AppLanguage.IT) "Proteine" else "Protein",
                grams = targets.proteinGrams,
                gPerKg = targets.proteinGKg,
                progress = (targets.proteinGKg / 2.6).toFloat(),
                ringColor = TextPrimary
            )
            AnimatedMacroRing(
                label = if (lang == AppLanguage.IT) "Grassi" else "Fats",
                grams = targets.fatsGrams,
                gPerKg = targets.fatsGKg,
                progress = (targets.fatsGKg / 1.4).toFloat(),
                ringColor = CortisolAmber
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(HydrationCyanDim)
                .border(1.dp, HydrationCyan.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.WaterDrop,
                    contentDescription = null,
                    tint = HydrationCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == AppLanguage.IT) "Idratazione & Sodio" else "Hydration & Sodium",
                    style = MaterialTheme.typography.labelLarge,
                    color = HydrationCyan
                )
            }
            Text(
                text = "${targets.fluidLitersPerDay}L/d · ${targets.sodiumMgPerHour} mg Na/h",
                style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun GlycogenCurveCard(
    state: CourtFuelUiState,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    GlassmorphicCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Bolt,
                    contentDescription = null,
                    tint = OpticLime,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == AppLanguage.IT) "CURVA GLICOGENO & PRONTEZZA" else "GLYCOGEN & READINESS CURVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Text(
                text = if (lang == AppLanguage.IT) "Fibre max ${state.targets.fiberCapGrams}g" else "Fiber cap ${state.targets.fiberCapGrams}g",
                style = MonoMetricSmall,
                color = HydrationCyan
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        GlycogenReadinessChart(points = state.targets.glycogenCurve)
    }
}
