package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CategoryAccents(
    val plnAccent: Color,
    val plnContainer: Color,
    val plnOnContainer: Color,
    val tvAccent: Color,
    val tvContainer: Color,
    val tvOnContainer: Color,
)

val LocalCategoryAccents = staticCompositionLocalOf {
    CategoryAccents(
        plnAccent = PlnAmberLight,
        plnContainer = PlnAmberContainerLight,
        plnOnContainer = PlnOnAmberContainerLight,
        tvAccent = TvBlueLight,
        tvContainer = TvBlueContainerLight,
        tvOnContainer = TvOnBlueContainerLight,
    )
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun CatatanPelangganTheme(
    isPlnActive: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val targetPrimary = when {
        darkTheme && isPlnActive -> PlnAmberDark
        darkTheme && !isPlnActive -> TvBlueDark
        !darkTheme && isPlnActive -> PlnAmberLight
        else -> TvBlueLight
    }
    val targetPrimaryContainer = when {
        darkTheme && isPlnActive -> PlnAmberContainerDark
        darkTheme && !isPlnActive -> TvBlueContainerDark
        !darkTheme && isPlnActive -> PlnAmberContainerLight
        else -> TvBlueContainerLight
    }
    val targetOnPrimaryContainer = when {
        darkTheme && isPlnActive -> PlnOnAmberContainerDark
        darkTheme && !isPlnActive -> TvOnBlueContainerDark
        !darkTheme && isPlnActive -> PlnOnAmberContainerLight
        else -> TvOnBlueContainerLight
    }

    val animatedPrimary by animateColorAsState(
        targetValue = targetPrimary,
        animationSpec = tween(durationMillis = 220),
        label = "primaryAccent",
    )
    val animatedPrimaryContainer by animateColorAsState(
        targetValue = targetPrimaryContainer,
        animationSpec = tween(durationMillis = 220),
        label = "primaryContainerAccent",
    )
    val animatedOnPrimaryContainer by animateColorAsState(
        targetValue = targetOnPrimaryContainer,
        animationSpec = tween(durationMillis = 220),
        label = "onPrimaryContainerAccent",
    )

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = animatedPrimary,
            onPrimary = Color(0xFF111418),
            primaryContainer = animatedPrimaryContainer,
            onPrimaryContainer = animatedOnPrimaryContainer,
            secondary = TvBlueDark,
            onSecondary = Color(0xFF0A1B3D),
            background = DarkBackground,
            onBackground = DarkOnSurface,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline,
            outlineVariant = DarkOutline,
            error = DangerDark,
            onError = Color(0xFF2B0B0B),
            errorContainer = DangerContainerDark,
            onErrorContainer = DangerDark,
        )
    } else {
        lightColorScheme(
            primary = animatedPrimary,
            onPrimary = Color.White,
            primaryContainer = animatedPrimaryContainer,
            onPrimaryContainer = animatedOnPrimaryContainer,
            secondary = TvBlueLight,
            onSecondary = Color.White,
            background = LightBackground,
            onBackground = LightOnSurface,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline,
            outlineVariant = LightOutline,
            error = DangerLight,
            onError = Color.White,
            errorContainer = DangerContainerLight,
            onErrorContainer = DangerLight,
        )
    }

    val accents = if (darkTheme) {
        CategoryAccents(
            plnAccent = PlnAmberDark,
            plnContainer = PlnAmberContainerDark,
            plnOnContainer = PlnOnAmberContainerDark,
            tvAccent = TvBlueDark,
            tvContainer = TvBlueContainerDark,
            tvOnContainer = TvOnBlueContainerDark,
        )
    } else {
        CategoryAccents(
            plnAccent = PlnAmberLight,
            plnContainer = PlnAmberContainerLight,
            plnOnContainer = PlnOnAmberContainerLight,
            tvAccent = TvBlueLight,
            tvContainer = TvBlueContainerLight,
            tvOnContainer = TvOnBlueContainerLight,
        )
    }

    CompositionLocalProvider(LocalCategoryAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
