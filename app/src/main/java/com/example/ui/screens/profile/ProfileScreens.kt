package com.example.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.SavedCalculationEntity
import com.example.data.entity.UserProfileEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProfileScreen(
    userProfile: UserProfileEntity?,
    onNavigateToKyc: () -> Unit,
    onNavigateToSavedCalculations: () -> Unit,
    onNavigateToRateAlerts: () -> Unit,
    onNavigateToAdminLogin: () -> Unit,
    onLogout: () -> Unit
) {
    val profile = userProfile ?: UserProfileEntity(
        mobile = "9876543210", fullName = "Rajesh Mehta", email = "rajesh.mehta@shreegems.com", city = "Surat", businessName = "Shree Gems & Jewellery", customerType = "Wholesaler", kycStatus = "Verified"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("profile_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "MY PROFILE & SETTINGS",
            color = GoldPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            letterSpacing = 0.5.sp
        )

        // Profile Avatar Card
        GlassCard(borderColor = BorderGold) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(GoldPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profile.fullName.take(1).uppercase(),
                        color = TextDark,
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(profile.fullName, color = TextWhite, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = profile.customerType,
                            color = OnGoldContainer,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("+91 ${profile.mobile} • ${profile.city}", color = TextMuted, fontSize = 12.sp)
                }
            }
        }

        // KYC Status Tile
        GlassCard(
            borderColor = if (profile.kycStatus == "Verified") UpGreen else BorderSilver,
            onClick = onNavigateToKyc
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = "KYC", tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("KYC Verification", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("PAN, Aadhaar & GST Verification", color = TextMuted, fontSize = 12.sp)
                    }
                }

                Surface(
                    color = if (profile.kycStatus == "Verified") UpGreenBg else PendingOrange,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = profile.kycStatus,
                        color = if (profile.kycStatus == "Verified") UpGreen else TextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Quick Settings List
        GlassCard(borderColor = BorderSilver) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ProfileOptionRow(
                    icon = Icons.Default.Calculate,
                    title = "Saved Calculations",
                    subtitle = "View and recalculate saved bullion estimates",
                    onClick = onNavigateToSavedCalculations
                )

                Divider(color = BorderSilver)

                ProfileOptionRow(
                    icon = Icons.Default.NotificationsActive,
                    title = "Rate Alerts",
                    subtitle = "Manage target price alert triggers",
                    onClick = onNavigateToRateAlerts
                )

                Divider(color = BorderSilver)

                ProfileOptionRow(
                    icon = Icons.Default.AdminPanelSettings,
                    title = "Dealer Admin Portal",
                    subtitle = "Admin login for live rate & order management",
                    onClick = onNavigateToAdminLogin
                )
            }
        }

        // Logout
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated, contentColor = DownRed),
            border = androidx.compose.foundation.BorderStroke(1.dp, DownRed),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Default.Logout, contentDescription = "Logout")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout Session", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProfileOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = GoldPrimary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = TextMuted, fontSize = 11.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = "Chevron", tint = TextMuted)
    }
}

@Composable
fun DemoKycScreen(
    userProfile: UserProfileEntity?,
    onSubmitKyc: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var panInput by remember { mutableStateOf(userProfile?.panNumber?.ifEmpty { "ABCDE1234F" } ?: "ABCDE1234F") }
    var aadhaarInput by remember { mutableStateOf("8899") }
    var gstInput by remember { mutableStateOf(userProfile?.gstNumber?.ifEmpty { "24ABCDE1234F1Z5" } ?: "24ABCDE1234F1Z5") }
    var bizNameInput by remember { mutableStateOf(userProfile?.businessName?.ifEmpty { "Shree Gems & Jewellery" } ?: "Shree Gems & Jewellery") }
    var documentSimulated by remember { mutableStateOf(true) }

    Surface(
        color = DarkBackground,
        modifier = Modifier.fillMaxSize().testTag("demo_kyc_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("KYC Document Verification", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }

            Text("For wholesale trading compliance, please verify business documents.", color = TextMuted, fontSize = 12.sp)

            OutlinedTextField(
                value = bizNameInput, onValueChange = { bizNameInput = it },
                label = { Text("Business / Firm Name") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = panInput, onValueChange = { panInput = it },
                label = { Text("PAN Number") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = aadhaarInput, onValueChange = { aadhaarInput = it },
                label = { Text("Aadhaar Number (Last 4 Digits)") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = gstInput, onValueChange = { gstInput = it },
                label = { Text("GSTIN Number") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                modifier = Modifier.fillMaxWidth()
            )

            // Document Upload Simulation Tile
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSilver),
                modifier = Modifier.fillMaxWidth().clickable { documentSimulated = true }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FileUpload, contentDescription = "Upload", tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (documentSimulated) "GST & PAN Proof Documents Attached ✓" else "Upload PAN / GST Certificate",
                        color = if (documentSimulated) UpGreen else TextWhite,
                        fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                    )
                }
            }

            Button(
                onClick = {
                    onSubmitKyc(panInput, aadhaarInput, gstInput, bizNameInput)
                    onBack()
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Submit KYC Documents", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun SavedCalculationsScreen(
    calculations: List<SavedCalculationEntity>,
    onDeleteCalc: (Long) -> Unit,
    onBack: () -> Unit
) {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .testTag("saved_calcs_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Saved Calculations", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        if (calculations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No saved calculations found.", color = TextMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(calculations, key = { it.id }) { calc ->
                    GlassCard(borderColor = BorderGold) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${calc.metal} ${calc.purity} (${calc.transactionType})", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("${calc.weight} ${calc.unit} • ${calc.timestamp}", color = TextMuted, fontSize = 11.sp)
                            }
                            IconButton(onClick = { onDeleteCalc(calc.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DownRed)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(format.format(calc.finalAmount), color = UpGreen, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}
