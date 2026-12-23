package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AccentPreset(val label: String, val hexLabel: String) {
    SIGNAL_GREEN("Signal Green", "#2EE57A"),
    LIME("Lime", "#B9FF3C"),
}

@Immutable
data class StudioPalette(
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val line: Color,
    val buttonBorder: Color,
    val text: Color,
    val textLead: Color,
    val textSecondary: Color,
    val textChip: Color,
    val muted: Color,
    val dim: Color,
    val strokeMuted: Color,
    val accent: Color,
    val accentHover: Color,
    val graph0: Color,
    val graph1: Color,
    val graph2: Color,
    val graph3: Color,
    val graph4: Color,
) {
    fun graphColor(level: Int): Color = when (level) {
        1 -> graph1
        2 -> graph2
        3 -> graph3
        4 -> graph4
        else -> graph0
    }
}

val SignalGreenPalette = StudioPalette(
    ink = Ink,
    ink2 = Ink2,
    ink3 = Ink3,
    line = Line,
    buttonBorder = ButtonBorder,
    text = TextPrimary,
    textLead = TextLead,
    textSecondary = TextSecondary,
    textChip = TextChip,
    muted = TextMuted,
    dim = TextDim,
    strokeMuted = StrokeMuted,
    accent = SignalGreen,
    accentHover = SignalGreenHover,
    graph0 = GraphLevel0,
    graph1 = GraphLevel1,
    graph2 = GraphLevel2,
    graph3 = GraphLevel3,
    graph4 = GraphLevel4,
)

val LimePalette = StudioPalette(
    ink = LimeBg,
    ink2 = LimeCard,
    ink3 = LimeCardHover,
    line = LimeLine,
    buttonBorder = ButtonBorder,
    text = TextPrimary,
    textLead = TextLead,
    textSecondary = TextSecondary,
    textChip = TextChip,
    muted = TextMuted,
    dim = TextDim,
    strokeMuted = StrokeMuted,
    accent = LimeAccent,
    accentHover = LimeAccentHover,
    graph0 = GraphLevel0,
    graph1 = LimeGraph1,
    graph2 = LimeGraph2,
    graph3 = LimeGraph3,
    graph4 = LimeGraph4,
)

val LocalStudioPalette = staticCompositionLocalOf { SignalGreenPalette }

object StudioTheme {
    val colors: StudioPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalStudioPalette.current
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(999.dp),
)

@Composable
fun AnkitStudioTheme(
    accentPreset: AccentPreset = AccentPreset.SIGNAL_GREEN,
    content: @Composable () -> Unit,
) {
    val studioPalette = when (accentPreset) {
        AccentPreset.SIGNAL_GREEN -> SignalGreenPalette
        AccentPreset.LIME -> LimePalette
    }

    val colorScheme = darkColorScheme(
        primary = studioPalette.accent,
        onPrimary = studioPalette.ink,
        secondary = studioPalette.accentHover,
        onSecondary = studioPalette.ink,
        background = studioPalette.ink,
        onBackground = studioPalette.text,
        surface = studioPalette.ink2,
        onSurface = studioPalette.text,
        surfaceVariant = studioPalette.ink3,
        onSurfaceVariant = studioPalette.muted,
        outline = studioPalette.line,
        outlineVariant = studioPalette.buttonBorder,
    )

    CompositionLocalProvider(LocalStudioPalette provides studioPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
