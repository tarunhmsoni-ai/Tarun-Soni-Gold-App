package com.example.ui.screens.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.RateAlertEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RateAlertsScreen(
    rateAlerts: List<RateAlertEntity>,
    onAddRateAlert: (String, String, String, String, Double) -> Unit,
    onToggleRateAlert: (Long, Boolean) -> Unit,
    onDeleteRateAlert: (Long) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var metal by remember { mutableStateOf("Gold") }
    var purity by remember { mutableStateOf("999") }
    var rateType by remember { mutableStateOf("BUY") }
    var condition by remember { mutableStateOf("BELOW") }
    var targetRateInput by remember { mutableStateOf("102000") }

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = GoldPrimary,
                contentColor = TextDark,
                modifier = Modifier.testTag("add_alert_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Alert")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
                .padding(16.dp)
                .testTag("rate_alerts_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "BULLION RATE ALERTS",
                color = GoldPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 0.5.sp
            )

            if (rateAlerts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No rate alerts set. Tap + to set a target price alert.", color = TextMuted)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(rateAlerts, key = { it.id }) { alert ->
                        GlassCard(borderColor = if (alert.isActive) BorderGold else BorderSilver) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = "Alert", tint = GoldPrimary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "${alert.metal} ${alert.purity} (${alert.rateType})",
                                            color = TextWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "Trigger when rate goes ${alert.condition} ${format.format(alert.targetRate)}",
                                            color = TextMuted,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = alert.isActive,
                                        onCheckedChange = { onToggleRateAlert(alert.id, it) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = GoldPrimary, checkedTrackColor = GoldContainer)
                                    )
                                    IconButton(onClick = { onDeleteRateAlert(alert.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DownRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                containerColor = DarkSurface,
                title = { Text("Set Rate Alert", color = GoldPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = metal == "Gold", onClick = { metal = "Gold" },
                                label = { Text("Gold") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = TextDark)
                            )
                            FilterChip(
                                selected = metal == "Silver", onClick = { metal = "Silver"; purity = "999" },
                                label = { Text("Silver") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SilverSecondary, selectedLabelColor = TextDark)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = condition == "BELOW", onClick = { condition = "BELOW" },
                                label = { Text("Rate Goes Below") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DownRed, selectedLabelColor = TextWhite)
                            )
                            FilterChip(
                                selected = condition == "ABOVE", onClick = { condition = "ABOVE" },
                                label = { Text("Rate Goes Above") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UpGreen, selectedLabelColor = TextDark)
                            )
                        }

                        OutlinedTextField(
                            value = targetRateInput,
                            onValueChange = { targetRateInput = it },
                            label = { Text("Target Rate (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val rateNum = targetRateInput.toDoubleOrNull() ?: 100000.0
                            onAddRateAlert(metal, purity, rateType, condition, rateNum)
                            showAddDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark)
                    ) {
                        Text("Create Alert")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }
    }
}
