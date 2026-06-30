package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.StoreViewModel

// ================= AUTH SCREENS =================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val authError by viewModel.authError.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer Login", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo("home") }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.ElectricBolt, "Bolt Logo", modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))
            Text("SWATHI ELECTRICALS", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text("Online Electrical Shop", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_email"),
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_password"),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(10.dp)
            )

            if (authError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(authError!!, color = Color.Red, fontSize = 12.sp, textAlign = TextAlign.Center)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Forgot Password?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        if (email.isNotEmpty()) {
                            viewModel.triggerForgotPassword(email)
                        } else {
                            Toast.makeText(context, "Please enter your email above first!", Toast.LENGTH_SHORT).show()
                        }
                    }
                )

                TextButton(onClick = { viewModel.navigateTo("signup") }, modifier = Modifier.testTag("go_to_signup")) {
                    Text("Register New Account", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (email.isNotEmpty()) {
                        viewModel.login(email)
                    } else {
                        Toast.makeText(context, "Please fill in email details first", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("login_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Login with Secure OTP")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Demo Login helper shortcuts
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Demo Accounts Quick Login:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Customer: jayanth@swathi.com (OTP '123456')", fontSize = 11.sp)
                    Text("• Admin Desk: admin@swathi.com (OTP '123456')", fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                email = "jayanth@swathi.com"
                                viewModel.login(email)
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("Customer Demo", fontSize = 10.sp)
                        }

                        Button(
                            onClick = {
                                email = "admin@swathi.com"
                                viewModel.login(email)
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            modifier = Modifier.height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text("Admin Demo", fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Google login mock
            OutlinedButton(
                onClick = {
                    email = "customer@gmail.com"
                    viewModel.login("jayanth@swathi.com") // log in default customer
                    Toast.makeText(context, "Logged in via Google Account!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.AccountBox, "Google Sign In")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Login with Google")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    val authError by viewModel.authError.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Account", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo("login") }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Join Swathi Electricals Store", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("Register to save wishlists, apply coupon discounts, and download tax invoices.", color = Color.Gray, fontSize = 11.sp)

            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth().testTag("signup_name"))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth().testTag("signup_email"))
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Mobile Phone") }, modifier = Modifier.fillMaxWidth().testTag("signup_phone"), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Site Delivery Address") }, modifier = Modifier.fillMaxWidth().testTag("signup_address"), minLines = 2)

            if (authError != null) {
                Text(authError!!, color = Color.Red, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.signup(name, email, phone, address)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("signup_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Register with OTP")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpVerificationScreen(
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var otpCode by remember { mutableStateOf("") }
    val otpState by viewModel.otpState.collectAsState()
    val authError by viewModel.authError.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OTP Verification", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo("login") }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Outlined.Lock, "Lock", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Verification Required", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("We've sent a 6-digit verification code to:", color = Color.Gray, fontSize = 11.sp)
            Text(otpState?.email ?: "", fontWeight = FontWeight.Bold, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = otpCode,
                onValueChange = { otpCode = it },
                label = { Text("Enter 6-Digit Code") },
                placeholder = { Text("Use '123456'") },
                modifier = Modifier
                    .width(200.dp)
                    .testTag("otp_input"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(10.dp)
            )

            if (authError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(authError!!, color = Color.Red, fontSize = 12.sp, textAlign = TextAlign.Center)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val verified = viewModel.verifyOtp(otpCode)
                    if (verified) {
                        Toast.makeText(context, "Verification Successful!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .width(200.dp)
                    .height(48.dp)
                    .testTag("verify_otp_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Verify OTP")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Didn't receive the code? Resend SMS",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    Toast.makeText(context, "Mock OTP Resent! Use '123456'.", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}


// ================= INFORMATION EXTRA PAGES SCREENS =================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutUsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About Swathi Electricals", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Since 2018", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Swathi Electricals & Electronics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Peddadevalpally, Telangana, India", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }

            Text("Our Story & Commitment", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Text(
                "Founded and operated by Sai Jayanth, Swathi Electricals has grown from a local retail outlet in Peddadevalpally, Telangana, to a premier online marketplace for state-of-the-art electrical accessories, household fixtures, agricultural panels, and solar installations.\n\nOur philosophy centers around providing 'Apple-level' retail precision and 'Amazon-level' operational speed, ensuring that every home owner, electrician, independent contractor, and builder receives the highest grade equipment on-time.",
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
                color = Color.DarkGray
            )

            Text("The Peddadevalpally Store Location Details", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Store Hours:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Monday - Saturday: 8:00 AM - 9:00 PM\nSunday: 9:00 AM - 5:00 PM", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Authorized Dealer For:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Anchor Roma, Havells, Polycab, Philips, Luminous, Taparia Tools, Finolex Wires.", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FAQsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val faqs = remember {
        listOf(
            "Do you sell authentic branded goods?" to "Yes! Every single switch, wire, bulb, panel or tool sold at Swathi Electricals is 100% authentic, sourced directly from manufacturers (Anchor, Havells, Philips, Finolex, Luminous). All manufacturer warranty cards are included inside the boxes.",
            "How does shipping and regional delivery work?" to "We offer rapid local delivery within the Nalgonda district and wider Telangana. Delivery is FREE on orders above ₹1000. Under ₹1000, we apply a flat delivery fee of ₹100.",
            "What is Swathi Electricals' Refund Policy?" to "We support a hassle-free 10-day replacement refund cycle if any product reaches your site with a manufacturing defect, physical damage, or technical fault.",
            "Can I request a customized quotation for bulk supplies?" to "Absolutely! Sai Jayanth directly facilitates contractors and builders. Reach out with your wiring, piping, or switches manifest at +91 62811 03556 or visit our retail store in Peddadevalpally.",
            "Are tax invoices inclusive of GST?" to "Yes, we generate comprehensive GST-compliant tax invoices for all orders. You can download the PDF tax invoice instantly from your Account dashboard after placing an order."
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Frequently Asked Questions", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            faqs.forEach { (q, a) ->
                var expanded by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(q, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle text"
                            )
                        }

                        if (expanded) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(a, fontSize = 12.sp, color = Color.DarkGray, lineHeight = 18.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorePoliciesScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Store Policies", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Swathi Electricals Store Regulations", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

            Text("1. Shipping Policy", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Text(
                "• Local deliveries in Peddadevalpally are dispatched same-day.\n• Standard deliveries across Telangana take 2-4 business days.\n• All items are packed in heavy water-proof protective sleeves to prevent shipping damage to switches, bulbs, and delicate LED panels.",
                fontSize = 12.sp, color = Color.DarkGray, lineHeight = 18.sp
            )

            Text("2. Privacy & Data Protection Policy", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Text(
                "• Your registered address, phone number, and purchase records are completely secured locally.\n• We do not sell your personal data or contractor lists to secondary promotional brokers.",
                fontSize = 12.sp, color = Color.DarkGray, lineHeight = 18.sp
            )

            Text("3. Returns & Refund Policy", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Text(
                "• Damaged or malfunctioning switches, MCBs, bulbs, or conduits qualify for 100% free replacements within 10 days.\n• Refunds are processed via instant UPI or direct bank transfer upon visual inspection by Sai Jayanth's store personnel.",
                fontSize = 12.sp, color = Color.DarkGray, lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
