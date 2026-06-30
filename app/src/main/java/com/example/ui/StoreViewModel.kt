package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = StoreRepository(database.storeDao())

    // --- State Expositions ---
    val products = repository.allProducts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val cartItems = repository.cartItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val wishlist = repository.wishlistItems.map { list -> list.map { it.productId }.toSet() }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val currentUser = repository.loggedInUser.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allOrders = repository.allOrders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allUsers = repository.allUsers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val coupons = repository.allCoupons.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Screen / Navigation State ---
    private val _currentScreen = MutableStateFlow<String>("home")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    private val _selectedOrder = MutableStateFlow<Order?>(null)
    val selectedOrder: StateFlow<Order?> = _selectedOrder.asStateFlow()

    // --- Search & Filter States ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _selectedBrand = MutableStateFlow<String?>(null)
    val selectedBrand = _selectedBrand.asStateFlow()

    private val _priceFilterMax = MutableStateFlow<Float?>(null)
    val priceFilterMax = _priceFilterMax.asStateFlow()

    private val _ratingFilter = MutableStateFlow<Float?>(null)
    val ratingFilter = _ratingFilter.asStateFlow()

    private val _sortBy = MutableStateFlow("Popular") // "Newest", "Popular", "Price Low to High", "Price High to Low", "Highest Rated"
    val sortBy = _sortBy.asStateFlow()

    // --- Shopping Cart & checkout computations ---
    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon = _appliedCoupon.asStateFlow()

    // --- Product specific reviews state ---
    private val _currentProductReviews = MutableStateFlow<List<Review>>(emptyList())
    val currentProductReviews = _currentProductReviews.asStateFlow()

    // --- OTP & Auth States ---
    private val _authError = MutableStateFlow<String?>(null)
    val authError = _authError.asStateFlow()

    private val _otpState = MutableStateFlow<OtpState?>(null) // null if not in OTP verification
    val otpState = _otpState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.preloadDefaultDataIfNeeded()
        }
    }

    // --- Navigation Actions ---
    fun navigateTo(screen: String) {
        _currentScreen.value = screen
        _authError.value = null
    }

    fun viewProductDetails(product: Product) {
        _selectedProduct.value = product
        viewModelScope.launch {
            repository.getReviewsForProduct(product.id).collect {
                _currentProductReviews.value = it
            }
        }
        navigateTo("product_details")
    }

    fun viewOrderDetails(order: Order) {
        _selectedOrder.value = order
        navigateTo("order_details")
    }

    // --- Product Filters & Sorting ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun selectBrand(brand: String?) {
        _selectedBrand.value = brand
    }

    fun updatePriceFilterMax(max: Float?) {
        _priceFilterMax.value = max
    }

    fun updateRatingFilter(rating: Float?) {
        _ratingFilter.value = rating
    }

    fun updateSortBy(sort: String) {
        _sortBy.value = sort
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _selectedBrand.value = null
        _priceFilterMax.value = null
        _ratingFilter.value = null
        _sortBy.value = "Popular"
    }

    val filteredProducts: StateFlow<List<Product>> = combine(
        products, searchQuery, selectedCategory, selectedBrand, priceFilterMax, ratingFilter, sortBy
    ) { flowsArray ->
        val prodList = flowsArray[0] as List<Product>
        val query = flowsArray[1] as String
        val cat = flowsArray[2] as String?
        val brand = flowsArray[3] as String?
        val maxPrice = flowsArray[4] as Double?
        val rating = flowsArray[5] as Float?
        val sort = flowsArray[6] as String

        var list = prodList

        // Search text filter
        if (query.isNotEmpty()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.brand.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        }

        // Category filter
        if (cat != null) {
            list = list.filter { it.category.equals(cat, ignoreCase = true) }
        }

        // Brand filter
        if (brand != null) {
            list = list.filter { it.brand.equals(brand, ignoreCase = true) }
        }

        // Price filter
        if (maxPrice != null) {
            list = list.filter { it.discountPrice <= maxPrice }
        }

        // Rating filter
        if (rating != null) {
            list = list.filter { it.rating >= rating }
        }

        // Sorting
        when (sort) {
            "Newest" -> list.sortedByDescending { it.id } // mock newest using ID sequence
            "Popular" -> list.sortedByDescending { it.rating + (it.stock % 10) } // mock popularity
            "Price Low to High" -> list.sortedBy { it.discountPrice }
            "Price High to Low" -> list.sortedByDescending { it.discountPrice }
            "Highest Rated" -> list.sortedByDescending { it.rating }
            else -> list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Cart Actions ---
    fun addToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product.id, quantity)
        }
    }

    fun updateCartQuantity(cartItemId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, quantity)
        }
    }

    fun removeFromCart(cartItemId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    // --- Cart Financial Calculations ---
    val cartSummaryState: Flow<CartSummary> = combine(cartItems, products, appliedCoupon) { items, allProds, coupon ->
        var subtotal = 0.0
        items.forEach { cartItem ->
            val p = allProds.find { it.id == cartItem.productId }
            if (p != null) {
                subtotal += p.discountPrice * cartItem.quantity
            }
        }

        // 18% GST calculation included in total
        val gst = subtotal * 0.18

        // Shipping Charges (₹100, free for orders above ₹1000)
        val shipping = if (subtotal == 0.0) 0.0 else if (subtotal >= 1000.0) 0.0 else 100.0

        // Coupon discount
        var discount = 0.0
        coupon?.let {
            if (subtotal >= it.minAmount) {
                val calculated = subtotal * (it.discountPercent / 100.0)
                // Cap max coupon discounts depending on coupon
                val cap = if (it.code == "ELECTRICAL20") 500.0 else if (it.code == "SWATHI10") 200.0 else 1000.0
                discount = minOf(calculated, cap)
            }
        }

        val total = maxOf(0.0, subtotal + gst + shipping - discount)

        CartSummary(
            subtotal = subtotal,
            gstAmount = gst,
            shippingCharges = shipping,
            discountAmount = discount,
            grandTotal = total
        )
    }

    fun applyCoupon(code: String): Boolean {
        val available = coupons.value
        val coupon = available.find { it.code.equals(code, ignoreCase = true) }
        return if (coupon != null) {
            _appliedCoupon.value = coupon
            true
        } else {
            false
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    // --- Wishlist Actions ---
    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            repository.toggleWishlist(product.id)
        }
    }

    // --- Authentication Actions ---
    fun login(email: String, phone: String = "") {
        _authError.value = null
        viewModelScope.launch {
            val user = database.storeDao().getUserByEmail(email)
            if (user != null) {
                // If it is an admin, let them login or trigger SMS OTP simulation
                // For a smooth demo checkout, we trigger the OTP state!
                _otpState.value = OtpState(
                    email = email,
                    name = user.name,
                    phone = user.phone,
                    address = user.address,
                    role = user.role,
                    otpCode = "123456", // standard mock OTP
                    isRegister = false
                )
                navigateTo("otp_verify")
            } else {
                _authError.value = "User not found. Please sign up."
            }
        }
    }

    fun signup(name: String, email: String, phone: String, address: String) {
        _authError.value = null
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            _authError.value = "Please fill in all fields"
            return
        }
        viewModelScope.launch {
            val existing = database.storeDao().getUserByEmail(email)
            if (existing != null) {
                _authError.value = "Email is already registered"
            } else {
                _otpState.value = OtpState(
                    email = email,
                    name = name,
                    phone = phone,
                    address = address,
                    role = "USER",
                    otpCode = "123456",
                    isRegister = true
                )
                navigateTo("otp_verify")
            }
        }
    }

    fun verifyOtp(enteredOtp: String): Boolean {
        val currentOtp = _otpState.value ?: return false
        if (enteredOtp == currentOtp.otpCode) {
            viewModelScope.launch {
                if (currentOtp.isRegister) {
                    repository.registerUser(
                        currentOtp.name,
                        currentOtp.email,
                        currentOtp.phone,
                        currentOtp.address
                    )
                } else {
                    repository.loginUser(currentOtp.email)
                }
                _otpState.value = null
                _authError.value = null
                // Go to dashboard or home depending on role
                val user = database.storeDao().getUserByEmail(currentOtp.email)
                if (user?.role == "ADMIN") {
                    navigateTo("admin_dashboard")
                } else {
                    navigateTo("home")
                }
            }
            return true
        } else {
            _authError.value = "Invalid OTP code. Please use '123456'."
            return false
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logoutUser()
            _appliedCoupon.value = null
            navigateTo("home")
        }
    }

    fun triggerForgotPassword(email: String) {
        _authError.value = null
        viewModelScope.launch {
            val user = database.storeDao().getUserByEmail(email)
            if (user != null) {
                _authError.value = "Reset link & mock OTP sent to $email. Use OTP '123456'."
                _otpState.value = OtpState(
                    email = email,
                    name = user.name,
                    phone = user.phone,
                    address = user.address,
                    role = user.role,
                    otpCode = "123456",
                    isRegister = false
                )
                navigateTo("otp_verify")
            } else {
                _authError.value = "Email not found"
            }
        }
    }

    // --- Order Placement ---
    fun checkout(paymentMethod: String, address: String, summary: CartSummary) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val items = cartItems.value
            val allProds = products.value
            val itemsSummary = items.mapNotNull { item ->
                val p = allProds.find { it.id == item.productId }
                if (p != null) {
                    "${p.brand} ${p.name} (Qty: ${item.quantity})"
                } else null
            }.joinToString(", ")

            val order = repository.placeOrder(
                userId = user.id,
                itemsSummaryJson = itemsSummary,
                address = address,
                paymentMethod = paymentMethod,
                subtotal = summary.subtotal,
                discountAmount = summary.discountAmount,
                shipping = summary.shippingCharges,
                gst = summary.gstAmount,
                total = summary.grandTotal
            )
            _selectedOrder.value = order
            navigateTo("order_confirmation")
        }
    }

    // --- Product Reviews ---
    fun submitReview(productId: String, rating: Float, comment: String) {
        val user = currentUser.value
        val name = user?.name ?: "Anonymous Customer"
        viewModelScope.launch {
            repository.submitReview(productId, name, rating, comment)
            // Refresh reviews list
            repository.getReviewsForProduct(productId).collect {
                _currentProductReviews.value = it
            }
        }
    }

    // --- Admin Dashboard Management Actions ---
    fun adminAddProduct(product: Product) {
        viewModelScope.launch {
            repository.addOrUpdateProduct(product)
        }
    }

    fun adminDeleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
        }
    }

    fun adminUpdateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
            // Update selected order details if currently viewing it
            if (_selectedOrder.value?.id == orderId) {
                _selectedOrder.value = _selectedOrder.value?.copy(status = newStatus)
            }
        }
    }

    fun adminAddCoupon(coupon: Coupon) {
        viewModelScope.launch {
            repository.addCoupon(coupon)
        }
    }

    fun adminDeleteCoupon(code: String) {
        viewModelScope.launch {
            repository.removeCoupon(code)
        }
    }

    fun adminReplyToReview(reviewId: Int, replyText: String, productId: String) {
        viewModelScope.launch {
            repository.replyToReview(reviewId, replyText)
            // Refresh product reviews
            repository.getReviewsForProduct(productId).collect {
                _currentProductReviews.value = it
            }
        }
    }
}

// Helper models for VM state
data class CartSummary(
    val subtotal: Double = 0.0,
    val gstAmount: Double = 0.0,
    val shippingCharges: Double = 0.0,
    val discountAmount: Double = 0.0,
    val grandTotal: Double = 0.0
)

data class OtpState(
    val email: String,
    val name: String,
    val phone: String,
    val address: String,
    val role: String,
    val otpCode: String,
    val isRegister: Boolean
)
