package com.ellert.kriptan.data.export

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.io.File

@Composable
actual fun rememberFileExporter(): FileExporter = remember { DesktopFileExporter() }

private class DesktopFileExporter : FileExporter {
    private val directory = File(System.getProperty("user.home"), "Kriptan")

    override fun save(fileName: String, content: String): String {
        directory.mkdirs()
        val file = File(directory, fileName)
        file.writeText(content)
        return file.absolutePath
    }
}
