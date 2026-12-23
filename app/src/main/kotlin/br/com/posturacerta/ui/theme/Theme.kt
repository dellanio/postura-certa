package br.com.posturacerta.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.posturacerta.R

private val ChalkBlue = Color(0xFF2A46C8)
private val ChalkLight = Color(0xFFA9B8FF)
private val Wall = Color(0xFFF2F5FC)
private val Ink = Color(0xFF121A3A)
private val Night = Color(0xFF0D1330)
private val NightHigh = Color(0xFF1A2350)

// Verde e vermelho ficam fora do tema: só a tela de treino os usa, para o veredito da execução.
// O papel "error" do Material existe no esquema, mas nenhuma outra tela deve usá-lo como enfeite.
internal val LightColors = lightColorScheme(
    primary = ChalkBlue,
    onPrimary = Color.White,
    primaryContainer = ChalkBlue,
    onPrimaryContainer = Color.White,
    inversePrimary = ChalkLight,
    secondary = Color(0xFF414B78),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E0FA),
    onSecondaryContainer = Ink,
    tertiary = Color(0xFF414B78),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD9E0FA),
    onTertiaryContainer = Ink,
    background = Wall,
    onBackground = Ink,
    surface = Wall,
    onSurface = Ink,
    surfaceVariant = Color(0xFFDFE5F6),
    onSurfaceVariant = Color(0xFF414B78),
    surfaceTint = ChalkBlue,
    inverseSurface = NightHigh,
    inverseOnSurface = Wall,
    error = Color(0xFFB3201A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF6B759F),
    outlineVariant = Color(0xFFC3CCE6),
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFD6DDF0),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFECF0FA),
    surfaceContainer = Color(0xFFE6EBF8),
    surfaceContainerHigh = Color(0xFFDFE5F6),
    surfaceContainerHighest = Color(0xFFD9E0F3),
)

internal val DarkColors = darkColorScheme(
    primary = ChalkLight,
    onPrimary = Night,
    primaryContainer = NightHigh,
    onPrimaryContainer = Color(0xFFE6EAFF),
    inversePrimary = ChalkBlue,
    secondary = Color(0xFFC0C9EA),
    onSecondary = Night,
    secondaryContainer = Color(0xFF2B3568),
    onSecondaryContainer = Color(0xFFE6EAFF),
    tertiary = Color(0xFFC0C9EA),
    onTertiary = Night,
    tertiaryContainer = Color(0xFF2B3568),
    onTertiaryContainer = Color(0xFFE6EAFF),
    background = Night,
    onBackground = Color(0xFFE9EDFB),
    surface = Night,
    onSurface = Color(0xFFE9EDFB),
    surfaceVariant = Color(0xFF232D5E),
    onSurfaceVariant = Color(0xFFBCC5E6),
    surfaceTint = ChalkLight,
    inverseSurface = Wall,
    inverseOnSurface = Ink,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8791BC),
    outlineVariant = Color(0xFF343F73),
    surfaceBright = Color(0xFF2B3568),
    surfaceDim = Night,
    surfaceContainerLowest = Color(0xFF090E25),
    surfaceContainerLow = Color(0xFF131A3E),
    surfaceContainer = Color(0xFF171F48),
    surfaceContainerHigh = NightHigh,
    surfaceContainerHighest = Color(0xFF232D5E),
)

private val Barlow = FontFamily(Font(R.font.barlow_semibold, FontWeight.SemiBold))

private val PosturaTypography = Typography().run {
    copy(
        headlineLarge = headlineLarge.copy(fontFamily = Barlow, fontWeight = FontWeight.SemiBold),
        headlineMedium = headlineMedium.copy(fontFamily = Barlow, fontWeight = FontWeight.SemiBold),
        headlineSmall = headlineSmall.copy(fontFamily = Barlow, fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontFamily = Barlow, fontWeight = FontWeight.SemiBold),
    )
}

private val PosturaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(12.dp),
)

/** Sem cor dinâmica: o papel de parede da pessoa poderia trazer verde ou vermelho para fora do veredito. */
@Composable
fun PosturaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = PosturaShapes,
        typography = PosturaTypography,
        content = content,
    )
}
