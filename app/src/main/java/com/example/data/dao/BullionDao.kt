package com.example.data.dao

import androidx.room.*
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BullionDao {

    // Live Rates
    @Query("SELECT * FROM live_rates")
    fun getAllLiveRates(): Flow<List<LiveRateEntity>>

    @Query("SELECT * FROM live_rates WHERE rateKey = :rateKey")
    suspend fun getRateByKey(rateKey: String): LiveRateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateRates(rates: List<LiveRateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateRate(rate: LiveRateEntity)

    // Market Summary
    @Query("SELECT * FROM market_summary WHERE id = 1")
    fun getMarketSummary(): Flow<MarketSummaryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateMarketSummary(summary: MarketSummaryEntity)

    // Orders
    @Query("SELECT * FROM trade_orders ORDER BY orderDate DESC")
    fun getAllOrders(): Flow<List<TradeOrderEntity>>

    @Query("SELECT * FROM trade_orders WHERE orderId = :orderId")
    suspend fun getOrderById(orderId: String): TradeOrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: TradeOrderEntity)

    @Query("UPDATE trade_orders SET status = :status, dealerNotes = :notes WHERE orderId = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String, notes: String)

    // Products
    @Query("SELECT * FROM products")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    // Rate Alerts
    @Query("SELECT * FROM rate_alerts ORDER BY id DESC")
    fun getAllRateAlerts(): Flow<List<RateAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRateAlert(alert: RateAlertEntity)

    @Query("UPDATE rate_alerts SET isActive = :isActive WHERE id = :id")
    suspend fun toggleRateAlert(id: Long, isActive: Boolean)

    @Query("DELETE FROM rate_alerts WHERE id = :id")
    suspend fun deleteRateAlert(id: Long)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY id DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotification(id: Long)

    // Market News
    @Query("SELECT * FROM market_news ORDER BY id DESC")
    fun getAllMarketNews(): Flow<List<MarketNewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(newsList: List<MarketNewsEntity>)

    // Saved Calculations
    @Query("SELECT * FROM saved_calculations ORDER BY id DESC")
    fun getAllSavedCalculations(): Flow<List<SavedCalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedCalculation(calc: SavedCalculationEntity)

    @Query("DELETE FROM saved_calculations WHERE id = :id")
    suspend fun deleteSavedCalculation(id: Long)

    // User Profile
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)
}
