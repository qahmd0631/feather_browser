package com.example.bitcoin

data class BitcoinPrice(
    val usd: Double,
    val change24hPercent: Double?,
    val updatedAt: Long
)

sealed interface BitcoinPriceUiState {
    data object Loading : BitcoinPriceUiState

    data class Available(
        val price: BitcoinPrice,
        val isRefreshing: Boolean = false,
        val isCached: Boolean = false
    ) : BitcoinPriceUiState

    data class Unavailable(val message: String) : BitcoinPriceUiState
}
