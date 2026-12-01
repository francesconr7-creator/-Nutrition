package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.GlycogenPoint
import com.example.model.MealPlanItem
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    accentColor: Color = OpticLime,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (highlighted) accentColor.copy(alpha = 0.55f) else GlassBorder,
        label = "card_border"
    )
    val shape = RoundedCornerShape(20.dp)
    val baseModifier = modifier
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (highlighted) GlassCardElevated else GlassCard,
                    GlassCard
                )
            )
        )
        .border(width = 1.dp, color = borderColor, shape = shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Column(
        modifier = baseModifier.padding(16.dp),
        content = content
    )
}

@Composable
fun TopReadinessHeader(
    readinessPct: Int,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(OpticLime)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "COURT FUEL PRO",
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(OpticLimeDim)
                    .border(1.dp, OpticLime.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.IT) "GLICOGENO & PRONTEZZA" else "GLYCOGEN READINESS",
                    style = MaterialTheme.typography.labelSmall,
                    color = OpticLime
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$readinessPct%",
                    style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                    color = OpticLime
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(50),
                color = GlassCardElevated,
                border = BorderStroke(1.dp, GlassBorderStrong),
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                    .testTag("language_toggle_btn")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.IT) "IT · EN" else "EN · IT",
                        style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
            }

            Surface(
                onClick = onOpenAiAssistant,
                shape = CircleShape,
                color = OpticLime,
                modifier = Modifier
                    .size(44.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("open_ai_drawer_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = if (language == AppLanguage.IT) "Apri Assistente AI" else "Open AI Assistant",
                        tint = OnOpticLime,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedMacroRing(
    label: String,
    grams: Int,
    gPerKg: Double,
    progress: Float,
    ringColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 94.dp
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (progress.coerceIn(0.08f, 1.0f)) * 360f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "macro_ring_sweep"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(size)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 8.dp.toPx()
                val diameter = this.size.minDimension - strokeWidth
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                val arcSize = Size(diameter, diameter)

                drawArc(
                    color = ringColor.copy(alpha = 0.14f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${grams}g",
                    style = MonoMetricMedium.copy(fontSize = 15.sp),
                    color = TextPrimary
                )
                Text(
                    text = "${String.format(Locale.US, "%.1f", gPerKg)} g/kg",
                    style = MonoMetricSmall.copy(fontSize = 10.sp),
                    color = ringColor
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun GlycogenReadinessChart(
    points: List<GlycogenPoint>,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val leftPad = 14.dp.toPx()
            val rightPad = 14.dp.toPx()
            val topPad = 16.dp.toPx()
            val bottomPad = 14.dp.toPx()
            val usableW = size.width - leftPad - rightPad
            val usableH = size.height - topPad - bottomPad

            // Subtle reference grid lines (50%, 75%, 100%)
            listOf(0.5f, 0.75f, 1.0f).forEach { level ->
                val y = topPad + usableH * (1f - ((level - 0.4f) / 0.6f))
                drawLine(
                    color = Color.White.copy(alpha = 0.06f),
                    start = Offset(leftPad, y),
                    end = Offset(size.width - rightPad, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = leftPad + (usableW * idx / (points.size - 1).toFloat())
                val normY = ((pt.readinessPct / 100f) - 0.4f) / 0.6f
                val y = topPad + usableH * (1f - normY.coerceIn(0f, 1f))
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 0 until coords.lastIndex) {
                    val p0 = coords[i]
                    val p1 = coords[i + 1]
                    val cx = (p0.x + p1.x) / 2f
                    cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, size.height - bottomPad)
                lineTo(coords.first().x, size.height - bottomPad)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        OpticLime.copy(alpha = 0.28f),
                        HydrationCyan.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    startY = topPad,
                    endY = size.height - bottomPad
                )
            )

            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(HydrationCyan, OpticLime, CortisolAmber, OpticLime)
                ),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            coords.forEachIndexed { idx, pt ->
                val isHighlight = points[idx].isActivePhase || points[idx].readinessPct >= 95f
                drawCircle(
                    color = ObsidianCanvas,
                    radius = if (isHighlight) 6.dp.toPx() else 4.5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = if (points[idx].readinessPct < 70f) CortisolAmber else OpticLime,
                    radius = if (isHighlight) 4.5.dp.toPx() else 3.dp.toPx(),
                    center = pt
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { pt ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${pt.readinessPct.toInt()}%",
                        style = MonoMetricSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = if (pt.readinessPct < 70f) CortisolAmber else OpticLime
                    )
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveMealCard(
    meal: MealPlanItem,
    isChecked: Boolean,
    isSwapped: Boolean,
    language: AppLanguage,
    onToggleCheck: () -> Unit,
    onToggleSwap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTitle = when {
        isSwapped && language == AppLanguage.IT -> meal.swapTitleIt
        isSwapped -> meal.swapTitleEn
        language == AppLanguage.IT -> meal.titleIt
        else -> meal.titleEn
    }
    val activeFoods = when {
        isSwapped && language == AppLanguage.IT -> meal.swapFoodsIt
        isSwapped -> meal.swapFoodsEn
        language == AppLanguage.IT -> meal.foodsIt
        else -> meal.foodsEn
    }
    val slotLabel = if (language == AppLanguage.IT) meal.slotLabelIt else meal.slotLabelEn
    val note = if (language == AppLanguage.IT) meal.biochemNoteIt else meal.biochemNoteEn

    GlassmorphicCard(
        modifier = modifier.fillMaxWidth(),
        highlighted = isChecked,
        accentColor = OpticLime
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isChecked) OpticLimeDim else GlassCardElevated,
                    border = BorderStroke(1.dp, if (isChecked) OpticLime.copy(0.4f) else GlassBorder)
                ) {
                    Text(
                        text = meal.clockTime,
                        style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isChecked) OpticLime else HydrationCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = slotLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleSwap,
                    modifier = Modifier
                        .size(44.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("meal_swap_${meal.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SwapHoriz,
                        contentDescription = if (language == AppLanguage.IT) "Cambia pasto" else "Swap meal",
                        tint = if (isSwapped) HydrationCyan else TextSecondary
                    )
                }
                IconButton(
                    onClick = onToggleCheck,
                    modifier = Modifier
                        .size(44.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("meal_check_${meal.id}")
                ) {
                    Icon(
                        imageVector = if (isChecked) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = if (language == AppLanguage.IT) "Segna completato" else "Mark completed",
                        tint = if (isChecked) OpticLime else TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = activeTitle,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = activeFoods,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MacroChip("CHO ${meal.carbsG}g", OpticLime)
            MacroChip("PRO ${meal.proteinG}g", TextPrimary)
            MacroChip("FAT ${meal.fatsG}g", CortisolAmber)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${meal.kcal} kcal",
                style = MonoMetricSmall,
                color = TextMuted
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(GlassSurfaceSubtle)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (meal.isLowFodmapSafe) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = HydrationCyan,
                    modifier = Modifier
                        .size(14.dp)
                        .padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = note,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = TextSecondary
            )
        }
    }
}

@Composable
fun MacroChip(text: String, accentColor: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = accentColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            style = MonoMetricSmall.copy(fontSize = 11.sp),
            color = accentColor,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTestTag: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = OpticLime
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(50),
                color = OpticLimeDim,
                border = BorderStroke(1.dp, OpticLime.copy(alpha = 0.45f)),
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .then(if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = OpticLime,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = OpticLime
                    )
                }
            }
        }
    }
}
