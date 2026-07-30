package com.example.ui.screens.news

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.MarketNewsEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun MarketNewsScreen(
    newsList: List<MarketNewsEntity>
) {
    var selectedNewsModal by remember { mutableStateOf<MarketNewsEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .testTag("market_news_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "MARKET UPDATES & INSIGHTS",
            color = GoldPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            letterSpacing = 0.5.sp
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(newsList, key = { it.id }) { news ->
                GlassCard(
                    borderColor = BorderSilver,
                    onClick = { selectedNewsModal = news }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(news.category, color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text(news.date, color = TextMuted, fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(news.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp)

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(news.shortDescription, color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Read Full Analysis →", color = GoldPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }

        // Full News Dialog
        selectedNewsModal?.let { news ->
            AlertDialog(
                onDismissRequest = { selectedNewsModal = null },
                containerColor = DarkSurface,
                title = { Text(news.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(news.category, color = GoldPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(news.date, color = TextMuted, fontSize = 12.sp)
                        }
                        Divider(color = BorderSilver)
                        Text(news.fullContent, color = TextWhite, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedNewsModal = null }) {
                        Text("Close", color = GoldPrimary)
                    }
                }
            )
        }
    }
}
