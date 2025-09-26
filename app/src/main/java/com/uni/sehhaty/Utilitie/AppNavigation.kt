package com.uni.sehhaty.Utilitie

import com.uni.sehhaty.R
import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.uni.sehhaty.AppointmentsScreen

import com.uni.sehhaty.Screens.Login.LoginScreen
import com.uni.sehhaty.Screens.Login.LoginViewModel
import com.uni.sehhaty.Screens.Results.ResultsScreen
import com.uni.sehhaty.Screens.Search.SearchScreen
import com.uni.sehhaty.Screens.Screens
import com.uni.sehhaty.MyViewModel
import com.uni.sehhaty.Screens.LabScreen
import com.uni.sehhaty.Screens.MedicineScreen
import com.uni.sehhaty.Screens.ProfileScreen
import com.uni.sehhaty.Screens.Results.DoctorDetailsScreen
import com.uni.sehhaty.Screens.Results.HospitalDetailsScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val loginViewModel: LoginViewModel = viewModel()
    val myViewModel = remember { MyViewModel() } // Single instance


    val currentUser by loginViewModel.currentUser.collectAsState()

    // Auto-navigate if user is already logged in
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            navController.navigate(Screens.SearchPage) {
                popUpTo<Screens.LoginPage> { inclusive = true }
            }
        }
    }

    // Bottom Navigation Items
    val navItems = listOf(
        NavItem(
            route = Screens.ProfilePage,
            label = "Profile",
            icon = Icons.Default.Person
        ),
        NavItem(
            route = Screens.LoginPage,
            label = "Search",
            icon = Icons.Default.Search
        ),
        NavItem(
            route = Screens.AppointmentsPage,
            label = "Appointments",
            icon = Icons.Default.DateRange
        ),
            NavItem(
                route = Screens.LabPage,
                label = "LabPage",
                icon = R.drawable.baseline_science_20
            ),
        NavItem(
            route = Screens.MedicinePage,
            label = "medicine", // Kept as requested
            icon = R.drawable.baseline_vaccines_20 // Drawable resource ID
        ),

    )

    Scaffold(
        bottomBar = {
            // Only show bottom bar if not on LoginPage
            val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
            if (currentRoute != Screens.LoginPage::class.qualifiedName) {
                NavigationBar {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            icon = {
                                when (item.icon) {
                                    is Int -> Icon(
                                        painter = painterResource(id = item.icon),
                                        contentDescription = item.label
                                    )
                                    is ImageVector -> Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label
                                    )
                                }
                            },
                            label = { Text(item.label) },
                            selected = currentRoute == item.route::class.qualifiedName,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    // }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screens.LoginPage,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Screens.LoginPage> {
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screens.SearchPage) {
                            popUpTo<Screens.LoginPage> { inclusive = true }
                        }
                    }
                )
            }

            composable<Screens.SearchPage> {
                SearchScreen(
                    viewModel = myViewModel,
                    toProfile = { navController.navigate(Screens.ProfilePage) }, // Updated to navigate to ProfilePage
                    toResults = { navController.navigate(Screens.ResultsPage) },
                )
            }

            composable<Screens.ResultsPage> {
                ResultsScreen(

                    onBack = {
                        navController.popBackStack()
                       // navController.popBackStack()
                             },
                    viewModel = myViewModel,
                    navController = navController
                )
            }

            composable<Screens.AppointmentsPage> {
                // Placeholder for Appointments Screen
                AppointmentsScreen(
                    viewModel = myViewModel,
                    navController = navController
                )
            }

            composable<Screens.ProfilePage> {
                // Placeholder for Profile Screen
                ProfileScreen(
                    viewModel = myViewModel,
                    navController = navController
                )
            }

            composable<Screens.DoctorDetailsPage> { backStackEntry ->
                val doctorId = backStackEntry.arguments?.getString("doctorId") ?: ""
                Log.d("N!@#", "doctor id :${doctorId}")
                DoctorDetailsScreen(
                    navController,
                    doctorId = doctorId,
                    viewModel = myViewModel,
                    ) { navController.popBackStack() }
            }

            composable<Screens.HospitalDetailsPage> { backStackEntry ->
                val hospitalId = backStackEntry.arguments?.getString("hospitalId") ?: ""
                Log.d("N!@#", "doctor id :${hospitalId}")
                HospitalDetailsScreen(
                    navController,
                    hospitalId = hospitalId,
                    viewModel = myViewModel,
                ) { navController.popBackStack() }
            }
            composable<Screens.LabPage> { backStackEntry ->
                LabScreen()
            }
            composable<Screens.MedicinePage> { backStackEntry ->
                MedicineScreen()
            }

        }
    }
}

// Data class for navigation items
data class NavItem(
    val route: Any,
    val label: String,
    val icon: Any
)
sealed class NavIcon {
    data class Vector(val imageVector: ImageVector) : NavIcon()
    data class Resource(val resId: Int) : NavIcon()
}