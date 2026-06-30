package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Coupon
import com.example.data.Product
import com.example.ui.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsState()
    val orders by viewModel.allOrders.collectAsState()
    val users by viewModel.allUsers.collectAsState()
    val coupons by viewModel.coupons.collectAsState()

    var activeTab by remember { mutableStateOf("analytics") } // "analytics", "products", "orders", "coupons", "users"

    // Form inputs for adding product
    var showAddProductDialog by remember { mutableStateOf(false) }
    var prodBrand by remember { mutableStateOf("") }
    var prodName by remember { mutableStateOf("") }
    var prodCategory by remember { mutableStateOf("Switches") }
    var prodDescription by remember { mutableStateOf("") }
    var prodPrice by remember { mutableStateOf("") }
    var prodDiscPrice by remember { mutableStateOf("") }
    var prodStock by remember { mutableStateOf("") }
    var prodSku by remember { mutableStateOf("") }
    var prodSpecs by remember { mutableStateOf("Voltage: 240V AC\nWarranty: 2 Years") }

    // Coupon creation inputs
    var showAddCouponDialog by remember { mutableStateOf(false) }
    var coupCode by remember { mutableStateOf("") }
    var coupPercent by remember { mutableStateOf("") }
    var coupMinAmt by remember { mutableStateOf("") }
    var coupDesc by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Operational Desk", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo("home") }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        Toast.makeText(context, "Admin logged out successfully!", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.Logout, "Logout", tint = MaterialTheme.colorScheme.primary)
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
        ) {
            // Horizontal Admin tabs
            ScrollableTabRow(
                selectedTabIndex = when (activeTab) {
                    "analytics" -> 0
                    "products" -> 1
                    "orders" -> 2
                    "coupons" -> 3
                    "users" -> 4
                    else -> 0
                },
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(selected = activeTab == "analytics", onClick = { activeTab = "analytics" }) {
                    Text("Analytics", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Tab(selected = activeTab == "products", onClick = { activeTab = "products" }, modifier = Modifier.testTag("admin_tab_products")) {
                    Text("Products", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Tab(selected = activeTab == "orders", onClick = { activeTab = "orders" }, modifier = Modifier.testTag("admin_tab_orders")) {
                    Text("Orders", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Tab(selected = activeTab == "coupons", onClick = { activeTab = "coupons" }) {
                    Text("Coupons", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Tab(selected = activeTab == "users", onClick = { activeTab = "users" }) {
                    Text("Users Desk", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                when (activeTab) {
                    "analytics" -> {
                        Text("Business Overview", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Metric grid cards
                        val totalSales = orders.sumOf { it.grandTotal }
                        val lowStockCount = products.count { it.stock < 15 }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard(title = "Total Sales Revenue", value = "₹${totalSales.toInt()}", icon = Icons.Default.MonetizationOn, modifier = Modifier.weight(1f))
                            MetricCard(title = "Total Orders Placed", value = orders.size.toString(), icon = Icons.Default.ReceiptLong, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard(title = "Registered Users", value = users.size.toString(), icon = Icons.Default.Group, modifier = Modifier.weight(1f))
                            MetricCard(title = "Low Stock Alerts", value = lowStockCount.toString(), icon = Icons.Default.ReportProblem, color = if (lowStockCount > 0) Color(0xFFC62828) else Color(0xFF2E7D32), modifier = Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Weekly Sales Analytics Graph", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom vector drawn chart
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height
                                    val strokeWidth = 5f

                                    // Draw background coordinate grids
                                    drawLine(color = Color.LightGray.copy(alpha = 0.5f), start = Offset(0f, h * 0.25f), end = Offset(w, h * 0.25f), strokeWidth = 2f)
                                    drawLine(color = Color.LightGray.copy(alpha = 0.5f), start = Offset(0f, h * 0.5f), end = Offset(w, h * 0.5f), strokeWidth = 2f)
                                    drawLine(color = Color.LightGray.copy(alpha = 0.5f), start = Offset(0f, h * 0.75f), end = Offset(w, h * 0.75f), strokeWidth = 2f)
                                    drawLine(color = Color.Gray, start = Offset(0f, h), end = Offset(w, h), strokeWidth = 4f)

                                    // Curve points mapping (weekly sales trend)
                                    val points = listOf(
                                        Offset(0f, h * 0.85f),
                                        Offset(w * 0.16f, h * 0.75f),
                                        Offset(w * 0.33f, h * 0.45f),
                                        Offset(w * 0.5f, h * 0.65f),
                                        Offset(w * 0.66f, h * 0.35f),
                                        Offset(w * 0.83f, h * 0.2f),
                                        Offset(w, h * 0.15f)
                                    )

                                    val curvePath = Path().apply {
                                        moveTo(points[0].x, points[0].y)
                                        for (i in 1 until points.size) {
                                            lineTo(points[i].x, points[i].y)
                                        }
                                    }

                                    // Draw linear fill gradient under curve
                                    val fillPath = Path().apply {
                                        moveTo(points[0].x, h)
                                        for (p in points) {
                                            lineTo(p.x, p.y)
                                        }
                                        lineTo(w, h)
                                        close()
                                    }

                                    drawPath(
                                        path = fillPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color(0xFFE53935).copy(alpha = 0.3f), Color.Transparent)
                                        )
                                    )

                                    drawPath(
                                        path = curvePath,
                                        color = Color(0xFFE53935),
                                        style = Stroke(width = strokeWidth)
                                    )

                                    // Plot points
                                    for (p in points) {
                                        drawCircle(color = Color(0xFFFFC107), radius = 8f, center = p)
                                        drawCircle(color = Color(0xFFE53935), radius = 4f, center = p)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Mon", fontSize = 11.sp, color = Color.Gray)
                            Text("Tue", fontSize = 11.sp, color = Color.Gray)
                            Text("Wed", fontSize = 11.sp, color = Color.Gray)
                            Text("Thu", fontSize = 11.sp, color = Color.Gray)
                            Text("Fri", fontSize = 11.sp, color = Color.Gray)
                            Text("Sat", fontSize = 11.sp, color = Color.Gray)
                            Text("Sun", fontSize = 11.sp, color = Color.Gray)
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        Text("Operational Tip", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Monsoon winds usually double demand for MCBs & Water Heaters in Telangana. Keep Swathi Electricals inventory well-supplied.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }

                    "products" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Manage Product Catalog", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Button(onClick = { showAddProductDialog = true }, modifier = Modifier.testTag("admin_add_product")) {
                                Icon(Icons.Default.Add, "Add")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Product")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        products.forEach { prod ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prod.brand, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("SKU: ${prod.sku} • Stock: ${prod.stock} items", fontSize = 11.sp, color = Color.Gray)
                                        Text("Price: ₹${prod.discountPrice.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }

                                    IconButton(onClick = {
                                        viewModel.adminDeleteProduct(prod.id)
                                        Toast.makeText(context, "Deleted ${prod.name}", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFC62828))
                                    }
                                }
                            }
                        }
                    }

                    "orders" -> {
                        Text("Platform Orders Management", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))

                        orders.forEach { ord ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(ord.id, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text("₹${ord.grandTotal.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Client ID: ${ord.userId}", fontSize = 11.sp, color = Color.Gray)
                                    Text("Items: ${ord.itemsJson}", fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("Deliver to: ${ord.shippingAddress}", fontSize = 11.sp)

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Divider()
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Action to update order status dropdown simulation
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Status: ${ord.status}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (ord.status != "Shipped" && ord.status != "Delivered") {
                                                FilledTonalButton(
                                                    onClick = {
                                                        viewModel.adminUpdateOrderStatus(ord.id, "Shipped")
                                                        Toast.makeText(context, "Order ${ord.id} marked as SHIPPED!", Toast.LENGTH_SHORT).show()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                                ) {
                                                    Text("Mark Shipped", fontSize = 11.sp)
                                                }
                                            }

                                            if (ord.status != "Delivered") {
                                                Button(
                                                    onClick = {
                                                        viewModel.adminUpdateOrderStatus(ord.id, "Delivered")
                                                        Toast.makeText(context, "Order ${ord.id} marked as DELIVERED!", Toast.LENGTH_SHORT).show()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                                ) {
                                                    Text("Mark Delivered", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "coupons" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Coupons & Discount Desk", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Button(onClick = { showAddCouponDialog = true }) {
                                Icon(Icons.Default.Add, "Add")
                                Text("New Coupon")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        coupons.forEach { coup ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(coup.code, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                                        Text(coup.description, fontSize = 12.sp, color = Color.DarkGray)
                                        Text("Min Purchase: ₹${coup.minAmount.toInt()} • Save: ${coup.discountPercent}%", fontSize = 11.sp, color = Color.Gray)
                                    }

                                    IconButton(onClick = { viewModel.adminDeleteCoupon(coup.code) }) {
                                        Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFC62828))
                                    }
                                }
                            }
                        }
                    }

                    "users" -> {
                        Text("Registered Customer Registry", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))

                        users.forEach { u ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(u.name.take(1).uppercase(), fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(u.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Role: ${u.role}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Email: ${u.email}", fontSize = 11.sp)
                                    Text("Phone: ${u.phone}", fontSize = 11.sp)
                                    Text("Address: ${u.address}", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }

    // --- Product creation dialog drawer ---
    if (showAddProductDialog) {
        val categoriesList = listOf("Switches", "LED Bulbs", "LED Panels", "Fans", "MCB", "Wires", "Cables", "Extension Boards", "Sockets", "PVC Pipes", "Electrical Tools", "Circuit Breakers", "Industrial Products", "Home Appliances", "Solar Products")

        AlertDialog(
            onDismissRequest = { showAddProductDialog = false },
            title = { Text("Add New Product") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(value = prodBrand, onValueChange = { prodBrand = it }, label = { Text("Brand (e.g. Philips)") })
                    OutlinedTextField(value = prodName, onValueChange = { prodName = it }, label = { Text("Product Name") })

                    // Dropdown simulation for categories
                    Text("Category Selector", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        categoriesList.forEach { c ->
                            FilterChip(
                                selected = prodCategory == c,
                                onClick = { prodCategory = c },
                                label = { Text(c) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }

                    OutlinedTextField(value = prodDescription, onValueChange = { prodDescription = it }, label = { Text("Description") }, minLines = 2)
                    OutlinedTextField(value = prodPrice, onValueChange = { prodPrice = it }, label = { Text("MRP Price (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = prodDiscPrice, onValueChange = { prodDiscPrice = it }, label = { Text("Discounted Sale Price (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = prodStock, onValueChange = { prodStock = it }, label = { Text("Inventory Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = prodSku, onValueChange = { prodSku = it }, label = { Text("SKU Code") })
                    OutlinedTextField(value = prodSpecs, onValueChange = { prodSpecs = it }, label = { Text("Specs (Newline separated)") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = prodPrice.toDoubleOrNull() ?: 0.0
                        val discPrice = prodDiscPrice.toDoubleOrNull() ?: 0.0
                        val stock = prodStock.toIntOrNull() ?: 0
                        if (prodBrand.isNotEmpty() && prodName.isNotEmpty() && prodSku.isNotEmpty() && price > 0) {
                            val newProd = Product(
                                id = "PROD-" + System.currentTimeMillis().toString().takeLast(4),
                                brand = prodBrand,
                                name = prodName,
                                category = prodCategory,
                                description = prodDescription,
                                price = price,
                                discountPrice = if (discPrice > 0) discPrice else price,
                                stock = stock,
                                sku = prodSku,
                                rating = 5.0f,
                                imageResNames = "ic_switch",
                                specifications = prodSpecs
                            )
                            viewModel.adminAddProduct(newProd)
                            showAddProductDialog = false
                            // Clear fields
                            prodBrand = ""
                            prodName = ""
                            prodDescription = ""
                            prodPrice = ""
                            prodDiscPrice = ""
                            prodStock = ""
                            prodSku = ""
                            Toast.makeText(context, "Added product successfully!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please enter all required fields", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Insert")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProductDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- Coupon creation dialog ---
    if (showAddCouponDialog) {
        AlertDialog(
            onDismissRequest = { showAddCouponDialog = false },
            title = { Text("Create Promotion Coupon") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(value = coupCode, onValueChange = { coupCode = it.uppercase() }, label = { Text("Coupon Code (e.g. SALE50)") })
                    OutlinedTextField(value = coupPercent, onValueChange = { coupPercent = it }, label = { Text("Discount Percent (1-99)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = coupMinAmt, onValueChange = { coupMinAmt = it }, label = { Text("Min Purchase Requirement (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = coupDesc, onValueChange = { coupDesc = it }, label = { Text("Coupon Description") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pct = coupPercent.toIntOrNull() ?: 0
                        val minAmt = coupMinAmt.toDoubleOrNull() ?: 0.0
                        if (coupCode.isNotEmpty() && pct in 1..99 && minAmt >= 0) {
                            val newCoup = Coupon(coupCode, pct, minAmt, coupDesc)
                            viewModel.adminAddCoupon(newCoup)
                            showAddCouponDialog = false
                            coupCode = ""
                            coupPercent = ""
                            coupMinAmt = ""
                            coupDesc = ""
                            Toast.makeText(context, "Coupon coupon created successfully!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please check form values!", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Generate")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCouponDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(icon, "Metric", tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
