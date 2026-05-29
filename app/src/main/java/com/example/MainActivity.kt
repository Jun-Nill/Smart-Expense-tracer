package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.Keep
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.SmartExpenseTrackerTheme
import com.example.ui.viewmodel.FinanceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val fViewModel: FinanceViewModel = viewModel()
            
            // Shared System state bindings
            val settings = fViewModel.settingsManager
            val currentMode by settings.theme.collectAsState()
            val useDarkTheme = when (currentMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme() // "system"
            }

            SmartExpenseTrackerTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigationContainer(viewModel = fViewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigationContainer(viewModel: FinanceViewModel) {
    val settings = viewModel.settingsManager
    val isLoggedIn by settings.isLoggedIn.collectAsState()
    val isPinActive by settings.pinEnabled.collectAsState()
    val lang by settings.language.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var pinVerifiedThisLaunch by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf("dashboard") }

    val unreadNotifications = remember(notifications) {
        notifications.filter { !it.isRead }.size
    }

    // App state routers (Barrier 1: Auth Screen)
    if (!isLoggedIn) {
        AuthScreen(
            settingsManager = settings,
            onAuthSuccess = {
                // Done - auth verified
                pinVerifiedThisLaunch = false
            }
        )
    } else if (isPinActive && !pinVerifiedThisLaunch) {
        // Barrier 2: PIN Lock Security Entrance
        SecurityScreen(
            settingsManager = settings,
            onVerified = {
                pinVerifiedThisLaunch = true
            }
        )
    } else {
        // Barrier 3: Main dashboard scaffold holding features
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (currentTab) {
                                "dashboard" -> if (lang == "bn") "ড্যাশবোর্ড" else "Smart Expense"
                                "budgets" -> if (lang == "bn") "মাসিক বাজেট" else "Budgets Target"
                                "savings" -> if (lang == "bn") "সঞ্চয় লক্ষ্য" else "Savings Goals"
                                "analytics" -> if (lang == "bn") "বিশ্লেষণ ও এআই" else "Analytics & AI"
                                "profile" -> if (lang == "bn") "প্রোফাইল সেটিংস" else "Preference Profile"
                                "notifications" -> if (lang == "bn") "নোটিফিকেশন" else "Alert Desk"
                                else -> "Smart Expense Tracker"
                            },
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            letterSpacing = (-0.5).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    actions = {
                        // Top alarm counter desk
                        if (currentTab != "notifications") {
                            IconButton(
                                onClick = { currentTab = "notifications" },
                                modifier = Modifier.testTag("main_bell_icon")
                            ) {
                                Box {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = "Notifications Board",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (unreadNotifications > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.error)
                                                .align(Alignment.TopEnd)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                CustomBottomNavigation(
                    currentTab = currentTab,
                    onTabSelected = { currentTab = it },
                    lang = lang
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Animated page transition layers
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    label = "tab_transition"
                ) { targetTab ->
                    when (targetTab) {
                        "dashboard" -> {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToAddTransaction = { currentTab = "add_tx" }
                            )
                        }
                        "budgets" -> {
                            BudgetScreen(viewModel = viewModel)
                        }
                        "savings" -> {
                            SavingsScreen(viewModel = viewModel)
                        }
                        "analytics" -> {
                            AnalyticsScreen(viewModel = viewModel)
                        }
                        "profile" -> {
                            ProfileScreen(
                                viewModel = viewModel,
                                onLogoutClicked = {
                                    currentTab = "dashboard"
                                    pinVerifiedThisLaunch = false
                                }
                            )
                        }
                        "notifications" -> {
                            NotificationsScreen(viewModel = viewModel)
                        }
                        "add_tx" -> {
                            AddTransactionScreen(
                                viewModel = viewModel,
                                onNavigateBack = { currentTab = "dashboard" }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomBottomNavigation(
    currentTab: String,
    onTabSelected: (String) -> Unit,
    lang: String
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        val navItems = listOf(
            NavigationTabInfo(
                id = "dashboard",
                label = if (lang == "bn") "হোম" else "Home",
                selectedIcon = Icons.Default.Dashboard,
                unselectedIcon = Icons.Outlined.Dashboard
            ),
            NavigationTabInfo(
                id = "budgets",
                label = if (lang == "bn") "বাজেট" else "Budgets",
                selectedIcon = Icons.Default.AccountBalanceWallet,
                unselectedIcon = Icons.Outlined.AccountBalanceWallet
            ),
            NavigationTabInfo(
                id = "savings",
                label = if (lang == "bn") "সঞ্চয়" else "Savings",
                selectedIcon = Icons.Default.Savings,
                unselectedIcon = Icons.Outlined.Savings
            ),
            NavigationTabInfo(
                id = "analytics",
                label = if (lang == "bn") "বিশ্লেষণ" else "AI Insights",
                selectedIcon = Icons.Default.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome
            ),
            NavigationTabInfo(
                id = "profile",
                label = if (lang == "bn") "সেটিংস" else "Profile",
                selectedIcon = Icons.Default.Person,
                unselectedIcon = Icons.Outlined.Person
            )
        )

        navItems.forEach { item ->
            val isSelected = currentTab == item.id
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(item.id) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 11.sp
                    )
                },
                modifier = Modifier.testTag("nav_btn_${item.id}"),
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            )
        }
    }
}

data class NavigationTabInfo(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)
