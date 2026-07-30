package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.BullionDao
import com.example.data.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        LiveRateEntity::class,
        MarketSummaryEntity::class,
        TradeOrderEntity::class,
        ProductEntity::class,
        RateAlertEntity::class,
        NotificationEntity::class,
        MarketNewsEntity::class,
        SavedCalculationEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BullionDatabase : RoomDatabase() {

    abstract fun bullionDao(): BullionDao

    companion object {
        @Volatile
        private var INSTANCE: BullionDatabase? = null

        fun getDatabase(context: Context): BullionDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BullionDatabase::class.java,
                    "bullion_pro_database"
                )
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialDemoData(database.bullionDao())
                    }
                }
            }
        }

        suspend fun populateInitialDemoData(dao: BullionDao) {
            // Live Rates
            val initialRates = listOf(
                LiveRateEntity("GOLD_999", "Gold", "999", 102850.0, 103150.0, "per 10 grams", 450.0, 0.44, true, "11:30 AM Today"),
                LiveRateEntity("GOLD_995", "Gold", "995", 102250.0, 102600.0, "per 10 grams", 400.0, 0.39, true, "11:30 AM Today"),
                LiveRateEntity("GOLD_916", "Gold", "916", 94200.0, 94650.0, "per 10 grams", 350.0, 0.37, true, "11:30 AM Today"),
                LiveRateEntity("SILVER_999", "Silver", "999", 115500.0, 116500.0, "per kilogram", -800.0, -0.68, false, "11:30 AM Today")
            )
            dao.insertOrUpdateRates(initialRates)

            // Market Summary
            val summary = MarketSummaryEntity(
                id = 1,
                goldOpening = 102400.0,
                goldHigh = 103300.0,
                goldLow = 102100.0,
                silverOpening = 116300.0,
                silverHigh = 117000.0,
                silverLow = 115100.0,
                isMarketOpen = true,
                lastUpdated = "30 Jul 2026, 11:35 AM"
            )
            dao.insertOrUpdateMarketSummary(summary)

            // Pre-populated User
            val user = UserProfileEntity(
                mobile = "9876543210",
                fullName = "Rajesh Mehta",
                email = "rajesh.mehta@shreegems.com",
                city = "Surat",
                businessName = "Shree Gems & Jewellery",
                customerType = "Wholesaler",
                panNumber = "ABCDE1234F",
                aadhaarMasked = "XXXX-XXXX-8899",
                gstNumber = "24ABCDE1234F1Z5",
                address = "402 Diamond Tower, Ring Road, Surat, Gujarat",
                kycStatus = "Verified"
            )
            dao.insertOrUpdateProfile(user)

            // Sample Orders (Buy & Sell)
            val orders = listOf(
                TradeOrderEntity(
                    orderId = "BPR-BUY-2026-001",
                    orderType = "BUY",
                    metal = "Gold",
                    purity = "999",
                    weight = 50.0,
                    unit = "Grams",
                    quantity = 1,
                    appliedRate = 103150.0,
                    estimatedAmount = 515750.0,
                    customerName = "Rajesh Mehta",
                    customerMobile = "9876543210",
                    customerEmail = "rajesh.mehta@shreegems.com",
                    address = "402 Diamond Tower, Ring Road, Surat",
                    city = "Surat",
                    deliveryMethod = "Home Delivery",
                    paymentPreference = "RTGS/NEFT",
                    status = "Dealer Confirmed",
                    orderDate = "30 Jul 2026, 10:15 AM",
                    dealerNotes = "Order verified. Dispatching via secured bullion transport."
                ),
                TradeOrderEntity(
                    orderId = "BPR-BUY-2026-002",
                    orderType = "BUY",
                    metal = "Silver",
                    purity = "999",
                    weight = 2.0,
                    unit = "Kilogram",
                    quantity = 2,
                    appliedRate = 116500.0,
                    estimatedAmount = 233000.0,
                    customerName = "Rajesh Mehta",
                    customerMobile = "9876543210",
                    customerEmail = "rajesh.mehta@shreegems.com",
                    address = "Store Pickup at Surat Main Counter",
                    city = "Surat",
                    deliveryMethod = "Store Pickup",
                    paymentPreference = "Bank Transfer",
                    status = "Ready for Pickup",
                    orderDate = "29 Jul 2026, 04:30 PM",
                    dealerNotes = "Items packed and ready at main counter."
                ),
                TradeOrderEntity(
                    orderId = "BPR-SELL-2026-001",
                    orderType = "SELL",
                    metal = "Gold",
                    purity = "995",
                    weight = 100.0,
                    unit = "Grams",
                    quantity = 1,
                    appliedRate = 102250.0,
                    estimatedAmount = 1022500.0,
                    customerName = "Rajesh Mehta",
                    customerMobile = "9876543210",
                    customerEmail = "rajesh.mehta@shreegems.com",
                    address = "Store Visit Scheduled",
                    city = "Surat",
                    deliveryMethod = "Store Visit",
                    paymentPreference = "RTGS/NEFT",
                    status = "Pending",
                    orderDate = "30 Jul 2026, 09:00 AM",
                    expectedPrice = 1025000.0,
                    inspectionDate = "31 Jul 2026, 11:00 AM"
                ),
                TradeOrderEntity(
                    orderId = "BPR-BUY-2026-003",
                    orderType = "BUY",
                    metal = "Gold",
                    purity = "916",
                    weight = 20.0,
                    unit = "Grams",
                    quantity = 1,
                    appliedRate = 94650.0,
                    estimatedAmount = 189300.0,
                    customerName = "Prakash Patel",
                    customerMobile = "9825012345",
                    customerEmail = "prakash@pateljewellers.in",
                    address = "Varachha Road, Surat",
                    city = "Surat",
                    deliveryMethod = "Home Delivery",
                    paymentPreference = "UPI",
                    status = "Completed",
                    orderDate = "25 Jul 2026, 02:00 PM",
                    dealerNotes = "Payment received and delivered."
                ),
                TradeOrderEntity(
                    orderId = "BPR-SELL-2026-002",
                    orderType = "SELL",
                    metal = "Silver",
                    purity = "999",
                    weight = 5.0,
                    unit = "Kilogram",
                    quantity = 1,
                    appliedRate = 115500.0,
                    estimatedAmount = 577500.0,
                    customerName = "Suresh Shah",
                    customerMobile = "9712398765",
                    customerEmail = "suresh.shah@gmail.com",
                    address = "Athwa Lines, Surat",
                    city = "Surat",
                    deliveryMethod = "Pickup requested",
                    paymentPreference = "Bank Transfer",
                    status = "Dealer Confirmed",
                    orderDate = "28 Jul 2026, 11:20 AM"
                ),
                TradeOrderEntity(
                    orderId = "BPR-BUY-2026-004",
                    orderType = "BUY",
                    metal = "Silver",
                    purity = "999",
                    weight = 1.0,
                    unit = "Kilogram",
                    quantity = 5,
                    appliedRate = 116500.0,
                    estimatedAmount = 582500.0,
                    customerName = "Amit Shah",
                    customerMobile = "9909011223",
                    customerEmail = "amit@shahjewellers.com",
                    address = "Zampa Bazar, Surat",
                    city = "Surat",
                    deliveryMethod = "Home Delivery",
                    paymentPreference = "RTGS/NEFT",
                    status = "Payment Pending",
                    orderDate = "27 Jul 2026, 05:45 PM"
                ),
                TradeOrderEntity(
                    orderId = "BPR-BUY-2026-005",
                    orderType = "BUY",
                    metal = "Gold",
                    purity = "999",
                    weight = 100.0,
                    unit = "Grams",
                    quantity = 1,
                    appliedRate = 103150.0,
                    estimatedAmount = 1031500.0,
                    customerName = "Rajesh Mehta",
                    customerMobile = "9876543210",
                    customerEmail = "rajesh.mehta@shreegems.com",
                    address = "Surat Branch",
                    city = "Surat",
                    deliveryMethod = "Store Pickup",
                    paymentPreference = "Cash",
                    status = "Completed",
                    orderDate = "20 Jul 2026, 01:10 PM"
                ),
                TradeOrderEntity(
                    orderId = "BPR-SELL-2026-003",
                    orderType = "SELL",
                    metal = "Gold",
                    purity = "999",
                    weight = 10.0,
                    unit = "Grams",
                    quantity = 2,
                    appliedRate = 102850.0,
                    estimatedAmount = 205700.0,
                    customerName = "Ketan Desai",
                    customerMobile = "9898033445",
                    customerEmail = "ketan.desai@yahoo.com",
                    address = "Ghopipura, Surat",
                    city = "Surat",
                    deliveryMethod = "Store Visit",
                    paymentPreference = "UPI",
                    status = "Completed",
                    orderDate = "18 Jul 2026, 10:00 AM"
                )
            )
            orders.forEach { dao.insertOrder(it) }

            // Products (12 sample products)
            val products = listOf(
                ProductEntity(name = "Gold Bar 10g – 999 Fine Gold", category = "Gold Bars", metal = "Gold", purity = "999", weight = 10.0, weightUnit = "g", estimatedPrice = 103150.0, availability = "In Stock", description = "LBMA / NABL accredited fine gold bar with tamper-proof blister packing and serial number.", iconType = "GOLD_BAR"),
                ProductEntity(name = "Gold Bar 50g – 999 Fine Gold", category = "Gold Bars", metal = "Gold", purity = "999", weight = 50.0, weightUnit = "g", estimatedPrice = 515750.0, availability = "In Stock", description = "999 fine gold minted bar with Swiss quality finish, serial stamp, and certificate.", iconType = "GOLD_BAR"),
                ProductEntity(name = "Gold Bar 100g – 999 Fine Gold", category = "Gold Bars", metal = "Gold", purity = "999", weight = 100.0, weightUnit = "g", estimatedPrice = 1031500.0, availability = "In Stock", description = "Cast bullion bar suitable for institutional investors and jewelers.", iconType = "GOLD_BAR"),
                ProductEntity(name = "Gold Coin 5g – Lakshmi Design 999", category = "Gold Coins", metal = "Gold", purity = "999", weight = 5.0, weightUnit = "g", estimatedPrice = 51575.0, availability = "In Stock", description = "24K Lakshmi embossed commemorative gold coin in clear acrylic capsule.", iconType = "GOLD_COIN"),
                ProductEntity(name = "Gold Coin 10g – Royal Crown 999", category = "Gold Coins", metal = "Gold", purity = "999", weight = 10.0, weightUnit = "g", estimatedPrice = 103150.0, availability = "In Stock", description = "Ideal for gifting, festivals, and savings. Guaranteed purity and weight certificate.", iconType = "GOLD_COIN"),
                ProductEntity(name = "Silver Bar 100g – 999 Fine Silver", category = "Silver Bars", metal = "Silver", purity = "999", weight = 100.0, weightUnit = "g", estimatedPrice = 11650.0, availability = "In Stock", description = "999 fine silver bar with anti-tarnish coating and hologram seal.", iconType = "SILVER_BAR"),
                ProductEntity(name = "Silver Bar 500g – 999 Fine Silver", category = "Silver Bars", metal = "Silver", purity = "999", weight = 500.0, weightUnit = "g", estimatedPrice = 58250.0, availability = "In Stock", description = "High luster silver bar crafted for retail and wholesale investors.", iconType = "SILVER_BAR"),
                ProductEntity(name = "Silver Bar 1kg – 999 Fine Silver", category = "Silver Bars", metal = "Silver", purity = "999", weight = 1.0, weightUnit = "kg", estimatedPrice = 116500.0, availability = "In Stock", description = "1 Kilogram silver ingot with hallmarked purity stamp.", iconType = "SILVER_BAR"),
                ProductEntity(name = "Silver Coin 50g – Ganesha 999", category = "Silver Coins", metal = "Silver", purity = "999", weight = 50.0, weightUnit = "g", estimatedPrice = 5825.0, availability = "In Stock", description = "Custom minted Lord Ganesha 999 fine silver coin in velvet presentation box.", iconType = "SILVER_COIN"),
                ProductEntity(name = "Gold Bar 1kg – 995 Wholesale", category = "Gold Bars", metal = "Gold", purity = "995", weight = 1.0, weightUnit = "kg", estimatedPrice = 10260000.0, availability = "Made to Order", description = "Wholesale gold brick for jewelers and industrial fabricators.", iconType = "GOLD_BAR"),
                ProductEntity(name = "Silver Coin 100g – Tree of Wealth", category = "Silver Coins", metal = "Silver", purity = "999", weight = 100.0, weightUnit = "g", estimatedPrice = 11650.0, availability = "In Stock", description = "Intricately detailed silver coin for corporate gifting and festivals.", iconType = "SILVER_COIN"),
                ProductEntity(name = "Gold Coin 20g – 916 Standard", category = "Gold Coins", metal = "Gold", purity = "916", weight = 20.0, weightUnit = "g", estimatedPrice = 189300.0, availability = "In Stock", description = "22K hallmark gold coin preferred for traditional jewelry making.", iconType = "GOLD_COIN")
            )
            dao.insertProducts(products)

            // Rate Alerts
            dao.insertRateAlert(RateAlertEntity(metal = "Gold", purity = "999", rateType = "BUY", condition = "BELOW", targetRate = 102000.0, createdAt = "28 Jul 2026"))
            dao.insertRateAlert(RateAlertEntity(metal = "Silver", purity = "999", rateType = "SELL", condition = "ABOVE", targetRate = 118000.0, createdAt = "29 Jul 2026"))

            // Notifications (15 sample items)
            val notifications = listOf(
                NotificationEntity(title = "Gold Rate Updated", message = "Gold 999 buy rate increased by ₹450 per 10 grams to ₹1,02,850.", timestamp = "10 mins ago", category = "Rate Update", isRead = false),
                NotificationEntity(title = "Buy Request Confirmed", message = "Your buy order BPR-BUY-2026-001 has been confirmed by Shree Bullion Traders.", timestamp = "1 hour ago", category = "Order Status", isRead = false),
                NotificationEntity(title = "Special Wholesale Offer", message = "Special bullion rates available today for registered wholesale customers.", timestamp = "3 hours ago", category = "Promotional", isRead = true),
                NotificationEntity(title = "Silver Rate Updated", message = "Silver 999 rates updated to ₹1,15,500 Buy / ₹1,16,500 Sell per kg.", timestamp = "5 hours ago", category = "Rate Update", isRead = true),
                NotificationEntity(title = "Order Ready for Pickup", message = "Order BPR-BUY-2026-002 is ready at the Surat counter.", timestamp = "1 day ago", category = "Order Status", isRead = true),
                NotificationEntity(title = "KYC Verified", message = "Your business KYC document verification was completed successfully.", timestamp = "2 days ago", category = "System", isRead = true),
                NotificationEntity(title = "Market Insight Alert", message = "US Fed rate decisions expected tonight; bullion volatility expected.", timestamp = "2 days ago", category = "Rate Update", isRead = true),
                NotificationEntity(title = "Payment Confirmation", message = "Payment received for order BPR-BUY-2026-005.", timestamp = "3 days ago", category = "Order Status", isRead = true),
                NotificationEntity(title = "New Product Arrival", message = "100g Silver Coins 'Tree of Wealth' are now back in stock.", timestamp = "4 days ago", category = "Promotional", isRead = true),
                NotificationEntity(title = "Rate Alert Triggered", message = "Gold 999 rate passed your target threshold of ₹1,02,500.", timestamp = "5 days ago", category = "Rate Update", isRead = true),
                NotificationEntity(title = "Festival Offer Live", message = "Zero making charge on 100g Silver Coins for festival bookings.", timestamp = "6 days ago", category = "Promotional", isRead = true),
                NotificationEntity(title = "Sell Request Received", message = "Your sell request BPR-SELL-2026-001 has been received for review.", timestamp = "7 days ago", category = "Order Status", isRead = true),
                NotificationEntity(title = "App Updated", message = "BullionPro updated with new live rate calculation tools.", timestamp = "8 days ago", category = "System", isRead = true),
                NotificationEntity(title = "Gold Imports Duty Update", message = "Customs duty updates announced in budget session.", timestamp = "10 days ago", category = "System", isRead = true),
                NotificationEntity(title = "Welcome to BullionPro", message = "Thank you for registering with Shree Bullion Traders.", timestamp = "12 days ago", category = "System", isRead = true)
            )
            notifications.forEach { dao.insertNotification(it) }

            // Market News (8 articles)
            val newsList = listOf(
                MarketNewsEntity(title = "Gold Touches Highs Amid Global Central Bank Purchases", shortDescription = "Gold prices gained momentum as global central banks continued aggressive reserve accumulation.", fullContent = "Gold prices held firm around key resistance levels as central bank buying and safe-haven demand provided strong support. Analysts expect rangebound trading with a bullish bias ahead of upcoming inflation data.", date = "30 Jul 2026", category = "Gold Trend"),
                MarketNewsEntity(title = "Silver Industrial Demand Surges in Solar Sector", shortDescription = "Increased photovoltaic manufacturing drives heavy demand for 999 fine industrial silver.", fullContent = "Industrial silver demand saw a 12% quarter-on-quarter increase, led by green energy and solar panel manufacturing in Asia. Physical silver premiums remain strong in wholesale markets.", date = "29 Jul 2026", category = "Silver Trend"),
                MarketNewsEntity(title = "Rupee vs Dollar: Currency Impact on Indian Bullion Rates", shortDescription = "Rupee movement against USD continues to shape local landed gold rates.", fullContent = "The Indian Rupee traded near 83.40 against the US Dollar, keeping domestic bullion landed costs elevated despite minor international spot gold corrections.", date = "28 Jul 2026", category = "Currency"),
                MarketNewsEntity(title = "Festival Season Booking Starts Early Across Gujarat Jewelers", shortDescription = "Retailers report strong pre-booking for gold bars and 22K jewelry ahead of festive season.", fullContent = "Surat and Ahmedabad bullion hubs report robust pre-orders. Jewelers are locking in bullion rates using advance contracts to hedge against potential price spikes.", date = "27 Jul 2026", category = "Gold Trend"),
                MarketNewsEntity(title = "Import Duty Revision Analysis for Precious Metals", shortDescription = "Understanding the impact of recent customs duty adjustments on physical gold import parity.", fullContent = "The overall landed cost structure for gold and silver imports has stabilized following duty clarifications, aligning domestic MCX rates closer to spot parity.", date = "25 Jul 2026", category = "Duty Update"),
                MarketNewsEntity(title = "International Spot Gold Technical Resistance at $2,450/oz", shortDescription = "Global spot gold tests key resistance levels as traders watch interest rate forecasts.", fullContent = "Comex gold futures fluctuated in tight ranges, with strong ETF inflows recorded in Asian trading hours.", date = "24 Jul 2026", category = "International"),
                MarketNewsEntity(title = "Wholesale Silver Bullion Ingot Supply Remains Tight", shortDescription = "High physical demand for 1kg and 30kg silver ingots leads to minor delivery delays.", fullContent = "Wholesale traders note tight immediate delivery supply for hallmarked 1kg silver bars in regional centers.", date = "22 Jul 2026", category = "Silver Trend"),
                MarketNewsEntity(title = "NABL Hallmarking Guidelines Strengthen Dealer Transparency", shortDescription = "Mandatory hallmarking protocols boost consumer trust in physical bullion coins and bars.", fullContent = "New digital hallmark verification codes allow buyers to scan and confirm purity and refinery source instantly.", date = "20 Jul 2026", category = "System")
            )
            dao.insertNews(newsList)
        }
    }
}
