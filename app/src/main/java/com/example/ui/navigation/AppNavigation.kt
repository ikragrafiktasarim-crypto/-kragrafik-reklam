package com.example.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.data.model.ServiceCategory
import com.example.data.model.ServiceItem
import com.example.ui.components.WhatsAppFAB
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.viewmodel.*

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    data object Splash : Screen("splash", "Açılış", Icons.Default.FlashOn)
    data object Home : Screen("home", "Ana Ekran", Icons.Default.Home)
    data object Services : Screen("services_list", "Hizmetler", Icons.Default.GridView)
    data object Track : Screen("order_tracking?code={code}", "Sipariş Takip", Icons.Default.Search)
    data object Account : Screen("account", "Hesabım", Icons.Default.Person)

    // Sub-routes
    data object CategoryDetail : Screen("category/{catId}", "Kategori", Icons.Default.Category)
    data object ServiceForm : Screen("service_form/{srvId}?catName={catName}", "Sipariş Formu", Icons.Default.Edit)
    data object OrderSuccess : Screen("order_success/{orderCode}", "Sipariş Tamamlandı", Icons.Default.CheckCircle)
    data object AdminPanel : Screen("admin_panel", "Admin Paneli", Icons.Default.AdminPanelSettings)
}

@Composable
fun MainAppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // ViewModels
    val homeViewModel: HomeViewModel = viewModel()
    val serviceFormViewModel: ServiceFormViewModel = viewModel()
    val trackingViewModel: OrderTrackingViewModel = viewModel()
    val accountViewModel: AccountViewModel = viewModel()
    val adminViewModel: AdminViewModel = viewModel()

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.Services,
        Screen.Track,
        Screen.Account
    )

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Services.route,
        "order_tracking?code={code}",
        Screen.Account.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Surface(
                    shadowElevation = 8.dp,
                    tonalElevation = 0.dp,
                    color = Color.White
                ) {
                    NavigationBar(
                        containerColor = Color.White,
                        contentColor = TextPrimaryLight,
                        tonalElevation = 0.dp
                    ) {
                        bottomNavItems.forEach { screen ->
                            val selected = currentRoute == screen.route ||
                                    (screen == Screen.Track && currentRoute?.startsWith("order_tracking") == true)

                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    val targetRoute = if (screen == Screen.Track) "order_tracking?code=" else screen.route
                                    navController.navigate(targetRoute) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = screen.icon,
                                        contentDescription = screen.title,
                                        tint = if (selected) NavyPrimary else TextSecondaryLight
                                    )
                                },
                                label = {
                                    Text(
                                        text = screen.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (selected) NavyPrimary else TextSecondaryLight,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = OrangeLight,
                                    selectedIconColor = NavyPrimary,
                                    unselectedIconColor = TextSecondaryLight,
                                    selectedTextColor = NavyPrimary,
                                    unselectedTextColor = TextSecondaryLight
                                )
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (showBottomBar) {
                WhatsAppFAB()
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Splash Screen
            composable(Screen.Splash.route) {
                SplashScreen(
                    onSplashFinished = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            // Home Screen
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onCategoryClick = { category ->
                        navController.navigate("category/${category.id}")
                    },
                    onServiceClick = { service ->
                        serviceFormViewModel.initService(service.id, "")
                        navController.navigate("service_form/${service.id}?catName=")
                    },
                    onOrderTrackingClick = {
                        navController.navigate("order_tracking?code=")
                    },
                    onNewOrderClick = {
                        val firstService = homeViewModel.featuredServices.value.firstOrNull()
                        if (firstService != null) {
                            serviceFormViewModel.initService(firstService.id, "Öne Çıkan")
                            navController.navigate("service_form/${firstService.id}?catName=Öne Çıkan")
                        } else {
                            navController.navigate(Screen.Services.route)
                        }
                    }
                )
            }

            // Services List (All Categories Overview)
            composable(Screen.Services.route) {
                val categories by homeViewModel.categories.collectAsState()
                val featuredServices by homeViewModel.featuredServices.collectAsState()

                CategoryDetailScreen(
                    category = ServiceCategory(
                        id = "all_cats",
                        name = "Tüm Hizmet & Ürün Kategorileri",
                        description = "İKRA GRAFİK REKLAM kaliteli açık hava ve matbaa çözümleri"
                    ),
                    servicesList = featuredServices,
                    onBackClick = { navController.navigateUp() },
                    onServiceClick = { service ->
                        serviceFormViewModel.initService(service.id, "Matbaa & Reklam")
                        navController.navigate("service_form/${service.id}?catName=Matbaa & Reklam")
                    }
                )
            }

            // Category Details
            composable(
                route = Screen.CategoryDetail.route,
                arguments = listOf(navArgument("catId") { type = NavType.StringType })
            ) { backStackEntry ->
                val catId = backStackEntry.arguments?.getString("catId") ?: ""
                val categories by homeViewModel.categories.collectAsState()
                val category = categories.find { it.id == catId } ?: ServiceCategory(catId, "Hizmet Kategorisi", "")

                val servicesForCat by homeViewModel.featuredServices.collectAsState()
                val filteredServices = servicesForCat.filter { it.categoryId == catId }

                CategoryDetailScreen(
                    category = category,
                    servicesList = if (filteredServices.isNotEmpty()) filteredServices else servicesForCat,
                    onBackClick = { navController.navigateUp() },
                    onServiceClick = { service ->
                        serviceFormViewModel.initService(service.id, category.name)
                        navController.navigate("service_form/${service.id}?catName=${category.name}")
                    }
                )
            }

            // Service Dynamic Form & Order
            composable(
                route = Screen.ServiceForm.route,
                arguments = listOf(
                    navArgument("srvId") { type = NavType.StringType },
                    navArgument("catName") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                val srvId = backStackEntry.arguments?.getString("srvId") ?: ""
                val catName = backStackEntry.arguments?.getString("catName") ?: ""

                LaunchedEffect(srvId) {
                    serviceFormViewModel.initService(srvId, catName)
                }

                ServiceFormScreen(
                    viewModel = serviceFormViewModel,
                    onBackClick = { navController.navigateUp() },
                    onOrderSuccess = { orderCode ->
                        navController.navigate("order_success/$orderCode") {
                            popUpTo(Screen.Home.route)
                        }
                    }
                )
            }

            // Order Success Confirmation
            composable(
                route = Screen.OrderSuccess.route,
                arguments = listOf(navArgument("orderCode") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderCode = backStackEntry.arguments?.getString("orderCode") ?: ""
                OrderSuccessScreen(
                    orderCode = orderCode,
                    onTrackOrderClick = { code ->
                        navController.navigate("order_tracking?code=$code") {
                            popUpTo(Screen.Home.route)
                        }
                    },
                    onHomeClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }

            // Order Tracking
            composable(
                route = Screen.Track.route,
                arguments = listOf(navArgument("code") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: ""
                OrderTrackingScreen(
                    viewModel = trackingViewModel,
                    initialOrderCode = code,
                    onBackClick = { navController.navigateUp() }
                )
            }

            // Customer Account
            composable(Screen.Account.route) {
                AccountScreen(
                    viewModel = accountViewModel,
                    onOrderClick = { code ->
                        navController.navigate("order_tracking?code=$code")
                    },
                    onAdminLoginClick = {
                        navController.navigate(Screen.AdminPanel.route)
                    }
                )
            }

            // Admin Panel
            composable(Screen.AdminPanel.route) {
                AdminPanelScreen(
                    viewModel = adminViewModel,
                    onBackClick = { navController.navigateUp() },
                    onTrackOrderClick = { code ->
                        navController.navigate("order_tracking?code=$code")
                    }
                )
            }
        }
    }
}
