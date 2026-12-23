package br.com.posturacerta.ui.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import br.com.posturacerta.ui.theme.PosturaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Sem o modo nativo, o Robolectric mede cada letra com 1 pixel e nenhum texto quebra linha.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `mostra os tres exercicios`() {
        show()
        listOf("Agachamento", "Flexão de braço", "Rosca direta").forEach {
            compose.onNodeWithText(it).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun `nada parece tocavel enquanto a calibracao nao existe`() {
        show()
        compose.onAllNodes(hasClickAction()).assertCountEquals(0)
    }

    @Test
    fun `fonte em 200 por cento nao corta texto e alcanca o ultimo exercicio`() {
        show(fontScale = 2f)
        assertNoClippedText()
        compose.onNodeWithText("Rosca direta").performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
    fun `celular deitado alcanca o ultimo exercicio`() {
        show()
        assertNoClippedText()
        compose.onNodeWithText("Rosca direta").performScrollTo().assertIsDisplayed()
    }

    private fun show(fontScale: Float = 1f) = compose.setContent {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
            PosturaTheme { HomeScreen() }
        }
    }

    private fun assertNoClippedText() {
        val hasLayout = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
        val layouts = mutableListOf<TextLayoutResult>()
        for (node in compose.onAllNodes(hasLayout, useUnmergedTree = true).fetchSemanticsNodes()) {
            assertTrue(node.config[SemanticsActions.GetTextLayoutResult].action!!(layouts))
        }
        assertTrue("Nenhum texto medido", layouts.isNotEmpty())
        assertEquals(emptyList<String>(), layouts.filter { it.isClipped() }.map { it.layoutInput.text.text })
    }

    /** `hasVisualOverflow` não serve aqui: compara com a largura máxima e acusa todo texto mais curto que a tela. */
    private fun TextLayoutResult.isClipped() = multiParagraph.didExceedMaxLines || (0 until lineCount).any { line ->
        isLineEllipsized(line) || getLineBottom(line) > size.height + 1 || getLineRight(line) > size.width + 1
    }
}
