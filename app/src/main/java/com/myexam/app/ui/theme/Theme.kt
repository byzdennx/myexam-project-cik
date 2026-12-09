package com.myexam.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

val CardShape = RoundedCornerShape(8.dp)
val ButtonShape = RoundedCornerShape(8.dp)
val InputShape = RoundedCornerShape(6.dp)

private val MyExamLightColorScheme = lightColorScheme(
    primary = BotanicalForestGreen,
    onPrimary = PureWhite,
    primaryContainer = BotanicalForestGreenTint,
    onPrimaryContainer = BotanicalForestGreen,
    secondary = MutedStone,
    onSecondary = PureWhite,
    background = WarmOffWhite,
    onBackground = CharcoalInk,
    surface = PureSurface,
    onSurface = CharcoalInk,
    surfaceVariant = SubtleStoneSurface,
    onSurfaceVariant = MutedStone,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = SemanticDanger,
    onError = PureWhite,
    errorContainer = SemanticDangerTint,
    onErrorContainer = SemanticDanger
)

private val MyExamShapes = Shapes(
    extraSmall = InputShape,
    small = InputShape,
    medium = CardShape,
    large = CardShape,
    extraLarge = CardShape
)

@Composable
fun MyExamTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MyExamLightColorScheme,
        typography = MyExamTypography,
        shapes = MyExamShapes,
        content = content
    )
}
