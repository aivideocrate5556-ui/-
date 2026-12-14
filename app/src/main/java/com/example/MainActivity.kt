package com.example

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.BanglaFormatters
import com.example.data.ShopConstants
import com.example.ui.ShopViewModel
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoryCatalogScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.OrangeLight
import com.example.ui.theme.OrangePrimary
import com.example.ui.theme.SobujComputerTheme
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val CART = "cart"
    const val PROFILE = "profile"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val CHECKOUT = "checkout"

    fun productDetail(productId: String) = "product/$productId"
}

private data class BottomTab(
    val route: String,
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    BottomTab(
        route = Routes.HOME,
        labelBn = "হোম",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    BottomTab(
        route = Routes.CATEGORIES,
        labelBn = "ক্যাটাগরি",
        selectedIcon = Icons.Rounded.Category,
        unselectedIcon = Icons.Outlined.Category,
        testTag = "nav_categories"
    ),
    BottomTab(
        route = Routes.CART,
        labelBn = "কার্ট",
        selectedIcon = Icons.Rounded.ShoppingCart,
        unselectedIcon = Icons.Outlined.ShoppingCart,
        testTag = "nav_cart"
    ),
    BottomTab(
        route = Routes.PROFILE,
        labelBn = "প্রোফাইল",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SobujComputerTheme(darkTheme = false) {
                SobujComputerApp()
            }
        }
    }
}

