package com.example.ui.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ContributionDay
import com.example.data.PortfolioProfile
import com.example.data.SocialLinkItem
import com.example.ui.components.PillButton
import com.example.ui.components.SectionHeaderTag
import com.example.ui.components.StudioEase
import com.example.ui.theme.InterTightFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GitHubSection(
    profile: PortfolioProfile,
    selectedContribution: ContributionDay?,
    graphVisible: Boolean,
    reducedMotion: Boolean,
    isExpanded: Boolean,
    onSelectContribution: (ContributionDay) -> Unit,
    onSocialClick: (SocialLinkItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val horizontalPad = if (isExpanded) 48.dp else 20.dp

    val profileColumn: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(72.dp)) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(colors.ink3)
                            .border(1.dp, colors.line, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = profile.fullName.firstOrNull()?.uppercase() ?: "A",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = InterTightFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 30.sp,
                                color = colors.text,
                            ),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-2).dp, y = (-2).dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(colors.ink)
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(colors.accent),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = profile.fullName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            color = colors.text,
                        ),
                    )
                    Text(
                        text = profile.githubHandle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            color = colors.muted,
                        ),
                    )
                }
            }

            Text(
                text = profile.bio,
                style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = colors.line)
                profile.socialLinks.forEach { link ->
                    SocialLinkRow(
                        link = link,
                        onClick = { onSocialClick(link) },
                    )
                    HorizontalDivider(color = colors.line)
                }
            }
        }
    }

    val activityColumn: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.ink2)
                    .border(1.dp, colors.line, RoundedCornerShape(20.dp))
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "ACTIVITY WAVE",
                            style = MaterialTheme.typography.labelMedium.copy(color = colors.muted),
                        )
                        Text(
                            text = "SAMPLE FEED",
                            style = MaterialTheme.typography.labelSmall.copy(color = colors.accent),
                        )
                    }

                    ContributionWaveGraph(
                        contributions = profile.contributions,
                        selectedContribution = selectedContribution,
                        graphVisible = graphVisible,
                        reducedMotion = reducedMotion,
                        onSelectContribution = onSelectContribution,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.graph_less),
                                style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                            )
                            (0..4).forEach { level ->
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(colors.graphColor(level)),
                                )
                            }
                            Text(
                                text = stringResource(R.string.graph_more),
                                style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                            )
                        }

                        selectedContribution?.let { day ->
                            Text(
                                text = day.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall.copy(color = colors.accent),
                            )
                        }
                    }

                    AnimatedVisibility(visible = selectedContribution == null) {
                        Text(
                            text = stringResource(R.string.graph_placeholder_note),
                            style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.stack_label),
                    style = MaterialTheme.typography.labelMedium.copy(color = colors.muted),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    profile.stackChips.forEach { chip ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.ink2)
                                .border(1.dp, colors.line, RoundedCornerShape(999.dp))
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    color = colors.textChip,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 1500.dp)
            .padding(horizontal = horizontalPad, vertical = if (isExpanded) 96.dp else 64.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        SectionHeaderTag(
            index = "04",
            label = stringResource(R.string.section_github_label),
        )

        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(56.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(modifier = Modifier.weight(4f)) { profileColumn() }
                Box(modifier = Modifier.weight(8f)) { activityColumn() }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(32.dp)) {
                profileColumn()
                activityColumn()
            }
        }
    }
}

@Composable
private fun SocialLinkRow(
    link: SocialLinkItem,
    onClick: () -> Unit,
) {
    val colors = StudioTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shiftX by animateFloatAsState(
        targetValue = if (isPressed) 8f else 0f,
        animationSpec = tween(durationMillis = 180, easing = StudioEase),
        label = "social_shift",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .graphicsLayer { translationX = shiftX }
            .testTag("social_link_${link.label.lowercase().replace(" ", "_")}"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = link.label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = if (isPressed) colors.accent else colors.text,
            ),
        )
        Text(
            text = "${link.handle}  →",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (isPressed) colors.accent else colors.muted,
            ),
        )
    }
}

