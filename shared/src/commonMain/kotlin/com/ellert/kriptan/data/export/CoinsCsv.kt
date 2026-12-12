package com.ellert.kriptan.data.export

import com.ellert.kriptan.domain.Coin

fun List<Coin>.toCsv(): String = buildString {
    appendLine("id,symbol,name,price_usd,change_24h_percent")
    this@toCsv.forEach { coin ->
        val change = coin.priceChangePercentage24h?.toString().orEmpty()
        appendLine("${cell(coin.id)},${cell(coin.symbol)},${cell(coin.name)},${coin.currentPrice},$change")
    }
}

// A value with a comma, quote or line break must be quoted, otherwise it breaks the columns.
private fun cell(value: String): String =
    if (value.any { it in ",\"\r\n" }) "\"${value.replace("\"", "\"\"")}\"" else value
