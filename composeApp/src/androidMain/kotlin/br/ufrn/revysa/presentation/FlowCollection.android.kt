package br.ufrn.revysa.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow

@Composable
internal actual fun <T> StateFlow<T>.collectAsPlatformState(): State<T> =
    collectAsStateWithLifecycle(minActiveState = Lifecycle.State.STARTED)
