package br.com.posturacerta.ui.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import br.com.posturacerta.ui.theme.PosturaTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class HomeScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun claro() = capture("inicial-claro")

    @Test
    fun escuro() = capture("inicial-escuro", darkTheme = true)

    @Test
    fun fonteGrande() = capture("inicial-fonte-200", fontScale = 2f)

    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xhdpi")
    fun paisagem() = capture("inicial-paisagem")

    private fun capture(name: String, darkTheme: Boolean = false, fontScale: Float = 1f) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                PosturaTheme(darkTheme = darkTheme) { HomeScreen() }
            }
        }
        compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")
    }
}
