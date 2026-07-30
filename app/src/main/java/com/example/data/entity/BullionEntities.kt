package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "live_rates")
data class LiveRateEntity(
    @PrimaryKey val rateKey: String, // e.g. GOLD_999, GOLD_995, GOLD_916, SILVER_999
    val metal: String, // "Gold" or "Silver"
    val purity: String, // "999", "995", "916"
    val buyRate: Double,
    val sellRate: Double,
    val unit: String, // "per 10 grams", "per kg"
    val priceChange: Double,
    val percentChange: Double,
    val isUp: Boolean,
    val lastUpdated: String
)

@Entity(tableName = "market_summary")
data class MarketSummaryEntity(
    @PrimaryKey val id: Int = 1,
    val goldOpening: Double,
    val goldHigh: Double,
    val goldLow: Double,
    val silverOpening: Double,
    val silverHigh: Double,
    val silverLow: Double,
    val isMarketOpen: Boolean,
    val lastUpdated: String
)

@Entity(tableName = "trade_orders")
data class TradeOrderEntity(
    @PrimaryKey val orderId: String, // e.g. BPR-BUY-2026-001
    val orderType: String, // "BUY" or "SELL"
    val metal: String,
    val purity: String,
    val weight: Double,
    val unit: String,
    val quantity: Int,
    val appliedRate: Double,
    val estimatedAmount: Double,
    val customerName: String,
    val customerMobile: String,
    val customerEmail: String,
    val address: String,
    val city: String,
    val deliveryMethod: String, // "Store Pickup", "Home Delivery"
    val paymentPreference: String, // "Cash", "Bank Transfer", "UPI", "RTGS/NEFT", "Pay after confirmation"
    val status: String, // "Pending", "Dealer Confirmed", "Payment Pending", "Ready for Pickup", "Out for Delivery", "Completed", "Cancelled"
    val orderDate: String,
    val dealerNotes: String = "",
    val expectedPrice: Double = 0.0,
    val inspectionDate: String = ""
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // "Gold Bars", "Gold Coins", "Silver Bars", "Silver Coins"
    val metal: String, // "Gold" or "Silver"
    val purity: String, // "999", "995", "916"
    val weight: Double,
    val weightUnit: String, // "g", "kg"
    val estimatedPrice: Double,
    val availability: String, // "In Stock", "Made to Order"
    val minQuantity: Int = 1,
    val description: String,
    val iconType: String // "GOLD_BAR", "GOLD_COIN", "SILVER_BAR", "SILVER_COIN"
)

@Entity(tableName = "rate_alerts")
data class RateAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val metal: String,
    val purity: String,
    val rateType: String, // "BUY" or "SELL"
    val condition: String, // "ABOVE" or "BELOW"
    val targetRate: Double,
    val notifyApp: Boolean = true,
    val notifySms: Boolean = false,
    val notifyWhatsapp: Boolean = true,
    val notifyEmail: Boolean = false,
    val isActive: Boolean = true,
    val createdAt: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val timestamp: String,
    val category: String, // "Rate Update", "Order Status", "Promotional", "System"
    val isRead: Boolean = false
)

@Entity(tableName = "market_news")
data class MarketNewsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val shortDescription: String,
    val fullContent: String,
    val date: String,
    val category: String // "Gold Trend", "Silver Trend", "International", "Currency", "Duty Update"
)

@Entity(tableName = "saved_calculations")
data class SavedCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val metal: String,
    val purity: String,
    val transactionType: String, // "Buy" or "Sell"
    val weight: Double,
    val unit: String,
    val rate: Double,
    val metalValue: Double,
    val serviceCharge: Double,
    val gstAmount: Double,
    val discount: Double,
    val finalAmount: Double,
    val timestamp: String
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val mobile: String,
    val fullName: String,
    val email: String,
    val city: String,
    val businessName: String,
    val customerType: String, // "Retail Customer", "Jewellery Shop", "Bullion Trader", "Investor", "Wholesaler"
    val panNumber: String = "",
    val aadhaarMasked: String = "",
    val gstNumber: String = "",
    val address: String = "",
    val kycStatus: String = "Under Review" // "Not Submitted", "Under Review", "Verified", "Rejected"
)
