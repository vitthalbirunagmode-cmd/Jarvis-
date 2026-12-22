package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JarvisColorScheme = darkColorScheme(
    primary = JarvisCyan,
    onPrimary = JarvisVoidBlack,
    primaryContainer = JarvisSurfaceElevated,
    onPrimaryContainer = JarvisCyan,
    secondary = JarvisElectricBlue,
    onSecondary = JarvisVoidBlack,
    secondaryContainer = JarvisSurface,
    onSecondaryContainer = JarvisSkyGlow,
    tertiary = JarvisAmber,
    onTertiary = JarvisVoidBlack,
    tertiaryContainer = ColorTokens.AmberContainer,
    onTertiaryContainer = JarvisAmber,
    background = JarvisVoidBlack,
    onBackground = JarvisIceText,
    surface = JarvisDeepNavy,
    onSurface = JarvisIceText,
    surfaceVariant = JarvisSurface,
    onSurfaceVariant = JarvisMutedText,
    outline = JarvisBorderBlue,
    outlineVariant = JarvisSurfaceBright,
    error = JarvisCrimson,
    onError = JarvisVoidBlack
)

private object ColorTokens {
    val AmberContainer = androidx.compose.ui.graphics.Color(0xFF2B2004)
}

val JarvisShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun JarvisTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JarvisColorScheme,
        typography = JarvisTypography,
        shapes = JarvisShapes,
        content = content
    )
}
