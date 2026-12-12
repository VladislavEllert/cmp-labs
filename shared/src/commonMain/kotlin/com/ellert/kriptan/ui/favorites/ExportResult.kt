package com.ellert.kriptan.ui.favorites

sealed interface ExportResult {
    data class Saved(val path: String) : ExportResult

    data object Failed : ExportResult
}
