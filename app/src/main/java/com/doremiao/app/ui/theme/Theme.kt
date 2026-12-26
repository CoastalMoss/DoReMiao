package com.doremiao.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.doremiao.app.domain.model.ThemePreference

object DoReMiaoColors {
    val GingerPrimary = Color(0xFFFF7A2F)
    val GingerDark = Color(0xFFD45A14)
    val GingerSoft = Color(0xFFFFE5D4)

    val TealSecondary = Color(0xFF2EC4B6)
    val TealDark = Color(0xFF1B968B)
    val TealSoft = Color(0xFFD6F6F2)

    val SuccessGreen = Color(0xFF38B67A)
    val SuccessDark = Color(0xFF228E5B)
    val SuccessSoft = Color(0xFFD9F7E8)

    val ErrorCoral = Color(0xFFEF5350)
    val ErrorDark = Color(0xFFC62828)
    val ErrorSoft = Color(0xFFFFE1E0)

    val GoldStar = Color(0xFFFFB800)
    val GoldDark = Color(0xFFD49100)
    val GoldSoft = Color(0xFFFFF3CC)

    val BerryPurple = Color(0xFF9B6BFF)
    val BerryDark = Color(0xFF7242D9)

    val SkyBlue = Color(0xFF4C8BF5)
    val SkyDark = Color(0xFF2D68CC)
}

@Immutable
data class DoReMiaoExtraColors(
    val cardBorder: Color,
    val subtleSurface: Color,
    val staffInk: Color,
    val staffPaper: Color,
    val mutedText: Color,
    val isDark: Boolean
)

val LocalDoReMiaoColors = staticCompositionLocalOf {
    DoReMiaoExtraColors(
        cardBorder = Color(0xFFEDE0D4),
        subtleSurface = Color(0xFFF7EFE7),
        staffInk = Color(0xFF261E34),
        staffPaper = Color(0xFFFFFFFF),
        mutedText = Color(0xFF6F657A),
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = DoReMiaoColors.GingerPrimary,
    onPrimary = Color.White,
    primaryContainer = DoReMiaoColors.GingerSoft,
    onPrimaryContainer = Color(0xFF4A1B00),
    secondary = DoReMiaoColors.TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = DoReMiaoColors.TealSoft,
    onSecondaryContainer = Color(0xFF003732),
    tertiary = DoReMiaoColors.BerryPurple,
    onTertiary = Color.White,
    background = Color(0xFFFFF9F2),
    onBackground = Color(0xFF261E34),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF261E34),
    surfaceVariant = Color(0xFFF6EDE4),
    onSurfaceVariant = Color(0xFF645B70),
    outline = Color(0xFFE6D9CC),
    error = DoReMiaoColors.ErrorCoral,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF8F4C),
    onPrimary = Color(0xFF2C1000),
    primaryContainer = Color(0xFF56250B),
    onPrimaryContainer = Color(0xFFFFDCC7),
    secondary = Color(0xFF45D6C8),
    onSecondary = Color(0xFF002B27),
    secondaryContainer = Color(0xFF0F4A45),
    onSecondaryContainer = Color(0xFFC8F7F2),
    tertiary = Color(0xFFB38FFF),
    onTertiary = Color(0xFF220959),
    background = Color(0xFF171422),
    onBackground = Color(0xFFF7F2EC),
    surface = Color(0xFF221E32),
    onSurface = Color(0xFFF7F2EC),
    surfaceVariant = Color(0xFF2E2942),
    onSurfaceVariant = Color(0xFFB8AFC7),
    outline = Color(0xFF3E3857),
    error = Color(0xFFFF6E6B),
    onError = Color(0xFF3B0807)
)

private val DoReMiaoTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun DoReMiaoTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) {
        DoReMiaoExtraColors(
            cardBorder = Color(0xFF393352),
            subtleSurface = Color(0xFF2B2640),
            staffInk = Color(0xFFF6F1EB),
            staffPaper = Color(0xFF262238),
            mutedText = Color(0xFFAFA6C2),
            isDark = true
        )
    } else {
        DoReMiaoExtraColors(
            cardBorder = Color(0xFFEDE0D4),
            subtleSurface = Color(0xFFF7EFE7),
            staffInk = Color(0xFF261E34),
            staffPaper = Color(0xFFFFFFFF),
            mutedText = Color(0xFF6F657A),
            isDark = false
        )
    }

    CompositionLocalProvider(LocalDoReMiaoColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DoReMiaoTypography,
            content = content
        )
    }
}
