package com.ellert.kriptan.ui.storage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.ellert.kriptan.data.storage.KeyValueStore
import platform.Foundation.NSUserDefaults

@Composable
actual fun rememberKeyValueStore(): KeyValueStore = remember {
    val defaults = NSUserDefaults.standardUserDefaults
    object : KeyValueStore {
        override fun getString(key: String): String? = defaults.stringForKey(key)

        override fun putString(key: String, value: String) {
            defaults.setObject(value, forKey = key)
        }
    }
}
