package my.nanihadesuka.compose.foundation

import androidx.compose.runtime.Composable

// Runs indicator in its own recompose scope so state reads inside indicator() only recompose the indicator, not the scrollbar layout.
@Composable
internal fun ScrollbarIndicator(indicator: @Composable () -> Unit) {
    indicator()
}
