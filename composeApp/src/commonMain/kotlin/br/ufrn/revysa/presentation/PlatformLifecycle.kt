package br.ufrn.revysa.presentation

import androidx.compose.runtime.Composable

@Composable
internal expect fun PlatformLifecycleProvider(content: @Composable () -> Unit)
