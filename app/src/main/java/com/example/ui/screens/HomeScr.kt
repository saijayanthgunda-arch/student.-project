package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Product
import com.example.ui.StoreViewModel
import com.example.ui.components.ElectricalCategoryIcon
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val products by viewModel.filteredProducts.collectAsState()
    val categories = remember {
        listOf(
            "Switches", "LED Bulbs", "LED Panels", "Fans", "MCB",
            "Wires", "Cables", "Extension Boards", "Sockets", "PVC Pipes",
            "Electrical Tools", "Circuit Breakers", "Industrial Products",
            "Home Appliances", "Solar Products"
        )
    }

    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val wishlistSet by viewModel.wishlist.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            HomeTopBar(
                searchQuery = searchQuery,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                cartItemCount = cartItems.sumOf { it.quantity },
                currentUser = currentUser,
                onCartClick = { viewModel.navigateTo("cart") },
                onProfileClick = {
                    if (currentUser != null) {
                        if (currentUser?.role == "ADMIN") {
                            viewModel.navigateTo("admin_dashboard")
                        } else {
                            viewModel.navigateTo("user_dashboard")
                        }
                    } else {
                        viewModel.navigateTo("login")
                    }
                },
                onFilterClick = { showFilterSheet = true }
            )
        },
        floatingActionButton = {
            if (currentUser?.role == "ADMIN") {
                ExtendedFloatingActionButton(
                    text = { Text("Admin Panel") },
                    icon = { Icon(Icons.Default.AdminPanelSettings, "Admin Panel") },
                    onClick = { viewModel.navigateTo("admin_dashboard") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
        ) {
            // Hero Banner Slider
            HeroBannerSlider()

            // Horizontal Categories List
            SectionHeader(title = "Product Categories", actionText = "Reset") {
                viewModel.selectCategory(null)
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory?.equals(cat, ignoreCase = true) == true
                    CategoryChip(
                        name = cat,
                        isSelected = isSelected,
                        onClick = {
                            if (isSelected) {
                                viewModel.selectCategory(null)
                            } else {
                                viewModel.selectCategory(cat)
                            }
                        }
                    )
                }
            }

            // Selected filters indicator
            if (selectedCategory != null) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SuggestionChip(
                        onClick = { viewModel.selectCategory(null) },
                        label = { Text("Category: $selectedCategory") },
                        icon = { Icon(Icons.Default.Close, contentDescription = "Clear filter", modifier = Modifier.size(16.dp)) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = { viewModel.resetFilters() }) {
                        Text("Clear All Filters", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Featured / Filtered Products Section
            val titleText = if (selectedCategory != null) "Category: $selectedCategory" else "Deals of the Day"
            SectionHeader(title = titleText, actionText = "See All") {
                viewModel.resetFilters()
            }

            if (products.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.PowerOff,
                            contentDescription = "No products found",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No products found matching filters",
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    products.take(8).forEach { product ->
                        ProductCard(
                            product = product,
                            isWishlisted = wishlistSet.contains(product.id),
                            onCardClick = { viewModel.viewProductDetails(product) },
                            onWishlistToggle = { viewModel.toggleWishlist(product) },
                            onAddToCartClick = {
                                viewModel.addToCart(product)
                                // Standard feedback
                            }
                        )
                    }
                }
            }

            // Business Profile Banner
            BusinessProfileSection(onLearnMore = { viewModel.navigateTo("about_us") })

            // Top Brands Grid
            SectionHeader(title = "Top Brands We Sell", actionText = null) {}
            BrandGridSection()

            // Customer Reviews Wall
            SectionHeader(title = "What Our Customers Say", actionText = null) {}
            ReviewsWallSection()

            // Quick Pages Links
            QuickLinksSection(onPageClick = { viewModel.navigateTo(it) })

            // Newsletter Section
            NewsletterSection()

            // Footer Section
            FooterSection()
        }
    }

    if (showFilterSheet) {
        FilterDialog(
            viewModel = viewModel,
            onDismiss = { showFilterSheet = false }
        )
    }
}

// --- Composable Subcomponents ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    cartItemCount: Int,
    currentUser: com.example.data.User?,
    onCartClick: () -> Unit,
    onProfileClick: () -> Unit,
    onFilterClick: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Surface(
        tonalElevation = 4.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "SE",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Column {
                        Text(
                            text = "Swathi",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                letterSpacing = (-0.5).sp
                            )
                        )
                        Text(
                            text = "Peddadevalpally, Telangana",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCartClick, modifier = Modifier.testTag("cart_button")) {
                        BadgedBox(
                            badge = {
                                if (cartItemCount > 0) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White
                                    ) {
                                        Text(cartItemCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Outlined.ShoppingCart, contentDescription = "Shopping Cart", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(onClick = onProfileClick, modifier = Modifier.testTag("profile_button")) {
                        if (currentUser != null) {
                            Icon(Icons.Filled.AccountCircle, contentDescription = "User Dashboard", tint = MaterialTheme.colorScheme.primary)
                        } else {
                            Icon(Icons.Outlined.AccountCircle, contentDescription = "Login", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Premium Search Bar with Filter Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("search_bar"),
                    placeholder = { Text("Search switches, bulbs, fans, wires...", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(Icons.Default.Search, "Search icon") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Default.Clear, "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboardController?.hide()
                    }),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                )

                Spacer(modifier = Modifier.width(10.dp))

                FilledIconButton(
                    onClick = onFilterClick,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("filter_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = "Filters")
                }
            }
        }
    }
}

@Composable
fun HeroBannerSlider() {
    val banners = remember {
        listOf(
            Triple(
                "Swathi Monsoon Sale",
                "UP TO 35% OFF on Roma Modular Switches & Havells Ceiling Fans",
                Color(0xFFE53935)
            ),
            Triple(
                "Go Green with Solar",
                "Switch to Luminous Monocrystalline Solar Grid Panels. Clean Power, Big Savings!",
                Color(0xFFFFC107)
            ),
            Triple(
                "Trusted by Electricians",
                "Standard Finolex House Wires & MCBs at wholesale prices. Secure your home today.",
                Color(0xFF212121)
            )
        )
    }

    var currentIndex by remember { mutableStateOf(0) }

    LaunchedEffect(key1 = currentIndex) {
        delay(4000)
        currentIndex = (currentIndex + 1) % banners.size
    }

    Box(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        banners[currentIndex].third,
                        banners[currentIndex].third.copy(alpha = 0.7f)
                    )
                )
            )
    ) {
        // Overlay Pattern
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = size.width * 0.4f,
                center = Offset(size.width * 0.9f, size.height * 0.2f)
            )
        }

        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxHeight()
                .widthIn(max = 280.dp),
            verticalArrangement = Arrangement.Center
        ) {
            val labelColor = if (banners[currentIndex].third == Color(0xFFFFC107)) Color.Black else Color.White
            val descColor = if (banners[currentIndex].third == Color(0xFFFFC107)) Color.Black.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.8f)

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.2f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    "SPECIAL PROMOTION",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = labelColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = banners[currentIndex].first,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = banners[currentIndex].second,
                fontSize = 12.sp,
                color = descColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Indicator dots
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            banners.forEachIndexed { idx, _ ->
                val active = idx == currentIndex
                val color = if (banners[currentIndex].third == Color(0xFFFFC107)) Color.Black else Color.White
                Box(
                    modifier = Modifier
                        .size(if (active) 12.dp else 6.dp, 6.dp)
                        .clip(CircleShape)
                        .background(if (active) color else color.copy(alpha = 0.4f))
                )
            }
        }
    }
}

