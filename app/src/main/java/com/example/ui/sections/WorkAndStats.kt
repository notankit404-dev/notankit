package com.example.ui.sections

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ProjectItem
import com.example.data.StatItem
import com.example.ui.components.SectionHeaderTag
import com.example.ui.components.StudioEase
import com.example.ui.components.StudioWipe
import com.example.ui.theme.InterTightFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme

@Composable
fun WorkSection(
    projects: List<ProjectItem>,
    isExpanded: Boolean,
    onProjectClick: (ProjectItem) -> Unit,
    onGhostClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val horizontalPad = if (isExpanded) 48.dp else 20.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 1500.dp)
            .padding(horizontal = horizontalPad, vertical = if (isExpanded) 96.dp else 64.dp),
        verticalArrangement = Arrangement.spacedBy(36.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SectionHeaderTag(
                index = "03",
                label = stringResource(R.string.section_work_label),
            )
            Text(
                text = "Featured\nprojects.",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = if (isExpanded) 80.sp else 46.sp,
                    lineHeight = if (isExpanded) 76.sp else 44.sp,
                    letterSpacing = if (isExpanded) (-4.4).sp else (-2.4).sp,
                    color = colors.text,
                ),
            )
        }

        if (isExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                projects.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        pair.forEach { project ->
                            Box(modifier = Modifier.weight(1f)) {
                                WorkCard(
                                    project = project,
                                    minHeightDp = 340,
                                    onClick = {
                                        if (project.isGhostPlaceholder) onGhostClick() else onProjectClick(project)
                                    },
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                projects.forEach { project ->
                    WorkCard(
                        project = project,
                        minHeightDp = 250,
                        onClick = {
                            if (project.isGhostPlaceholder) onGhostClick() else onProjectClick(project)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkCard(
    project: ProjectItem,
    minHeightDp: Int,
    onClick: () -> Unit,
) {
    val colors = StudioTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val wipeProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = if (isPressed) 340 else 420, easing = StudioWipe),
        label = "work_wipe",
    )
    val arrowRotation by animateFloatAsState(
        targetValue = if (isPressed) -45f else 0f,
        animationSpec = tween(durationMillis = 320, easing = StudioEase),
        label = "arrow_rot",
    )

    val titleColor = lerp(colors.text, colors.ink, wipeProgress)
    val metaColor = lerp(colors.muted, colors.ink, wipeProgress)
    val borderColor = if (isPressed) colors.accent else colors.line

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeightDp.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (project.isGhostPlaceholder) Color.Transparent else colors.ink2)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .testTag("work_card_${project.id}"),
    ) {
        // Dashed border for ghost placeholder slot, hairline solid border for regular cards
        if (project.isGhostPlaceholder && !isPressed) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                    style = Stroke(
                        width = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                    ),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(1.dp, borderColor, RoundedCornerShape(22.dp)),
            )
        }

        // Bottom-to-top Signal Green wipe layer on press
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    translationY = size.height * (1f - wipeProgress)
                }
                .background(colors.accent),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeightDp.dp)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${project.index} / ${project.category}",
                    style = MaterialTheme.typography.labelMedium.copy(color = metaColor),
                )
                Text(
                    text = project.year,
                    style = MaterialTheme.typography.labelMedium.copy(color = metaColor),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 36.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = InterTightFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 36.sp,
                            lineHeight = 36.sp,
                            letterSpacing = (-1.8).sp,
                            color = titleColor,
                        ),
                    )
                    Text(
                        text = project.summary,
                        style = MaterialTheme.typography.bodyMedium.copy(color = metaColor),
                    )
                }

                Text(
                    text = "→",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 26.sp,
                        color = if (isPressed) colors.ink else colors.accent,
                    ),
                    modifier = Modifier.graphicsLayer { rotationZ = arrowRotation },
                )
            }
        }
    }
}

@Composable
fun StatsSection(
    stats: List<StatItem>,
    isVisible: Boolean,
    reducedMotion: Boolean,
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val horizontalPad = if (isExpanded) 48.dp else 20.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 1500.dp)
            .padding(horizontal = horizontalPad, vertical = 20.dp),
    ) {
        HorizontalDivider(color = colors.line)

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxWidth()) {
                stats.forEachIndexed { index, stat ->
                    StatCell(
                        stat = stat,
                        isVisible = isVisible,
                        reducedMotion = reducedMotion,
                        modifier = Modifier
                            .weight(1f)
                            .padding(
                                start = if (index == 0) 0.dp else 24.dp,
                                end = 16.dp,
                                top = 36.dp,
                                bottom = 36.dp,
                            ),
                    )
                    if (index < stats.lastIndex) {
                        VerticalDivider(
                            color = colors.line,
                            modifier = Modifier.height(140.dp),
                        )
                    }
                }
            }
        } else {
            val rows = stats.chunked(2)
            rows.forEachIndexed { rowIndex, rowItems ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    rowItems.forEachIndexed { colIndex, stat ->
                        StatCell(
                            stat = stat,
                            isVisible = isVisible,
                            reducedMotion = reducedMotion,
                            modifier = Modifier
                                .weight(1f)
                                .padding(
                                    start = if (colIndex == 0) 0.dp else 20.dp,
                                    end = 12.dp,
                                    top = 28.dp,
                                    bottom = 28.dp,
                                ),
                        )
                        if (colIndex == 0 && rowItems.size == 2) {
                            VerticalDivider(
                                color = colors.line,
                                modifier = Modifier.height(116.dp),
                            )
                        }
                    }
                }
                if (rowIndex < rows.lastIndex) {
                    HorizontalDivider(color = colors.line)
                }
            }
        }

        HorizontalDivider(color = colors.line)
    }
}

@Composable
private fun StatCell(
    stat: StatItem,
    isVisible: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val animValue = remember(stat.label) { Animatable(if (reducedMotion) stat.value.toFloat() else 0f) }

    LaunchedEffect(isVisible, reducedMotion, stat.value) {
        if (reducedMotion) {
            animValue.snapTo(stat.value.toFloat())
        } else if (isVisible) {
            animValue.animateTo(
                targetValue = stat.value.toFloat(),
                animationSpec = tween(durationMillis = 1050, easing = StudioEase),
            )
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                append("${animValue.value.toInt()}")
                withStyle(SpanStyle(color = colors.accent)) {
                    append(stat.suffix)
                }
            },
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = InterTightFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 54.sp,
                lineHeight = 52.sp,
                letterSpacing = (-3.2).sp,
                fontFeatureSettings = "tnum",
                color = colors.text,
            ),
        )
        Text(
            text = stat.label,
            style = MaterialTheme.typography.labelMedium.copy(color = colors.muted),
        )
        Text(
            text = stat.note,
            style = MaterialTheme.typography.labelSmall.copy(color = colors.strokeMuted),
        )
    }
}
