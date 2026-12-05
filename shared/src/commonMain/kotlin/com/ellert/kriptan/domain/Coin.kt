package com.ellert.kriptan.domain

import kotlinx.serialization.Serializable

// Serializable because the favorites list keeps a copy of each coin for offline use.
@Serializable
data class Coin(
    val id: String,
    val symbol: String,
    val name: String,
    val image: String,
    val currentPrice: Double,
    val marketCap: Long,
    val marketCapRank: Int?,
    val totalVolume: Double,
    val high24h: Double?,
    val low24h: Double?,
    val priceChangePercentage24h: Double?,
    val circulatingSupply: Double?,
    val totalSupply: Double?,
    val maxSupply: Double?,
    val ath: Double,
    val athDate: String,
    val lastUpdated: String,
)
