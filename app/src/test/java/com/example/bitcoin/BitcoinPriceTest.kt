package com.example.bitcoin

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BrowserPreferences
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BitcoinPriceTest {
    @Test
    fun parsesPriceAnd24HourChange() {
        val price = parseBitcoinPriceResponse(
            """{"bitcoin":{"usd":67234.56,"usd_24h_change":-1.25}}""",
            updatedAt = 1234L
        )

        assertEquals(67234.56, price.usd, 0.0)
        assertEquals(-1.25, requireNotNull(price.change24hPercent), 0.0)
        assertEquals(1234L, price.updatedAt)
    }

    @Test
    fun allowsResponseWithout24HourChange() {
        val price = parseBitcoinPriceResponse("""{"bitcoin":{"usd":67234.56}}""")

        assertNull(price.change24hPercent)
    }

    @Test(expected = IOException::class)
    fun rejectsInvalidPriceData() {
        parseBitcoinPriceResponse("""{"bitcoin":{"usd":0}}""")
    }

    @Test
    fun migratesExistingWeatherCardPreferenceToBitcoinCard() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sharedPreferences = context.getSharedPreferences(
            "feather_browser_preferences",
            Context.MODE_PRIVATE
        )
        sharedPreferences.edit()
            .remove("pref_bitcoin_price_card_enabled")
            .putBoolean("pref_weather_on_new_tab", false)
            .commit()

        val preferences = BrowserPreferences(context)
        assertFalse(preferences.isBitcoinPriceCardEnabled())

        preferences.setBitcoinPriceCardEnabled(true)
        assertTrue(preferences.isBitcoinPriceCardEnabled())
        assertFalse(sharedPreferences.contains("pref_weather_on_new_tab"))
        sharedPreferences.edit().remove("pref_bitcoin_price_card_enabled").apply()
    }

    @Test
    fun keepsCachedPriceWhenRefreshFails() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cache = context.getSharedPreferences("agen_bitcoin_price_cache", Context.MODE_PRIVATE)
        cache.edit()
            .clear()
            .putString("bitcoin_usd", "67234.56")
            .putString("bitcoin_change_24h", "1.25")
            .putLong("bitcoin_updated_at", 1234L)
            .commit()

        val repository = BitcoinPriceRepository(
            context,
            BitcoinPriceProvider { throw IOException("offline") }
        )
        repository.refresh()

        val available = repository.priceState.value as BitcoinPriceUiState.Available
        assertEquals(67234.56, available.price.usd, 0.0)
        assertTrue(available.isCached)
        assertNotNull(available.price.change24hPercent)
    }
}
