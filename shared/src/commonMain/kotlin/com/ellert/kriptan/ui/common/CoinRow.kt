package com.ellert.kriptan.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.ellert.kriptan.domain.Coin
import com.ellert.kriptan.ui.format.formatCompact
import com.ellert.kriptan.ui.format.formatPrice
import com.ellert.kriptan.ui.theme.Dimens

// One row is used both by the market list and by the favorites screen.
@Composable
fun CoinRow(coin: Coin, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.SpacingLarge, vertical = Dimens.SpacingMedium),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoinAvatar(coin.symbol)
        Column(modifier = Modifier.weight(1f)) {
            Text(coin.symbol.uppercase(), fontWeight = FontWeight.Bold)
            Text(
                text = "${coin.name} | ${formatCompact(coin.totalVolume)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(formatPrice(coin.currentPrice), fontWeight = FontWeight.Bold)
        ChangePill(coin.priceChangePercentage24h, Modifier.width(Dimens.ChangePillWidth))
    }
}
