package com.ellert.kriptan.data.export

import androidx.compose.runtime.Composable

// Writes a text file to a folder the user can open and returns its full path.
interface FileExporter {
    fun save(fileName: String, content: String): String
}

// Each platform has its own place for user files.
@Composable
expect fun rememberFileExporter(): FileExporter
