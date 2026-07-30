package com.example.ui.screens.calculator

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.LiveRateEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BullionCalculatorScreen(
    liveRates: List<LiveRateEntity>,
    onSaveCalculation: (String, String, String, Double, String, Double, Double, Double, Double, Double, Double) -> Unit,
    onProceedToTrade: (String, String, Double, String, Double) -> Unit
) {
    val context = LocalContext.current
    var selectedMetal by remember { mutableStateOf("Gold") } // "Gold" or "Silver"
    var selectedPurity by remember { mutableStateOf("999") } // "999", "995", "916"
    var selectedType by remember { mutableStateOf("Buy") } // "Buy" or "Sell"
    var weightInput by remember { mutableStateOf("10") }
    var selectedUnit by remember { mutableStateOf("Grams") } // "Grams", "10 Grams", "100 Grams", "Kilogram"
    var makingChargeInput by remember { mutableStateOf("250") }
    var gstPctInput by remember { mutableStateOf("3.0") }
    var discountInput by remember { mutableStateOf("0") }
    var additionalChargeInput by remember { mutableStateOf("0") }
    var savedSuccessSnackbar by remember { mutableStateOf(false) }

    // Auto-resolve base rate from live rates
    val matchingRate = remember(liveRates, selectedMetal, selectedPurity, selectedType) {
        val rateKey = when {
            selectedMetal == "Gold" && selectedPurity == "999" -> "GOLD_999"
            selectedMetal == "Gold" && selectedPurity == "995" -> "GOLD_995"
            selectedMetal == "Gold" && selectedPurity == "916" -> "GOLD_916"
            else -> "SILVER_999"
        }
        val rateEntity = liveRates.find { it.rateKey == rateKey }
        if (selectedType == "Buy") (rateEntity?.buyRate ?: 102850.0) else (rateEntity?.sellRate ?: 103150.0)
    }

    // Calculations logic
    val weightNum = weightInput.toDoubleOrNull() ?: 0.0
    val weightInGrams = when (selectedUnit) {
        "Grams" -> weightNum
        "10 Grams" -> weightNum * 10.0
        "100 Grams" -> weightNum * 100.0
        "Kilogram" -> weightNum * 1000.0
        else -> weightNum
    }

    val baseRatePerGram = if (selectedMetal == "Gold") matchingRate / 10.0 else matchingRate / 1000.0
    val metalValue = weightInGrams * baseRatePerGram
    val makingCharge = makingChargeInput.toDoubleOrNull() ?: 0.0
    val discount = discountInput.toDoubleOrNull() ?: 0.0
    val addCharge = additionalChargeInput.toDoubleOrNull() ?: 0.0

    val subtotal = (metalValue + makingCharge + addCharge - discount).coerceAtLeast(0.0)
    val gstPct = gstPctInput.toDoubleOrNull() ?: 0.0
    val gstAmount = subtotal * (gstPct / 100.0)
    val finalTotal = subtotal + gstAmount

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

    Scaffold(
        snackbarHost = {
            if (savedSuccessSnackbar) {
                Snackbar(
                    containerColor = GoldPrimary,
                    contentColor = TextDark,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Calculation saved successfully!", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("bullion_calculator_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "BULLION VALUE CALCULATOR",
                color = GoldPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 0.5.sp
            )

            // Select Metal & Type Tabs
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
                        .background(if (selectedMetal == "Gold") GoldPrimary else DarkSurfaceVariant)
                        .clickable { selectedMetal = "Gold"; if (selectedPurity == "999") selectedPurity = "999" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("GOLD", color = if (selectedMetal == "Gold") TextDark else TextWhite, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedMetal == "Silver") SilverSecondary else DarkSurfaceVariant)
                        .clickable { selectedMetal = "Silver"; selectedPurity = "999" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("SILVER", color = if (selectedMetal == "Silver") TextDark else TextWhite, fontWeight = FontWeight.Bold)
                }
            }

            // Transaction Type (Buy / Sell)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedType == "Buy",
                    onClick = { selectedType = "Buy" },
                    label = { Text("Buy Estimate") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UpGreen, selectedLabelColor = TextDark, containerColor = DarkSurfaceVariant, labelColor = TextWhite),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedType == "Sell",
                    onClick = { selectedType = "Sell" },
                    label = { Text("Sell Estimate") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = TextDark, containerColor = DarkSurfaceVariant, labelColor = TextWhite),
                    modifier = Modifier.weight(1f)
                )
            }

            // Purity Selector
            Column {
                Text("Select Purity", color = TextMuted, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val purities = if (selectedMetal == "Gold") listOf("999", "995", "916") else listOf("999")
                    purities.forEach { p ->
                        FilterChip(
                            selected = selectedPurity == p,
                            onClick = { selectedPurity = p },
                            label = { Text("$p Purity") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = TextDark, containerColor = DarkSurfaceVariant, labelColor = TextWhite)
                        )
                    }
                }
            }

            // Weight & Unit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Enter Weight") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("calc_weight_input")
                )

                // Unit Selection
                var unitExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = unitExpanded,
                    onExpandedChange = { unitExpanded = !unitExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedUnit,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Unit") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )

                    ExposedDropdownMenu(expanded = unitExpanded, onDismissRequest = { unitExpanded = false }) {
                        listOf("Grams", "10 Grams", "100 Grams", "Kilogram").forEach { u ->
                            DropdownMenuItem(text = { Text(u) }, onClick = { selectedUnit = u; unitExpanded = false })
                        }
                    }
                }
            }

            // Charges & Discounts Inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = makingChargeInput,
                    onValueChange = { makingChargeInput = it },
                    label = { Text("Making Charge (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = gstPctInput,
                    onValueChange = { gstPctInput = it },
                    label = { Text("GST (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            // Calculation Breakdown Card
            GlassCard(borderColor = BorderGold) {
                Text("ESTIMATED BREAKDOWN", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Applied Demo Rate", color = TextMuted, fontSize = 13.sp)
                    Text(format.format(matchingRate), color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Weight in Grams", color = TextMuted, fontSize = 13.sp)
                    Text("$weightInGrams g", color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Metal Value", color = TextMuted, fontSize = 13.sp)
                    Text(format.format(metalValue), color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Making / Service Charge", color = TextMuted, fontSize = 13.sp)
                    Text("+ ${format.format(makingCharge)}", color = TextWhite, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("GST Amount ($gstPct%)", color = TextMuted, fontSize = 13.sp)
                    Text("+ ${format.format(gstAmount)}", color = TextWhite, fontSize = 13.sp)
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp), color = BorderGold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("FINAL ESTIMATED VALUE", color = TextWhite, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Text(format.format(finalTotal), color = GoldPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                }
            }

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        weightInput = "10"
                        makingChargeInput = "0"
                        discountInput = "0"
                    },
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderSilver),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset", color = TextWhite)
                }

                Button(
                    onClick = {
                        onSaveCalculation(
                            selectedMetal, selectedPurity, selectedType,
                            weightInGrams, selectedUnit, matchingRate,
                            metalValue, makingCharge, gstAmount, discount, finalTotal
                        )
                        savedSuccessSnackbar = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated, contentColor = GoldPrimary),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderGold),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }

                Button(
                    onClick = {
                        val shareText = "BullionPro Estimate:\n$selectedMetal $selectedPurity ($weightInput $selectedUnit)\nTotal: ${format.format(finalTotal)}\nDealer: Shree Bullion Traders"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Estimate"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Share")
                }
            }

            // Proceed to Buy/Sell Request
            Button(
                onClick = {
                    onProceedToTrade(selectedMetal, selectedPurity, weightInGrams, selectedUnit, finalTotal)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("calc_proceed_trade_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = UpGreen, contentColor = TextDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Proceed to $selectedType Request →", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
