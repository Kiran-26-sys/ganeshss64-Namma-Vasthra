package com.mindmatrix.nammovastra.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mindmatrix.nammovastra.ui.screens.auth.LoginScreen
import com.mindmatrix.nammovastra.ui.screens.auth.OtpVerifyScreen
import com.mindmatrix.nammovastra.ui.screens.auth.ProfileSetupScreen
import com.mindmatrix.nammovastra.ui.screens.costing.CostingHistoryScreen
import com.mindmatrix.nammovastra.ui.screens.costing.CostingScreen
import com.mindmatrix.nammovastra.ui.screens.loomgallery.AddProductScreen
import com.mindmatrix.nammovastra.ui.screens.loomgallery.LoomGalleryScreen
import com.mindmatrix.nammovastra.ui.screens.loomgallery.ProductDetailScreen
import com.mindmatrix.nammovastra.ui.screens.profile.ProfileScreen
import com.mindmatrix.nammovastra.ui.screens.profile.OrdersScreen
import com.mindmatrix.nammovastra.ui.screens.trendboard.TrendBoardScreen
import com.mindmatrix.nammovastra.viewmodel.AuthViewModel

sealed class Screen(val route: String) {
    // Auth
    object Login : Screen("login")
    object OtpVerify : Screen("otp_verify/{phoneNumber}") {
        fun createRoute(phone: String) = "otp_verify/$phone"
    }
    object ProfileSetup : Screen("profile_setup")

    // Main
    object TrendBoard : Screen("trend_board")
    object LoomGallery : Screen("loom_gallery")
    object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(id: String) = "product_detail/$id"
    }
    object AddProduct : Screen("add_product")
    object Costing : Screen("costing")
    object CostingHistory : Screen("costing_history")
    object Profile : Screen("profile")
    object Orders : Screen("orders")
}

@Composable
fun NammaVastraNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val hasProfile by authViewModel.hasProfile.collectAsState()

    val startDestination = when {
        !isLoggedIn -> Screen.Login.route
        !hasProfile -> Screen.ProfileSetup.route
        else -> Screen.TrendBoard.route
    }

    NavHost(navController = navController, startDestination = startDestination) {

        // ── Auth Flow ────────────────────────────────────────────────────────
        composable(Screen.Login.route) {
            LoginScreen(onNavigateToOtp = { phone ->
                navController.navigate(Screen.OtpVerify.createRoute(phone))
            })
        }

        composable(
            route = Screen.OtpVerify.route,
            arguments = listOf(navArgument("phoneNumber") { type = NavType.StringType })
        ) { backStackEntry ->
            val phone = backStackEntry.arguments?.getString("phoneNumber") ?: ""
            OtpVerifyScreen(
                phoneNumber = phone,
                onVerified = {
                    navController.navigate(Screen.ProfileSetup.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ProfileSetup.route) {
            ProfileSetupScreen(
                onProfileSaved = {
                    navController.navigate(Screen.TrendBoard.route) {
                        popUpTo(Screen.ProfileSetup.route) { inclusive = true }
                    }
                }
            )
        }

        // ── Main Screens ─────────────────────────────────────────────────────
        composable(Screen.TrendBoard.route) {
            TrendBoardScreen(
                onNavigateToGallery = { navController.navigate(Screen.LoomGallery.route) },
                onNavigateToCosting = { navController.navigate(Screen.Costing.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) }
            )
        }

        composable(Screen.LoomGallery.route) {
            LoomGalleryScreen(
                onNavigateBack = { navController.popBackStack() },
                onProductClick = { id -> navController.navigate(Screen.ProductDetail.createRoute(id)) },
                onAddProduct = { navController.navigate(Screen.AddProduct.route) }
            )
        }

        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            ProductDetailScreen(
                productId = productId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AddProduct.route) {
            AddProductScreen(
                onNavigateBack = { navController.popBackStack() },
                onProductAdded = { navController.popBackStack() }
            )
        }

        composable(Screen.Costing.route) {
            CostingScreen(
                onNavigateBack = { navController.popBackStack() },
                onViewHistory = { navController.navigate(Screen.CostingHistory.route) }
            )
        }

        composable(Screen.CostingHistory.route) {
            CostingHistoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onViewOrders = { navController.navigate(Screen.Orders.route) },
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Orders.route) {
            OrdersScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}