package com.ellert.kriptan.data.storage

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberKeyValueStore(): KeyValueStore {
    val context = LocalContext.current
    return remember(context) {
        val preferences = context.getSharedPreferences("kriptan", Context.MODE_PRIVATE)
        object : KeyValueStore {
            override fun getString(key: String): String? = preferences.getString(key, null)

            override fun putString(key: String, value: String) {
                preferences.edit().putString(key, value).apply()
            }
        }
    }
}
