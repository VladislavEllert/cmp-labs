package com.ellert.kriptan.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CoinDetailDto(
    val id: String,
    val symbol: String,
    val name: String,
    val image: ImageDto,
    @SerialName("market_cap_rank")
    val marketCapRank: Int? = null,
    val description: DescriptionDto = DescriptionDto(),
    @SerialName("market_data")
    val marketData: MarketDataDto,
    @SerialName("last_updated")
    val lastUpdated: String,
)

@Serializable
data class ImageDto(val large: String)

@Serializable
data class MarketDataDto(
    @SerialName("current_price")
    val currentPrice: UsdAmountDto,
    @SerialName("market_cap")
    val marketCap: UsdAmountDto,
    @SerialName("total_volume")
    val totalVolume: UsdAmountDto,
    @SerialName("high_24h")
    val high24h: UsdAmountDto = UsdAmountDto(),
    @SerialName("low_24h")
    val low24h: UsdAmountDto = UsdAmountDto(),
    @SerialName("price_change_percentage_24h")
    val priceChangePercentage24h: Double? = null,
    @SerialName("circulating_supply")
    val circulatingSupply: Double? = null,
    @SerialName("total_supply")
    val totalSupply: Double? = null,
    @SerialName("max_supply")
    val maxSupply: Double? = null,
    val ath: UsdAmountDto = UsdAmountDto(),
    @SerialName("ath_date")
    val athDate: UsdDateDto = UsdDateDto(),
)

@Serializable
data class UsdAmountDto(val usd: Double? = null)

@Serializable
data class UsdDateDto(val usd: String? = null)

@Serializable
data class DescriptionDto(val en: String? = null)