@Composable
fun SobujComputerApp(
    viewModel: ShopViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.CATEGORIES, Routes.CART, Routes.PROFILE)

    fun showToastMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF1F1610),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 6.dp
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            modifier = Modifier.testTag(tab.testTag),
                            icon = {
                                val iconVector = if (selected) tab.selectedIcon else tab.unselectedIcon
                                if (tab.route == Routes.CART && uiState.totalCartQuantity > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = OrangePrimary,
                                                contentColor = Color.White
                                            ) {
                                                Text(BanglaFormatters.toBanglaDigits(uiState.totalCartQuantity))
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = iconVector,
                                            contentDescription = tab.labelBn
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = tab.labelBn
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = tab.labelBn,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OrangePrimary,
                                selectedTextColor = OrangePrimary,
                                indicatorColor = OrangeLight,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onSearchBarClick = {
                            viewModel.selectCategory(null)
                            navigateToTab(Routes.CATEGORIES)
                        },
                        onCartClick = { navigateToTab(Routes.CART) },
                        onCategoryClick = { category ->
                            viewModel.selectCategory(category)
                            navigateToTab(Routes.CATEGORIES)
                        },
                        onProductClick = { product ->
                            navController.navigate(Routes.productDetail(product.id))
                        },
                        onAddToCart = { product ->
                            viewModel.addToCart(product, 1)
                            showToastMessage("${product.nameBn} কার্টে যোগ হয়েছে")
                        },
                        onSeeAllProducts = {
                            viewModel.selectCategory(null)
                            viewModel.updateSearchQuery("")
                            navigateToTab(Routes.CATEGORIES)
                        }
                    )
                }

                composable(Routes.CATEGORIES) {
                    CategoryCatalogScreen(
                        uiState = uiState,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onCategorySelected = viewModel::selectCategory,
                        onProductClick = { product ->
                            navController.navigate(Routes.productDetail(product.id))
                        },
                        onAddToCart = { product ->
                            viewModel.addToCart(product, 1)
                            showToastMessage("${product.nameBn} কার্টে যোগ হয়েছে")
                        }
                    )
                }

                composable(Routes.CART) {
                    CartScreen(
                        uiState = uiState,
                        onProductClick = { product ->
                            navController.navigate(Routes.productDetail(product.id))
                        },
                        onIncrement = viewModel::incrementCartItem,
                        onDecrement = viewModel::decrementCartItem,
                        onRemove = { productId ->
                            viewModel.removeCartItem(productId)
                            showToastMessage("পণ্যটি কার্ট থেকে সরানো হয়েছে")
                        },
                        onSelectDelivery = viewModel::selectDeliveryOption,
                        onStartShopping = { navigateToTab(Routes.CATEGORIES) },
                        onProceedToCheckout = { navController.navigate(Routes.CHECKOUT) }
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileScreen(
                        uiState = uiState,
                        onSaveProfile = { name, mobile, address ->
                            viewModel.saveProfileInfo(name, mobile, address)
                            showToastMessage("আপনার তথ্য সংরক্ষণ করা হয়েছে")
                        },
                        onContactShopWhatsApp = {
                            val uri = Uri.parse("https://wa.me/${ShopConstants.WHATSAPP_NUMBER}")
                            val opened = launchWhatsAppIntent(context, uri)
                            if (!opened) {
                                showToastMessage("হোয়াটসঅ্যাপ খোলা যায়নি, নম্বর: ${ShopConstants.DISPLAY_PHONE_BN}")
                            }
                        },
                        onResendOrderWhatsApp = { order ->
                            val uri = viewModel.buildWhatsAppUri(order.whatsappMessage)
                            val opened = launchWhatsAppIntent(context, uri)
                            if (!opened) {
                                clipboardManager.setText(AnnotatedString(order.whatsappMessage))
                                showToastMessage("অর্ডার মেসেজ কপি করা হয়েছে")
                            }
                        }
                    )
                }

                composable(
                    route = Routes.PRODUCT_DETAIL,
                    arguments = listOf(navArgument("productId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val productId = backStackEntry.arguments?.getString("productId").orEmpty()
                    val product = viewModel.getProductById(productId)
                    if (product != null) {
                        ProductDetailScreen(
                            product = product,
                            cartCount = uiState.totalCartQuantity,
                            onBackClick = { navController.popBackStack() },
                            onCartClick = { navigateToTab(Routes.CART) },
                            onAddToCart = { prod, qty ->
                                viewModel.addToCart(prod, qty)
                                showToastMessage("${prod.nameBn} (${BanglaFormatters.toBanglaDigits(qty)}টি) কার্টে যোগ হয়েছে")
                            },
                            onBuyNow = { prod, qty ->
                                viewModel.addToCart(prod, qty)
                                navController.navigate(Routes.CHECKOUT)
                            }
                        )
                    }
                }

                composable(Routes.CHECKOUT) {
                    CheckoutScreen(
                        uiState = uiState,
                        onBackClick = { navController.popBackStack() },
                        onNameChange = viewModel::updateCheckoutName,
                        onMobileChange = viewModel::updateCheckoutMobile,
                        onAddressChange = viewModel::updateCheckoutAddress,
                        onNoteChange = viewModel::updateCheckoutNote,
                        onConfirmOrderClick = {
                            val result = viewModel.confirmOrderAndBuildWhatsAppUri()
                            if (result != null) {
                                val (_, whatsappUri) = result
                                val opened = launchWhatsAppIntent(context, whatsappUri)
                                if (!opened) {
                                    showToastMessage("অর্ডার তৈরি হয়েছে! মেসেজ কপি করে হোয়াটসঅ্যাপে পাঠান")
                                }
                            }
                        },
                        onOpenWhatsAppAgain = { order ->
                            val uri = viewModel.buildWhatsAppUri(order.whatsappMessage)
                            val opened = launchWhatsAppIntent(context, uri)
                            if (!opened) {
                                clipboardManager.setText(AnnotatedString(order.whatsappMessage))
                                showToastMessage("হোয়াটসঅ্যাপ পাওয়া যায়নি, মেসেজ কপি করা হয়েছে")
                            }
                        },
                        onCopyOrderMessage = { order ->
                            clipboardManager.setText(AnnotatedString(order.whatsappMessage))
                            showToastMessage("সম্পূর্ণ অর্ডার মেসেজ কপি করা হয়েছে")
                        },
                        onDismissConfirmation = {
                            viewModel.clearLastConfirmedOrder()
                            navigateToTab(Routes.HOME)
                        }
                    )
                }
            }
        }
    }
}

private fun launchWhatsAppIntent(context: Context, uri: Uri): Boolean {
    val packageCandidates = listOf("com.whatsapp", "com.whatsapp.w4b")
    for (pkg in packageCandidates) {
        val targetedIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(targetedIntent)
            return true
        } catch (_: ActivityNotFoundException) {
            // Try next WhatsApp package or fallback to browser
        }
    }

    val genericIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        context.startActivity(genericIntent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
