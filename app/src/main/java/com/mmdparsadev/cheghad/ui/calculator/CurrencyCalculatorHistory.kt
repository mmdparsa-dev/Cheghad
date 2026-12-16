package com.mmdparsadev.cheghad.ui.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.utils.formatPrice
import com.mmdparsadev.cheghad.utils.isIndexAsset
import com.mmdparsadev.cheghad.utils.isUsdQuotedAsset
import com.mmdparsadev.cheghad.utils.parseTargetPrice
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
data class CalculationHistoryItem(
    val assetSymbol: String,
    val amount: String,
    val result: String,
    val mode: Int,
    val timestamp: Long = System.currentTimeMillis()
)

fun formatCalculatorToman(
    value: Double,
    digitType: String,
    tomanLabel: String
): String {
    if (value.isInfinite() || value.isNaN()) return "Overflow"
    return "${formatPrice(value, digitType)} $tomanLabel"
}

fun formatCalculatorAssetAmount(
    amount: Double,
    symbol: String,
    digitType: String,
    inputOverflow: Boolean = false
): String {
    if (inputOverflow || amount.isInfinite() || amount.isNaN()) return "Overflow"
    return String.format(Locale.US, "%.4f", amount).toLocalizedDigits(digitType) + " " + symbol
}

internal fun resolveTomanUnitPrice(item: CurrencyItem?, usdTomanRate: Double): Double {
    if (item == null || item.currentPrice <= 0.0) return 0.0
    return when {
        isIndexAsset(item.symbol) -> 0.0
        isUsdQuotedAsset(item.symbol) -> if (usdTomanRate > 0.0) item.currentPrice * usdTomanRate else 0.0
        else -> item.currentPrice
    }
}


@Composable
internal fun CalculationHistoryCard(
    historyItem: CalculationHistoryItem,
    digitType: String,
    datePattern: String,
    locale: Locale,
    modifier: Modifier = Modifier
) {
    val tomanLabel = stringResource(R.string.currency_toman)
    val isTv = isTvDevice()
    (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.02f,
        focusedBorderWidth = 2.dp,
        unfocusedBorderWidth = 0.dp,
        unfocusedBorderColor = Color.Transparent
    )
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isTv) {
                    Modifier
                        .zIndex(if (isFocused) 2f else 0f)
                        .scale(scale)
                        .focusable(interactionSource = interactionSource)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(16.dp),
        border = if (isFocused) BorderStroke(
            borderWidth,
            borderColor
        ) else null,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                alpha = if (isFocused) 0.55f else 0.35f
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (historyItem.mode == 0) {
                        "${historyItem.amount.toLocalizedDigits(digitType)} ${historyItem.assetSymbol}"
                    } else {
                        "${
                            formatPrice(
                                parseTargetPrice(historyItem.amount) ?: 0.0,
                                digitType
                            )
                        } $tomanLabel"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = SimpleDateFormat(
                        datePattern,
                        locale
                    ).format(Date(historyItem.timestamp)).toLocalizedDigits(digitType),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier
                    .size(16.dp)
                    .padding(horizontal = 4.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            )
            Text(
                text = if (historyItem.mode == 0) {
                    if (historyItem.result == "Overflow") "Overflow" else "${historyItem.result} $tomanLabel"
                } else {
                    historyItem.result
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End
            )
        }
    }
}
