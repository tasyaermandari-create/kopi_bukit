package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Skema warna terang utama bernuansa cokelat kopi dan krem hangat
private val KopiBukitLightColorScheme = lightColorScheme(
    primary = CoffeeBrown,
    onPrimary = Color.White,
    primaryContainer = LatteContainer,
    onPrimaryContainer = EspressoInk,
    secondary = CaramelAccent,
    onSecondary = Color.White,
    secondaryContainer = CaramelContainer,
    onSecondaryContainer = CoffeeBrownDark,
    tertiary = LeafGreenAccent,
    onTertiary = Color.White,
    tertiaryContainer = LeafGreenContainer,
    onTertiaryContainer = EspressoInk,
    background = CreamBackground,
    onBackground = EspressoInk,
    surface = CreamBackground,
    onSurface = EspressoInk,
    surfaceVariant = WarmSandContainer,
    onSurfaceVariant = RoastedBeanMuted,
    surfaceContainerLow = WarmIvoryCard,
    surfaceContainer = WarmSandContainer,
    outline = WarmOutline,
    outlineVariant = WarmOutlineSubtle
)

// Skema warna gelap bernuansa kopi sangrai malam
private val KopiBukitDarkColorScheme = darkColorScheme(
    primary = WarmLatteLight,
    onPrimary = DarkEspressoBackground,
    primaryContainer = CoffeeBrown,
    onPrimaryContainer = CreamTextLight,
    secondary = CaramelLight,
    onSecondary = DarkEspressoBackground,
    secondaryContainer = DarkRoastContainer,
    onSecondaryContainer = CaramelLight,
    tertiary = LeafGreenLight,
    onTertiary = DarkEspressoBackground,
    background = DarkEspressoBackground,
    onBackground = CreamTextLight,
    surface = DarkEspressoBackground,
    onSurface = CreamTextLight,
    surfaceVariant = DarkRoastContainer,
    onSurfaceVariant = CreamMutedLight,
    surfaceContainerLow = DarkRoastSurface,
    surfaceContainer = DarkRoastContainer,
    outline = DarkOutline,
    outlineVariant = DarkRoastContainer
)

// Sudut membulat yang lembut dan konsisten di seluruh komponen
val KopiBukitShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

/**
 * Tema utama aplikasi Kopi Bukit.
 * Warna dinamis dimatikan secara default agar identitas cokelat kopi dan krem hangat tetap terjaga.
 */
@Composable
fun KopiBukitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> KopiBukitDarkColorScheme
        else -> KopiBukitLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KopiBukitShapes,
        content = content
    )
}
