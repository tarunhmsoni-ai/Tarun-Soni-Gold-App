package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.BullionDatabase
import com.example.data.entity.*
import com.example.data.repository.AuthRepository
import com.example.data.repository.BullionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class BullionViewModel(application: Application) : AndroidViewModel(application) {

    private val db = BullionDatabase.getDatabase(application)
    val repository = BullionRepository(db.bullionDao())
    val authRepository = AuthRepository()

    val authUser = authRepository.authState
    val liveRates = repository.liveRates
    val marketSummary = repository.marketSummary
    val allOrders = repository.allOrders
    val orders = repository.allOrders
    val allProducts = repository.allProducts
    val products = repository.allProducts
    val rateAlerts = repository.rateAlerts
    val notifications = repository.notifications
    val unreadNotifications = repository.notifications.map { list -> list.filter { !it.isRead } }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val marketNews = repository.marketNews
    val newsList = repository.marketNews
    val savedCalculations = repository.savedCalculations
    val userProfile = repository.userProfile
    val currentProfile = repository.userProfile.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val isMarketOpen = repository.marketSummary.map { it?.isMarketOpen ?: true }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // Auth Shortcuts
    fun loginWithDemo(): Boolean {
        authRepository.continueAsDemoUser()
        return true
    }
    fun loginWithCredentials(mobile: String, pass: String): Boolean = authRepository.loginWithPassword(mobile, pass)
    fun verifyOtp(mobile: String, otp: String): Boolean = authRepository.verifyOtp(mobile, otp)
    fun registerUser(name: String, mobile: String, email: String, city: String, biz: String, type: String): UserProfileEntity {
        authRepository.continueAsDemoUser()
        val newProfile = UserProfileEntity(
            mobile = mobile,
            fullName = name,
            email = email,
            city = city,
            businessName = biz,
            customerType = type
        )
        updateProfile(newProfile)
        return newProfile
    }
    fun logout() = authRepository.logout()

    // Aliases for trade submit
    fun submitBuyOrder(
        metal: String, purity: String, weight: Double, unit: String, quantity: Int, rate: Double,
        estimatedTotal: Double, deliveryMethod: String, paymentPref: String, customerName: String,
        customerMobile: String, customerEmail: String, address: String, city: String, onSuccess: (String) -> Unit
    ) {
        placeBuyOrder(metal, purity, weight, unit, quantity, rate, estimatedTotal, deliveryMethod, paymentPref, customerName, customerMobile, customerEmail, address, city, onSuccess)
    }

    fun submitSellOrder(
        metal: String, purity: String, weight: Double, unit: String, rate: Double, estimatedTotal: Double,
        expectedPrice: Double, inspectionDate: String, customerName: String, customerMobile: String, address: String, city: String, onSuccess: (String) -> Unit
    ) {
        placeSellOrder(metal, purity, weight, unit, rate, estimatedTotal, expectedPrice, inspectionDate, customerName, customerMobile, address, city, onSuccess)
    }

    fun cancelOrder(orderId: String) {
        adminUpdateOrderStatus(orderId, "Cancelled", "Cancelled by user request.")
    }

    fun adminUpdateRate(rateKey: String, buyRate: Double, sellRate: Double, isOpen: Boolean) {
        adminUpdateRate(rateKey, buyRate, sellRate)
        adminToggleMarketOpen(isOpen)
    }

    fun broadcastNotification(title: String, msg: String, cat: String) {
        adminBroadcastNotification(title, msg, cat)
    }

    fun deleteCalculation(id: Long) = deleteSavedCalculation(id)
    fun updateKyc(pan: String, aadhaar: String, gst: String, bizName: String) = submitKyc(pan, aadhaar, gst, bizName)

    // Admin Rate Edit State
    private val _adminSuccessMsg = MutableStateFlow<String?>(null)
    val adminSuccessMsg: StateFlow<String?> = _adminSuccessMsg

    fun clearAdminMsg() {
        _adminSuccessMsg.value = null
    }

    // Place Buy Request
    fun placeBuyOrder(
        metal: String,
        purity: String,
        weight: Double,
        unit: String,
        quantity: Int,
        rate: Double,
        estimatedTotal: Double,
        deliveryMethod: String,
        paymentPref: String,
        customerName: String,
        customerMobile: String,
        customerEmail: String,
        address: String,
        city: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            val randomNum = (100..999).random()
            val orderId = "BPR-BUY-2026-$randomNum"
            val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

            val newOrder = TradeOrderEntity(
                orderId = orderId,
                orderType = "BUY",
                metal = metal,
                purity = purity,
                weight = weight,
                unit = unit,
                quantity = quantity,
                appliedRate = rate,
                estimatedAmount = estimatedTotal,
                customerName = customerName.ifBlank { "Demo Customer" },
                customerMobile = customerMobile.ifBlank { "9876543210" },
                customerEmail = customerEmail.ifBlank { "demo@bullionpro.com" },
                address = address.ifBlank { "Surat Main Branch" },
                city = city.ifBlank { "Surat" },
                deliveryMethod = deliveryMethod,
                paymentPreference = paymentPref,
                status = "Pending",
                orderDate = nowStr,
                dealerNotes = "Buy request submitted. Awaiting dealer confirmation."
            )

            repository.placeOrder(newOrder)

            // Add notification
            val notif = NotificationEntity(
                title = "Buy Request Submitted",
                message = "Your buy order $orderId for $weight $unit $metal ($purity) has been submitted.",
                timestamp = "Just now",
                category = "Order Status",
                isRead = false
            )
            repository.addNotification(notif)

            onSuccess(orderId)
        }
    }

    // Place Sell Request
    fun placeSellOrder(
        metal: String,
        purity: String,
        weight: Double,
        unit: String,
        rate: Double,
        estimatedTotal: Double,
        expectedPrice: Double,
        inspectionDate: String,
        customerName: String,
        customerMobile: String,
        address: String,
        city: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            val randomNum = (100..999).random()
            val orderId = "BPR-SELL-2026-$randomNum"
            val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

            val newOrder = TradeOrderEntity(
                orderId = orderId,
                orderType = "SELL",
                metal = metal,
                purity = purity,
                weight = weight,
                unit = unit,
                quantity = 1,
                appliedRate = rate,
                estimatedAmount = estimatedTotal,
                customerName = customerName.ifBlank { "Demo Customer" },
                customerMobile = customerMobile.ifBlank { "9876543210" },
                customerEmail = "demo@bullionpro.com",
                address = address.ifBlank { "Store Inspection Scheduled" },
                city = city.ifBlank { "Surat" },
                deliveryMethod = "Store Visit Inspection",
                paymentPreference = "Bank Transfer",
                status = "Pending",
                orderDate = nowStr,
                expectedPrice = expectedPrice,
                inspectionDate = inspectionDate.ifBlank { "Tomorrow" },
                dealerNotes = "Sell request submitted. Pending weight and purity verification."
            )

            repository.placeOrder(newOrder)

            val notif = NotificationEntity(
                title = "Sell Request Submitted",
                message = "Your sell request $orderId for $weight $unit $metal ($purity) has been submitted.",
                timestamp = "Just now",
                category = "Order Status",
                isRead = false
            )
            repository.addNotification(notif)

            onSuccess(orderId)
        }
    }

    // Admin Update Live Rates
    fun adminUpdateRate(
        rateKey: String,
        buyRate: Double,
        sellRate: Double
    ) {
        viewModelScope.launch {
            val current = repository.liveRates.firstOrNull()?.find { it.rateKey == rateKey }
            if (current != null) {
                val diff = buyRate - current.buyRate
                val pct = if (current.buyRate > 0) (diff / current.buyRate) * 100 else 0.0
                val nowStr = SimpleDateFormat("hh:mm a 'Today'", Locale.getDefault()).format(Date())

                val updated = current.copy(
                    buyRate = buyRate,
                    sellRate = sellRate,
                    priceChange = diff,
                    percentChange = pct,
                    isUp = diff >= 0,
                    lastUpdated = nowStr
                )
                repository.updateRate(updated)
                _adminSuccessMsg.value = "${current.metal} ${current.purity} rates updated successfully!"
            }
        }
    }

    // Admin Update Market Status
    fun adminToggleMarketOpen(isOpen: Boolean) {
        viewModelScope.launch {
            val current = repository.marketSummary.firstOrNull()
            if (current != null) {
                val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
                repository.updateMarketSummary(current.copy(isMarketOpen = isOpen, lastUpdated = nowStr))
                _adminSuccessMsg.value = "Market status updated to ${if (isOpen) "Open" else "Closed"}"
            }
        }
    }

    // Admin Update Order Status
    fun adminUpdateOrderStatus(orderId: String, status: String, notes: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status, notes)
            _adminSuccessMsg.value = "Order $orderId status changed to $status"

            // Notify user
            val notif = NotificationEntity(
                title = "Order Status Updated",
                message = "Order $orderId status was updated to $status by dealer.",
                timestamp = "Just now",
                category = "Order Status",
                isRead = false
            )
            repository.addNotification(notif)
        }
    }

    // Admin Broadcast Custom Notification
    fun adminBroadcastNotification(title: String, msg: String, category: String) {
        viewModelScope.launch {
            val notif = NotificationEntity(
                title = title,
                message = msg,
                timestamp = "Just now",
                category = category,
                isRead = false
            )
            repository.addNotification(notif)
            _adminSuccessMsg.value = "Notification broadcasted to all customers!"
        }
    }

    // Save Calculator Estimate
    fun saveCalculation(
        metal: String,
        purity: String,
        type: String,
        weight: Double,
        unit: String,
        rate: Double,
        metalVal: Double,
        serviceCharge: Double,
        gst: Double,
        discount: Double,
        finalTotal: Double
    ) {
        viewModelScope.launch {
            val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            val entity = SavedCalculationEntity(
                metal = metal,
                purity = purity,
                transactionType = type,
                weight = weight,
                unit = unit,
                rate = rate,
                metalValue = metalVal,
                serviceCharge = serviceCharge,
                gstAmount = gst,
                discount = discount,
                finalAmount = finalTotal,
                timestamp = nowStr
            )
            repository.saveCalculation(entity)
        }
    }

    fun deleteSavedCalculation(id: Long) {
        viewModelScope.launch {
            repository.deleteSavedCalculation(id)
        }
    }

    // Rate Alert
    fun addRateAlert(metal: String, purity: String, rateType: String, condition: String, targetRate: Double) {
        viewModelScope.launch {
            val nowStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            val alert = RateAlertEntity(
                metal = metal,
                purity = purity,
                rateType = rateType,
                condition = condition,
                targetRate = targetRate,
                createdAt = nowStr
            )
            repository.addRateAlert(alert)
        }
    }

    fun toggleRateAlert(id: Long, isActive: Boolean) {
        viewModelScope.launch {
            repository.toggleRateAlert(id, isActive)
        }
    }

    fun deleteRateAlert(id: Long) {
        viewModelScope.launch {
            repository.deleteRateAlert(id)
        }
    }

    // Notifications
    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch {
            repository.deleteNotification(id)
        }
    }

    // Profile & KYC
    fun updateProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            repository.updateProfile(profile)
        }
    }

    fun submitKyc(pan: String, aadhaar: String, gst: String, bizName: String) {
        viewModelScope.launch {
            val current = repository.userProfile.firstOrNull() ?: UserProfileEntity(
                mobile = "9876543210", fullName = "Demo Customer", email = "demo@bullionpro.com", city = "Surat", businessName = bizName, customerType = "Wholesaler"
            )
            val updated = current.copy(
                panNumber = pan,
                aadhaarMasked = if (aadhaar.length >= 4) "XXXX-XXXX-${aadhaar.takeLast(4)}" else aadhaar,
                gstNumber = gst,
                businessName = bizName.ifBlank { current.businessName },
                kycStatus = "Under Review"
            )
            repository.updateProfile(updated)

            val notif = NotificationEntity(
                title = "KYC Submitted",
                message = "Your KYC verification documents have been submitted for review.",
                timestamp = "Just now",
                category = "System",
                isRead = false
            )
            repository.addNotification(notif)
        }
    }

    // Currency Formatter Utility
    fun formatCurrency(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }
}
