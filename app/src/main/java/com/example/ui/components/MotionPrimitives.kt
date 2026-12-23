package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PortfolioSection
import com.example.ui.theme.InterTightFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val StudioEase = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1.0f)
val StudioWipe = CubicBezierEasing(0.76f, 0.0f, 0.24f, 1.0f)

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
        } catch (_: Exception) {
            1f
        }
        scale == 0f
    }
}

@Composable
fun PreloaderOverlay(
    brandWord: String,
    reducedMotion: Boolean,
    visible: Boolean,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val progress = remember { Animatable(0f) }
    val slideOffset = remember { Animatable(0f) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
            slideOffset.snapTo(1f)
            onComplete()
        } else {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1250, easing = StudioEase),
            )
            delay(140)
            launch {
                slideOffset.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 720, easing = StudioWipe),
                )
            }
            delay(280)
            onComplete()
        }
    }

    if (visible || slideOffset.value < 0.999f) {
        val percent = (progress.value * 100f).toInt().coerceIn(0, 100)
        Box(
            modifier = modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = -slideOffset.value * size.height
                }
                .background(colors.ink)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = buildAnnotatedString {
                        append(brandWord.lowercase())
                        withStyle(SpanStyle(color = colors.accent)) { append(".") }
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        color = colors.muted,
                    ),
                )
                Text(
                    text = stringResource(R.string.loading_experience),
                    style = MaterialTheme.typography.labelMedium.copy(color = colors.muted),
                )
            }

            Row(
                modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 28.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "$percent",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = InterTightFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 112.sp,
                        lineHeight = 96.sp,
                        letterSpacing = (-7.5).sp,
                        fontFeatureSettings = "tnum",
                        color = colors.text,
                    ),
                )
                Text(
                    text = "%",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = InterTightFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 96.sp,
                        lineHeight = 96.sp,
                        letterSpacing = (-5).sp,
                        color = colors.accent,
                    ),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.BottomCenter)
                    .background(colors.line),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            scaleX = progress.value
                        }
                        .background(colors.accent),
                )
            }
        }
    }
}

@Composable
fun StudioTopBar(
    brandWord: String,
    scrollProgress: Float,
    visible: Boolean,
    isExpanded: Boolean,
    isMenuOpen: Boolean,
    onLogoClick: () -> Unit,
    onMenuToggle: () -> Unit,
    onNavigate: (PortfolioSection) -> Unit,
    onCustomizeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    Box(modifier = modifier.fillMaxWidth()) {
        // Hairline scroll progress bar pinned to very top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    scaleX = scrollProgress.coerceIn(0f, 1f)
                }
                .background(colors.accent),
        )

        AnimatedVisibility(
            visible = visible || isMenuOpen,
            enter = slideInVertically(animationSpec = tween(320, easing = StudioEase)) { -it },
            exit = slideOutVertically(animationSpec = tween(280, easing = StudioEase)) { -it },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = if (isExpanded) 40.dp else 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val logoDesc = "$brandWord, back to top"
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onLogoClick)
                        .padding(horizontal = 4.dp)
                        .semantics { contentDescription = logoDesc }
                        .testTag("nav_logo_button"),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = buildAnnotatedString {
                            append(brandWord.lowercase())
                            withStyle(SpanStyle(color = colors.accent)) { append(".") }
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 23.sp,
                            letterSpacing = (-1).sp,
                            color = colors.text,
                        ),
                    )
                }

                if (isExpanded) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.ink2.copy(alpha = 0.94f))
                            .border(1.dp, colors.line, RoundedCornerShape(999.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val navItems = listOf(
                            PortfolioSection.ABOUT,
                            PortfolioSection.SERVICES,
                            PortfolioSection.WORK,
                            PortfolioSection.GITHUB,
                            PortfolioSection.CONTACT,
                        )
                        navItems.forEach { section ->
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onNavigate(section) }
                                    .padding(horizontal = 16.dp)
                                    .testTag("nav_link_${section.name.lowercase()}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = section.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 14.sp,
                                        color = colors.muted,
                                    ),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onCustomizeClick)
                                .testTag("nav_customize_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.nav_customize),
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = onCustomizeClick,
                            shape = CircleShape,
                            color = colors.ink2.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, colors.line),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("nav_customize_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = stringResource(R.string.nav_customize),
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        Surface(
                            onClick = onMenuToggle,
                            shape = CircleShape,
                            color = colors.ink2.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, if (isMenuOpen) colors.accent else colors.line),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("nav_menu_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isMenuOpen) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.menu_close_desc),
                                        tint = colors.text,
                                        modifier = Modifier.size(20.dp),
                                    )
                                } else {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.semantics {
                                            contentDescription = "Open navigation menu"
                                        },
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(16.dp)
                                                .height(1.5.dp)
                                                .background(colors.text),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(16.dp)
                                                .height(1.5.dp)
                                                .background(colors.text),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullScreenMenuOverlay(
    visible: Boolean,
    location: String,
    accentHex: String,
    onNavigate: (PortfolioSection) -> Unit,
    onCustomizeClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(animationSpec = tween(420, easing = StudioWipe)) { -it },
        exit = slideOutVertically(animationSpec = tween(360, easing = StudioWipe)) { -it },
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.ink)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 24.dp, vertical = 88.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val items = listOf(
                    "01" to PortfolioSection.ABOUT,
                    "02" to PortfolioSection.SERVICES,
                    "03" to PortfolioSection.WORK,
                    "04" to PortfolioSection.GITHUB,
                    "05" to PortfolioSection.CONTACT,
                )
                items.forEach { (num, section) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onClose()
                                onNavigate(section)
                            }
                            .padding(vertical = 8.dp)
                            .testTag("menu_item_${section.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = num,
                            style = MaterialTheme.typography.labelMedium.copy(color = colors.accent),
                        )
                        Text(
                            text = section.label,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 48.sp,
                                lineHeight = 52.sp,
                                letterSpacing = (-2.4).sp,
                                color = colors.text,
                            ),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                HorizontalDivider(color = colors.line)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = location.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(color = colors.muted),
                        )
                        Text(
                            text = "ACCENT $accentHex",
                            style = MaterialTheme.typography.labelSmall.copy(color = colors.accent),
                        )
                    }
                    PillButton(
                        text = stringResource(R.string.nav_customize),
                        onClick = onCustomizeClick,
                        filled = true,
                        testTag = "menu_customize_button",
                    )
                }
            }
        }
    }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    testTag: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = StudioTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 120, easing = StudioEase),
        label = "pill_scale",
    )

    val bgColor = when {
        filled && isPressed -> colors.accentHover
        filled -> colors.accent
        isPressed -> colors.ink3
        else -> colors.ink
    }
    val fgColor = if (filled) colors.ink else colors.text
    val borderColor = when {
        filled && isPressed -> colors.accentHover
        filled -> colors.accent
        isPressed -> colors.text
        else -> colors.buttonBorder
    }

    val baseModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = baseModifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leadingIcon?.invoke()
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = fgColor,
                ),
            )
        }
    }
}

@Composable
fun SectionHeaderTag(
    index: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = index,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                color = colors.accent,
            ),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(color = colors.muted),
        )
    }
}

@Composable
fun BlinkingEyebrow(
    text: String,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = StudioTheme.colors
    val dotAlpha = if (reducedMotion) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "eyebrow_blink")
        val a by transition.animateFloat(
            initialValue = 1f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = StudioEase),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "dot_alpha",
        )
        a
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(dotAlpha)
                .clip(CircleShape)
                .background(colors.accent),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(color = colors.muted),
        )
    }
}
