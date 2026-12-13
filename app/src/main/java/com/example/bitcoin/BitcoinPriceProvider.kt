package com.example.bitcoin

import com.example.privacy.ProfileProxyManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

fun interface BitcoinPriceProvider {
    suspend fun fetchPrice(): BitcoinPrice
}

class CoinGeckoBitcoinPriceProvider : BitcoinPriceProvider {
    override suspend fun fetchPrice(): BitcoinPrice = withContext(Dispatchers.IO) {
        val connection = URL(PRICE_URL)
            .openConnection(ProfileProxyManager.getActiveJavaNetProxy()) as HttpURLConnection
        try {
            connection.connectTimeout = REQUEST_TIMEOUT_MS
            connection.readTimeout = REQUEST_TIMEOUT_MS
            connection.useCaches = false
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "AGENBrowser/1.0 (Android)")

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("Bitcoin price service returned HTTP ${connection.responseCode}")
            }

            val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
            parseBitcoinPriceResponse(responseBody)
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val PRICE_URL =
            "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd&include_24hr_change=true"
        const val REQUEST_TIMEOUT_MS = 10_000
    }
}

internal fun parseBitcoinPriceResponse(
    responseBody: String,
    updatedAt: Long = System.currentTimeMillis()
): BitcoinPrice {
    return try {
        val bitcoin = JSONObject(responseBody).optJSONObject("bitcoin")
            ?: throw IOException("Bitcoin price is missing from the response")
        val usd = bitcoin.optDouble("usd", Double.NaN)
        if (!usd.isFinite() || usd <= 0.0) {
            throw IOException("Bitcoin price is invalid")
        }
        val change24hPercent = if (bitcoin.has("usd_24h_change") && !bitcoin.isNull("usd_24h_change")) {
            bitcoin.optDouble("usd_24h_change", Double.NaN).takeIf { it.isFinite() }
        } else {
            null
        }
        BitcoinPrice(usd, change24hPercent, updatedAt)
    } catch (error: JSONException) {
        throw IOException("Bitcoin price service returned invalid data", error)
    }
}
