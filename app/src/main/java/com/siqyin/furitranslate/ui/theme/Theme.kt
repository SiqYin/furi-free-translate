package com.siqyin.furitranslate.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fallback Material 3 palette, tuned after the wugniu_zyinzozin / wugniu_yundu reference sites
// (blue primary #2d5f8b, cool paper surface #f6f8fd). Android 12+ replaces it with dynamic colors.
private val LightColors = lightColorScheme(
    primary = Color(0xFF2D5F8B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E4FF),
    onPrimaryContainer = Color(0xFF001D36),
    secondary = Color(0xFF516070),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E3F6),
    onSecondaryContainer = Color(0xFF0E1C2A),
    tertiary = Color(0xFF8A5A2B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCB7),
    onTertiaryContainer = Color(0xFF2E1500),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF6F8FD),
    onBackground = Color(0xFF191C20),
    surface = Color(0xFFF6F8FD),
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFE1E5EC),
    onSurfaceVariant = Color(0xFF42474E),
    outline = Color(0xFF72777F),
    outlineVariant = Color(0xFFC2C7CF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F3FA),
    surfaceContainer = Color(0xFFE9EDF5),
    surfaceContainerHigh = Color(0xFFE3E7EF),
    surfaceContainerHighest = Color(0xFFDCE1E9),
    inverseSurface = Color(0xFF2E3135),
    inverseOnSurface = Color(0xFFEFF0F6),
    inversePrimary = Color(0xFFA6C8F5),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA6C8F5),
    onPrimary = Color(0xFF00325A),
    primaryContainer = Color(0xFF144A75),
    onPrimaryContainer = Color(0xFFD3E4FF),
    secondary = Color(0xFFB9C8DA),
    onSecondary = Color(0xFF243141),
    secondaryContainer = Color(0xFF3A4858),
    onSecondaryContainer = Color(0xFFD5E3F6),
    tertiary = Color(0xFFF4BD85),
    onTertiary = Color(0xFF4A2800),
    tertiaryContainer = Color(0xFF6A3D0A),
    onTertiaryContainer = Color(0xFFFFDCB7),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF111418),
    onBackground = Color(0xFFE1E2E8),
    surface = Color(0xFF111418),
    onSurface = Color(0xFFE1E2E8),
    surfaceVariant = Color(0xFF42474E),
    onSurfaceVariant = Color(0xFFC2C7CF),
    outline = Color(0xFF8C9199),
    outlineVariant = Color(0xFF42474E),
    surfaceContainerLowest = Color(0xFF0C0F12),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainer = Color(0xFF1D2024),
    surfaceContainerHigh = Color(0xFF282A2F),
    surfaceContainerHighest = Color(0xFF33353A),
    inverseSurface = Color(0xFFE1E2E8),
    inverseOnSurface = Color(0xFF2E3135),
    inversePrimary = Color(0xFF2D5F8B),
)

private val FuriShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

private val FuriTypography = Typography().let { base ->
    base.copy(
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp),
    )
}

@Composable
fun FuriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = FuriShapes,
        typography = FuriTypography,
        content = content,
    )
}

/** Shared translation text style: large, airy, easy to scan like Google Translate. */
val TranslateInputTextStyle = TextStyle(
    fontSize = 22.sp,
    lineHeight = 32.sp,
    fontWeight = FontWeight.Normal,
    letterSpacing = 0.sp,
)

val TranslateOutputTextStyle = TextStyle(
    fontSize = 22.sp,
    lineHeight = 32.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)
