package com.ellert.kriptan.data.export

import android.os.Environment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File

@Composable
actual fun rememberFileExporter(): FileExporter {
    val context = LocalContext.current
    return remember(context) {
        object : FileExporter {
            override fun save(fileName: String, content: String): String {
                // The app's own folder needs no permission; null means the shared storage is unavailable.
                val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
                val file = File(directory, fileName)
                file.writeText(content)
                return file.absolutePath
            }
        }
    }
}
