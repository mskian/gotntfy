package com.santhoshveer.gotntfy.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.santhoshveer.gotntfy.model.ThemeMode

internal object ExpressiveMotion {
    fun <T> spatialSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> fastSpatialSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> effectsSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
}

internal object ExpressiveShapes {
    val Hero = RoundedCornerShape(28.dp)
    val Card = RoundedCornerShape(24.dp)
    val InnerCard = RoundedCornerShape(18.dp)
    val Pill = RoundedCornerShape(50)
    val Input = RoundedCornerShape(18.dp)
    val Badge = RoundedCornerShape(14.dp)
    val GroupTop = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    val GroupMiddle = RoundedCornerShape(6.dp)
    val GroupBottom = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    val GroupSingle = RoundedCornerShape(24.dp)

    fun grouped(index: Int, count: Int): RoundedCornerShape = when {
        count <= 1 -> GroupSingle
        index == 0 -> GroupTop
        index == count - 1 -> GroupBottom
        else -> GroupMiddle
    }
}

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF8F1D24),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDAD8),
    onPrimaryContainer = Color(0xFF3B060B),
    inversePrimary = Color(0xFFFFB3B0),

    secondary = Color(0xFF725251),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF9DDDC),
    onSecondaryContainer = Color(0xFF2B1515),

    tertiary = Color(0xFF146C52),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFA8F2D3),
    onTertiaryContainer = Color(0xFF002116),

    background = Color(0xFFFFF8F7),
    onBackground = Color(0xFF211A1A),
    surface = Color(0xFFFFF8F7),
    onSurface = Color(0xFF211A1A),
    surfaceVariant = Color(0xFFF3DFDF),
    onSurfaceVariant = Color(0xFF524343),
    surfaceTint = Color(0xFF8F1D24),

    inverseSurface = Color(0xFF362E2E),
    inverseOnSurface = Color(0xFFFCEDED),

    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),

    outline = Color(0xFF857372),
    outlineVariant = Color(0xFFD8C2C1),
    scrim = Color(0xFF000000),

    surfaceBright = Color(0xFFFFF8F7),
    surfaceDim = Color(0xFFE5D7D6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF1F0),
    surfaceContainer = Color(0xFFF6EBEA),
    surfaceContainerHigh = Color(0xFFF0E4E3),
    surfaceContainerHighest = Color(0xFFEADEDD)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB3B0),
    onPrimary = Color(0xFF5A0A12),
    primaryContainer = Color(0xFF75121A),
    onPrimaryContainer = Color(0xFFFFDAD8),
    inversePrimary = Color(0xFF8F1D24),

    secondary = Color(0xFFE2BEBC),
    onSecondary = Color(0xFF422726),
    secondaryContainer = Color(0xFF5A3D3C),
    onSecondaryContainer = Color(0xFFFFDAD8),

    tertiary = Color(0xFF8CD6B9),
    onTertiary = Color(0xFF003828),
    tertiaryContainer = Color(0xFF00513C),
    onTertiaryContainer = Color(0xFFA8F2D3),

    background = Color(0xFF161111),
    onBackground = Color(0xFFEEE0DF),
    surface = Color(0xFF161111),
    onSurface = Color(0xFFEEE0DF),
    surfaceVariant = Color(0xFF524343),
    onSurfaceVariant = Color(0xFFD7C1C0),
    surfaceTint = Color(0xFFFFB3B0),

    inverseSurface = Color(0xFFEEE0DF),
    inverseOnSurface = Color(0xFF352D2D),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    outline = Color(0xFF9F8C8B),
    outlineVariant = Color(0xFF524343),
    scrim = Color(0xFF000000),

    surfaceBright = Color(0xFF3E3636),
    surfaceDim = Color(0xFF161111),
    surfaceContainerLowest = Color(0xFF110C0C),
    surfaceContainerLow = Color(0xFF1F1919),
    surfaceContainer = Color(0xFF241D1D),
    surfaceContainerHigh = Color(0xFF2F2727),
    surfaceContainerHighest = Color(0xFF3A3232)
)

