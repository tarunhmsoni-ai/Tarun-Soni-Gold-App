package com.example.ui.screens.contact

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun DealerContactScreen() {
    val context = LocalContext.current

    var nameInput by remember { mutableStateOf("Rajesh Mehta") }
    var mobileInput by remember { mutableStateOf("9876543210") }
    var subjectInput by remember { mutableStateOf("Wholesale Gold Booking Inquiry") }
    var msgInput by remember { mutableStateOf("I would like to inquire about 100g 999 gold bar wholesale rates for next week delivery.") }
    var enquirySubmitted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("dealer_contact_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "BULLION DEALER CONTACT",
            color = GoldPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            letterSpacing = 0.5.sp
        )

        // Dealer Info Card
        GlassCard(borderColor = BorderGold) {
            Text("Shree Bullion Traders", color = TextWhite, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text("Authorized Fine Gold & Silver Bullion Dealer", color = GoldPrimary, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = "Contact", tint = GoldPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Demo Dealer (Surat Desk)", color = TextWhite, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Phone, contentDescription = "Phone", tint = GoldPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("+91 98765 43210", color = TextWhite, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Email, contentDescription = "Email", tint = GoldPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("info@shreebulliondemo.com", color = TextWhite, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = GoldPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("402 Diamond Tower, Ring Road, Surat, Gujarat, India", color = TextWhite, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = "Hours", tint = GoldPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mon - Sat: 10:00 AM to 8:00 PM", color = TextMuted, fontSize = 12.sp)
            }
        }

        // Quick Direct Contact Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919876543210"))
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = UpGreen, contentColor = TextDark),
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Icon(Icons.Default.Call, contentDescription = "Call", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Call", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/919876543210"))
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Icon(Icons.Default.Chat, contentDescription = "WhatsApp", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("WhatsApp", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:info@shreebulliondemo.com"))
                    context.startActivity(intent)
                },
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSilver),
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Text("Email", color = TextWhite, fontSize = 12.sp)
            }
        }

        // Send Inquiry Form
        GlassCard(borderColor = BorderSilver) {
            Text("SUBMIT DIRECT ENQUIRY", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(10.dp))

            if (enquirySubmitted) {
                Surface(
                    color = UpGreenBg,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enquiry submitted successfully! Dealer will get back to you shortly.", color = UpGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp))
                }
            } else {
                OutlinedTextField(
                    value = nameInput, onValueChange = { nameInput = it },
                    label = { Text("Your Name") }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = mobileInput, onValueChange = { mobileInput = it },
                    label = { Text("Mobile Number") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = subjectInput, onValueChange = { subjectInput = it },
                    label = { Text("Subject") }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = msgInput, onValueChange = { msgInput = it },
                    label = { Text("Message") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { enquirySubmitted = true },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Submit Enquiry", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
