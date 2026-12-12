package com.ellert.kriptan.data.storage

// Tiny synchronous string store. The app keeps only a few small values here:
// settings, cached pages and the favorites list.
interface KeyValueStore {
    fun getString(key: String): String?

    fun putString(key: String, value: String)
}
