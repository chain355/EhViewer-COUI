package io.github.suqi8.coui.kmp.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Stable
data class Colors(
    val primary: Color,
    val onPrimary: Color,
    val error: Color,
    val background: Color,
    val backgroundWithCard: Color,
    val backgroundElevated: Color,
    val backgroundElevatedWithCard: Color,
    val backgroundTop: Color,
    val surface: Color,
    val surfaceTop: Color,
    val surfaceWithCard: Color,
    val card: Color,
    val cardBackground: Color,
    val cardPressed: Color,
    val labelPrimary: Color,
    val labelSecondary: Color,
    val labelSecondaryVariant: Color,
    val labelTertiary: Color,
    val labelOnColor: Color,
    val containerTheme: Color,
    val primaryText: Color,
    val mask: Color,
    val divider: Color,
    val disabledNeutral: Color,
    val disable: Color = Color(0x4D0080FF),
    val disabledOnPrimaryButton: Color = Color(0x8AFFFFFF),
    val disabledSecondaryButton: Color = Color(0x14000000),
    val disabledOnSecondaryButton: Color = Color(0x42000000),
    val secondaryButton: Color = Color(0x14000000),
    val secondary: Color = Color(0x260080FF),
    val outline: Color = Color(0x1F000000),
    val sliderBackground: Color = Color(0x1F000000),
    val dialogButton: Color = Color(0x14000000),
    val dragHandle: Color = Color(0x29000000),
    val transparentButton: Color = Color(0x4DFFFFFF),
    val onTransparentButton: Color = Color.White,
    val disabledOnTransparentButton: Color = Color(0x80FFFFFF),
    val primaryTextOnPopup: Color = Color(0xFF0080FF),
    val errorDisabled: Color = Color(0x4DDB382C),
    val errorTextBg: Color = Color(0xFFE82A18),
    val success: Color = Color(0xFF00BD13),
    val tips: Color = Color(0xFF0080FF),
    val additional: Color = Color(0xFF0080FF),
    val assist: Color = Color(0xFF5C93E5),
    val bar: Color = Color(0xFFFAFAFA),
    val bottomBar: Color = Color(0xFFFAFAFA),
    val labelPrimaryVariant: Color = Color(0xB8000000),
    val labelQuaternary: Color = Color(0x14000000),
    val hintNeutral: Color = Color(0x42000000),
    val container4: Color = Color(0x0A000000),
    val container8: Color = Color(0x14000000),
    val container12: Color = Color(0x1F000000),
    val container16: Color = Color(0x29000000),
    val containerSolid: Color = Color(0xFFEBEBEB),
    val fillSolid: Color = Color(0xFFEBEBEB),
    val fillThin: Color = Color(0x0A000000),
    val controls: Color = Color(0x29000000),
    val quarternaryNeutral: Color = Color(0x14000000),
    val press: Color = Color(0x14000000),
    val hover: Color = Color(0x0A000000),
    val focus: Color = Color(0x14000000),
    val disabledTextFieldBorder: Color = Color(0x33000000),
    val disabledSliderThumb: Color = Color(0x4D000000),
    val disabledSliderKeyPoint: Color = Color(0x4D000000),
    val sliderThumbShadow: Color = Color.Black,
    val isDark: Boolean = false,
)

@Stable
data class TextStyles(
    val displayL: TextStyle = TextStyle(fontSize = 72.sp, fontWeight = FontWeight.Medium, lineHeight = 84.sp),
    val display: TextStyle = TextStyle(fontSize = 48.sp, fontWeight = FontWeight.Medium),
    val displayM: TextStyle = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.SemiBold, lineHeight = 44.sp),
    val displayS: TextStyle = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.SemiBold, lineHeight = 40.sp),
    val displayXS: TextStyle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold, lineHeight = 32.sp),
    val headlineL: TextStyle = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Medium, lineHeight = 36.sp),
    val headlineM: TextStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium, lineHeight = 28.sp),
    val headlineS: TextStyle = TextStyle(fontSize = 18.sp, fontWeight = FontWeight(550), lineHeight = 26.sp),
    val headlineXS: TextStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 24.sp),
    val bodyXL: TextStyle = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    val bodyL: TextStyle = TextStyle(fontSize = 15.sp, lineHeight = 23.sp),
    val bodyM: TextStyle = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
    val bodyS: TextStyle = TextStyle(fontSize = 13.sp, lineHeight = 20.sp),
    val bodyXS: TextStyle = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    val buttonL: TextStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 24.sp),
    val buttonM: TextStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, lineHeight = 22.sp),
    val buttonS: TextStyle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 18.sp),
    val description: TextStyle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp),
    val caption: TextStyle = TextStyle(fontSize = 10.sp, lineHeight = 14.sp),
    val tag: TextStyle = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Medium, lineHeight = 14.sp),
)