@Composable
fun CategoryChip(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .width(100.dp)
            .height(115.dp)
            .testTag("category_chip_$name")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) Color.White.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                ElectricalCategoryIcon(category = name, modifier = Modifier.size(32.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    isWishlisted: Boolean,
    onCardClick: () -> Unit,
    onWishlistToggle: () -> Unit,
    onAddToCartClick: () -> Unit
) {
    var animateScale by remember { mutableStateOf(1f) }
    val scale by animateFloatAsState(
        targetValue = animateScale,
        animationSpec = tween(durationMillis = 150)
    )

    Card(
        onClick = onCardClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .width(170.dp)
            .testTag("product_card_${product.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                // Bespoke visual canvas icon matching category
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ElectricalCategoryIcon(category = product.category, modifier = Modifier.size(64.dp))
                }

                // Discount Badge
                if (product.discountPercent > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${product.discountPercent}% OFF",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Wishlist Icon button
                IconButton(
                    onClick = onWishlistToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .testTag("wishlist_button_${product.id}")
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = if (isWishlisted) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.brand,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Price Section
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "₹${product.discountPrice.toInt()}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "₹${product.price.toInt()}",
                        fontSize = 11.sp,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Gray,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Ratings
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Rating",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = product.rating.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        onAddToCartClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .testTag("add_to_cart_${product.id}"),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Icon", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add to Cart", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String?,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        )
        if (actionText != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionText,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun BusinessProfileSection(onLearnMore: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Swathi Electricals",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Owner: Sai Jayanth • Peddadevalpally, Telangana",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                "Serving Home Owners, Electricians, Contractors, and Builders with high-grade switches, LED bulbs, panel lights, heavy duty conduit pipes, solar installations, and industrial gear since 2018.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(onClick = onLearnMore) {
                    Text("Contact & Location Details")
                }
                Text(
                    "+91 62811 03556",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun BrandGridSection() {
    val brands = remember {
        listOf(
            "Philips", "Havells", "Anchor Roma", "Crompton",
            "Polycab", "Finolex", "Schneider", "Luminous"
        )
    }

    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        brands.forEach { brand ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier
                    .width(110.dp)
                    .height(55.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        brand,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun ReviewsWallSection() {
    val reviews = remember {
        listOf(
            Triple("Anish Gunda", "Best electrical shop in Peddadevalpally! Highly reliable products and very reasonable pricing. Sai Jayanth handles customers extremely well.", 5f),
            Triple("K. Venkatesh (Builder)", "Purchase all conduit pipes, switches and cables in bulk from Swathi Electricals. Outstanding premium quality and fast delivery to site.", 5f),
            Triple("Raju Electrician", "I highly recommend Anchor switches and MCBs here. Very transparent dealing, excellent warranty support, and they always maintain fresh stock.", 4.8f)
        )
    }

    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        reviews.forEach { (name, review, rating) ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .width(260.dp)
                    .height(130.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, "Star", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(14.dp))
                            Text(rating.toString(), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        review,
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun QuickLinksSection(onPageClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Useful Pages", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { onPageClick("about_us") }) {
                    Text("About Us", fontSize = 13.sp)
                }
                TextButton(onClick = { onPageClick("faqs") }) {
                    Text("FAQs", fontSize = 13.sp)
                }
                TextButton(onClick = { onPageClick("policies") }) {
                    Text("Store Policies", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun NewsletterSection() {
    var emailInput by remember { mutableStateOf("") }
    var subSuccess by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Subscribe to Our Newsletter",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Get instant alerts on stock replenishment, coupons & price drops.",
                fontSize = 11.sp,
                color = Color.LightGray,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (subSuccess) {
                Text(
                    "✓ Thank you! You will receive weekly updates.",
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        placeholder = { Text("Enter your email", color = Color.LightGray, fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.White.copy(alpha = 0.1f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.LightGray
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (emailInput.isNotEmpty()) {
                                subSuccess = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Subscribe", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FooterSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF151515))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "SWATHI ELECTRICALS",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Your One-Stop Electrical Shop & Online Store",
            fontSize = 11.sp,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = Color.DarkGray)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Address: Peddadevalpally, Telangana, India",
            fontSize = 11.sp,
            color = Color.LightGray
        )
        Text(
            "Call: +91 62811 03556 (Owner: Sai Jayanth)",
            fontSize = 11.sp,
            color = Color.LightGray
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "© 2026 Swathi Electricals. All Rights Reserved. Designed for performance.",
            fontSize = 10.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

// --- Filter dialog panel ---
@Composable
fun FilterDialog(
    viewModel: StoreViewModel,
    onDismiss: () -> Unit
) {
    val selectedBrand by viewModel.selectedBrand.collectAsState()
    val priceFilterMax by viewModel.priceFilterMax.collectAsState()
    val ratingFilter by viewModel.ratingFilter.collectAsState()
    val sortBy by viewModel.sortBy.collectAsState()

    val brands = remember { listOf("Philips", "Havells", "Anchor Roma", "Finolex", "Polycab", "Schneider", "Luminous") }
    val ratings = remember { listOf(4.5f, 4.0f, 3.5f, 3.0f) }
    val sortOptions = remember { listOf("Popular", "Newest", "Price Low to High", "Price High to Low", "Highest Rated") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Filter & Sort Products") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sorting options
                Text("Sort By", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sortOptions.forEach { opt ->
                        val isSel = opt == sortBy
                        FilterChip(
                            selected = isSel,
                            onClick = { viewModel.updateSortBy(opt) },
                            label = { Text(opt) }
                        )
                    }
                }

                // Brand selection
                Text("Brand", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedBrand == null,
                        onClick = { viewModel.selectBrand(null) },
                        label = { Text("All Brands") }
                    )
                    brands.forEach { b ->
                        val isSel = b == selectedBrand
                        FilterChip(
                            selected = isSel,
                            onClick = { viewModel.selectBrand(b) },
                            label = { Text(b) }
                        )
                    }
                }

                // Price limit slider (mock range up to 10000)
                Text("Max Price: ₹${priceFilterMax?.toInt() ?: "No Limit"}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = priceFilterMax ?: 10000f,
                    onValueChange = { viewModel.updatePriceFilterMax(it) },
                    valueRange = 50f..10000f,
                    steps = 20
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("₹50", fontSize = 11.sp)
                    Text("₹10,000+", fontSize = 11.sp)
                }

                // Minimum Rating
                Text("Rating", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = ratingFilter == null,
                        onClick = { viewModel.updateRatingFilter(null) },
                        label = { Text("All Ratings") }
                    )
                    ratings.forEach { r ->
                        val isSel = r == ratingFilter
                        FilterChip(
                            selected = isSel,
                            onClick = { viewModel.updateRatingFilter(r) },
                            label = { Text("$r+ ★") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                viewModel.resetFilters()
                onDismiss()
            }) {
                Text("Reset All")
            }
        }
    )
}
