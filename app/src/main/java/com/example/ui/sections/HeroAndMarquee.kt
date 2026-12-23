package com.example.ui.sections

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PortfolioProfile
import com.example.ui.components.BlinkingEyebrow
import com.example.ui.components.PillButton
import com.example.ui.components.StudioEase
import com.example.ui.theme.InterTightFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HeroSection(
    profile: PortfolioProfile,
    ready: Boolean,
    reducedMotion: Boolean,
    isExpanded: Boolean,
    onViewWorkClick: () -> Unit,
    onContactClick: () -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val horizontalPad = if (isExpanded) 48.dp else 20.dp

    val line1Offset = remember { Animatable(if (reducedMotion) 0f else 1f) }
    val line2Offset = remember { Animatable(if (reducedMotion) 0f else 1f) }
    val line3Offset = remember { Animatable(if (reducedMotion) 0f else 1f) }
    val fadeProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(ready, reducedMotion) {
        if (reducedMotion) {
            line1Offset.snapTo(0f)
            line2Offset.snapTo(0f)
            line3Offset.snapTo(0f)
            fadeProgress.snapTo(1f)
            return@LaunchedEffect
        }
        if (ready) {
            line1Offset.animateTo(0f, tween(820, easing = StudioEase))
        }
    }
    LaunchedEffect(ready, reducedMotion) {
        if (!reducedMotion && ready) {
            delay(100)
            line2Offset.animateTo(0f, tween(820, easing = StudioEase))
        }
    }
    LaunchedEffect(ready, reducedMotion) {
        if (!reducedMotion && ready) {
            delay(200)
            line3Offset.animateTo(0f, tween(820, easing = StudioEase))
        }
    }
    LaunchedEffect(ready, reducedMotion) {
        if (!reducedMotion && ready) {
            delay(340)
            fadeProgress.animateTo(1f, tween(760, easing = StudioEase))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 1500.dp)
            .padding(horizontal = horizontalPad)
            .padding(top = if (isExpanded) 144.dp else 118.dp, bottom = 44.dp),
        verticalArrangement = Arrangement.spacedBy(if (isExpanded) 64.dp else 44.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            BlinkingEyebrow(
                text = "${profile.availability} · ${profile.location}",
                reducedMotion = reducedMotion,
            )

            val headlineSize = if (isExpanded) 116.sp else 62.sp
            val headlineLineHeight = if (isExpanded) 106.sp else 58.sp
            val headlineLetterSpacing = if (isExpanded) (-6.5).sp else (-3.6).sp

            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                MaskedHeadlineLine(
                    text = profile.headlineLine1,
                    progress = line1Offset.value,
                    fontSize = headlineSize,
                    lineHeight = headlineLineHeight,
                    letterSpacing = headlineLetterSpacing,
                    color = colors.text,
                )
                MaskedHeadlineLine(
                    text = profile.headlineLine2,
                    progress = line2Offset.value,
                    fontSize = headlineSize,
                    lineHeight = headlineLineHeight,
                    letterSpacing = headlineLetterSpacing,
                    color = colors.accent,
                )
                MaskedHeadlineLine(
                    text = profile.headlineLine3,
                    progress = line3Offset.value,
                    fontSize = headlineSize,
                    lineHeight = headlineLineHeight,
                    letterSpacing = headlineLetterSpacing,
                    color = colors.text,
                )
            }
        }

        val fadeMod = Modifier.graphicsLayer {
            alpha = fadeProgress.value
            translationY = (1f - fadeProgress.value) * 28f
        }

        if (isExpanded) {
            Row(
                modifier = fadeMod.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 500.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Text(
                        text = profile.leadCopy,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 19.sp,
                            lineHeight = 28.sp,
                            color = colors.textLead,
                        ),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton(
                            text = stringResource(R.string.cta_view_work),
                            onClick = onViewWorkClick,
                            filled = true,
                            testTag = "hero_view_work_button",
                        )
                        PillButton(
                            text = stringResource(R.string.cta_get_in_touch),
                            onClick = onContactClick,
                            testTag = "hero_contact_button",
                        )
                    }
                }
                RotatingScrollBadge(
                    reducedMotion = reducedMotion,
                    onClick = onExploreClick,
                )
            }
        } else {
            Column(
                modifier = fadeMod.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                Text(
                    text = profile.leadCopy,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        lineHeight = 25.sp,
                        color = colors.textLead,
                    ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton(
                            text = stringResource(R.string.cta_view_work),
                            onClick = onViewWorkClick,
                            filled = true,
                            testTag = "hero_view_work_button",
                        )
                        PillButton(
                            text = stringResource(R.string.cta_get_in_touch),
                            onClick = onContactClick,
                            testTag = "hero_contact_button",
                        )
                    }
                    RotatingScrollBadge(
                        reducedMotion = reducedMotion,
                        onClick = onExploreClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun MaskedHeadlineLine(
    text: String,
    progress: Float,
    fontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    letterSpacing: androidx.compose.ui.unit.TextUnit,
    color: androidx.compose.ui.graphics.Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clipToBounds()
            .padding(bottom = 2.dp),
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = InterTightFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = fontSize,
                lineHeight = lineHeight,
                letterSpacing = letterSpacing,
                color = color,
            ),
            modifier = Modifier.graphicsLayer {
                translationY = progress * size.height * 1.15f
            },
        )
    }
}

