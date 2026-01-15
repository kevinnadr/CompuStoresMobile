package com.example.compustores.view

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.compustores.viewmodel.HomeViewModel

// 1. Daftar Halaman (Tanpa Login/Register terpisah)
enum class PengelolaHalaman {
    Home,
    Riwayat,
    Profile,
    EditProfile,
    Entry,
    Detail,
    Update,
    Checkout
}

// 2. Item Bottom Bar
data class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

@Composable
fun CompuStoreApp(navController: NavHostController = rememberNavController()) {

    // Konfigurasi Menu Bawah
    val bottomNavItems = listOf(
        BottomNavItem(PengelolaHalaman.Home.name, Icons.Default.Home, "Home"),
        BottomNavItem(PengelolaHalaman.Riwayat.name, Icons.Default.ShoppingCart, "Riwayat"),
        BottomNavItem(PengelolaHalaman.Profile.name, Icons.Default.Person, "Profile")
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Tampilkan Bottom Bar hanya di 3 halaman utama
    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = PengelolaHalaman.Home.name, // Mulai langsung di Home
            modifier = Modifier.padding(innerPadding)
        ) {

            // --- MENU UTAMA (BOTTOM BAR) ---

            // 1. HOME
            composable(route = PengelolaHalaman.Home.name) {
                val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
                HomeScreen(
                    homeUiState = homeViewModel.homeUiState,
                    retryAction = { homeViewModel.getProduk(homeViewModel.searchQuery) },
                    navigateToItemEntry = { navController.navigate(PengelolaHalaman.Entry.name) },
                    onDetailClick = { id ->
                        navController.navigate("${PengelolaHalaman.Detail.name}/$id")
                    },
                    viewModel = homeViewModel
                )
            }

            // 2. RIWAYAT
            composable(route = PengelolaHalaman.Riwayat.name) {
                RiwayatScreen()
            }

            // 3. PROFILE (Hanya Lihat / Login Form ada di dalamnya)
            composable(route = PengelolaHalaman.Profile.name) {
                ProfileScreen(
                    navigateBack = { navController.popBackStack() },
                    navigateToEdit = {
                        navController.navigate(PengelolaHalaman.EditProfile.name)
                    }
                )
            }

            // --- MENU LAINNYA ---

            // 4. EDIT PROFILE
            composable(route = PengelolaHalaman.EditProfile.name) {
                EditProfileScreen(
                    navigateBack = { navController.popBackStack() }
                )
            }

            // 5. ENTRY (TAMBAH BARANG)
            composable(route = PengelolaHalaman.Entry.name) {
                InsertProdukScreen(navigateBack = { navController.popBackStack() })
            }

            // 6. DETAIL
            composable(
                route = "${PengelolaHalaman.Detail.name}/{id_produk}",
                arguments = listOf(
                    navArgument("id_produk") { type = NavType.IntType }
                )
            ) {
                DetailScreen(
                    navigateBack = { navController.popBackStack() },
                    navigateToCheckout = { id ->
                        navController.navigate("${PengelolaHalaman.Checkout.name}/$id")
                    }
                )
            }

            // 7. UPDATE (EDIT BARANG)
            composable(
                route = "${PengelolaHalaman.Update.name}/{id_produk}",
                arguments = listOf(
                    navArgument("id_produk") { type = NavType.IntType }
                )
            ) {
                UpdateScreen(
                    navigateBack = { navController.popBackStack() }
                )
            }

            // 8. CHECKOUT
            composable(
                route = "${PengelolaHalaman.Checkout.name}/{id_produk}",
                arguments = listOf(navArgument("id_produk") { type = NavType.IntType })
            ) {
                CheckoutScreen(
                    navigateBack = { navController.popBackStack() },
                    navigateToProfile = {
                        // Jika alamat kosong, user diarahkan ke Profile untuk isi data
                        navController.navigate(PengelolaHalaman.Profile.name) {
                            popUpTo(PengelolaHalaman.Home.name)
                        }
                    }
                )
            }
        }
    }
}