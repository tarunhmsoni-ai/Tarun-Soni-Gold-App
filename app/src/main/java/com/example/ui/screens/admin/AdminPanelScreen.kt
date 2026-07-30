package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.LiveRateEntity
import com.example.data.entity.TradeOrderEntity
import com.example.data.entity.UserProfileEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    liveRates: List<LiveRateEntity>,
    orders: List<TradeOrderEntity>,
    customers: List<UserProfileEntity>,
    onUpdateRates: (String, Double, Double, Boolean) -> Unit,
    onUpdateOrderStatus: (String, String, String) -> Unit,
    onBroadcastNotification: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var isAuthenticated by remember { mutableStateOf(false) }
    var usernameInput by remember { mutableStateOf("admin") }
    var passwordInput by remember { mutableStateOf("admin123") }
    var authError by remember { mutableStateOf<String?>(null) }

    var activeTab by remember { mutableStateOf(0) } // 0: Rates, 1: Orders, 2: Broadcast, 3: Customers

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

    if (!isAuthenticated) {
        // Admin Login Gate
        Surface(
            color = DarkBackground,
            modifier = Modifier.fillMaxSize().testTag("admin_login_screen")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = GoldPrimary, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Dealer Admin Portal", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                Text("Shree Bullion Traders Management Desk", color = TextMuted, fontSize = 13.sp)

                Spacer(modifier = Modifier.height(32.dp))

                OutlinedTextField(
                    value = usernameInput, onValueChange = { usernameInput = it },
                    label = { Text("Admin Username") }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    modifier = Modifier.fillMaxWidth().testTag("admin_user_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = passwordInput, onValueChange = { passwordInput = it },
                    label = { Text("Password") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    modifier = Modifier.fillMaxWidth().testTag("admin_pass_input")
                )

                if (authError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(authError!!, color = DownRed, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (usernameInput == "admin" && passwordInput == "admin123") {
                            isAuthenticated = true
                        } else {
                            authError = "Invalid admin credentials (admin / admin123)"
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_login_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark)
                ) {
                    Text("Access Admin Desk", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(onClick = onBack) {
                    Text("Back to App", color = TextMuted)
                }
            }
        }
    } else {
        // Authenticated Admin Dashboard
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(16.dp)
                .testTag("admin_dashboard_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ADMIN DESK", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }

                TextButton(onClick = { isAuthenticated = false }) {
                    Text("Logout", color = DownRed, fontWeight = FontWeight.Bold)
                }
            }

            // Tab Bar
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = DarkSurfaceVariant,
                contentColor = GoldPrimary
            ) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }) {
                    Text("Live Rates", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }) {
                    Text("Orders (${orders.size})", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Tab(selected = activeTab == 2, onClick = { activeTab = 2 }) {
                    Text("Broadcast", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Tab(selected = activeTab == 3, onClick = { activeTab = 3 }) {
                    Text("Clients", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            when (activeTab) {
                0 -> AdminRateManagementTab(liveRates = liveRates, onUpdateRates = onUpdateRates)
                1 -> AdminOrderManagementTab(orders = orders, onUpdateOrderStatus = onUpdateOrderStatus)
                2 -> AdminBroadcastTab(onBroadcast = onBroadcastNotification)
                3 -> AdminCustomersTab(customers = customers)
            }
        }
    }
}

@Composable
fun AdminRateManagementTab(
    liveRates: List<LiveRateEntity>,
    onUpdateRates: (String, Double, Double, Boolean) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(liveRates, key = { it.rateKey }) { rate ->
            var buyRateInput by remember(rate) { mutableStateOf(rate.buyRate.toString()) }
            var sellRateInput by remember(rate) { mutableStateOf(rate.sellRate.toString()) }
            var isOpen by remember { mutableStateOf(true) }
            var updateSuccess by remember { mutableStateOf(false) }

            GlassCard(borderColor = BorderGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${rate.metal} ${rate.purity} (${rate.unit})", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isOpen) "Market Open" else "Closed", color = if (isOpen) UpGreen else DownRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Switch(checked = isOpen, onCheckedChange = { isOpen = it })
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = buyRateInput, onValueChange = { buyRateInput = it },
                        label = { Text("Buy Rate (₹)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = UpGreen, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = sellRateInput, onValueChange = { sellRateInput = it },
                        label = { Text("Sell Rate (₹)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        val b = buyRateInput.toDoubleOrNull() ?: rate.buyRate
                        val s = sellRateInput.toDoubleOrNull() ?: rate.sellRate
                        onUpdateRates(rate.rateKey, b, s, isOpen)
                        updateSuccess = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (updateSuccess) "Rates Updated ✓" else "Publish Live Rate Update", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminOrderManagementTab(
    orders: List<TradeOrderEntity>,
    onUpdateOrderStatus: (String, String, String) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(orders, key = { it.orderId }) { order ->
            var selectedStatus by remember(order) { mutableStateOf(order.status) }
            var noteInput by remember(order) { mutableStateOf(order.dealerNotes) }

            GlassCard(borderColor = BorderSilver) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${order.orderId} (${order.orderType})", color = GoldPrimary, fontWeight = FontWeight.Bold)
                    StatusBadge(status = order.status)
                }

                Text("${order.customerName} (${order.customerMobile})", color = TextWhite, fontSize = 13.sp)
                Text("${order.metal} ${order.purity} • ${order.weight}${order.unit}", color = TextMuted, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Pending", "Dealer Confirmed", "Ready for Pickup", "Completed", "Cancelled").forEach { st ->
                        val isSel = selectedStatus == st
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                selectedStatus = st
                                onUpdateOrderStatus(order.orderId, st, noteInput)
                            },
                            label = { Text(st, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = TextDark)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminBroadcastTab(
    onBroadcast: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("Live Rate Alert Notice") }
    var msg by remember { mutableStateOf("Gold rates have surged +₹350 per 10g due to global market updates. Book your orders now.") }
    var sent by remember { mutableStateOf(false) }

    GlassCard(borderColor = BorderGold) {
        Text("BROADCAST NOTIFICATION TO ALL CLIENTS", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = title, onValueChange = { title = it },
            label = { Text("Title") }, singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = msg, onValueChange = { msg = it },
            label = { Text("Message Body") },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
            modifier = Modifier.fillMaxWidth().height(100.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                onBroadcast(title, msg, "Market Alert")
                sent = true
            },
            colors = ButtonDefaults.buttonColors(containerColor = UpGreen, contentColor = TextDark),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(if (sent) "Broadcast Sent ✓" else "Send Broadcast Notification", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AdminCustomersTab(
    customers: List<UserProfileEntity>
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(customers, key = { it.mobile }) { user ->
            GlassCard(borderColor = BorderSilver) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(user.fullName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${user.businessName} • ${user.customerType}", color = GoldPrimary, fontSize = 12.sp)
                        Text("+91 ${user.mobile} • ${user.city}", color = TextMuted, fontSize = 12.sp)
                    }

                    Surface(
                        color = if (user.kycStatus == "Verified") UpGreenBg else PendingOrange,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(user.kycStatus, color = if (user.kycStatus == "Verified") UpGreen else TextDark, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
        }
    }
}
