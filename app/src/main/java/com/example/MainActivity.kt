package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.StoreViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: StoreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable true Edge-to-Edge full bleed layout support
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()
                val currentUser by viewModel.currentUser.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        val showBottomBar = currentScreen in listOf(
                            "home", "cart", "checkout", "order_confirmation",
                            "user_dashboard", "order_details", "admin_dashboard"
                        )
                        if (showBottomBar) {
                            AppBottomNavigation(
                                currentScreen = currentScreen,
                                currentUser = currentUser,
                                onNavigate = { screen -> viewModel.navigateTo(screen) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        // High-performance smooth AnimatedContent transition for Apple-Level UI fluid animations
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                            },
                            label = "screen_transitions"
                        ) { screenKey ->
                            when (screenKey) {
                                "home" -> HomeScreen(viewModel = viewModel)
                                "product_details" -> ProductDetailsScreen(viewModel = viewModel)
                                "cart", "checkout", "order_confirmation" -> CartScreen(viewModel = viewModel)
                                "user_dashboard", "order_details" -> UserDashboardScreen(viewModel = viewModel)
                                "admin_dashboard" -> AdminDashboardScreen(viewModel = viewModel)
                                "login" -> LoginScreen(viewModel = viewModel)
                                "signup" -> SignUpScreen(viewModel = viewModel)
                                "otp_verify" -> OtpVerificationScreen(viewModel = viewModel)
                                "about_us" -> AboutUsScreen(onBackClick = { viewModel.navigateTo("home") })
                                "faqs" -> FAQsScreen(onBackClick = { viewModel.navigateTo("home") })
                                "policies" -> StorePoliciesScreen(onBackClick = { viewModel.navigateTo("home") })
                                else -> HomeScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppBottomNavigation(
    currentScreen: String,
    currentUser: com.example.data.User?,
    onNavigate: (String) -> Unit
) {
    Surface(
        tonalElevation = 0.dp, // Stark minimalism uses borders rather than heavy shadows
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isHome = currentScreen == "home"
            val isCart = currentScreen in listOf("cart", "checkout", "order_confirmation")
            val isProfile = currentScreen in listOf("user_dashboard", "admin_dashboard")

            BottomNavItem(
                label = "Home",
                icon = if (isHome) Icons.Filled.Home else Icons.Outlined.Home,
                selected = isHome,
                onClick = { onNavigate("home") }
            )

            BottomNavItem(
                label = "Categories",
                icon = Icons.Outlined.GridView,
                selected = false,
                onClick = {
                    onNavigate("home")
                    // Categories chip can be scrolled or filtered on Home screen
                }
            )

            BottomNavItem(
                label = "Cart",
                icon = if (isCart) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart,
                selected = isCart,
                onClick = { onNavigate("cart") }
            )

            BottomNavItem(
                label = "Profile",
                icon = if (isProfile) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle,
                selected = isProfile,
                onClick = {
                    if (currentUser != null) {
                        if (currentUser.role == "ADMIN") {
                            onNavigate("admin_dashboard")
                        } else {
                            onNavigate("user_dashboard")
                        }
                    } else {
                        onNavigate("login")
                    }
                }
            )
        }
    }
}

@Composable
fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(80.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val background = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
        val tint = if (selected) MaterialTheme.colorScheme.primary else Color.Gray

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(background)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint
        )
    }
}
