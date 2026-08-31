package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalActivity
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FastTrackPassesScreen
import com.example.ui.screens.FastTrackStoreScreen
import com.example.ui.screens.GateStaffScannerScreen
import com.example.ui.screens.LoyaltyLedgerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.*
import com.example.ui.theme.PlazaCyanAccent
import com.example.ui.theme.PlazaGoldAccent
import com.example.ui.theme.PlazaNavyPrimary
import com.example.ui.theme.PlazaNavySecondary
import com.example.ui.theme.PlazaTheme
import com.example.ui.viewmodel.PlazaViewModel
import com.example.ui.viewmodel.UiEvent

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Dashboard : Screen("dashboard", "Cüzdan", Icons.Filled.Home, Icons.Outlined.Home)
    object Passes : Screen("passes", "Pass", Icons.Filled.ConfirmationNumber, Icons.Outlined.ConfirmationNumber)
    object Store : Screen("store", "Puanla Al", Icons.Filled.LocalActivity, Icons.Outlined.LocalActivity)
    object Ledger : Screen("ledger", "Sadakat", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong)
    object Scanner : Screen("scanner", "Görevli", Icons.Filled.QrCodeScanner, Icons.Outlined.QrCodeScanner)
    object Profile : Screen("profile", "Profil", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle)
}

class MainActivity : ComponentActivity() {
    private val viewModel: PlazaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PlazaTheme {
                PlazaAppMain(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlazaAppMain(viewModel: PlazaViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            if (event is UiEvent.ShowToast) {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val screens = listOf(
        Screen.Dashboard,
        Screen.Passes,
        Screen.Store,
        Screen.Ledger,
        Screen.Scanner,
        Screen.Profile
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "PLAZAFLOW",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        ),
                        color = BoldPurplePrimary
                    )
                },
                actions = {
                    IconButton(
                        onClick = { navController.navigate(Screen.Profile.route) },
                        modifier = Modifier.testTag("top_profile_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profil",
                            tint = BoldTextDark
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = BoldBgLight
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = BoldNavBg,
                contentColor = BoldTextDark,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                screens.forEach { screen ->
                    val isSelected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BoldPurpleDarkText,
                            selectedTextColor = BoldPurplePrimary,
                            indicatorColor = BoldPurpleCard,
                            unselectedIconColor = BoldTextMuted,
                            unselectedTextColor = BoldTextMuted
                        ),
                        modifier = Modifier.testTag("nav_tab_${screen.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Dashboard.route
            ) {
                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToFastTrackPasses = { navController.navigate(Screen.Passes.route) },
                        onNavigateToStore = { navController.navigate(Screen.Store.route) },
                        onNavigateToLedger = { navController.navigate(Screen.Ledger.route) },
                        onNavigateToScanner = { navController.navigate(Screen.Scanner.route) }
                    )
                }

                composable(Screen.Passes.route) {
                    FastTrackPassesScreen(
                        viewModel = viewModel,
                        onNavigateToStore = { navController.navigate(Screen.Store.route) }
                    )
                }

                composable(Screen.Store.route) {
                    FastTrackStoreScreen(
                        viewModel = viewModel,
                        onNavigateToPasses = { navController.navigate(Screen.Passes.route) }
                    )
                }

                composable(Screen.Ledger.route) {
                    LoyaltyLedgerScreen(
                        viewModel = viewModel
                    )
                }

                composable(Screen.Scanner.route) {
                    GateStaffScannerScreen(
                        viewModel = viewModel
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
