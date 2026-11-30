package br.ufrn.revysa.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import kotlinx.coroutines.flow.StateFlow

@Composable
internal expect fun <T> StateFlow<T>.collectAsPlatformState(): State<T>
