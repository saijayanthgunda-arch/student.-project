package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CartSummary
import com.example.ui.StoreViewModel
import com.example.ui.components.ElectricalCategoryIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val products by viewModel.products.collectAsState()
    val summary by viewModel.cartSummaryState.collectAsState(initial = CartSummary())
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val context = LocalContext.current
    var couponInput by remember { mutableStateOf("") }
    var couponError by remember { mutableStateOf<String?>(null) }

    // Checkout specific variables
    var shippingAddress by remember { mutableStateOf(currentUser?.address ?: "") }
    var receiverPhone by remember { mutableStateOf(currentUser?.phone ?: "") }
    var paymentMethod by remember { mutableStateOf("UPI / QR Code") } // "Razorpay (Cards/NetBanking)", "UPI / QR Code", "Cash on Delivery"

    // Sync address if current user loads late
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            shippingAddress = currentUser?.address ?: ""
            receiverPhone = currentUser?.phone ?: ""
        }
    }

    when (currentScreen) {
        "cart" -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Shopping Cart", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium) },
                        navigationIcon = {
                            IconButton(onClick = { viewModel.navigateTo("home") }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                        },
                        actions = {
                            if (cartItems.isNotEmpty()) {
                                IconButton(onClick = { viewModel.clearCart() }) {
                                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear all", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (cartItems.isNotEmpty()) {
                        Surface(
                            tonalElevation = 8.dp,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("GST (18%) & Shipping Included", fontSize = 11.sp, color = Color.Gray)
                                        Text("₹${summary.grandTotal.toInt()}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                    }

                                    Button(
                                        onClick = {
                                            if (currentUser != null) {
                                                viewModel.navigateTo("checkout")
                                            } else {
                                                Toast.makeText(context, "Please sign in to proceed to checkout", Toast.LENGTH_SHORT).show()
                                                viewModel.navigateTo("login")
                                            }
                                        },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .width(160.dp)
                                            .testTag("proceed_to_checkout"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Checkout")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.ArrowForward, contentDescription = "Checkout")
                                    }
                                }
                            }
                        }
                    }
                },
                modifier = modifier
            ) { innerPadding ->
                if (cartItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = "Empty Cart",
                                modifier = Modifier.size(80.dp),
                                tint = Color.LightGray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Your cart is empty!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Check out Swathi Electricals' premium categories to add switches, bulbs, panels, and cables.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(onClick = { viewModel.navigateTo("home") }) {
                                Text("Shop Now")
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Cart items list
                        Text(
                            text = "Items in Cart (${cartItems.sumOf { it.quantity }})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )

                        cartItems.forEach { item ->
                            val p = products.find { it.id == item.productId }
                            if (p != null) {
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                        .testTag("cart_item_${item.productId}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Product custom category visual icon
                                        Box(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFF5F5F5)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            ElectricalCategoryIcon(category = p.category, modifier = Modifier.size(45.dp))
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(p.brand, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                            Text(p.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("₹${p.discountPrice.toInt()} each", fontSize = 11.sp, color = Color.Gray)
                                            Text("Total: ₹${(p.discountPrice * item.quantity).toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }

                                        // Qty controls
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(6.dp))
                                        ) {
                                            IconButton(
                                                onClick = { viewModel.updateCartQuantity(item.id, item.quantity - 1) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(Icons.Default.Remove, "Dec", modifier = Modifier.size(12.dp))
                                            }
                                            Text(item.quantity.toString(), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp))
                                            IconButton(
                                                onClick = { viewModel.updateCartQuantity(item.id, item.quantity + 1) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(Icons.Default.Add, "Inc", modifier = Modifier.size(12.dp))
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        IconButton(onClick = { viewModel.removeFromCart(item.id) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Delete, "Remove", tint = Color.LightGray)
                                        }
                                    }
                                }
                            }
                        }

                        // Promo Coupon input
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Apply Store Coupon", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(8.dp))

                                if (appliedCoupon != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFE8F5E9))
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Code: ${appliedCoupon!!.code} Applied!", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF2E7D32))
                                            Text(appliedCoupon!!.description, fontSize = 10.sp, color = Color.DarkGray)
                                        }
                                        IconButton(onClick = { viewModel.removeCoupon() }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.Cancel, "Remove", tint = Color(0xFFC62828))
                                        }
                                    }
                                } else {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        OutlinedTextField(
                                            value = couponInput,
                                            onValueChange = {
                                                couponInput = it
                                                couponError = null
                                            },
                                            placeholder = { Text("e.g. SWATHI10, SAIJAYANTH", fontSize = 11.sp) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            singleLine = true,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Button(
                                            onClick = {
                                                val success = viewModel.applyCoupon(couponInput)
                                                if (success) {
                                                    Toast.makeText(context, "Coupon applied successfully!", Toast.LENGTH_SHORT).show()
                                                    couponInput = ""
                                                } else {
                                                    couponError = "Invalid or expired coupon code"
                                                }
                                            },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Apply", fontSize = 12.sp)
                                        }
                                    }
                                    if (couponError != null) {
                                        Text(couponError!!, color = Color.Red, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Tip: Use coupon code 'SAIJAYANTH' to save 15% immediately!", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                            }
                        }

                        // Financial breakdown
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Price Details (INR)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Items Subtotal", fontSize = 13.sp, color = Color.Gray)
                                    Text("₹${summary.subtotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("GST (18% for electrical parts)", fontSize = 13.sp, color = Color.Gray)
                                    Text("₹${summary.gstAmount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Delivery / Shipping charges", fontSize = 13.sp, color = Color.Gray)
                                    Text(if (summary.shippingCharges == 0.0) "FREE" else "₹${summary.shippingCharges.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (summary.shippingCharges == 0.0) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface)
                                }

                                if (summary.shippingCharges > 0.0) {
                                    Text("Add ₹${(1000.0 - summary.subtotal).toInt()} more to qualify for FREE Delivery!", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 2.dp))
                                }

                                if (summary.discountAmount > 0) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Coupon Discount", fontSize = 13.sp, color = Color(0xFF2E7D32))
                                        Text("-₹${summary.discountAmount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(14.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Grand Total", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text("₹${summary.grandTotal.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }

        "checkout" -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Shipping & Payment", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium) },
                        navigationIcon = {
                            IconButton(onClick = { viewModel.navigateTo("cart") }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                        }
                    )
                },
                bottomBar = {
                    Surface(
                        tonalElevation = 8.dp,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        Button(
                            onClick = {
                                if (shippingAddress.isEmpty() || receiverPhone.isEmpty()) {
                                    Toast.makeText(context, "Please enter shipping address and phone number", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.checkout(paymentMethod, "$shippingAddress (Phone: $receiverPhone)", summary)
                                    Toast.makeText(context, "Order Placed Successfully!", Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("place_order_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Place Order & Pay (₹${summary.grandTotal.toInt()})")
                        }
                    }
                },
                modifier = modifier
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Progress path
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("1. Cart ✓", fontSize = 11.sp, color = Color.Gray)
                            Icon(Icons.Default.ArrowForward, "", modifier = Modifier.size(12.dp), tint = Color.Gray)
                            Text("2. Shipping & Payment", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Icon(Icons.Default.ArrowForward, "", modifier = Modifier.size(12.dp), tint = Color.Gray)
                            Text("3. Confirm", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    // Shipping Address card
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Delivery Shipping Address", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = shippingAddress,
                                onValueChange = { shippingAddress = it },
                                label = { Text("Full Site Delivery Address") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                shape = RoundedCornerShape(8.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = receiverPhone,
                                onValueChange = { receiverPhone = it },
                                label = { Text("Receiver Mobile Number") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }

                    // Payment method card
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Choose Payment Method", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(12.dp))

                            val paymentOptions = listOf("Razorpay (UPI / Cards / NetBanking)", "UPI QR Scan (Instant Delivery)", "Cash on Delivery")
                            paymentOptions.forEach { opt ->
                                val selected = opt == paymentMethod
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { paymentMethod = opt }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = selected, onClick = { paymentMethod = opt })
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(opt, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                                }
                                Divider(color = Color.LightGray.copy(alpha = 0.3f))
                            }
                        }
                    }

                    // Small summary checklist
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Order Billing Details", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subtotal", fontSize = 12.sp, color = Color.Gray)
                                Text("₹${summary.subtotal.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("GST (18%)", fontSize = 12.sp, color = Color.Gray)
                                Text("₹${summary.gstAmount.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Shipping", fontSize = 12.sp, color = Color.Gray)
                                Text("₹${summary.shippingCharges.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            if (summary.discountAmount > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Discount", fontSize = 12.sp, color = Color(0xFF2E7D32))
                                    Text("-₹${summary.discountAmount.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                }
                            }
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Payable Amount", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("₹${summary.grandTotal.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }

        "order_confirmation" -> {
            val order by viewModel.selectedOrder.collectAsState()

            Scaffold(
                bottomBar = {
                    Surface(
                        tonalElevation = 8.dp,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        Button(
                            onClick = { viewModel.navigateTo("home") },
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("continue_shopping"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Continue Shopping")
                        }
                    }
                },
                modifier = modifier
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Success animated checkmark
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Success",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        "Order Placed Successfully!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Your payment has been accepted and processed securely.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    order?.let { ord ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Order ID:", fontSize = 13.sp, color = Color.Gray)
                                    Text(ord.id, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("GST Invoice:", fontSize = 13.sp, color = Color.Gray)
                                    Text(ord.invoiceNumber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Paid Amount:", fontSize = 13.sp, color = Color.Gray)
                                    Text("₹${ord.grandTotal.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Delivery Address:", fontSize = 13.sp, color = Color.Gray)
                                    Text(ord.shippingAddress, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Status:", fontSize = 13.sp, color = Color.Gray)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFE8F5E9))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(ord.status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Trigger download simulation
                        OutlinedButton(
                            onClick = {
                                Toast.makeText(context, "GST Invoice ${ord.invoiceNumber} PDF downloaded successfully to Downloads!", Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Download")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Download GST Invoice PDF")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        TextButton(onClick = { viewModel.navigateTo("user_dashboard") }) {
                            Text("Track Order Progress")
                        }
                    }
                }
            }
        }
    }
}
