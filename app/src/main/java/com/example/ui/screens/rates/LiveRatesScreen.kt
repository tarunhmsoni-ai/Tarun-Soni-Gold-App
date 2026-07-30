package com.example.ui.screens.rates

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.LiveRateEntity
import com.example.ui.components.BullionChart
import com.example.ui.components.GlassCard
import com.example.ui.components.RateCard
import com.example.ui.theme.*

@Composable
fun LiveRatesScreen(
    liveRates: List<LiveRateEntity>,
    onBuyClick: (LiveRateEntity) -> Unit,
    onSellClick: (LiveRateEntity) -> Unit
) {
    var selectedMetalTab by remember { mutableStateOf("Gold") } // "Gold" or "Silver"
    var selectedPurityFilter by remember { mutableStateOf("ALL") } // "ALL", "999", "995", "916"
    var selectedTimeframe by remember { mutableStateOf("7 Days") } // "Today", "7 Days", "30 Days"
    var isRefreshing by remember { mutableStateOf(false) }

    val filteredRates = remember(liveRates, selectedMetalTab, selectedPurityFilter) {
        liveRates.filter { rate ->
            rate.metal.equals(selectedMetalTab, ignoreCase = true) &&
                    (selectedPurityFilter == "ALL" || rate.purity == selectedPurityFilter)
        }
    }

    // Demo Chart Data Points based on timeframe
    val chartDataPoints = remember(selectedMetalTab, selectedTimeframe) {
        when (selectedTimeframe) {
            "Today" -> listOf(102400f, 102600f, 102300f, 102750f, 102850f)
            "7 Days" -> listOf(101200f, 101800f, 101500f, 102100f, 102300f, 102600f, 102850f)
            else -> listOf(98000f, 99500f, 99100f, 100200f, 101000f, 102100f, 101900f, 102850f)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .testTag("live_rates_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title & Refresh
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LIVE MARKET RATES",
                        color = GoldPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 0.5.sp
                    )
                    Text("Real-time physical bullion pricing", color = TextMuted, fontSize = 12.sp)
                }

                IconButton(
                    onClick = {
                        isRefreshing = true
                        // Simulating refresh feedback
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = GoldPrimary
                    )
                }
            }
        }

        // Metal Selection Tabs (Gold / Silver)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceVariant)
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedMetalTab == "Gold") GoldPrimary else DarkSurfaceVariant)
                        .clickable { selectedMetalTab = "Gold" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "GOLD RATES",
                        color = if (selectedMetalTab == "Gold") TextDark else TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedMetalTab == "Silver") SilverSecondary else DarkSurfaceVariant)
                        .clickable { selectedMetalTab = "Silver" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SILVER RATES",
                        color = if (selectedMetalTab == "Silver") TextDark else TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Purity Filter Pills (Only for Gold)
        if (selectedMetalTab == "Gold") {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ALL", "999", "995", "916").forEach { p ->
                        val isSelected = selectedPurityFilter == p
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedPurityFilter = p },
                            label = { Text(if (p == "ALL") "All Purities" else "$p Purity") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = TextDark,
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextWhite
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = BorderGold
                            )
                        )
                    }
                }
            }
        }

        // Interactive Rate Chart Section
        item {
            GlassCard(borderColor = if (selectedMetalTab == "Gold") BorderGold else BorderSilver) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$selectedMetalTab Rate History Trend",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    // Timeframe filter
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Today", "7 Days", "30 Days").forEach { tf ->
                            val isSelected = selectedTimeframe == tf
                            Text(
                                text = tf,
                                color = if (isSelected) GoldPrimary else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) GoldContainer else DarkSurfaceElevated)
                                    .clickable { selectedTimeframe = tf }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                BullionChart(
                    dataPoints = chartDataPoints,
                    lineColor = if (selectedMetalTab == "Gold") GoldPrimary else SilverSecondary
                )
            }
        }

        // Filtered Rate Cards
        items(filteredRates, key = { it.rateKey }) { rate ->
            RateCard(
                rate = rate,
                onBuyClick = { onBuyClick(rate) },
                onSellClick = { onSellClick(rate) }
            )
        }

        // Disclaimer Banner
        item {
            Surface(
                color = DarkSurfaceVariant,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSilver),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Disclaimer",
                        tint = GoldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Disclaimer: Displayed rates are for demonstration purposes. Final rates are confirmed by the bullion dealer at the time of order booking.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}
