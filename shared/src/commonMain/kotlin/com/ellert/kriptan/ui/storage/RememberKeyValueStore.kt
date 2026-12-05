package com.ellert.kriptan.ui.storage

import androidx.compose.runtime.Composable
import com.ellert.kriptan.data.storage.KeyValueStore

// Each platform owns the real store: SharedPreferences, NSUserDefaults or a properties file.
@Composable
expect fun rememberKeyValueStore(): KeyValueStore
