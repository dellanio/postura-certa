package br.com.posturacerta.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.com.posturacerta.R
import br.com.posturacerta.analysis.Exercise

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val sideInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
    Column(modifier.fillMaxSize().background(colors.background)) {
        // Faixa fixa: mantém os ícones da barra de status legíveis quando a tela rola.
        Spacer(
            Modifier
                .fillMaxWidth()
                .background(colors.primaryContainer)
                .windowInsetsTopHeight(WindowInsets.safeDrawing),
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Header(Modifier.background(colors.primaryContainer).windowInsetsPadding(sideInsets))
            ExerciseList(Modifier.windowInsetsPadding(sideInsets))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
        }
    }
}

@Composable
private fun Header(modifier: Modifier = Modifier) {
    val onHeader = MaterialTheme.colorScheme.onPrimaryContainer
    Column(
        modifier.fillMaxWidth().padding(start = 24.dp, top = 32.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            stringResource(R.string.app_name),
            Modifier.semantics { heading() },
            color = onHeader,
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(stringResource(R.string.home_summary), color = onHeader, style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.home_status), color = onHeader, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ExerciseList(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp)) {
        Text(
            stringResource(R.string.home_exercises),
            Modifier.padding(bottom = 8.dp).semantics { heading() },
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium,
        )
        Exercise.entries.forEachIndexed { index, exercise ->
            if (index > 0) HorizontalDivider(color = colors.outlineVariant)
            Column(
                Modifier.fillMaxWidth().padding(vertical = 16.dp).semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    stringResource(exercise.nameRes),
                    color = colors.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    stringResource(exercise.tracksRes),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@get:StringRes
private val Exercise.nameRes: Int
    get() = when (this) {
        Exercise.SQUAT -> R.string.exercise_squat
        Exercise.PUSH_UP -> R.string.exercise_push_up
        Exercise.BICEPS_CURL -> R.string.exercise_biceps_curl
    }

@get:StringRes
private val Exercise.tracksRes: Int
    get() = when (this) {
        Exercise.SQUAT -> R.string.exercise_squat_tracks
        Exercise.PUSH_UP -> R.string.exercise_push_up_tracks
        Exercise.BICEPS_CURL -> R.string.exercise_biceps_curl_tracks
    }
