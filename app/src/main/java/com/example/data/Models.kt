package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: String,
    val brand: String,
    val name: String,
    val category: String,
    val description: String,
    val price: Double,
    val discountPrice: Double,
    val stock: Int,
    val sku: String,
    val rating: Float,
    val imageResNames: String, // Comma separated list of local drawable names (e.g. "ic_fan,ic_fan_2")
    val specifications: String // Newline separated "Key: Value" pairs
) {
    val discountPercent: Int
        get() = if (price > 0) (((price - discountPrice) / price) * 100).toInt() else 0
}

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val quantity: Int
)

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey val productId: String
)

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val address: String,
    val role: String = "USER", // "USER" or "ADMIN"
    val isLoggedIn: Boolean = false,
    val isOtpVerified: Boolean = false
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey val id: String,
    val userId: String,
    val orderDate: Long,
    val itemsJson: String, // Serialized list of ItemSummary
    val shippingAddress: String,
    val paymentMethod: String, // "Razorpay (UPI/Card)", "UPI QR Scan", "Cash on Delivery"
    val shippingCharges: Double,
    val gstAmount: Double,
    val grandTotal: Double,
    val status: String, // "Pending", "Confirmed", "Shipped", "Delivered"
    val invoiceNumber: String
)

@Entity(tableName = "coupons")
data class Coupon(
    @PrimaryKey val code: String,
    val discountPercent: Int,
    val minAmount: Double,
    val description: String
)

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val userName: String,
    val rating: Float,
    val comment: String,
    val reply: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