@Composable
private fun ContributionWaveGraph(
    contributions: List<ContributionDay>,
    selectedContribution: ContributionDay?,
    graphVisible: Boolean,
    reducedMotion: Boolean,
    onSelectContribution: (ContributionDay) -> Unit,
) {
    val colors = StudioTheme.colors
    val waveProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(graphVisible, reducedMotion) {
        if (reducedMotion) {
            waveProgress.snapTo(1f)
        } else if (graphVisible) {
            waveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = StudioEase),
            )
        }
    }

    val groupedByWeek = remember(contributions) {
        contributions.groupBy { it.week }.toSortedMap()
    }
    val totalWeeks = groupedByWeek.size.coerceAtLeast(1)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("contribution_graph_scroll"),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        groupedByWeek.forEach { (weekIndex, days) ->
            val threshold = (weekIndex.toFloat() / totalWeeks.toFloat()) * 0.72f
            val localProgress = ((waveProgress.value - threshold) / 0.28f).coerceIn(0f, 1f)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                days.sortedBy { it.day }.forEach { cell ->
                    val isSelected = selectedContribution == cell
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .graphicsLayer {
                                alpha = if (reducedMotion) 1f else localProgress
                                val scale = if (reducedMotion) 1f else (0.3f + 0.7f * localProgress)
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(3.dp))
                            .background(colors.graphColor(cell.level))
                            .then(
                                if (isSelected) {
                                    Modifier.border(1.5.dp, colors.text, RoundedCornerShape(3.dp))
                                } else {
                                    Modifier
                                },
                            )
                            .clickable { onSelectContribution(cell) },
                    )
                }
            }
        }
    }
}

@Composable
fun ContactAndFooterSection(
    profile: PortfolioProfile,
    isExpanded: Boolean,
    onSendEmailClick: () -> Unit,
    onCopyEmailClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    onBackToTopClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val horizontalPad = if (isExpanded) 48.dp else 20.dp
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val headlineColor by animateColorAsState(
        targetValue = if (isPressed) colors.accent else colors.text,
        animationSpec = tween(durationMillis = 180, easing = StudioEase),
        label = "contact_headline_color",
    )
    val arrowShift by animateFloatAsState(
        targetValue = if (isPressed) 14f else 0f,
        animationSpec = tween(durationMillis = 220, easing = StudioEase),
        label = "contact_arrow_shift",
    )
    val year = remember { Calendar.getInstance().get(Calendar.YEAR) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1500.dp)
                .padding(horizontal = horizontalPad)
                .padding(top = if (isExpanded) 96.dp else 64.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            SectionHeaderTag(
                index = "05",
                label = stringResource(R.string.section_contact_label),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onSendEmailClick,
                    )
                    .testTag("contact_big_cta"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Let's talk",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = InterTightFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (isExpanded) 112.sp else 58.sp,
                        lineHeight = if (isExpanded) 104.sp else 56.sp,
                        letterSpacing = if (isExpanded) (-6.8).sp else (-3.6).sp,
                        color = headlineColor,
                    ),
                )
                Text(
                    text = " →",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = if (isExpanded) 92.sp else 46.sp,
                        color = colors.accent,
                    ),
                    modifier = Modifier.graphicsLayer { translationX = arrowShift },
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PillButton(
                    text = stringResource(R.string.cta_send_email),
                    onClick = onSendEmailClick,
                    filled = true,
                    testTag = "contact_send_email_button",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.MailOutline,
                            contentDescription = null,
                            tint = colors.ink,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
                PillButton(
                    text = stringResource(R.string.cta_copy_email),
                    onClick = onCopyEmailClick,
                    testTag = "contact_copy_email_button",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = colors.text,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
                PillButton(
                    text = stringResource(R.string.nav_customize),
                    onClick = onCustomizeClick,
                    testTag = "contact_customize_button",
                )
                PillButton(
                    text = stringResource(R.string.cta_back_to_top),
                    onClick = onBackToTopClick,
                    testTag = "contact_top_button",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            tint = colors.text,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
            }
        }

        HorizontalDivider(color = colors.line)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPad, vertical = 22.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "© $year ${profile.fullName} · ${profile.location}",
                style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
            )
            Text(
                text = profile.accentPreset.hexLabel,
                style = MaterialTheme.typography.labelSmall.copy(color = colors.accent),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
