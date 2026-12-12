package com.ellert.kriptan.data.export

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.writeToFile

@Composable
actual fun rememberFileExporter(): FileExporter = remember { DocumentsFileExporter() }

private class DocumentsFileExporter : FileExporter {
    @OptIn(BetaInteropApi::class, ExperimentalForeignApi::class)
    override fun save(fileName: String, content: String): String {
        val directory = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first()
        val path = "$directory/$fileName"
        val isSaved = NSString.create(string = content)
            .writeToFile(path, atomically = true, encoding = NSUTF8StringEncoding, error = null)
        check(isSaved) { "Cannot write $path" }
        return path
    }
}
