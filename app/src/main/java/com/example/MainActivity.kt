package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.data.entity.UserProfileEntity
import com.example.ui.components.TopAppBar
import com.example.ui.screens.admin.AdminPanelScreen
import com.example.ui.screens.alerts.RateAlertsScreen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.OtpVerifyScreen
import com.example.ui.screens.auth.RegisterScreen
import com.example.ui.screens.calculator.BullionCalculatorScreen
import com.example.ui.screens.contact.DealerContactScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.news.MarketNewsScreen
import com.example.ui.screens.notifications.NotificationsScreen
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.screens.orders.OrderDetailsScreen
import com.example.ui.screens.orders.OrdersScreen
import com.example.ui.screens.products.ProductsScreen
import com.example.ui.screens.profile.DemoKycScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.profile.SavedCalculationsScreen
import com.example.ui.screens.rates.LiveRatesScreen
import com.example.ui.screens.splash.SplashScreen
import com.example.ui.screens.trade.BuyRequestScreen
import com.example.ui.screens.trade.SellRequestScreen
import com.example.ui.theme.*
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Splash : Screen("splash", "Splash")
    object Onboarding : Screen("onboarding", "Onboarding")
    object Login : Screen("login", "Login")
    object Otp : Screen("otp/{mobile}", "OTP Verification") {
        fun createRoute(mobile: String) = "otp/$mobile"
    }
    object Register : Screen("register", "Register")

    // Main Bottom Navigation Screens
    object Home : Screen("home", "Home", Icons.Default.Home)
    object LiveRates : Screen("live_rates", "Live Rates", Icons.Default.ShowChart)
    object Calculator : Screen("calculator", "Calculator", Icons.Default.Calculate)
    object Products : Screen("products", "Products", Icons.Default.ShoppingBag)
    object Orders : Screen("orders", "My Orders", Icons.Default.ReceiptLong)

    // Secondary Screens
    object BuyRequest : Screen("buy_request", "Buy Request")
    object SellRequest : Screen("sell_request", "Sell Request")
    object OrderDetails : Screen("order_details/{orderId}", "Order Details") {
        fun createRoute(orderId: String) = "order_details/$orderId"
    }
    object RateAlerts : Screen("rate_alerts", "Rate Alerts")
    object Notifications : Screen("notifications", "Notifications")
    object MarketNews : Screen("market_news", "Market News")
    object DealerContact : Screen("dealer_contact", "Dealer Contact")
    object Profile : Screen("profile", "Profile")
    object DemoKyc : Screen("demo_kyc", "KYC Verification")
    object SavedCalculations : Screen("saved_calcs", "Saved Calculations")
    object AdminPanel : Screen("admin_panel", "Admin Panel")
}

class MainActivity : ComponentActivity() {

