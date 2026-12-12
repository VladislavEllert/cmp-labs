package com.ellert.kriptan

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.ellert.kriptan.data.export.rememberFileExporter
import com.ellert.kriptan.data.storage.rememberKeyValueStore

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Kriptan",
    ) {
        App(storage = rememberKeyValueStore(), fileExporter = rememberFileExporter())
    }
}