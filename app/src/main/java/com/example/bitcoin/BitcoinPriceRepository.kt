package com.example.bitcoin

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex

class BitcoinPriceRepository(
    context: Context,
    private val provider: BitcoinPriceProvider = CoinGeckoBitcoinPriceProvider()
) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val refreshMutex = Mutex()
    private val _priceState = MutableStateFlow<BitcoinPriceUiState>(BitcoinPriceUiState.Loading)
    val priceState: StateFlow<BitcoinPriceUiState> = _priceState.asStateFlow()

    init {
        loadCachedPrice()?.let { cached ->
            _priceState.value = BitcoinPriceUiState.Available(cached, isCached = true)
        }
    }

    suspend fun refresh() {
        if (!refreshMutex.tryLock()) return

        try {
            val cached = loadCachedPrice()
            _priceState.value = if (cached == null) {
                BitcoinPriceUiState.Loading
            } else {
                BitcoinPriceUiState.Available(cached, isRefreshing = true, isCached = true)
            }

            try {
                val latest = provider.fetchPrice()
                savePrice(latest)
                _priceState.value = BitcoinPriceUiState.Available(latest)
            } catch (_: java.io.IOException) {
                _priceState.value = cached?.let {
                    BitcoinPriceUiState.Available(it, isCached = true)
                } ?: BitcoinPriceUiState.Unavailable(
                    "Could not update the price. Check your connection and try again."
                )
            }
        } finally {
            refreshMutex.unlock()
        }
    }

    private fun savePrice(price: BitcoinPrice) {
        preferences.edit()
            .putString(KEY_USD, price.usd.toString())
            .putString(KEY_CHANGE_24H, price.change24hPercent?.toString())
            .putLong(KEY_UPDATED_AT, price.updatedAt)
            .apply()
    }

    private fun loadCachedPrice(): BitcoinPrice? {
        val usd = preferences.getString(KEY_USD, null)?.toDoubleOrNull()
            ?.takeIf { it.isFinite() && it > 0.0 }
            ?: return null
        val updatedAt = preferences.getLong(KEY_UPDATED_AT, 0L)
            .takeIf { it > 0L }
            ?: return null
        val change24h = preferences.getString(KEY_CHANGE_24H, null)
            ?.toDoubleOrNull()
            ?.takeIf { it.isFinite() }
        return BitcoinPrice(usd, change24h, updatedAt)
    }

    private companion object {
        const val PREFERENCES_NAME = "agen_bitcoin_price_cache"
        const val KEY_USD = "bitcoin_usd"
        const val KEY_CHANGE_24H = "bitcoin_change_24h"
        const val KEY_UPDATED_AT = "bitcoin_updated_at"
    }
}