@Composable
private fun RotatingScrollBadge(
    reducedMotion: Boolean,
    onClick: () -> Unit,
) {
    val colors = StudioTheme.colors
    val rotation = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "badge_spin")
        val deg by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "deg",
        )
        deg
    }

    val bobY = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "badge_bob")
        val offset by transition.animateFloat(
            initialValue = -3f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = StudioEase),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "bob",
        )
        offset
    }

    val label = stringResource(R.string.scroll_to_explore)
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .size(108.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("hero_scroll_badge"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(108.dp)
                .graphicsLayer { rotationZ = rotation },
        ) {
            val radius = size.minDimension * 0.42f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val paint = android.graphics.Paint().apply {
                color = colors.muted.toArgb()
                isAntiAlias = true
                textSize = with(density) { 9.5.sp.toPx() }
                textAlign = android.graphics.Paint.Align.CENTER
                letterSpacing = 0.08f
            }
            val step = 360f / label.length.toFloat()
            label.forEachIndexed { index, ch ->
                val angleDeg = index * step - 90f
                val angleRad = Math.toRadians(angleDeg.toDouble())
                val x = cx + radius * cos(angleRad).toFloat()
                val y = cy + radius * sin(angleRad).toFloat()
                drawContext.canvas.nativeCanvas.save()
                drawContext.canvas.nativeCanvas.rotate(angleDeg + 90f, x, y)
                drawContext.canvas.nativeCanvas.drawText(ch.toString(), x, y, paint)
                drawContext.canvas.nativeCanvas.restore()
            }
        }
        Icon(
            imageVector = Icons.Rounded.ArrowDownward,
            contentDescription = "Scroll down to about section",
            tint = colors.accent,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer { translationY = bobY },
        )
    }
}

@Composable
fun MarqueeSection(
    rowOne: List<String>,
    rowTwo: List<String>,
    reducedMotion: Boolean,
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {},
            ),
    ) {
        HorizontalDivider(color = colors.line)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (isExpanded) 22.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MarqueeTrack(
                words = rowOne,
                reverse = false,
                startOutlined = false,
                paused = isPressed || reducedMotion,
                isExpanded = isExpanded,
                speedPxPerSec = if (isExpanded) 52f else 38f,
            )
            MarqueeTrack(
                words = rowTwo,
                reverse = true,
                startOutlined = true,
                paused = isPressed || reducedMotion,
                isExpanded = isExpanded,
                speedPxPerSec = if (isExpanded) 42f else 30f,
            )
        }
        HorizontalDivider(color = colors.line)
    }
}

@Composable
private fun MarqueeTrack(
    words: List<String>,
    reverse: Boolean,
    startOutlined: Boolean,
    paused: Boolean,
    isExpanded: Boolean,
    speedPxPerSec: Float,
) {
    val colors = StudioTheme.colors
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val fontSize = if (isExpanded) 78.sp else 42.sp
    val strokePx = with(density) { 1.2.dp.toPx() }
    var initialized by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(paused, reverse, speedPxPerSec) {
        if (paused) return@LaunchedEffect
        var lastTime = androidx.compose.runtime.withFrameNanos { it }
        while (isActive) {
            val frameTime = androidx.compose.runtime.withFrameNanos { it }
            val dt = ((frameTime - lastTime) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastTime = frameTime
            val maxScroll = scrollState.maxValue.toFloat()
            if (maxScroll > 0f) {
                val half = maxScroll / 2f
                if (initialized == 0f && reverse) {
                    scrollState.scrollTo(half.toInt())
                    initialized = 1f
                }
                val current = scrollState.value.toFloat()
                val next = if (reverse) {
                    val shifted = current - speedPxPerSec * dt
                    if (shifted <= 0f) half else shifted
                } else {
                    val shifted = current + speedPxPerSec * dt
                    if (shifted >= half) 0f else shifted
                }
                scrollState.scrollTo(next.toInt())
            }
        }
    }

    // Repeat items to guarantee seamless infinite loop across wide viewports
    val repeated = remember(words) { words + words + words + words }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState, enabled = false),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeated.forEachIndexed { index, word ->
            val outlined = if (startOutlined) index % 2 == 0 else index % 2 == 1
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 24.dp),
            ) {
                Text(
                    text = word,
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = InterTightFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = fontSize,
                        lineHeight = fontSize * 1.05f,
                        letterSpacing = if (isExpanded) (-4).sp else (-2.1).sp,
                        color = if (outlined) colors.strokeMuted else colors.text,
                        drawStyle = if (outlined) {
                            Stroke(width = strokePx, join = StrokeJoin.Round)
                        } else {
                            null
                        },
                    ),
                )
                Spacer(modifier = Modifier.width(24.dp))
                Box(
                    modifier = Modifier
                        .size(if (isExpanded) 10.dp else 7.dp)
                        .clip(CircleShape)
                        .background(colors.accent),
                )
            }
        }
    }
}
