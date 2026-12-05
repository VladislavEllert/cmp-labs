package com.ellert.kriptan

import androidx.compose.ui.window.ComposeUIViewController
import com.ellert.kriptan.ui.storage.rememberKeyValueStore

fun MainViewController() = ComposeUIViewController { App(storage = rememberKeyValueStore()) }