package com.example.ui.screens.trade

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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

@Composable
fun BuyRequestScreen(
    initialMetal: String = "Gold",
    initialPurity: String = "999",
    initialWeight: Double = 10.0,
    initialUnit: String = "Grams",
    initialRate: Double = 103150.0,
    liveRates: List<LiveRateEntity>,
    onSubmitBuyRequest: (String, String, Double, String, Int, Double, Double, String, String, String, String, String, String, String, (String) -> Unit) -> Unit,
    onViewOrder: (String) -> Unit,
    onReturnHome: () -> Unit
) {
    val context = LocalContext.current
    var currentStep by remember { mutableStateOf(1) } // 1 to 7

    var metal by remember { mutableStateOf(initialMetal) }
    var productType by remember { mutableStateOf("Bar") } // "Bar", "Coin", "Custom Weight"
    var purity by remember { mutableStateOf(initialPurity) }
    var weightInput by remember { mutableStateOf(initialWeight.toString()) }
    var unit by remember { mutableStateOf(initialUnit) }
    var quantityInput by remember { mutableStateOf("1") }

    var deliveryMethod by remember { mutableStateOf("Home Delivery") } // "Store pickup", "Home delivery"
    var customerName by remember { mutableStateOf("Rajesh Mehta") }
    var customerMobile by remember { mutableStateOf("9876543210") }
    var customerEmail by remember { mutableStateOf("rajesh.mehta@shreegems.com") }
    var address by remember { mutableStateOf("402 Diamond Tower, Ring Road") }
    var city by remember { mutableStateOf("Surat") }
    var paymentPref by remember { mutableStateOf("RTGS/NEFT") }

    var generatedOrderId by remember { mutableStateOf<String?>(null) }

    // Rate calculation
    val weightNum = weightInput.toDoubleOrNull() ?: 10.0
    val weightInGrams = when (unit) {
        "Grams" -> weightNum
        "10 Grams" -> weightNum * 10.0
        "100 Grams" -> weightNum * 100.0
        "Kilogram" -> weightNum * 1000.0
        else -> weightNum
    }
    val qty = quantityInput.toIntOrNull() ?: 1

    val matchingRate = remember(liveRates, metal, purity) {
        val key = if (metal == "Gold") "GOLD_$purity" else "SILVER_999"
        liveRates.find { it.rateKey == key }?.sellRate ?: if (metal == "Gold") 103150.0 else 116500.0
    }

    val ratePerGram = if (metal == "Gold") matchingRate / 10.0 else matchingRate / 1000.0
    val estimatedTotal = weightInGrams * ratePerGram * qty

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

    Surface(
        color = DarkBackground,
        modifier = Modifier.fillMaxSize().testTag("buy_request_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "BUY BULLION REQUEST",
                color = GoldPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 0.5.sp
            )

            if (generatedOrderId != null) {
                // Success Screen
                Spacer(modifier = Modifier.height(24.dp))
                GlassCard(borderColor = UpGreen) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(UpGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Success", tint = TextDark, modifier = Modifier.size(36.dp))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Buy Request Submitted!", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Order ID: ${generatedOrderId!!}", color = GoldPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Estimated Value: ${format.format(estimatedTotal)}", color = UpGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Your request has been sent to Shree Bullion Traders. A representative will contact you shortly to confirm lock-in rate.", color = TextMuted, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { onViewOrder(generatedOrderId!!) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("View Order Status", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919876543210"))
                                context.startActivity(intent)
                            },
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSilver),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = TextWhite)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Call Dealer Now", color = TextWhite)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(onClick = onReturnHome) {
                            Text("Return to Home", color = TextMuted)
                        }
                    }
                }
            } else {
                // Multi-step Form Tracker
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Step $currentStep of 7", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LinearProgressIndicator(
                        progress = currentStep / 7f,
                        color = GoldPrimary,
                        trackColor = DarkSurfaceVariant,
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (currentStep) {
                    1 -> { // Step 1: Select Metal
                        Text("Step 1: Select Metal", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            GlassCard(
                                borderColor = if (metal == "Gold") GoldPrimary else BorderSilver,
                                onClick = { metal = "Gold" },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = "Gold", tint = GoldPrimary, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Gold", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }

                            GlassCard(
                                borderColor = if (metal == "Silver") SilverSecondary else BorderSilver,
                                onClick = { metal = "Silver"; purity = "999" },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Layers, contentDescription = "Silver", tint = SilverSecondary, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Silver", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }

                    2 -> { // Step 2: Product Form Factor
                        Text("Step 2: Select Form Factor", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        listOf("Bar", "Coin", "Custom Weight").forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (productType == item) DarkSurfaceElevated else DarkSurfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (productType == item) GoldPrimary else BorderSilver),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { productType = item }
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = productType == item, onClick = { productType = item }, colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(item, color = TextWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    3 -> { // Step 3: Enter Details
                        Text("Step 3: Quantity & Purity", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        if (metal == "Gold") {
                            Text("Purity", color = TextMuted, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("999", "995", "916").forEach { p ->
                                    FilterChip(
                                        selected = purity == p, onClick = { purity = p },
                                        label = { Text("$p Fine Gold") },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = TextDark)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        OutlinedTextField(
                            value = weightInput, onValueChange = { weightInput = it },
                            label = { Text("Weight ($unit)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                            shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = quantityInput, onValueChange = { quantityInput = it },
                            label = { Text("Quantity") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                            shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                        )
                    }

                    4 -> { // Step 4: Delivery
                        Text("Step 4: Delivery Method", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        listOf("Home Delivery", "Store Pickup").forEach { del ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (deliveryMethod == del) DarkSurfaceElevated else DarkSurfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (deliveryMethod == del) GoldPrimary else BorderSilver),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { deliveryMethod = del }
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = deliveryMethod == del, onClick = { deliveryMethod = del }, colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(del, color = TextWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    5 -> { // Step 5: Customer Info
                        Text("Step 5: Customer Details", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = customerName, onValueChange = { customerName = it },
                            label = { Text("Full Name") }, singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customerMobile, onValueChange = { customerMobile = it },
                            label = { Text("Mobile Number") }, singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = address, onValueChange = { address = it },
                            label = { Text("Delivery Address") }, singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    6 -> { // Step 6: Payment Preference
                        Text("Step 6: Payment Preference", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        listOf("RTGS/NEFT", "Bank Transfer", "UPI", "Cash", "Pay After Dealer Confirmation").forEach { pay ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (paymentPref == pay) DarkSurfaceElevated else DarkSurfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (paymentPref == pay) GoldPrimary else BorderSilver),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { paymentPref = pay }
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = paymentPref == pay, onClick = { paymentPref = pay }, colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(pay, color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                }
                            }
                        }
                    }

                    7 -> { // Step 7: Review & Submit
                        Text("Step 7: Review Order Summary", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        GlassCard(borderColor = BorderGold) {
                            Text("ORDER SPECIFICATIONS", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Metal: $metal ($purity Purity)", color = TextWhite)
                            Text("Weight: $weightInGrams grams x $qty", color = TextWhite)
                            Text("Delivery: $deliveryMethod", color = TextWhite)
                            Text("Payment: $paymentPref", color = TextWhite)
                            Text("Customer: $customerName ($customerMobile)", color = TextWhite)
                            Divider(color = BorderSilver, modifier = Modifier.padding(vertical = 8.dp))
                            Text("ESTIMATED AMOUNT: ${format.format(estimatedTotal)}", color = UpGreen, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSilver),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Back", color = TextWhite)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    Button(
                        onClick = {
                            if (currentStep < 7) {
                                currentStep++
                            } else {
                                onSubmitBuyRequest(
                                    metal, purity, weightInGrams, unit, qty, matchingRate, estimatedTotal,
                                    deliveryMethod, paymentPref, customerName, customerMobile, customerEmail, address, city
                                ) { orderId ->
                                    generatedOrderId = orderId
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("buy_next_submit_btn")
                    ) {
                        Text(if (currentStep == 7) "Submit Buy Request" else "Next Step", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SellRequestScreen(
    liveRates: List<LiveRateEntity>,
    onSubmitSellRequest: (String, String, Double, String, Double, Double, Double, String, String, String, String, String, (String) -> Unit) -> Unit,
    onViewOrder: (String) -> Unit,
    onReturnHome: () -> Unit
) {
    var metal by remember { mutableStateOf("Gold") }
    var purity by remember { mutableStateOf("999") }
    var weightInput by remember { mutableStateOf("10") }
    var unit by remember { mutableStateOf("Grams") }
    var expectedPriceInput by remember { mutableStateOf("102500") }
    var inspectionDate by remember { mutableStateOf("Tomorrow 11:00 AM") }
    var customerName by remember { mutableStateOf("Rajesh Mehta") }
    var customerMobile by remember { mutableStateOf("9876543210") }
    var address by remember { mutableStateOf("Surat Main Store") }
    var uploadedImageSimulated by remember { mutableStateOf(true) }
    var generatedOrderId by remember { mutableStateOf<String?>(null) }

    val matchingRate = remember(liveRates, metal, purity) {
        val key = if (metal == "Gold") "GOLD_$purity" else "SILVER_999"
        liveRates.find { it.rateKey == key }?.buyRate ?: if (metal == "Gold") 102850.0 else 115500.0
    }

    val weightNum = weightInput.toDoubleOrNull() ?: 10.0
    val weightInGrams = when (unit) {
        "Grams" -> weightNum
        "10 Grams" -> weightNum * 10.0
        "100 Grams" -> weightNum * 100.0
        "Kilogram" -> weightNum * 1000.0
        else -> weightNum
    }

    val ratePerGram = if (metal == "Gold") matchingRate / 10.0 else matchingRate / 1000.0
    val estimatedTotal = weightInGrams * ratePerGram
    val expectedPrice = expectedPriceInput.toDoubleOrNull() ?: estimatedTotal

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

    Surface(
        color = DarkBackground,
        modifier = Modifier.fillMaxSize().testTag("sell_request_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "SELL BULLION TO DEALER",
                color = GoldPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 0.5.sp
            )

            if (generatedOrderId != null) {
                GlassCard(borderColor = UpGreen) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(UpGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Success", tint = TextDark, modifier = Modifier.size(36.dp))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Sell Request Submitted!", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Order ID: ${generatedOrderId!!}", color = GoldPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Estimated Buyout Value: ${format.format(estimatedTotal)}", color = UpGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Final value will be confirmed after purity and weight verification by the dealer.", color = TextMuted, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { onViewOrder(generatedOrderId!!) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("View Order Status", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(onClick = onReturnHome) {
                            Text("Return to Home", color = TextMuted)
                        }
                    }
                }
            } else {
                // Inputs
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = metal == "Gold", onClick = { metal = "Gold" },
                        label = { Text("Sell Gold") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = TextDark),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = metal == "Silver", onClick = { metal = "Silver"; purity = "999" },
                        label = { Text("Sell Silver") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SilverSecondary, selectedLabelColor = TextDark),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = weightInput, onValueChange = { weightInput = it },
                    label = { Text("Weight (Grams)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = expectedPriceInput, onValueChange = { expectedPriceInput = it },
                    label = { Text("Expected Price (₹)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    modifier = Modifier.fillMaxWidth()
                )

                // Simulated Image Upload Button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderSilver),
                    modifier = Modifier.fillMaxWidth().clickable { uploadedImageSimulated = true }
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Upload", tint = GoldPrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (uploadedImageSimulated) "Bullion & Certificate Image Attached ✓" else "Upload Bullion Image / Bill",
                            color = if (uploadedImageSimulated) UpGreen else TextWhite,
                            fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                        )
                    }
                }

                GlassCard(borderColor = BorderGold) {
                    Text("DEALER BUYOUT ESTIMATE", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Current Buying Rate: ${format.format(matchingRate)}", color = TextWhite, fontSize = 13.sp)
                    Text("Estimated Buyout Total: ${format.format(estimatedTotal)}", color = UpGreen, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }

                Button(
                    onClick = {
                        onSubmitSellRequest(
                            metal, purity, weightInGrams, unit, matchingRate, estimatedTotal, expectedPrice,
                            inspectionDate, customerName, customerMobile, address, "Surat"
                        ) { orderId ->
                            generatedOrderId = orderId
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_sell_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Submit Sell Request", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}
