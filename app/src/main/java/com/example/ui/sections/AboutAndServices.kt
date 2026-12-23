package com.example.ui.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PortfolioProfile
import com.example.data.ServiceItem
import com.example.ui.components.SectionHeaderTag
import com.example.ui.components.StudioEase
import com.example.ui.theme.InterTightFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme
import kotlin.math.ceil

@Composable
fun AboutScrollFillSection(
    profile: PortfolioProfile,
    revealFraction: Float,
    reducedMotion: Boolean,
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val horizontalPad = if (isExpanded) 48.dp else 20.dp
    val effectiveFraction = if (reducedMotion) 1f else revealFraction.coerceIn(0f, 1f)
    val totalWords = profile.aboutWords.size
    val litCount = ceil(totalWords * effectiveFraction).toInt().coerceIn(0, totalWords)

    val statement = buildAnnotatedString {
        profile.aboutWords.forEachIndexed { index, word ->
            val isLit = index < litCount
            val isAccent = index in profile.aboutHighlightIndices
            val color = when {
                isLit && isAccent -> colors.accent
                isLit -> colors.text
                else -> colors.dim
            }
            withStyle(SpanStyle(color = color)) {
                append(word)
            }
            if (index < totalWords - 1) append(" ")
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 1500.dp)
            .padding(horizontal = horizontalPad, vertical = if (isExpanded) 128.dp else 80.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        SectionHeaderTag(
            index = "01",
            label = stringResource(R.string.section_about_label),
        )
        Text(
            text = statement,
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = InterTightFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = if (isExpanded) 56.sp else 30.sp,
                lineHeight = if (isExpanded) 60.sp else 34.sp,
                letterSpacing = if (isExpanded) (-2.6).sp else (-1.2).sp,
            ),
            modifier = Modifier.widthIn(max = 1120.dp),
        )
    }
}

@Composable
fun ServicesSection(
    services: List<ServiceItem>,
    expandedIndex: String?,
    onToggleService: (String) -> Unit,
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val horizontalPad = if (isExpanded) 48.dp else 20.dp

    val headingContent: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SectionHeaderTag(
                index = "02",
                label = stringResource(R.string.section_services_label),
            )
            Text(
                text = "What I\nbuild.",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = if (isExpanded) 78.sp else 46.sp,
                    lineHeight = if (isExpanded) 74.sp else 44.sp,
                    letterSpacing = if (isExpanded) (-4.2).sp else (-2.4).sp,
                    color = colors.text,
                ),
            )
            Text(
                text = "Tap any card to inspect deliverables and focus areas.",
                style = MaterialTheme.typography.bodyMedium.copy(color = colors.muted),
                modifier = Modifier.widthIn(max = 360.dp),
            )
        }
    }

    val cardsContent: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            services.forEach { item ->
                ServiceCard(
                    item = item,
                    expanded = expandedIndex == item.index,
                    onClick = { onToggleService(item.index) },
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 1500.dp)
            .padding(horizontal = horizontalPad, vertical = if (isExpanded) 96.dp else 64.dp),
    ) {
        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(64.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(modifier = Modifier.weight(5f)) { headingContent() }
                Box(modifier = Modifier.weight(7f)) { cardsContent() }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(32.dp)) {
                headingContent()
                cardsContent()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceCard(
    item: ServiceItem,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val colors = StudioTheme.colors
    val borderColor by animateColorAsState(
        targetValue = if (expanded) colors.accent else colors.line,
        animationSpec = tween(durationMillis = 220, easing = StudioEase),
        label = "service_border",
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.ink2,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("service_card_${item.index}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.index,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = colors.accent,
                        fontWeight = FontWeight.Medium,
                    ),
                )
                Text(
                    text = if (expanded) "−" else "+",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = if (expanded) colors.accent else colors.muted,
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 32.sp,
                        lineHeight = 34.sp,
                        letterSpacing = (-1.4).sp,
                        color = colors.text,
                    ),
                )
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodyMedium.copy(color = colors.muted),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(260, easing = StudioEase)),
                exit = shrinkVertically(tween(220, easing = StudioEase)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.ink3)
                        .border(1.dp, colors.line, RoundedCornerShape(14.dp))
                        .padding(16.dp),
                ) {
                    Text(
                        text = item.details,
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item.tags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .border(1.dp, colors.line, RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary),
                        )
                    }
                }
            }
        }
    }
}
