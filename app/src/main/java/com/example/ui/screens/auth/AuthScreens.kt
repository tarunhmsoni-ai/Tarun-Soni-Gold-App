package com.example.ui.screens.auth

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToOtp: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onAdminTriggerClick: () -> Unit,
    onContinueAsDemo: () -> Unit,
    onLoginClick: (String, String) -> Boolean
) {
    var mobile by remember { mutableStateOf("9876543210") }
    var password by remember { mutableStateOf("demo123") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var tapCount by remember { mutableStateOf(0) }

    Surface(
        color = DarkBackground,
        modifier = Modifier.fillMaxSize().testTag("login_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Logo with tap counter for hidden admin
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(GoldPrimary)
                    .clickable {
                        tapCount++
                        if (tapCount >= 5) {
                            tapCount = 0
                            onAdminTriggerClick()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("B", color = TextDark, fontWeight = FontWeight.Black, fontSize = 42.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("BullionPro", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Text("Shree Bullion Traders Trading Portal", color = GoldPrimary, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(36.dp))

            // Demo Login Card Note
            Surface(
                color = DarkSurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Info", tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Demo User Credentials", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Mobile: 9876543210 | Pass: demo123 | OTP: 123456", color = TextMuted, fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Mobile Number Input
            OutlinedTextField(
                value = mobile,
                onValueChange = { mobile = it },
                label = { Text("Mobile Number") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone", tint = GoldPrimary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = BorderSilver,
                    focusedLabelColor = GoldPrimary,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("mobile_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Input
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = GoldPrimary) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle Password",
                            tint = TextMuted
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = BorderSilver,
                    focusedLabelColor = GoldPrimary,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("password_input")
            )

            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = errorMsg!!, color = DownRed, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Login Button
            Button(
                onClick = {
                    if (mobile.isBlank() || password.isBlank()) {
                        errorMsg = "Please enter mobile number and password"
                    } else {
                        val success = onLoginClick(mobile, password)
                        if (success) {
                            onLoginSuccess()
                        } else {
                            errorMsg = "Invalid credentials. Use demo 9876543210 / demo123"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("login_submit_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Login to Account", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Login with OTP Link
            OutlinedButton(
                onClick = {
                    if (mobile.isBlank()) {
                        errorMsg = "Please enter mobile number to send OTP"
                    } else {
                        onNavigateToOtp(mobile)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("login_otp_btn"),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSilver),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Login with OTP", color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Demo User Shortcut
            TextButton(
                onClick = {
                    onContinueAsDemo()
                    onLoginSuccess()
                },
                modifier = Modifier.testTag("continue_demo_btn")
            ) {
                Text("Continue as Demo User →", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Don't have an account?", color = TextMuted, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Register Now",
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onNavigateToRegister() }
                )
            }
        }
    }
}

@Composable
fun OtpVerifyScreen(
    mobile: String,
    onOtpVerified: () -> Unit,
    onBack: () -> Unit,
    onVerifyOtpClick: (String, String) -> Boolean
) {
    var otpCode by remember { mutableStateOf("123456") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var timerSeconds by remember { mutableStateOf(30) }

    LaunchedEffect(Unit) {
        while (timerSeconds > 0) {
            kotlinx.coroutines.delay(1000)
            timerSeconds--
        }
    }

    Surface(
        color = DarkBackground,
        modifier = Modifier.fillMaxSize().testTag("otp_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("OTP Verification", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.height(36.dp))

            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(GoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Sms, contentDescription = "OTP", tint = GoldPrimary, modifier = Modifier.size(36.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Enter Verification Code", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("We sent a 6-digit code to +91 $mobile", color = TextMuted, fontSize = 14.sp)
            Text("(Demo OTP: 123456)", color = GoldPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = otpCode,
                onValueChange = { if (it.length <= 6) otpCode = it },
                label = { Text("6-Digit OTP") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = BorderSilver,
                    focusedLabelColor = GoldPrimary,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("otp_input")
            )

            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = errorMsg!!, color = DownRed, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val valid = onVerifyOtpClick(mobile, otpCode)
                    if (valid) {
                        onOtpVerified()
                    } else {
                        errorMsg = "Invalid OTP code. Try 123456"
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("verify_otp_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Verify & Continue", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = { timerSeconds = 30 },
                enabled = timerSeconds == 0
            ) {
                Text(
                    text = if (timerSeconds > 0) "Resend OTP in ${timerSeconds}s" else "Resend OTP",
                    color = if (timerSeconds > 0) TextMuted else GoldPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBack: () -> Unit,
    onRegisterSubmit: (String, String, String, String, String, String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var businessName by remember { mutableStateOf("") }
    var customerType by remember { mutableStateOf("Jewellery Shop") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var acceptedTc by remember { mutableStateOf(true) }
    var expandedDropdown by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val customerTypes = listOf("Retail Customer", "Jewellery Shop", "Bullion Trader", "Investor", "Wholesaler")

    Surface(
        color = DarkBackground,
        modifier = Modifier.fillMaxSize().testTag("register_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create New Account", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Inputs
            OutlinedTextField(
                value = fullName, onValueChange = { fullName = it },
                label = { Text("Full Name") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = mobile, onValueChange = { mobile = it },
                label = { Text("Mobile Number") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text("Email Address") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = city, onValueChange = { city = it },
                label = { Text("City") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = businessName, onValueChange = { businessName = it },
                label = { Text("Business / Firm Name") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Customer Type Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedDropdown,
                onExpandedChange = { expandedDropdown = !expandedDropdown },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = customerType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Customer Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expandedDropdown,
                    onDismissRequest = { expandedDropdown = false }
                ) {
                    customerTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                customerType = type
                                expandedDropdown = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Password") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmPassword, onValueChange = { confirmPassword = it },
                label = { Text("Confirm Password") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = acceptedTc,
                    onCheckedChange = { acceptedTc = it },
                    colors = CheckboxDefaults.colors(checkedColor = GoldPrimary)
                )
                Text("I accept Terms & Conditions and Privacy Policy", color = TextMuted, fontSize = 12.sp)
            }

            if (errorMsg != null) {
                Text(text = errorMsg!!, color = DownRed, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (fullName.isBlank() || mobile.isBlank() || password.isBlank()) {
                        errorMsg = "Please fill in all required fields"
                    } else if (password != confirmPassword) {
                        errorMsg = "Passwords do not match"
                    } else if (!acceptedTc) {
                        errorMsg = "Please accept Terms & Conditions"
                    } else {
                        onRegisterSubmit(fullName, mobile, email, city, businessName, customerType)
                        onRegisterSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("register_submit_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Register Account", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
