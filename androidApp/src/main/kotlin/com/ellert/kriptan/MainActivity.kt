package com.ellert.kriptan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ellert.kriptan.data.export.rememberFileExporter
import com.ellert.kriptan.data.storage.rememberKeyValueStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(storage = rememberKeyValueStore(), fileExporter = rememberFileExporter())
        }
    }
}

