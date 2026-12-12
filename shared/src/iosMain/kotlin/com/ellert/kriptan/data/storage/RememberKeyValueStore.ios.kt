package com.ellert.kriptan.data.storage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
