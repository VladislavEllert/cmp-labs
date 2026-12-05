package com.ellert.kriptan.ui.navigation

import androidx.compose.runtime.Composable

// The wide layout has no NavDisplay, so Android's system back needs its own handler.
// Desktop and iOS have no system back button, so their actuals do nothing.
@Composable
expect fun SystemBackHandler(enabled: Boolean, onBack: () -> Unit)