    private val viewModel: com.example.ui.viewmodel.BullionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BullionProTheme {
                BullionProApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BullionProApp(viewModel: com.example.ui.viewmodel.BullionViewModel) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val liveRates by viewModel.liveRates.collectAsState(initial = emptyList())
    val marketSummary by viewModel.marketSummary.collectAsState(initial = null)
    val products by viewModel.products.collectAsState(initial = emptyList())
    val orders by viewModel.orders.collectAsState(initial = emptyList())
    val unreadNotifications by viewModel.unreadNotifications.collectAsState(initial = emptyList())
    val newsList by viewModel.newsList.collectAsState(initial = emptyList())
    val savedCalculations by viewModel.savedCalculations.collectAsState(initial = emptyList())
    val rateAlerts by viewModel.rateAlerts.collectAsState(initial = emptyList())
    val currentProfile by viewModel.currentProfile.collectAsState(initial = null)
    val isMarketOpen by viewModel.isMarketOpen.collectAsState(initial = true)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarScreens = listOf(
        Screen.Home,
        Screen.LiveRates,
        Screen.Calculator,
        Screen.Products,
        Screen.Orders
    )

    val showBars = currentRoute in bottomBarScreens.map { it.route } ||
            currentRoute == Screen.Notifications.route ||
            currentRoute == Screen.MarketNews.route ||
            currentRoute == Screen.DealerContact.route ||
            currentRoute == Screen.Profile.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showBars,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = DarkSurface,
                drawerContentColor = TextWhite,
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        // Drawer Header Banner
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("B", color = TextDark, fontWeight = FontWeight.Black, fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("BullionPro", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Shree Bullion Traders", color = GoldPrimary, fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        HorizontalDivider(color = BorderSilver)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Navigation Drawer Items
                        DrawerItemRow("Home Dashboard", Icons.Default.Home, currentRoute == Screen.Home.route) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.Home.route)
                        }

                        DrawerItemRow("Live Bullion Rates", Icons.Default.ShowChart, currentRoute == Screen.LiveRates.route) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.LiveRates.route)
                        }

                        DrawerItemRow("Bullion Calculator", Icons.Default.Calculate, currentRoute == Screen.Calculator.route) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.Calculator.route)
                        }

                        DrawerItemRow("Product Catalogue", Icons.Default.ShoppingBag, currentRoute == Screen.Products.route) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.Products.route)
                        }

                        DrawerItemRow("My Trade Orders", Icons.Default.ReceiptLong, currentRoute == Screen.Orders.route) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.Orders.route)
                        }

                        DrawerItemRow("Rate Alerts", Icons.Default.NotificationsActive, currentRoute == Screen.RateAlerts.route) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.RateAlerts.route)
                        }

                        DrawerItemRow("Market News & Analysis", Icons.Default.Newspaper, currentRoute == Screen.MarketNews.route) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.MarketNews.route)
                        }

                        DrawerItemRow("Contact Dealer", Icons.Default.SupportAgent, currentRoute == Screen.DealerContact.route) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.DealerContact.route)
                        }

                        DrawerItemRow("Account Profile", Icons.Default.Person, currentRoute == Screen.Profile.route) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.Profile.route)
                        }

                        DrawerItemRow("Dealer Admin Panel", Icons.Default.AdminPanelSettings, currentRoute == Screen.AdminPanel.route) {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.AdminPanel.route)
                        }
                    }

                    // Drawer Footer
                    Text(
                        text = "Demo Version 1.0.0 • APK Ready",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (showBars) {
                    TopAppBar(
                        userName = currentProfile?.fullName ?: "Rajesh Mehta",
                        marketOpen = isMarketOpen,
                        unreadNotifCount = unreadNotifications.size,
                        onNotifClick = { navController.navigate(Screen.Notifications.route) },
                        onProfileClick = { navController.navigate(Screen.Profile.route) },
                        onAdminTriggerClick = { navController.navigate(Screen.AdminPanel.route) },
                        onMenuClick = { scope.launch { drawerState.open() } }
                    )
                }
            },
            bottomBar = {
                if (showBars) {
                    NavigationBar(
                        containerColor = DarkSurface,
                        contentColor = GoldPrimary,
                        tonalElevation = 8.dp
                    ) {
                        bottomBarScreens.forEach { screen ->
                            val isSelected = currentRoute == screen.route
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = screen.icon!!,
                                        contentDescription = screen.title
                                    )
                                },
                                label = { Text(screen.title, fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextDark,
                                    selectedTextColor = GoldPrimary,
                                    indicatorColor = GoldPrimary,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Splash.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Splash.route) {
                    SplashScreen(
                        onSplashFinished = {
                            navController.navigate(Screen.Onboarding.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Onboarding.route) {
                    OnboardingScreen(
                        onFinishOnboarding = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onNavigateToOtp = { mobile ->
                            navController.navigate(Screen.Otp.createRoute(mobile))
                        },
                        onNavigateToRegister = {
                            navController.navigate(Screen.Register.route)
                        },
                        onAdminTriggerClick = {
                            navController.navigate(Screen.AdminPanel.route)
                        },
                        onContinueAsDemo = {
                            viewModel.loginWithDemo()
                        },
                        onLoginClick = { mobile, pass ->
                            viewModel.loginWithCredentials(mobile, pass)
                        }
                    )
                }

                composable(
                    route = Screen.Otp.route,
                    arguments = listOf(navArgument("mobile") { type = NavType.StringType })
                ) { backStackEntry ->
                    val mobile = backStackEntry.arguments?.getString("mobile") ?: "9876543210"
                    OtpVerifyScreen(
                        mobile = mobile,
                        onOtpVerified = {
                            viewModel.loginWithDemo()
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() },
                        onVerifyOtpClick = { mob, otp ->
                            viewModel.verifyOtp(mob, otp)
                        }
                    )
                }

                composable(Screen.Register.route) {
                    RegisterScreen(
                        onRegisterSuccess = {
                            viewModel.loginWithDemo()
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() },
                        onRegisterSubmit = { name, mob, email, city, biz, type ->
                            viewModel.registerUser(name, mob, email, city, biz, type)
                        }
                    )
                }

                composable(Screen.Home.route) {
                    HomeScreen(
                        liveRates = liveRates,
                        marketSummary = marketSummary,
                        userName = currentProfile?.fullName ?: "Rajesh Mehta",
                        onBuyClick = { rate ->
                            navController.navigate(Screen.BuyRequest.route)
                        },
                        onSellClick = { rate ->
                            navController.navigate(Screen.SellRequest.route)
                        },
                        onCalculatorClick = { navController.navigate(Screen.Calculator.route) },
                        onOrdersClick = { navController.navigate(Screen.Orders.route) },
                        onContactDealerClick = { navController.navigate(Screen.DealerContact.route) },
                        onDownloadRateListClick = { navController.navigate(Screen.LiveRates.route) }
                    )
                }

                composable(Screen.LiveRates.route) {
                    LiveRatesScreen(
                        liveRates = liveRates,
                        onBuyClick = { navController.navigate(Screen.BuyRequest.route) },
                        onSellClick = { navController.navigate(Screen.SellRequest.route) }
                    )
                }

                composable(Screen.Calculator.route) {
                    BullionCalculatorScreen(
                        liveRates = liveRates,
                        onSaveCalculation = { metal, purity, type, w, unit, rate, valM, making, gst, disc, total ->
                            viewModel.saveCalculation(metal, purity, type, w, unit, rate, valM, making, gst, disc, total)
                        },
                        onProceedToTrade = { metal, purity, w, unit, total ->
                            if (typeEquals(metal)) {
                                navController.navigate(Screen.BuyRequest.route)
                            } else {
                                navController.navigate(Screen.BuyRequest.route)
                            }
                        }
                    )
                }

                composable(Screen.Products.route) {
                    ProductsScreen(
                        products = products,
                        onBuyNowClick = { prod ->
                            navController.navigate(Screen.BuyRequest.route)
                        }
                    )
                }

                composable(Screen.Orders.route) {
                    OrdersScreen(
                        orders = orders,
                        onOrderClick = { order ->
                            navController.navigate(Screen.OrderDetails.createRoute(order.orderId))
                        }
                    )
                }

                composable(
                    route = Screen.OrderDetails.route,
                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                    val order = orders.find { it.orderId == orderId }
                    if (order != null) {
                        OrderDetailsScreen(
                            order = order,
                            onBackClick = { navController.popBackStack() },
                            onCancelOrderClick = { id ->
                                viewModel.cancelOrder(id)
                                navController.popBackStack()
                            }
                        )
                    }
                }

                composable(Screen.BuyRequest.route) {
                    BuyRequestScreen(
                        liveRates = liveRates,
                        onSubmitBuyRequest = { metal, purity, w, unit, qty, rate, est, del, pay, name, mob, email, addr, city, callback ->
                            viewModel.submitBuyOrder(metal, purity, w, unit, qty, rate, est, del, pay, name, mob, email, addr, city, callback)
                        },
                        onViewOrder = { orderId ->
                            navController.navigate(Screen.OrderDetails.createRoute(orderId))
                        },
                        onReturnHome = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.SellRequest.route) {
                    SellRequestScreen(
                        liveRates = liveRates,
                        onSubmitSellRequest = { metal, purity, w, unit, rate, est, exp, dt, name, mob, addr, city, callback ->
                            viewModel.submitSellOrder(metal, purity, w, unit, rate, est, exp, dt, name, mob, addr, city, callback)
                        },
                        onViewOrder = { orderId ->
                            navController.navigate(Screen.OrderDetails.createRoute(orderId))
                        },
                        onReturnHome = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.RateAlerts.route) {
                    RateAlertsScreen(
                        rateAlerts = rateAlerts,
                        onAddRateAlert = { metal, purity, type, cond, target ->
                            viewModel.addRateAlert(metal, purity, type, cond, target)
                        },
                        onToggleRateAlert = { id, active ->
                            viewModel.toggleRateAlert(id, active)
                        },
                        onDeleteRateAlert = { id ->
                            viewModel.deleteRateAlert(id)
                        }
                    )
                }

                composable(Screen.Notifications.route) {
                    NotificationsScreen(
                        notifications = unreadNotifications,
                        onMarkAllRead = { viewModel.markAllNotificationsRead() },
                        onDeleteNotification = { id -> viewModel.deleteNotification(id) }
                    )
                }

                composable(Screen.MarketNews.route) {
                    MarketNewsScreen(newsList = newsList)
                }

                composable(Screen.DealerContact.route) {
                    DealerContactScreen()
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        userProfile = currentProfile,
                        onNavigateToKyc = { navController.navigate(Screen.DemoKyc.route) },
                        onNavigateToSavedCalculations = { navController.navigate(Screen.SavedCalculations.route) },
                        onNavigateToRateAlerts = { navController.navigate(Screen.RateAlerts.route) },
                        onNavigateToAdminLogin = { navController.navigate(Screen.AdminPanel.route) },
                        onLogout = {
                            viewModel.logout()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.DemoKyc.route) {
                    DemoKycScreen(
                        userProfile = currentProfile,
                        onSubmitKyc = { pan, aadh, gst, biz ->
                            viewModel.updateKyc(pan, aadh, gst, biz)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.SavedCalculations.route) {
                    SavedCalculationsScreen(
                        calculations = savedCalculations,
                        onDeleteCalc = { id -> viewModel.deleteCalculation(id) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.AdminPanel.route) {
                    AdminPanelScreen(
                        liveRates = liveRates,
                        orders = orders,
                        customers = listOf(currentProfile ?: UserProfileEntity(mobile="9876543210", fullName="Rajesh Mehta", email="rajesh@gems.com", city="Surat", businessName="Shree Gems", customerType="Wholesaler", kycStatus="Verified")),
                        onUpdateRates = { key, buy, sell, open ->
                            viewModel.adminUpdateRate(key, buy, sell, open)
                        },
                        onUpdateOrderStatus = { orderId, status, notes ->
                            viewModel.adminUpdateOrderStatus(orderId, status, notes)
                        },
                        onBroadcastNotification = { title, msg, cat ->
                            viewModel.broadcastNotification(title, msg, cat)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

private fun typeEquals(metal: String): Boolean = true

@Composable
fun DrawerItemRow(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) GoldContainer else DarkSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) OnGoldContainer else GoldPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                color = if (isSelected) OnGoldContainer else TextWhite,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 14.sp
            )
        }
    }
}
