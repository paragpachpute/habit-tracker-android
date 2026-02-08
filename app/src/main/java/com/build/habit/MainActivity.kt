package com.build.habit

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.hilt.navigation.compose.hiltViewModel
import com.build.habit.ui.screens.DailyTrackerScreen
import com.build.habit.ui.screens.HabitManagementScreen
import com.build.habit.ui.screens.StatisticsScreen
import com.build.habit.ui.theme.DarkMintGreen
import com.build.habit.ui.theme.DarkNavBarBackground
import com.build.habit.ui.theme.HabitFlowTheme
import com.build.habit.ui.theme.MintGreenDark
import com.build.habit.ui.theme.MintGreenLight
import com.build.habit.ui.viewmodel.DailyTrackerViewModel
import com.build.habit.ui.viewmodel.HabitManagementViewModel
import com.build.habit.ui.viewmodel.StatisticsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        setContent {
            HabitFlowTheme {
                HabitFlowApp()
            }
        }
    }

    private fun requestNotificationPermission() {
        // Skip permission request in test environment (HiltTestApplication)
        if (application.javaClass.name.contains("HiltTestApplication")) {
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001
    }
}

enum class AppDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DAILY_TRACKER("Today", Icons.Filled.Home, Icons.Outlined.Home),
    STATISTICS("Stats", Icons.Filled.DateRange, Icons.Outlined.DateRange),
    HABITS("Habits", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun HabitFlowApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.DAILY_TRACKER) }

    val dailyTrackerViewModel: DailyTrackerViewModel = hiltViewModel()
    val statisticsViewModel: StatisticsViewModel = hiltViewModel()
    val habitManagementViewModel: HabitManagementViewModel = hiltViewModel()

    val isDarkTheme = isSystemInDarkTheme()
    val navBarContainerColor = if (isDarkTheme) DarkNavBarBackground else MintGreenLight
    val navBarItemColor = if (isDarkTheme) DarkMintGreen else MintGreenDark
    val navBarIndicatorColor = if (isDarkTheme) DarkNavBarBackground else MintGreenLight

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = navBarContainerColor
            ) {
                AppDestination.entries.forEach { destination ->
                    val selected = currentDestination == destination
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentDestination = destination },
                        icon = {
                            Icon(
                                imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = navBarItemColor,
                            selectedTextColor = navBarItemColor,
                            indicatorColor = navBarIndicatorColor
                        ),
                        modifier = Modifier.testTag("nav_${destination.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        when (currentDestination) {
            AppDestination.DAILY_TRACKER -> {
                DailyTrackerScreen(
                    viewModel = dailyTrackerViewModel,
                    onNavigateToHabits = { currentDestination = AppDestination.HABITS },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            AppDestination.STATISTICS -> {
                StatisticsScreen(
                    viewModel = statisticsViewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            AppDestination.HABITS -> {
                HabitManagementScreen(
                    viewModel = habitManagementViewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
