package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.viewmodel.CourtFuelUiState
import com.example.model.SupplementCategory
import com.example.model.SupplementItem
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.*

@Composable
fun SupplementStackScreen(
    state: CourtFuelUiState,
    onToggleSupplementCheck: (String) -> Unit,
    onOptimizeStackAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val dailyStack = state.supplements.filter { it.category == SupplementCategory.DAILY_FOUNDATION }
    val acuteStack = state.supplements.filter { it.category == SupplementCategory.ACUTE_MATCH }
    val activeConflicts = state.supplements.mapNotNull {
        if (lang == AppLanguage.IT) it.conflictWarningIt else it.conflictWarningEn
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(
                    eyebrow = if (lang == AppLanguage.IT) "MODULO D · INTEGRAZIONE DI PRECISIONE" else "MODULE D · SMART SUPPLEMENT STACK",
                    title = if (lang == AppLanguage.IT) "Stack Cronico & Acuto WADA" else "Chronic & Acute WADA Stack",
                    actionLabel = if (lang == AppLanguage.IT) "Ottimizza AI" else "Optimize AI",
                    onActionClick = onOptimizeStackAi,
                    actionTestTag = "ai_optimize_stack_btn"
                )
            }

            // Anti-Doping + Smart Conflict Banner
            item {
                GlassmorphicCard(
                    highlighted = activeConflicts.isNotEmpty(),
                    accentColor = if (activeConflicts.isNotEmpty()) CortisolAmber else HydrationCyan
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = HydrationCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.IT) {
                                "CONFORMITÀ WADA / ITIA ANTI-DOPING ATTIVA"
                            } else {
                                "WADA / ITIA ANTI-DOPING COMPLIANCE ACTIVE"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = HydrationCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (lang == AppLanguage.IT) {
                            "Ogni molecola è verificata su lotti certificati Informed-Sport o NSF Certified for Sport. Gli orari si aggiornano automaticamente rispetto al match (${state.delayBridge.effectiveMatchTime}) e ai cicli di sonno."
                        } else {
                            "Every compound is batch-screened under Informed-Sport or NSF Certified for Sport. Timings auto-sync to effective match start (${state.delayBridge.effectiveMatchTime}) and 90-min sleep cycles."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    if (activeConflicts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        activeConflicts.forEach { warning ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CortisolAmberDim)
                                    .border(1.dp, CortisolAmber.copy(0.4f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = CortisolAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = warning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CortisolAmber
                                )
                            }
                        }
                    }
                }
            }

            if (isWide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StackColumnHeader(
                                title = if (lang == AppLanguage.IT) "1. Stack Quotidiano di Base" else "1. Daily Foundation Stack",
                                subtitle = if (lang == AppLanguage.IT) "Saturazione cronica & recupero" else "Chronic saturation & repair",
                                color = HydrationCyan
                            )
                            dailyStack.forEach { item ->
                                SupplementCard(
                                    item = item,
                                    isChecked = item.id in state.checkedSupplementIds,
                                    language = lang,
                                    accentColor = HydrationCyan,
                                    onToggleCheck = { onToggleSupplementCheck(item.id) }
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StackColumnHeader(
                                title = if (lang == AppLanguage.IT) "2. Stack Acuto Pre/In-Match" else "2. Acute Pre/In-Match Stack",
                                subtitle = if (lang == AppLanguage.IT) "Ergogenia & buffering gara" else "Ergogenics & match buffering",
                                color = OpticLime
                            )
                            acuteStack.forEach { item ->
                                SupplementCard(
                                    item = item,
                                    isChecked = item.id in state.checkedSupplementIds,
                                    language = lang,
                                    accentColor = OpticLime,
                                    onToggleCheck = { onToggleSupplementCheck(item.id) }
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    StackColumnHeader(
                        title = if (lang == AppLanguage.IT) "1. Stack Quotidiano di Base" else "1. Daily Foundation Stack",
                        subtitle = if (lang == AppLanguage.IT) "Saturazione cronica & recupero" else "Chronic saturation & repair",
                        color = HydrationCyan
                    )
                }
                items(dailyStack, key = { it.id }) { item ->
                    SupplementCard(
                        item = item,
                        isChecked = item.id in state.checkedSupplementIds,
                        language = lang,
                        accentColor = HydrationCyan,
                        onToggleCheck = { onToggleSupplementCheck(item.id) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    StackColumnHeader(
                        title = if (lang == AppLanguage.IT) "2. Stack Acuto Pre/In-Match" else "2. Acute Pre/In-Match Stack",
                        subtitle = if (lang == AppLanguage.IT) "Ergogenia & buffering gara" else "Ergogenics & match buffering",
                        color = OpticLime
                    )
                }
                items(acuteStack, key = { it.id }) { item ->
                    SupplementCard(
                        item = item,
                        isChecked = item.id in state.checkedSupplementIds,
                        language = lang,
                        accentColor = OpticLime,
                        onToggleCheck = { onToggleSupplementCheck(item.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(84.dp)) }
        }
    }
}

@Composable
private fun StackColumnHeader(
    title: String,
    subtitle: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = TextMuted
        )
    }
}

@Composable
private fun SupplementCard(
    item: SupplementItem,
    isChecked: Boolean,
    language: AppLanguage,
    accentColor: androidx.compose.ui.graphics.Color,
    onToggleCheck: () -> Unit
) {
    val name = if (language == AppLanguage.IT) item.nameIt else item.nameEn
    val timingRule = if (language == AppLanguage.IT) item.timingRuleIt else item.timingRuleEn
    val conflict = if (language == AppLanguage.IT) item.conflictWarningIt else item.conflictWarningEn

    GlassmorphicCard(
        highlighted = isChecked,
        accentColor = accentColor,
        onClick = onToggleCheck
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = item.exactClockTime,
                        style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = item.dosageText,
                    style = MonoMetricMedium.copy(fontSize = 14.sp),
                    color = TextPrimary
                )
            }

            IconButton(
                onClick = onToggleCheck,
                modifier = Modifier
                    .size(44.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("supp_check_${item.id}")
            ) {
                Icon(
                    imageVector = if (isChecked) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = if (language == AppLanguage.IT) "Segna assunto" else "Mark taken",
                    tint = if (isChecked) accentColor else TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = timingRule,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = GlassSurfaceSubtle,
            border = BorderStroke(1.dp, GlassBorder)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = HydrationCyan,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = item.certificationBadge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = HydrationCyan
                )
            }
        }

        if (conflict != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = conflict,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = CortisolAmber
            )
        }
    }
}
