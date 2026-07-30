package com.example.ui.screens.orders

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.TradeOrderEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OrdersScreen(
    orders: List<TradeOrderEntity>,
    onOrderClick: (TradeOrderEntity) -> Unit
) {
    var selectedTab by remember { mutableStateOf("All") }
    val tabs = listOf("All", "Buy Requests", "Sell Requests", "Pending", "Confirmed", "Completed", "Cancelled")

    val filteredOrders = remember(orders, selectedTab) {
        orders.filter { order ->
            when (selectedTab) {
                "Buy Requests" -> order.orderType == "BUY"
                "Sell Requests" -> order.orderType == "SELL"
                "Pending" -> order.status == "Pending"
                "Confirmed" -> order.status.contains("Confirmed", ignoreCase = true)
                "Completed" -> order.status == "Completed"
                "Cancelled" -> order.status == "Cancelled"
                else -> true
            }
        }
    }

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .testTag("orders_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "BULLION TRADE ORDERS",
            color = GoldPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            letterSpacing = 0.5.sp
        )

        // Filter Tabs Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                val isSelected = selectedTab == tab
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTab = tab },
                    label = { Text(tab, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = TextDark,
                        containerColor = DarkSurfaceVariant,
                        labelColor = TextWhite
                    )
                )
            }
        }

        if (filteredOrders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = "Empty", tint = TextMuted, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No orders found for '$selectedTab'", color = TextMuted, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredOrders, key = { it.orderId }) { order ->
                    val isBuy = order.orderType == "BUY"
                    GlassCard(
                        borderColor = if (isBuy) BorderGold else BorderSilver,
                        onClick = { onOrderClick(order) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = if (isBuy) GoldContainer else SilverContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = order.orderType,
                                        color = if (isBuy) GoldPrimary else SilverSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = order.orderId,
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }

                            StatusBadge(status = order.status)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${order.metal} (${order.purity} Purity) • ${order.weight} ${order.unit}",
                            color = TextWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Estimated Total",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = format.format(order.estimatedAmount),
                                    color = UpGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }

                            Text(
                                text = order.orderDate,
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderDetailsScreen(
    order: TradeOrderEntity,
    onBackClick: () -> Unit,
    onCancelOrderClick: (String) -> Unit
) {
    val context = LocalContext.current
    var showReceiptDialog by remember { mutableStateOf(false) }
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

    Surface(
        color = DarkBackground,
        modifier = Modifier.fillMaxSize().testTag("order_details_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Order Details", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }

            // Order Header Card
            GlassCard(borderColor = BorderGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(order.orderId, color = GoldPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("Placed on ${order.orderDate}", color = TextMuted, fontSize = 12.sp)
                    }
                    StatusBadge(status = order.status)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = BorderSilver)
                Spacer(modifier = Modifier.height(14.dp))

                Text("COMMODITY SPECIFICATIONS", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Metal: ${order.metal} (${order.purity} Purity)", color = TextWhite, fontSize = 14.sp)
                Text("Weight: ${order.weight} ${order.unit} (Qty: ${order.quantity})", color = TextWhite, fontSize = 14.sp)
                Text("Applied Rate: ${format.format(order.appliedRate)}", color = TextWhite, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ESTIMATED AMOUNT", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(format.format(order.estimatedAmount), color = UpGreen, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }
            }

            // Delivery & Customer Information
            GlassCard(borderColor = BorderSilver) {
                Text("CUSTOMER & FULFILLMENT", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Customer: ${order.customerName}", color = TextWhite, fontSize = 13.sp)
                Text("Mobile: +91 ${order.customerMobile}", color = TextWhite, fontSize = 13.sp)
                Text("Method: ${order.deliveryMethod}", color = TextWhite, fontSize = 13.sp)
                Text("Address: ${order.address}, ${order.city}", color = TextWhite, fontSize = 13.sp)
                Text("Payment: ${order.paymentPreference}", color = TextWhite, fontSize = 13.sp)
            }

            // Order Timeline Tracking
            GlassCard(borderColor = BorderGold) {
                Text("ORDER STATUS TIMELINE", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))

                val steps = listOf("Pending", "Dealer Confirmed", "Ready for Pickup / Transit", "Completed")
                steps.forEachIndexed { idx, stepName ->
                    val isCurrent = order.status.contains(stepName, ignoreCase = true) || order.status == stepName
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(if (isCurrent) UpGreen else DarkSurfaceElevated)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stepName,
                            color = if (isCurrent) TextWhite else TextMuted,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }

                if (order.dealerNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = BorderSilver)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Dealer Note:", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(order.dealerNotes, color = TextWhite, fontSize = 13.sp)
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showReceiptDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = "Receipt")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download Receipt", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919876543210"))
                        context.startActivity(intent)
                    },
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderSilver),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Call", tint = TextWhite)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Dealer", color = TextWhite, fontSize = 12.sp)
                }
            }

            if (order.status == "Pending") {
                Button(
                    onClick = { onCancelOrderClick(order.orderId) },
                    colors = ButtonDefaults.buttonColors(containerColor = DownRed, contentColor = TextWhite),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Cancel Request", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Receipt Download Dialog
        if (showReceiptDialog) {
            AlertDialog(
                onDismissRequest = { showReceiptDialog = false },
                containerColor = DarkSurface,
                title = { Text("Bullion Trade Invoice", color = GoldPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Dealer: Shree Bullion Traders, Surat", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Invoice #: INV-${order.orderId}", color = TextMuted, fontSize = 12.sp)
                        Text("Customer: ${order.customerName}", color = TextWhite, fontSize = 13.sp)
                        Text("Item: ${order.metal} ${order.purity} (${order.weight} ${order.unit})", color = TextWhite, fontSize = 13.sp)
                        Text("Total Amount: ${format.format(order.estimatedAmount)}", color = UpGreen, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Status: ${order.status}", color = GoldPrimary, fontSize = 12.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showReceiptDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark)
                    ) {
                        Text("Download PDF")
                    }
                }
            )
        }
    }
}
