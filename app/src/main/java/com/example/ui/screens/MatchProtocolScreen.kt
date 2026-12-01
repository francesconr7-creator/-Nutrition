package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NutritionEngine
import com.example.model.*
import com.example.viewmodel.CourtFuelUiState
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.InteractiveMealCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun MatchProtocolScreen(
    state: CourtFuelUiState,
    onSelectStage: (MatchTimelineStage) -> Unit,
    onSetDelay: (Int) -> Unit,
    onAdjustMatchTime: (Int) -> Unit,
    onToggleMealCheck: (String) -> Unit,
    onToggleMealSwap: (String) -> Unit,
    onRegenerateMatchAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val nominalTime = NutritionEngine.formatClock(state.profile.matchHour * 60 + state.profile.matchMinute)
    val delay = state.delayBridge
    val bottle = state.isotonicFormula

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = if (lang == AppLanguage.IT) "MODULO C · PROTOCOLLO GARA D-1 -> POST" else "MODULE C · D-1 TO POST PROTOCOL",
                title = if (lang == AppLanguage.IT) "Countdown Match Day" else "Match-Day Countdown",
                actionLabel = if (lang == AppLanguage.IT) "Genera con AI" else "AI Protocol",
                onActionClick = onRegenerateMatchAi,
                actionTestTag = "ai_regenerate_match_btn"
            )
        }

        // Match Clock + LIVE Rain Delay Recalculator
        item {
            GlassmorphicCard(
                highlighted = state.delayMinutes > 0,
                accentColor = if (state.delayMinutes > 0) CortisolAmber else OpticLime
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (lang == AppLanguage.IT) "ORARIO MATCH PROGRAMMATO" else "SCHEDULED MATCH START",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = nominalTime,
                                style = MonoMetricLarge,
                                color = TextPrimary
                            )
                            if (state.delayMinutes > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "-> ${delay.effectiveMatchTime}",
                                    style = MonoMetricLarge,
                                    color = CortisolAmber
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onAdjustMatchTime(-30) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, GlassBorderStrong),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                                .testTag("match_time_minus_btn")
                        ) {
                            Text("-30m", style = MonoMetricSmall, color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = { onAdjustMatchTime(30) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, GlassBorderStrong),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                                .testTag("match_time_plus_btn")
                        ) {
                            Text("+30m", style = MonoMetricSmall, color = TextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CloudQueue,
                        contentDescription = null,
                        tint = if (state.delayMinutes > 0) CortisolAmber else HydrationCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.IT) {
                            "LIVE · RICALCOLATORE RITARDO MATCH / PIOGGIA"
                        } else {
                            "LIVE · MATCH / RAIN DELAY RECALCULATOR"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.delayMinutes > 0) CortisolAmber else HydrationCyan
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf(0, 45, 90, 120)
                    options.forEach { mins ->
                        val selected = state.delayMinutes == mins
                        val label = when (mins) {
                            0 -> if (lang == AppLanguage.IT) "In Orario" else "On Time"
                            120 -> "+2h"
                            else -> "+${mins}m"
                        }
                        Surface(
                            onClick = { onSetDelay(mins) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                selected && mins > 0 -> CortisolAmber
                                selected -> OpticLime
                                else -> GlassSurfaceSubtle
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    selected && mins > 0 -> CortisolAmber
                                    selected -> OpticLime
                                    else -> GlassBorder
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 42.dp)
                                .testTag("delay_$mins")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = label,
                                    style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) OnOpticLime else TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (state.delayMinutes > 0) CortisolAmberDim else OpticLimeDim)
                        .border(
                            1.dp,
                            if (state.delayMinutes > 0) CortisolAmber.copy(0.4f) else OpticLime.copy(0.35f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (lang == AppLanguage.IT) "NUOVO TIMING CAFFEINA" else "SHIFTED CAFFEINE DOSE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.delayMinutes > 0) CortisolAmber else OpticLime
                        )
                        Text(
                            text = delay.caffeineHoldTime + if (delay.bridgeCarbGrams > 0) " · +${delay.bridgeCarbGrams}g CHO" else "",
                            style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (lang == AppLanguage.IT) delay.bridgeNoteIt else delay.bridgeNoteEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        // Horizontal Timeline Scrubber
        item {
            Text(
                text = if (lang == AppLanguage.IT) "TIMELINE SCRUBBER D-1 -> POST-MATCH" else "TIMELINE SCRUBBER D-1 -> POST-MATCH",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchTimelineStage.entries.forEach { stage ->
                    val selected = stage == state.selectedMatchStage
                    Surface(
                        onClick = { onSelectStage(stage) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) OpticLime else GlassCard,
                        border = BorderStroke(1.dp, if (selected) OpticLime else GlassBorder),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("stage_tab_${stage.name}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = stage.code,
                                style = MonoMetricMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                color = if (selected) OnOpticLime else OpticLime
                            )
                            Text(
                                text = if (lang == AppLanguage.IT) stage.labelIt else stage.labelEn,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                color = if (selected) OnOpticLime else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Focused Stage Card first, followed by full timeline
        val sortedMeals = state.matchTimelineMeals.sortedByDescending { it.stage == state.selectedMatchStage }
        items(sortedMeals, key = { it.id }) { meal ->
            val isFocused = meal.stage == state.selectedMatchStage
            Column {
                if (isFocused) {
                    Text(
                        text = if (lang == AppLanguage.IT) "FASE SELEZIONATA" else "SELECTED STAGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = OpticLime,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                InteractiveMealCard(
                    meal = meal,
                    isChecked = meal.id in state.checkedMealIds,
                    isSwapped = meal.id in state.swappedMealIds,
                    language = lang,
                    onToggleCheck = { onToggleMealCheck(meal.id) },
                    onToggleSwap = { onToggleMealSwap(meal.id) }
                )
            }
        }

        // Custom Isotonic Bottle Builder & Changeover Strategy
        item {
            GlassmorphicCard(highlighted = true, accentColor = HydrationCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Science,
                            contentDescription = null,
                            tint = HydrationCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.IT) {
                                "BORRACCIA ISOTONICA (${bottle.flaskVolumeMl} ml)"
                            } else {
                                "ISOTONIC FLASK BUILDER (${bottle.flaskVolumeMl} ml)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = HydrationCyanDim,
                        border = BorderStroke(1.dp, HydrationCyan.copy(0.4f))
                    ) {
                        Text(
                            text = "${bottle.osmolalityMOsmKg} mOsm/kg",
                            style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                            color = HydrationCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BottleMetricTile(
                        title = if (lang == AppLanguage.IT) "Acqua" else "Water",
                        value = "${bottle.waterMl} ml",
                        color = HydrationCyan,
                        modifier = Modifier.weight(1f)
                    )
                    BottleMetricTile(
                        title = if (lang == AppLanguage.IT) "Carbo (${String.format(Locale.US, "%.1f", bottle.concentrationPct)}%)" else "Carbs (${String.format(Locale.US, "%.1f", bottle.concentrationPct)}%)",
                        value = "${bottle.carbsGrams} g",
                        color = OpticLime,
                        modifier = Modifier.weight(1f)
                    )
                    BottleMetricTile(
                        title = if (lang == AppLanguage.IT) "Sodio / Sale" else "Sodium / Salt",
                        value = "${bottle.sodiumMg}mg (${bottle.seaSaltGrams}g)",
                        color = TextPrimary,
                        modifier = Modifier.weight(1.25f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (lang == AppLanguage.IT) bottle.carbSourceIt else bottle.carbSourceEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(GlassSurfaceSubtle)
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SportsTennis,
                        contentDescription = null,
                        tint = OpticLime,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (lang == AppLanguage.IT) "STRATEGIA CAMBIO CAMPO" else "CHANGEOVER FUEL STRATEGY",
                            style = MaterialTheme.typography.labelSmall,
                            color = OpticLime
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (lang == AppLanguage.IT) bottle.changeoverStrategyIt else bottle.changeoverStrategyEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(84.dp)) }
    }
}

@Composable
private fun BottleMetricTile(
    title: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianCanvas)
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
            color = TextMuted,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MonoMetricMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1
        )
    }
}
