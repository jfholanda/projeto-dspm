package br.ufrn.revysa.presentation

import androidx.compose.runtime.Composable

@Composable
internal actual fun PlatformLifecycleProvider(content: @Composable () -> Unit) {
    content()
}
