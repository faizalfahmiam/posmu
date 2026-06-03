package com.example.posmu.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.posmu.ui.cashier.CashierScreen
import com.example.posmu.ui.cashier.CashierViewModel
import com.example.posmu.ui.inventory.InventoryScreen
import com.example.posmu.ui.payment.PaymentScreen
import com.example.posmu.ui.payment.SuccessScreen
import com.example.posmu.ui.theme.PosMuTheme
import com.example.posmu.ui.theme.Primary

sealed class Screen(val route: String, val title: String = "", val icon: Int = 0) {
    object Cashier : Screen("cashier", "Kasir", android.R.drawable.ic_menu_agenda)
    object Inventory : Screen("inventory", "Inventori", android.R.drawable.ic_menu_save)
    object Reports : Screen("reports", "Laporan", android.R.drawable.ic_menu_sort_by_size)
    object Settings : Screen("settings", "Pengaturan", android.R.drawable.ic_menu_manage)
    
    object Payment : Screen("payment")
    object Success : Screen("success")
}

@Composable
fun MainContainer(
    navController: NavHostController,
    viewModel: CashierViewModel
) {
    val items = listOf(
        Screen.Cashier,
        Screen.Inventory,
        Screen.Reports,
        Screen.Settings
    )
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    MainContainerContent(
        items = items,
        currentRoute = currentDestination?.route,
        isItemSelected = { screen ->
            currentDestination?.hierarchy?.any { it.route == screen.route } == true
        },
        onNavigate = { screen ->
            navController.navigate(screen.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Cashier.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Cashier.route) {
                CashierScreen(
                    viewModel = viewModel,
                    onNavigateToCheckout = {
                        navController.navigate(Screen.Payment.route)
                    }
                )
            }
            composable(Screen.Inventory.route) {
                InventoryScreen(
                    viewModel = viewModel,
                    onAddProductClick = { /* TODO */ }
                )
            }
            composable(Screen.Reports.route) {
                Box { Text("Laporan Screen") }
            }
            composable(Screen.Settings.route) {
                Box { Text("Pengaturan Screen") }
            }
            composable(Screen.Payment.route) {
                PaymentScreen(
                    viewModel = viewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onPaymentSuccess = {
                        navController.navigate(Screen.Success.route)
                    }
                )
            }
            composable(Screen.Success.route) {
                SuccessScreen(
                    viewModel = viewModel,
                    onNewTransaction = {
                        viewModel.clearCart()
                        viewModel.resetPayment()
                        navController.popBackStack(Screen.Cashier.route, false)
                    }
                )
            }
        }
    }
}

@Composable
private fun MainContainerContent(
    items: List<Screen>,
    currentRoute: String?,
    isItemSelected: (Screen) -> Boolean,
    onNavigate: (Screen) -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val showBottomBar = currentRoute in items.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White) {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(painterResource(id = screen.icon), contentDescription = null) },
                            label = { Text(screen.title) },
                            selected = isItemSelected(screen),
                            onClick = { onNavigate(screen) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Primary,
                                selectedTextColor = Primary,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Primary.copy(alpha = 0.1f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        content(innerPadding)
    }
}

@Preview(showBackground = true)
@Composable
fun MainContainerPreview() {
    PosMuTheme {
        MainContainerContent(
            items = listOf(
                Screen.Cashier,
                Screen.Inventory,
                Screen.Reports,
                Screen.Settings
            ),
            currentRoute = Screen.Cashier.route,
            isItemSelected = { it == Screen.Cashier },
            onNavigate = {}
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                Text(
                    text = "Screen Content Placeholder",
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}