private fun ColorScheme.softenLightDynamic(): ColorScheme = copy(
    primaryContainer = lerp(primaryContainer, surfaceContainerHigh, 0.38f),
    onPrimaryContainer = lerp(onPrimaryContainer, onSurface, 0.20f),
    secondaryContainer = lerp(secondaryContainer, surfaceContainerHigh, 0.35f),
    onSecondaryContainer = lerp(onSecondaryContainer, onSurface, 0.20f),
    tertiaryContainer = lerp(tertiaryContainer, surfaceContainerHigh, 0.38f),
    onTertiaryContainer = lerp(onTertiaryContainer, onSurface, 0.20f)
)

private val GotNtfyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private val ExpressiveTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.15).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.2.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.25.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
private fun Color.animated(): Color {
    val value by animateColorAsState(
        targetValue = this,
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "themeColor"
    )
    return value
}

@Composable
private fun animateColorScheme(target: ColorScheme): ColorScheme = target.copy(
    primary = target.primary.animated(),
    onPrimary = target.onPrimary.animated(),
    primaryContainer = target.primaryContainer.animated(),
    onPrimaryContainer = target.onPrimaryContainer.animated(),
    secondary = target.secondary.animated(),
    onSecondary = target.onSecondary.animated(),
    secondaryContainer = target.secondaryContainer.animated(),
    onSecondaryContainer = target.onSecondaryContainer.animated(),
    tertiary = target.tertiary.animated(),
    onTertiary = target.onTertiary.animated(),
    tertiaryContainer = target.tertiaryContainer.animated(),
    onTertiaryContainer = target.onTertiaryContainer.animated(),
    background = target.background.animated(),
    onBackground = target.onBackground.animated(),
    surface = target.surface.animated(),
    onSurface = target.onSurface.animated(),
    surfaceVariant = target.surfaceVariant.animated(),
    onSurfaceVariant = target.onSurfaceVariant.animated(),
    inverseSurface = target.inverseSurface.animated(),
    inverseOnSurface = target.inverseOnSurface.animated(),
    surfaceContainerLowest = target.surfaceContainerLowest.animated(),
    surfaceContainerLow = target.surfaceContainerLow.animated(),
    surfaceContainer = target.surfaceContainer.animated(),
    surfaceContainerHigh = target.surfaceContainerHigh.animated(),
    surfaceContainerHighest = target.surfaceContainerHighest.animated(),
    outline = target.outline.animated(),
    outlineVariant = target.outlineVariant.animated(),
    error = target.error.animated(),
    onError = target.onError.animated(),
    errorContainer = target.errorContainer.animated(),
    onErrorContainer = target.onErrorContainer.animated()
)

@Composable
internal fun previewColorsFor(mode: ThemeMode, dynamicColor: Boolean): Triple<Color, Color, Color> {
    val systemDark = isSystemInDarkTheme()
    val dark = when (mode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val scheme = when {
        dynamicColor -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context).softenLightDynamic()
        dark -> DarkColorScheme
        else -> LightColorScheme
    }
    return Triple(scheme.primary, scheme.primaryContainer, scheme.surface)
}

@Composable
fun GotNtfyTheme(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val targetScheme = when {
        dynamicColor -> if (darkTheme) {
            dynamicDarkColorScheme(context)
        } else {
            dynamicLightColorScheme(context).softenLightDynamic()
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val animatedScheme = animateColorScheme(targetScheme)

    val view = LocalView.current
    val isLightSurface = targetScheme.surface.luminance() > 0.5f
    val isLightNav = targetScheme.surfaceContainer.luminance() > 0.5f
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = isLightSurface
            insetsController.isAppearanceLightNavigationBars = isLightNav
            window.isNavigationBarContrastEnforced = false
        }
    }

    MaterialTheme(
        colorScheme = animatedScheme,
        shapes = GotNtfyShapes,
        typography = ExpressiveTypography,
        content = content
    )
}
