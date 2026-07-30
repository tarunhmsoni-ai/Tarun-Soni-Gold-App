package com.example.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.LiveRateEntity
import com.example.data.entity.MarketSummaryEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.QuickActionButton
import com.example.ui.components.RateCard
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeScreen(
    liveRates: List<LiveRateEntity>,
    marketSummary: MarketSummaryEntity?,
    userName: String,
    onBuyClick: (LiveRateEntity) -> Unit,
    onSellClick: (LiveRateEntity) -> Unit,
    onCalculatorClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onContactDealerClick: () -> Unit,
    onDownloadRateListClick: () -> Unit
) {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .testTag("home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Welcome Greeting Header
        item {
            Column {
                Text(
                    text = "Welcome back,",
                    color = TextMuted,
                    fontSize = 13.sp
                )
                Text(
                    text = if (userName.isNotBlank()) userName else "Shree Bullion Trader",
                    color = TextWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                )
            }
        }

        // Live Rates Carousel / Stack
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(GoldPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LIVE BULLION RATES",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 0.5.sp
                    )
                }

                Surface(
                    color = DarkSurfaceVariant,
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderGold)
                ) {
                    Text(
                        text = "DEMO RATES",
                        color = GoldPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Rate Cards List
        items(liveRates, key = { it.rateKey }) { rate ->
            RateCard(
                rate = rate,
                onBuyClick = { onBuyClick(rate) },
                onSellClick = { onSellClick(rate) }
            )
        }

        // Quick Actions Grid
        item {
            GlassCard(borderColor = BorderSilver) {
                Text(
                    text = "QUICK ACTIONS",
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        QuickActionButton(
                            title = "Buy Gold",
                            icon = Icons.Default.AddShoppingCart,
                            iconTint = GoldPrimary,
                            onClick = {
                                liveRates.find { it.rateKey == "GOLD_999" }?.let { onBuyClick(it) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            title = "Sell Gold",
                            icon = Icons.Default.Sell,
                            iconTint = GoldPrimary,
                            onClick = {
                                liveRates.find { it.rateKey == "GOLD_999" }?.let { onSellClick(it) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            title = "Buy Silver",
                            icon = Icons.Default.AddShoppingCart,
                            iconTint = SilverSecondary,
                            onClick = {
                                liveRates.find { it.rateKey == "SILVER_999" }?.let { onBuyClick(it) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            title = "Sell Silver",
                            icon = Icons.Default.Sell,
                            iconTint = SilverSecondary,
                            onClick = {
                                liveRates.find { it.rateKey == "SILVER_999" }?.let { onSellClick(it) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        QuickActionButton(
                            title = "Calculator",
                            icon = Icons.Default.Calculate,
                            iconTint = GoldPrimary,
                            onClick = onCalculatorClick,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            title = "My Orders",
                            icon = Icons.Default.ReceiptLong,
                            iconTint = GoldPrimary,
                            onClick = onOrdersClick,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            title = "Contact Dealer",
                            icon = Icons.Default.SupportAgent,
                            iconTint = GoldPrimary,
                            onClick = onContactDealerClick,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            title = "Rate List",
                            icon = Icons.Default.PictureAsPdf,
                            iconTint = SilverSecondary,
                            onClick = onDownloadRateListClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Market Summary Card
        item {
            if (marketSummary != null) {
                GlassCard(borderColor = BorderGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MARKET SUMMARY",
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = marketSummary.lastUpdated,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Gold Stats
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gold (per 10g)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Open: ${format.format(marketSummary.goldOpening)}", color = TextMuted, fontSize = 12.sp)
                            Text("High: ${format.format(marketSummary.goldHigh)}", color = UpGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("Low: ${format.format(marketSummary.goldLow)}", color = DownRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Divider(
                            modifier = Modifier
                                .height(60.dp)
                                .width(1.dp),
                            color = BorderSilver
                        )

                        // Silver Stats
                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                            Text("Silver (per kg)", color = SilverSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Open: ${format.format(marketSummary.silverOpening)}", color = TextMuted, fontSize = 12.sp)
                            Text("High: ${format.format(marketSummary.silverHigh)}", color = UpGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("Low: ${format.format(marketSummary.silverLow)}", color = DownRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Promotional Wholesale Banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkSurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onContactDealerClick() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WHOLESALE BULLION RATES",
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Special rates for registered jewellery shops & wholesale traders.",
                            color = TextWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onContactDealerClick,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Contact Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