val LocalContentColor = compositionLocalOf { Color.Black }
val LocalTextStyles = compositionLocalOf { TextStyles() }

private val LocalCompatColors = compositionLocalOf {
    Colors(
        primary = Color(0xFF0080FF),
        onPrimary = Color.White,
        error = Color(0xFFDB382C),
        background = Color.White,
        backgroundWithCard = Color(0xFFF0F1F2),
        backgroundElevated = Color.White,
        backgroundElevatedWithCard = Color(0xFFF0F1F2),
        backgroundTop = Color.White,
        surface = Color.White,
        surfaceTop = Color.White,
        surfaceWithCard = Color(0xFFF0F1F2),
        card = Color.White,
        cardBackground = Color.White,
        cardPressed = Color(0xFFE6E6E6),
        labelPrimary = Color(0xE6000000),
        labelSecondary = Color(0x8A000000),
        labelSecondaryVariant = Color(0x66000000),
        labelTertiary = Color(0x42000000),
        labelOnColor = Color.White,
        containerTheme = Color(0xFF0080FF),
        primaryText = Color(0xFF0080FF),
        mask = Color(0x33000000),
        divider = Color(0x1F000000),
        disabledNeutral = Color(0x42000000),
    )
}

object COUITheme {
    val colorScheme: Colors
        @Composable @ReadOnlyComposable get() = LocalCompatColors.current
    val textStyles: TextStyles
        @Composable @ReadOnlyComposable get() = LocalTextStyles.current

    @Composable
    operator fun invoke(
        controller: Any? = null,
        textStyles: TextStyles = TextStyles(),
        content: @Composable () -> Unit,
    ) {
        val m = MaterialTheme.colorScheme
        val colors = remember(m) {
            val dark = m.background.luminanceCompat() < 0.5f
            Colors(
                primary = m.primary,
                onPrimary = m.onPrimary,
                error = m.error,
                background = m.background,
                backgroundWithCard = m.surface,
                backgroundElevated = m.surfaceContainerHigh,
                backgroundElevatedWithCard = m.surfaceContainerHigh,
                backgroundTop = m.surfaceContainerHighest,
                surface = m.surface,
                surfaceTop = m.surfaceContainerHighest,
                surfaceWithCard = m.surfaceContainer,
                card = m.surfaceContainer,
                cardBackground = m.surfaceContainerHigh,
                cardPressed = m.surfaceContainerHighest,
                labelPrimary = m.onSurface,
                labelSecondary = m.onSurfaceVariant,
                labelSecondaryVariant = m.onSurfaceVariant.copy(alpha = 0.68f),
                labelTertiary = m.onSurfaceVariant.copy(alpha = 0.45f),
                labelOnColor = m.onPrimary,
                containerTheme = m.primaryContainer,
                primaryText = m.primary,
                mask = m.scrim.copy(alpha = 0.5f),
                divider = m.outlineVariant,
                disabledNeutral = m.onSurface.copy(alpha = 0.38f),
                isDark = dark,
            )
        }
        CompositionLocalProvider(
            LocalCompatColors provides colors,
            LocalTextStyles provides textStyles,
            LocalContentColor provides colors.labelPrimary,
        ) { content() }
    }
}

private fun Color.luminanceCompat(): Float = 0.299f * red + 0.587f * green + 0.114f * blue
