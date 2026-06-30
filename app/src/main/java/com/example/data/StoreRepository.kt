package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class StoreRepository(private val storeDao: StoreDao) {

    // --- Products ---
    val allProducts: Flow<List<Product>> = storeDao.getAllProducts()

    suspend fun getProductById(productId: String): Product? = storeDao.getProductById(productId)

    suspend fun addOrUpdateProduct(product: Product) = storeDao.insertProduct(product)

    suspend fun deleteProduct(productId: String) = storeDao.deleteProductById(productId)

    // Preload electrical products if DB is empty
    suspend fun preloadDefaultDataIfNeeded() {
        val currentProducts = storeDao.getAllProducts().map { it.size }.firstOrNull() ?: 0
        if (currentProducts == 0) {
            val defaultProducts = listOf(
                Product(
                    id = "PROD-001",
                    brand = "Anchor Roma",
                    name = "Roma Classic 1 Way Switch 10A",
                    category = "Switches",
                    description = "Premium polycarbonate modular switches with silver cadmium contact tips. Fire-retardant and highly durable, operating smoothly for over 100,000 clicks.",
                    price = 45.0,
                    discountPrice = 32.0,
                    stock = 500,
                    sku = "ANCH-ROM-SW-10A",
                    rating = 4.7f,
                    imageResNames = "ic_switch",
                    specifications = "Current Rating: 10A\nVoltage: 240V AC\nColor: Classic White\nWarranty: 10 Years Manufacturer Warranty\nMaterial: Polycarbonate"
                ),
                Product(
                    id = "PROD-002",
                    brand = "Philips",
                    name = "Stellar Bright 9W LED Bulb (Cool Day Light)",
                    category = "LED Bulbs",
                    description = "Eco-friendly, energy-saving LED bulb with up to 50% energy savings compared to standard lights. Instant brightness without flickering.",
                    price = 140.0,
                    discountPrice = 99.0,
                    stock = 250,
                    sku = "PHIL-ST-LED-9W",
                    rating = 4.5f,
                    imageResNames = "ic_bulb",
                    specifications = "Wattage: 9W\nLumen Output: 900 lm\nBase Type: B22\nLifespan: 15,000 Hours\nColor Temp: 6500K (Cool White)"
                ),
                Product(
                    id = "PROD-003",
                    brand = "Havells",
                    name = "Slim Premium 15W Square LED Panel Light",
                    category = "LED Panels",
                    description = "Ultra-slim design square panel light with anti-glare diffuser. Consumes less power, produces low heat, and offers elegant modern aesthetics for home ceilings.",
                    price = 450.0,
                    discountPrice = 349.0,
                    stock = 120,
                    sku = "HAV-PAN-SQ-15W",
                    rating = 4.6f,
                    imageResNames = "ic_panel",
                    specifications = "Wattage: 15W\nShape: Square\nDimension: 6x6 inches\nBeam Angle: 120 Degrees\nWarranty: 2 Years"
                ),
                Product(
                    id = "PROD-004",
                    brand = "Crompton",
                    name = "Sea Wind High Speed 48-inch Ceiling Fan",
                    category = "Fans",
                    description = "Double ball bearing ceiling fan with heavy duty copper motor. Dynamically balanced ribs for noise-free and highly efficient air delivery.",
                    price = 2200.0,
                    discountPrice = 1799.0,
                    stock = 45,
                    sku = "CROM-SW-FAN-48",
                    rating = 4.4f,
                    imageResNames = "ic_fan",
                    specifications = "Sweep Size: 1200 mm (48 inches)\nSpeed: 380 RPM\nAir Delivery: 210 CMM\nPower Consumption: 75W\nWarranty: 2 Years"
                ),
                Product(
                    id = "PROD-005",
                    brand = "Legrand Myrius",
                    name = "Single Pole MCB 16A C-Curve",
                    category = "MCB",
                    description = "High-performance miniature circuit breaker with short circuit and overload protection. Fits easily on standard DIN rails. Ideal for home household loads.",
                    price = 180.0,
                    discountPrice = 135.0,
                    stock = 150,
                    sku = "LEG-MCB-1P-16A",
                    rating = 4.8f,
                    imageResNames = "ic_mcb",
                    specifications = "No. of Poles: 1 Pole (SP)\nCurrent Rating: 16A\nTripping Curve: C Curve\nBreaking Capacity: 10 kA\nWarranty: 2 Years"
                ),
                Product(
                    id = "PROD-006",
                    brand = "Polycab",
                    name = "Single Core Flame Retardant 1.5 Sq mm Wire (90m)",
                    category = "Wires",
                    description = "High purity oxygen-free copper wire with Flame Retardant (FR) PVC compound insulation. Safe for standard house wiring, reduces leakage current.",
                    price = 1850.0,
                    discountPrice = 1499.0,
                    stock = 80,
                    sku = "POLY-FR-W-1.5",
                    rating = 4.7f,
                    imageResNames = "ic_wire",
                    specifications = "Length: 90 Meters\nConductor Size: 1.5 Sq mm\nConductor Material: Copper\nInsulation: Flame Retardant PVC\nVoltage Grade: Up to 1100V"
                ),
                Product(
                    id = "PROD-007",
                    brand = "Finolex",
                    name = "CAT 6 High Speed Ethernet Cable (20m Roll)",
                    category = "Cables",
                    description = "Coaxial and network communication cable with heavy insulation. Perfect for high-speed internet connections, data transmission, and smart TV networks.",
                    price = 1100.0,
                    discountPrice = 799.0,
                    stock = 60,
                    sku = "FIN-CAT6-CAB-20",
                    rating = 4.3f,
                    imageResNames = "ic_cable",
                    specifications = "Cable Type: LAN / CAT6\nLength: 20 Meters\nSpeed support: Up to 1 Gbps\nFrequency Support: 250 MHz\nConductor Material: Pure Copper"
                ),
                Product(
                    id = "PROD-008",
                    brand = "Anchor by Panasonic",
                    name = "4-Way Surge Protector Extension Board with Master Switch",
                    category = "Extension Boards",
                    description = "Equipped with international sockets, high-grade fuse protection, and 2-meter heavy copper cord. Essential for home computers, TVs, and sensitive electronics.",
                    price = 650.0,
                    discountPrice = 449.0,
                    stock = 110,
                    sku = "ANCH-PAN-EXT-4W",
                    rating = 4.5f,
                    imageResNames = "ic_extension",
                    specifications = "No. of Sockets: 4 Sockets\nCord Length: 2 Meters\nMax Load: 6A, 1500W\nProtection: Surge & Spike Protection\nLED Indicator: Yes"
                ),
                Product(
                    id = "PROD-009",
                    brand = "Goldmedal",
                    name = "G-Power 3 Pin Multi Socket 6A/16A",
                    category = "Sockets",
                    description = "Versatile universal socket made of high heat resistant material. High conductivity brass contacts for stable connection of microwave, fridge, or AC plug.",
                    price = 120.0,
                    discountPrice = 85.0,
                    stock = 200,
                    sku = "GOLD-SOC-3P-16A",
                    rating = 4.4f,
                    imageResNames = "ic_socket",
                    specifications = "Type: Multi-socket adapter\nCurrent Rating: 6A to 16A Dual\nVoltage: 240V AC\nMaterial: Flame-retardant Polycarbonate\nShutter Protection: Yes"
                ),
                Product(
                    id = "PROD-010",
                    brand = "Sudhakar",
                    name = "Heavy Duty PVC Conduit Pipe 25mm (3m Bundle of 5)",
                    category = "PVC Pipes",
                    description = "Rigid non-metallic conduit pipes with high impact strength. Fire-retardant and corrosion resistant, perfect for concealed wall electrical wiring installation.",
                    price = 450.0,
                    discountPrice = 325.0,
                    stock = 90,
                    sku = "SUDH-PVC-HD-25",
                    rating = 4.6f,
                    imageResNames = "ic_pipe",
                    specifications = "Diameter: 25 mm\nLength per Pipe: 3 Meters\nQuantity: Bundle of 5 Pipes\nWall Thickness: Heavy Duty (2.0 mm)\nColor: Grey"
                ),
                Product(
                    id = "PROD-011",
                    brand = "Taparia",
                    name = "Pro Neon Bulb Tester with insulated shank",
                    category = "Electrical Tools",
                    description = "Accurate multi-functional pocket electrical tester. Heat-treated steel blade with insulating sleeve to prevent accidental shocks. Pocket clip for easy carry.",
                    price = 95.0,
                    discountPrice = 69.0,
                    stock = 300,
                    sku = "TAP-NEON-TESTER",
                    rating = 4.8f,
                    imageResNames = "ic_tool",
                    specifications = "Testing Range: 100V - 500V AC\nBlade Width: 3.5 mm\nOverall Length: 130 mm\nStandard: IS 5579\nInsulated Handle: Yes"
                ),
                Product(
                    id = "PROD-012",
                    brand = "Schneider Electric",
                    name = "Triple Pole Molded Case Circuit Breaker (MCCB) 63A",
                    category = "Circuit Breakers",
                    description = "Highly reliable industrial grade triple pole circuit breaker designed for high current electrical power distribution, offering thermal and magnetic tripping protection.",
                    price = 4800.0,
                    discountPrice = 3999.0,
                    stock = 15,
                    sku = "SCHN-MCCB-3P-63",
                    rating = 4.9f,
                    imageResNames = "ic_breaker",
                    specifications = "No. of Poles: 3 Pole (TP)\nCurrent Rating: 63 Amps\nBreaking Capacity: 18 kA\nVoltage Rating: 415V AC\nWarranty: 1 Year"
                ),
                Product(
                    id = "PROD-013",
                    brand = "L&T Switchgear",
                    name = "Three Phase Direct-On-Line (DOL) Motor Starter 10HP",
                    category = "Industrial Products",
                    description = "Premium industrial DOL motor starter with thermal overload relay protection. Enclosed inside durable weather-proof metal sheet casing.",
                    price = 3600.0,
                    discountPrice = 2899.0,
                    stock = 12,
                    sku = "LT-DOL-STARTER-10",
                    rating = 4.7f,
                    imageResNames = "ic_industrial",
                    specifications = "Motor Capacity: Up to 10 HP\nRelay Range: 13A - 21A\nFrequency: 50 Hz\nPhase Type: 3 Phase\nProtection Class: IP54"
                ),
                Product(
                    id = "PROD-014",
                    brand = "Bajaj",
                    name = "Splendora 3-Litre Instant Water Heater (Geyser)",
                    category = "Home Appliances",
                    description = "Instant electric geyser with high-grade ABS rustproof body, copper heating element, and multi-functional safety valve. Best suited for high rise apartments.",
                    price = 4200.0,
                    discountPrice = 2999.0,
                    stock = 20,
                    sku = "BAJ-INST-GEYS-3L",
                    rating = 4.5f,
                    imageResNames = "ic_appliance",
                    specifications = "Capacity: 3 Litres\nWattage: 3000 Watts\nPressure support: 6.5 Bars\nOuter Body: High-impact Rustproof ABS\nWarranty: 2 Years"
                ),
                Product(
                    id = "PROD-015",
                    brand = "Luminous",
                    name = "165W Monocrystalline PV Solar Panel Grid Tie",
                    category = "Solar Products",
                    description = "Highly efficient monocrystalline silicon photovoltaic solar panel. Excellent performance in low-light environments with anodized rust-resistant aluminum frame.",
                    price = 8500.0,
                    discountPrice = 6499.0,
                    stock = 8,
                    sku = "LUM-MONO-SOL-165",
                    rating = 4.6f,
                    imageResNames = "ic_solar",
                    specifications = "Peak Power: 165 Watts\nPanel Type: Monocrystalline\nOperating Voltage: 19.5 V\nWeight: 11 kg\nPower Warranty: 25 Years"
                )
            )
            storeDao.insertProducts(defaultProducts)
        }

        val currentCoupons = storeDao.getAllCoupons().map { it.size }.firstOrNull() ?: 0
        if (currentCoupons == 0) {
            val defaultCoupons = listOf(
                Coupon("SWATHI10", 10, 500.0, "Get 10% OFF on orders above ₹500. Max discount ₹200."),
                Coupon("ELECTRICAL20", 20, 1500.0, "Save 20% on premium accessories. Max discount ₹500."),
                Coupon("SAIJAYANTH", 15, 100.0, "Exclusive Owner's Welcome coupon! 15% OFF on any product.")
            )
            for (c in defaultCoupons) {
                storeDao.insertCoupon(c)
            }
        }

        // Initialize default user profiles if none exist
        val currentUsers = storeDao.getAllUsers().map { it.size }.firstOrNull() ?: 0
        if (currentUsers == 0) {
            // Default user
            storeDao.insertUser(
                User(
                    id = "USER-101",
                    name = "Sai Jayanth",
                    email = "jayanth@swathi.com",
                    phone = "+91 62811 03556",
                    address = "Peddadevalpally, Telangana, India",
                    role = "USER",
                    isLoggedIn = true,
                    isOtpVerified = true
                )
            )
            // Default admin user
            storeDao.insertUser(
                User(
                    id = "ADMIN-99",
                    name = "Swathi Electricals Admin",
                    email = "admin@swathi.com",
                    phone = "+91 62811 03556",
                    address = "Peddadevalpally Store, Telangana, India",
                    role = "ADMIN",
                    isLoggedIn = false,
                    isOtpVerified = true
                )
            )
        }
    }

    // --- Cart operations ---
    val cartItems: Flow<List<CartItem>> = storeDao.getCartItems()

    suspend fun addToCart(productId: String, quantity: Int = 1) {
        val currentCart = storeDao.getCartItems().map { it }.firstOrNull() ?: emptyList()
        val existing = currentCart.find { it.productId == productId }
        if (existing != null) {
            storeDao.updateCartItemQuantity(existing.id, existing.quantity + quantity)
        } else {
            storeDao.insertCartItem(CartItem(productId = productId, quantity = quantity))
        }
    }

    suspend fun updateCartQuantity(cartItemId: Int, quantity: Int) {
        if (quantity <= 0) {
            storeDao.deleteCartItem(cartItemId)
        } else {
            storeDao.updateCartItemQuantity(cartItemId, quantity)
        }
    }

    suspend fun removeFromCart(cartItemId: Int) = storeDao.deleteCartItem(cartItemId)
    suspend fun removeProductFromCart(productId: String) = storeDao.deleteCartItemByProductId(productId)
    suspend fun clearCart() = storeDao.clearCart()

    // --- Wishlist operations ---
    val wishlistItems: Flow<List<WishlistItem>> = storeDao.getWishlistItems()

    suspend fun toggleWishlist(productId: String) {
        val currentWishlist = storeDao.getWishlistItems().map { it }.firstOrNull() ?: emptyList()
        val exists = currentWishlist.any { it.productId == productId }
        if (exists) {
            storeDao.removeFromWishlist(productId)
        } else {
            storeDao.addToWishlist(WishlistItem(productId = productId))
        }
    }

    fun isProductInWishlist(productId: String): Flow<Boolean> = storeDao.isProductInWishlist(productId)

    // --- Auth operations ---
    val loggedInUser: Flow<User?> = storeDao.getLoggedInUser()
    val allUsers: Flow<List<User>> = storeDao.getAllUsers()

    suspend fun loginUser(email: String): Boolean {
        val user = storeDao.getUserByEmail(email) ?: return false
        storeDao.logoutAllUsers()
        storeDao.insertUser(user.copy(isLoggedIn = true))
        return true
    }

    suspend fun registerUser(name: String, email: String, phone: String, address: String): Boolean {
        val existing = storeDao.getUserByEmail(email)
        if (existing != null) return false

        val newUser = User(
            id = "USER-" + System.currentTimeMillis().toString().takeLast(5),
            name = name,
            email = email,
            phone = phone,
            address = address,
            role = "USER",
            isLoggedIn = true,
            isOtpVerified = true
        )
        storeDao.logoutAllUsers()
        storeDao.insertUser(newUser)
        return true
    }

    suspend fun logoutUser() {
        storeDao.logoutAllUsers()
    }

    // --- Orders ---
    val allOrders: Flow<List<Order>> = storeDao.getAllOrders()

    fun getOrdersForUser(userId: String): Flow<List<Order>> = storeDao.getOrdersByUserId(userId)

    suspend fun placeOrder(
        userId: String,
        itemsSummaryJson: String,
        address: String,
        paymentMethod: String,
        subtotal: Double,
        discountAmount: Double,
        shipping: Double,
        gst: Double,
        total: Double
    ): Order {
        val orderId = "SE-ORD-" + (1000 + (storeDao.getAllOrders().map { it.size }.firstOrNull() ?: 0))
        val invoiceNo = "SE-INV-GST-" + (5000 + (storeDao.getAllOrders().map { it.size }.firstOrNull() ?: 0))

        val order = Order(
            id = orderId,
            userId = userId,
            orderDate = System.currentTimeMillis(),
            itemsJson = itemsSummaryJson,
            shippingAddress = address,
            paymentMethod = paymentMethod,
            shippingCharges = shipping,
            gstAmount = gst,
            grandTotal = total,
            status = "Confirmed", // auto-confirmed in local demo
            invoiceNumber = invoiceNo
        )
        storeDao.insertOrder(order)
        storeDao.clearCart() // clear cart after placing order
        return order
    }

    suspend fun updateOrderStatus(orderId: String, status: String) {
        storeDao.updateOrderStatus(orderId, status)
    }

    // --- Coupons ---
    val allCoupons: Flow<List<Coupon>> = storeDao.getAllCoupons()
    suspend fun addCoupon(coupon: Coupon) = storeDao.insertCoupon(coupon)
    suspend fun removeCoupon(code: String) = storeDao.deleteCoupon(code)

    // --- Reviews ---
    fun getReviewsForProduct(productId: String): Flow<List<Review>> = storeDao.getReviewsForProduct(productId)

    suspend fun submitReview(productId: String, userName: String, rating: Float, comment: String) {
        val review = Review(
            productId = productId,
            userName = userName,
            rating = rating,
            comment = comment,
            timestamp = System.currentTimeMillis()
        )
        storeDao.insertReview(review)
        
        // Let's recalculate the average rating of the product
        val product = storeDao.getProductById(productId)
        if (product != null) {
            val reviews = storeDao.getReviewsForProduct(productId).map { it }.firstOrNull() ?: emptyList()
            val allRatings = reviews.map { it.rating } + rating
            val averageRating = allRatings.average().toFloat()
            storeDao.insertProduct(product.copy(rating = averageRating))
        }
    }

    suspend fun replyToReview(reviewId: Int, replyText: String) {
        storeDao.updateReviewReply(reviewId, replyText)
    }
}
