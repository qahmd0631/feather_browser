package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bitcoin.BitcoinPrice
import com.example.bitcoin.BitcoinPriceUiState
import java.text.NumberFormat
import java.util.Locale

private val CardSurface = Color(0xFF111111)
private val CardText = Color(0xFFF5F5F5)
private val CardMuted = Color(0xFFB8B8B8)
private val BitcoinOrange = Color(0xFFF7931A)
private val PriceUp = Color(0xFF4ADE80)
private val PriceDown = Color(0xFFF87171)

@Composable
fun BitcoinPriceCard(
    state: BitcoinPriceUiState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, Color(0xFF2A2A2A)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("bitcoin_price_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .background(BitcoinOrange.copy(alpha = 0.16f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.CurrencyBitcoin,
                        contentDescription = null,
                        tint = BitcoinOrange,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "BITCOIN",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = CardText
                    )
                    Text(
                        text = "BTC / USD",
                        fontSize = 12.sp,
                        color = CardMuted
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Bitcoin price",
                        tint = CardText,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            when (state) {
                BitcoinPriceUiState.Loading -> LoadingPrice()
                is BitcoinPriceUiState.Available -> AvailablePrice(state.price, state.isCached, state.isRefreshing)
                is BitcoinPriceUiState.Unavailable -> UnavailablePrice(state.message)
            }
        }
    }
}

@Composable
private fun LoadingPrice() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = BitcoinOrange
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text("Fetching BTC/USD price…", fontSize = 13.sp, color = CardMuted)
    }
}

@Composable
private fun AvailablePrice(price: BitcoinPrice, isCached: Boolean, isRefreshing: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = NumberFormat.getCurrencyInstance(Locale.US).apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }.format(price.usd),
            fontSize = 29.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            color = CardText
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (price.change24hPercent != null) {
                val positive = price.change24hPercent >= 0.0
                val changeColor = if (positive) PriceUp else PriceDown
                Icon(
                    imageVector = if (positive) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                    contentDescription = if (positive) "Up" else "Down",
                    tint = changeColor,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = String.format(Locale.US, "%+.2f%%", price.change24hPercent),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = changeColor
                )
                Text("24h", fontSize = 12.sp, color = CardMuted)
            } else {
                Text("24h change unavailable", fontSize = 12.sp, color = CardMuted)
            }
        }

        Text(
            text = when {
                isRefreshing -> "Updating price…"
                isCached -> "Showing saved price · ${updatedAgo(price.updatedAt)}"
                else -> "Updated ${updatedAgo(price.updatedAt)}"
            },
            fontSize = 11.sp,
            color = CardMuted
        )
    }
}

@Composable
private fun UnavailablePrice(message: String) {
    Text(
        text = message,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = CardMuted
    )
}

private fun updatedAgo(timestamp: Long): String {
    val elapsedMinutes = ((System.currentTimeMillis() - timestamp).coerceAtLeast(0L) / 60_000L)
    return when {
        elapsedMinutes == 0L -> "just now"
        elapsedMinutes == 1L -> "1 minute ago"
        else -> "$elapsedMinutes minutes ago"
    }
}
