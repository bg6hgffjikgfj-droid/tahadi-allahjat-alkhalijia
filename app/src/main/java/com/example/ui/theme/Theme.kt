package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = GulfTeal,
    onPrimary = Color.White,
    primaryContainer = GulfTealContainer,
    onPrimaryContainer = OnGulfTealContainer,
    secondary = SaffronGold,
    onSecondary = Color.White,
    secondaryContainer = SaffronGoldContainer,
    onSecondaryContainer = OnSaffronGoldContainer,
    tertiary = HennaTerracotta,
    onTertiary = Color.White,
    tertiaryContainer = HennaContainer,
    onTertiaryContainer = OnHennaContainer,
    background = DesertParchment,
    onBackground = DeepEspressoInk,
    surface = WarmCardWhite,
    onSurface = DeepEspressoInk,
    surfaceVariant = SandSurface,
    onSurfaceVariant = MutedSlateInk,
    outline = SoftDesertBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = NightTealPrimary,
    onPrimary = NightOnTeal,
    primaryContainer = NightTealContainer,
    onPrimaryContainer = Color(0xFFD7F7F4),
    secondary = NightGoldSecondary,
    onSecondary = NightOnGold,
    secondaryContainer = NightGoldContainer,
    onSecondaryContainer = Color(0xFFFFEBC8),
    tertiary = Color(0xFFF08A78),
    onTertiary = Color(0xFF4A130A),
    tertiaryContainer = Color(0xFF6B2217),
    onTertiaryContainer = Color(0xFFFFDAD4),
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightMutedInk,
    outline = Color(0xFF334B4C)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GulfDialectsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
