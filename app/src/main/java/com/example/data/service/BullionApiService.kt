package com.example.data.service

import com.example.data.entity.*

/**
 * Placeholder API Client interface structure.
 * Ready for ASP.NET Core Web API / REST integration.
 */
interface BullionApiClient {

    // Auth endpoints
    suspend fun login(mobile: String, pass: String): Result<UserProfileEntity>
    suspend fun sendOtp(mobile: String): Result<Boolean>
    suspend fun verifyOtp(mobile: String, otp: String): Result<Boolean>
    suspend fun register(profile: UserProfileEntity): Result<Boolean>

    // Rate endpoints
    suspend fun fetchLiveRates(): Result<List<LiveRateEntity>>
    suspend fun fetchMarketSummary(): Result<MarketSummaryEntity>

    // Product endpoints
    suspend fun fetchProducts(): Result<List<ProductEntity>>

    // Order endpoints
    suspend fun placeBuyRequest(order: TradeOrderEntity): Result<String>
    suspend fun placeSellRequest(order: TradeOrderEntity): Result<String>
    suspend fun fetchCustomerOrders(mobile: String): Result<List<TradeOrderEntity>>

    // Notification & Alerts
    suspend fun fetchNotifications(mobile: String): Result<List<NotificationEntity>>
    suspend fun createRateAlert(alert: RateAlertEntity): Result<Boolean>
}

class MockBullionApiClient : BullionApiClient {
    override suspend fun login(mobile: String, pass: String): Result<UserProfileEntity> {
        return Result.success(
            UserProfileEntity(
                mobile = mobile,
                fullName = "Demo User",
                email = "demo@bullionpro.com",
                city = "Surat",
                businessName = "Shree Gems",
                customerType = "Wholesaler"
            )
        )
    }

    override suspend fun sendOtp(mobile: String): Result<Boolean> = Result.success(true)
    override suspend fun verifyOtp(mobile: String, otp: String): Result<Boolean> = Result.success(otp == "123456")
    override suspend fun register(profile: UserProfileEntity): Result<Boolean> = Result.success(true)

    override suspend fun fetchLiveRates(): Result<List<LiveRateEntity>> = Result.success(emptyList())
    override suspend fun fetchMarketSummary(): Result<MarketSummaryEntity> {
        return Result.success(
            MarketSummaryEntity(
                goldOpening = 102400.0, goldHigh = 103300.0, goldLow = 102100.0,
                silverOpening = 116300.0, silverHigh = 117000.0, silverLow = 115100.0,
                isMarketOpen = true, lastUpdated = "Live"
            )
        )
    }

    override suspend fun fetchProducts(): Result<List<ProductEntity>> = Result.success(emptyList())
    override suspend fun placeBuyRequest(order: TradeOrderEntity): Result<String> = Result.success(order.orderId)
    override suspend fun placeSellRequest(order: TradeOrderEntity): Result<String> = Result.success(order.orderId)
    override suspend fun fetchCustomerOrders(mobile: String): Result<List<TradeOrderEntity>> = Result.success(emptyList())
    override suspend fun fetchNotifications(mobile: String): Result<List<NotificationEntity>> = Result.success(emptyList())
    override suspend fun createRateAlert(alert: RateAlertEntity): Result<Boolean> = Result.success(true)
}
