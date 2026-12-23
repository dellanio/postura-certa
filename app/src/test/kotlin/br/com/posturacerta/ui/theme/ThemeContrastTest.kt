package br.com.posturacerta.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {
    @Test
    fun `tema claro tem texto legivel em todos os fundos`() = assertReadable(LightColors)

    @Test
    fun `tema escuro tem texto legivel em todos os fundos`() = assertReadable(DarkColors)

    private fun assertReadable(colors: ColorScheme) {
        val failures = textPairs(colors)
            .map { (name, text, background) -> name to contrast(text, background) }
            .filter { (_, ratio) -> ratio < MIN_TEXT_CONTRAST }
        assertTrue("Contraste abaixo de $MIN_TEXT_CONTRAST: $failures", failures.isEmpty())
    }

    private fun textPairs(c: ColorScheme): List<Triple<String, Color, Color>> {
        val surfaces = mapOf(
            "background" to c.background,
            "surface" to c.surface,
            "surfaceDim" to c.surfaceDim,
            "surfaceBright" to c.surfaceBright,
            "surfaceVariant" to c.surfaceVariant,
            "surfaceContainerLowest" to c.surfaceContainerLowest,
            "surfaceContainerLow" to c.surfaceContainerLow,
            "surfaceContainer" to c.surfaceContainer,
            "surfaceContainerHigh" to c.surfaceContainerHigh,
            "surfaceContainerHighest" to c.surfaceContainerHighest,
        )
        val texts = mapOf(
            "onBackground" to c.onBackground,
            "onSurface" to c.onSurface,
            "onSurfaceVariant" to c.onSurfaceVariant,
            "primary" to c.primary,
        )
        return surfaces.flatMap { (surface, background) ->
            texts.map { (text, color) -> Triple("$text/$surface", color, background) }
        } + listOf(
            Triple("onPrimary/primary", c.onPrimary, c.primary),
            Triple("onPrimaryContainer/primaryContainer", c.onPrimaryContainer, c.primaryContainer),
            Triple("onSecondary/secondary", c.onSecondary, c.secondary),
            Triple("onSecondaryContainer/secondaryContainer", c.onSecondaryContainer, c.secondaryContainer),
            Triple("onTertiary/tertiary", c.onTertiary, c.tertiary),
            Triple("onTertiaryContainer/tertiaryContainer", c.onTertiaryContainer, c.tertiaryContainer),
            Triple("onError/error", c.onError, c.error),
            Triple("onErrorContainer/errorContainer", c.onErrorContainer, c.errorContainer),
            Triple("inverseOnSurface/inverseSurface", c.inverseOnSurface, c.inverseSurface),
            Triple("inversePrimary/inverseSurface", c.inversePrimary, c.inverseSurface),
        )
    }

    private fun contrast(a: Color, b: Color): Float {
        val (light, dark) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (light + 0.05f) / (dark + 0.05f)
    }

    private companion object {
        const val MIN_TEXT_CONTRAST = 4.5f
    }
}
