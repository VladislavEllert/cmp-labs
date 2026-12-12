package com.ellert.kriptan.data.storage

import androidx.compose.runtime.Composable

// Each platform owns the real store: SharedPreferences, NSUserDefaults or a properties file.
@Composable
expect fun rememberKeyValueStore(): KeyValueStore
