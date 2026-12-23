package com.example.pocketfinance.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Todas as rotas do app num único lugar.
 * Para navegar: navController.navigate(Screen.Home.route)
 */
sealed class Screen(val route: String) {

    data object Onboarding : Screen("onboarding")

    // Abas da bottom navigation
    data object Home : Screen("home")
    data object History : Screen("history")
    data object Statistics : Screen("statistics")
    data object Profile : Screen("profile")

    // Telas abertas por cima das abas
    data object AddTransaction : Screen("add_transaction")

    data object TransactionDetail : Screen("transaction_detail/{$ARG_TRANSACTION_ID}") {
        fun createRoute(transactionId: Int) = "transaction_detail/$transactionId"
    }

    companion object {
        const val ARG_TRANSACTION_ID = "transactionId"
    }
}

/**
 * Uma aba da bottom navigation.
 * Ícone preenchido quando selecionada, contornado quando não (padrão do Material 3).
 */
data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Início", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Screen.History, "Extrato", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
    BottomNavItem(Screen.Statistics, "Estatísticas", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    BottomNavItem(Screen.Profile, "Perfil", Icons.Filled.Person, Icons.Outlined.Person),
)