package br.com.posturacerta

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.posturacerta.ui.home.HomeScreen
import br.com.posturacerta.ui.theme.PosturaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // O topo da tela é azul nos dois temas, então os ícones da barra de status são sempre claros.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContent { PosturaTheme { HomeScreen() } }
    }
}
