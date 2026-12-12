package com.ellert.kriptan

import androidx.compose.ui.window.ComposeUIViewController
import com.ellert.kriptan.data.export.rememberFileExporter
import com.ellert.kriptan.data.storage.rememberKeyValueStore

fun MainViewController() = ComposeUIViewController { App(storage = rememberKeyValueStore(), fileExporter = rememberFileExporter()) }