package com.ellert.kriptan.domain

import kotlinx.serialization.Serializable

@Serializable
data class CoinDetail(
    val coin: Coin,
    val description: String?,
)
