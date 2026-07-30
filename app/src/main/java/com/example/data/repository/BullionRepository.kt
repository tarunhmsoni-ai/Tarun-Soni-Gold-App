package com.example.data.repository

import com.example.data.dao.BullionDao
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

class BullionRepository(private val dao: BullionDao) {

    val liveRates: Flow<List<LiveRateEntity>> = dao.getAllLiveRates()
    val marketSummary: Flow<MarketSummaryEntity?> = dao.getMarketSummary()
    val allOrders: Flow<List<TradeOrderEntity>> = dao.getAllOrders()
    val allProducts: Flow<List<ProductEntity>> = dao.getAllProducts()
    val rateAlerts: Flow<List<RateAlertEntity>> = dao.getAllRateAlerts()
    val notifications: Flow<List<NotificationEntity>> = dao.getAllNotifications()
    val marketNews: Flow<List<MarketNewsEntity>> = dao.getAllMarketNews()
    val savedCalculations: Flow<List<SavedCalculationEntity>> = dao.getAllSavedCalculations()
    val userProfile: Flow<UserProfileEntity?> = dao.getUserProfile()

    suspend fun updateRate(rate: LiveRateEntity) {
        dao.updateRate(rate)
    }

    suspend fun updateMarketSummary(summary: MarketSummaryEntity) {
        dao.insertOrUpdateMarketSummary(summary)
    }

    suspend fun placeOrder(order: TradeOrderEntity) {
        dao.insertOrder(order)
    }

    suspend fun updateOrderStatus(orderId: String, status: String, notes: String) {
        dao.updateOrderStatus(orderId, status, notes)
    }

    suspend fun addRateAlert(alert: RateAlertEntity) {
        dao.insertRateAlert(alert)
    }

    suspend fun toggleRateAlert(id: Long, isActive: Boolean) {
        dao.toggleRateAlert(id, isActive)
    }

    suspend fun deleteRateAlert(id: Long) {
        dao.deleteRateAlert(id)
    }

    suspend fun addNotification(notification: NotificationEntity) {
        dao.insertNotification(notification)
    }

    suspend fun markAllNotificationsAsRead() {
        dao.markAllNotificationsAsRead()
    }

    suspend fun deleteNotification(id: Long) {
        dao.deleteNotification(id)
    }

    suspend fun saveCalculation(calc: SavedCalculationEntity) {
        dao.insertSavedCalculation(calc)
    }

    suspend fun deleteSavedCalculation(id: Long) {
        dao.deleteSavedCalculation(id)
    }

    suspend fun updateProfile(profile: UserProfileEntity) {
        dao.insertOrUpdateProfile(profile)
    }
}
