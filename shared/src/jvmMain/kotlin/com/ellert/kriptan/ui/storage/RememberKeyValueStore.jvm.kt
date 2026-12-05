package com.ellert.kriptan.ui.storage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.ellert.kriptan.data.storage.KeyValueStore
import java.io.File
import java.util.Properties

@Composable
actual fun rememberKeyValueStore(): KeyValueStore = remember { DesktopKeyValueStore() }

// The desktop app has no system-wide settings store, so a small file next to the user home is enough.
private class DesktopKeyValueStore : KeyValueStore {
    private val file = File(System.getProperty("user.home"), ".kriptan/storage.properties")
    private val properties = Properties().apply {
        if (file.isFile) {
            runCatching { file.reader(Charsets.UTF_8).use { load(it) } }
        }
    }

    @Synchronized
    override fun getString(key: String): String? = properties.getProperty(key)

    @Synchronized
    override fun putString(key: String, value: String) {
        properties.setProperty(key, value)
        runCatching {
            file.parentFile?.mkdirs()
            file.writer(Charsets.UTF_8).use { properties.store(it, null) }
        }
    }
}
