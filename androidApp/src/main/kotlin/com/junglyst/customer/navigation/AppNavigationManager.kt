package com.junglyst.customer.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.junglyst.customer.sharedLogic.core.AppError
import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.usecase.CreateAddressUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.GetHomeAggregateUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.GetCartUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListCategoriesUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListAddressesUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListProductsUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.auth.LoginAndSyncGuestCartUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.product.ProductDetailUseCase
import com.junglyst.customer.sharedLogic.presentation.address.AddressViewModel
import com.junglyst.customer.sharedLogic.presentation.productdetail.ProductDetailViewModel
import com.junglyst.customer.ui.BuyFlowScreen
import com.junglyst.customer.ui.DiscoveryRootScreen
import com.junglyst.customer.ui.GrowersRootScreen
import com.junglyst.customer.ui.screens.AddressListScreen
import com.junglyst.customer.ui.screens.CartScreen
import com.junglyst.customer.ui.screens.CreateAddressScreen
import com.junglyst.customer.ui.screens.PaymentScreen
import com.junglyst.customer.ui.screens.ProductDetailScreen
import com.junglyst.customer.ui.screens.ShopScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private sealed interface AppDestination {
    data object Splash : AppDestination
    data object Onboarding : AppDestination
    data object Login : AppDestination
    data object Home : AppDestination
    data object Shop : AppDestination
    data object Growers : AppDestination
    data object Cart : AppDestination
    data object Orders : AppDestination
    data class Payment(
        val cartId: String,
        val addressId: Int,
        val pincode: String,
    ) : AppDestination
    data class AddressList(val cartId: String) : AppDestination
    data object CreateAddress : AppDestination
    data class ProductDetail(val productId: String) : AppDestination
}

@Composable
fun AppNavigationManager() {
    val homeUseCase: GetHomeAggregateUseCase = koinInject()
    val cartUseCase: GetCartUseCase = koinInject()
    val categoriesUseCase: ListCategoriesUseCase = koinInject()
    val productsUseCase: ListProductsUseCase = koinInject()
    val loginUseCase: LoginAndSyncGuestCartUseCase = koinInject()
    val listAddressesUseCase: ListAddressesUseCase = koinInject()
    val createAddressUseCase: CreateAddressUseCase = koinInject()
    val productDetailUseCase: ProductDetailUseCase = koinInject()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val addressViewModel: AddressViewModel = viewModel {
        AddressViewModel(
            listAddressesUseCase = listAddressesUseCase,
            createAddressUseCase = createAddressUseCase,
        )
    }

    val productViewModel : ProductDetailViewModel = viewModel {
        ProductDetailViewModel(
            productDetailUseCase = productDetailUseCase,
            getCartUseCase = cartUseCase,
        )
    }

    val backStack = remember { mutableStateListOf<AppDestination>(AppDestination.Splash) }

    fun navigate(route: AppDestination) {
        backStack.add(route)
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeLast()
        }
    }

    fun replaceWithHome() {
        backStack.clear()
        backStack.add(AppDestination.Home)
    }

    fun openProduct(product: Product) {
        if (product.id.isBlank()) return
        navigate(AppDestination.ProductDetail(product.slug))
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        NavDisplay(
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            backStack = backStack,
            modifier = Modifier.fillMaxSize(),
            onBack = ::popBack,
            entryProvider = { destination ->
                when (destination) {
                    AppDestination.Splash -> NavEntry(destination) {
                        SplashScreen(
                            onFinished = {

                                backStack.clear()
                                backStack.add(AppDestination.Home)
                            }
                        )
                    }

                    AppDestination.Onboarding -> NavEntry(destination) {
                        OnboardingScreen(
                            onContinue = { navigate(AppDestination.Login) },
                            onSignIn = { navigate(AppDestination.Login) },
                        )
                    }

                    AppDestination.Login -> NavEntry(destination) {
                        LoginScreen(
                            onBack = ::popBack,
                            onLogin = { email, password, onError ->
                                scope.launch {
                                    when (val result =
                                        loginUseCase(
                                            LoginAndSyncGuestCartUseCase.Params(
                                                email = email,
                                                password = password,
                                            )
                                        )) {
                                        is AppResult.Success -> replaceWithHome()
                                        is AppResult.Failure -> onError(result.error.toUiMessage())
                                    }
                                }
                            },
                        )
                    }

                    AppDestination.Home -> NavEntry(destination) {
                        DiscoveryRootScreen(
                            homeUseCase = homeUseCase,
                            onOpenShop = { navigate(AppDestination.Shop) },
                            onOpenGrowers = { navigate(AppDestination.Growers) },
                            onSelectProduct = ::openProduct,
                            onOpenCart = { navigate(AppDestination.Cart) },
                            onOpenOrders = { navigate(AppDestination.Orders) },
                            onSignOut = {
                                backStack.clear()
                                backStack.add(AppDestination.Login)
                            },
                        )
                    }

                    AppDestination.Shop -> NavEntry(destination) {
                        ShopScreen(
                            categoriesUseCase = categoriesUseCase,
                            productsUseCase = productsUseCase,
                            onBackHome = ::popBack,
                            onSelectProduct = ::openProduct,
                        )
                    }

                    AppDestination.Growers -> NavEntry(destination) {
                        GrowersRootScreen(
                            onBack = ::popBack,
                            onOpenProduct = ::openProduct,
                        )
                    }

                    is AppDestination.ProductDetail -> NavEntry(destination) {
                        ProductDetailScreen(
                            productId = destination.productId,
                            onBackClick = ::popBack,
                            onShareClick = {},
                            onFavoriteClick = {},
                            onAddToCartClick = { navigate(AppDestination.Cart) },
                            viewModel = productViewModel
                        )
                    }

                    AppDestination.Cart -> NavEntry(destination) {
                        CartScreen(
                            onBackClick = {},
                            onDeleteCartClick = {},
                            onQuantityIncrease = {},
                            onQuantityDecrease = {},
                            onPromoApplyClick = {},
                            onCheckoutClick = { cartId ->
                                navigate(AppDestination.AddressList(cartId))
                            }
                        )
                    }

                    AppDestination.Orders -> NavEntry(destination) {
                        OrdersScreen(onBack = ::popBack)
                    }

                    is AppDestination.Payment -> NavEntry(destination) {
                        PaymentScreen(
                            cartId = destination.cartId,
                            addressId = destination.addressId,
                            pincode = destination.pincode,
                            onBackClick = ::popBack,
                            onBackToHome = {
                                backStack.clear()
                                backStack.add(AppDestination.Home)
                            },
                        )
                    }

                    is AppDestination.AddressList -> NavEntry(destination) {
                        AddressListScreen(
                            cartId = destination.cartId,
                            onBackClick = ::popBack,
                            onAddAddressClick = { navigate(AppDestination.CreateAddress) },
                            onContinueClick = { cartId, addressId, pincode ->
                                navigate(AppDestination.Payment(cartId, addressId, pincode))
                            },
                            viewModel = addressViewModel,
                        )
                    }

                    AppDestination.CreateAddress -> NavEntry(destination) {
                        CreateAddressScreen(
                            onBackClick = ::popBack,
                            onAddressCreated = ::popBack,
                            viewModel = addressViewModel,
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(600)
        onFinished()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Junglyst", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(10.dp))
        CircularProgressIndicator()
    }
}

@Composable
private fun OnboardingScreen(
    onContinue: () -> Unit,
    onSignIn: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Every grower, individually vetted.", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Build your sanctuary with trusted aquatic plants and hardscape.")
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            Text("Continue")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) {
            Text("Sign in")
        }
    }
}

@Composable
private fun LoginScreen(
    onBack: () -> Unit,
    onLogin: (email: String, password: String, onError: (String?) -> Unit) -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Sign in", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                loading = true
                error = null
                onLogin(email.trim(), password) { message ->
                    error = message
                    loading = false
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Sign in")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onBack, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
        if (loading) {
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator()
        }
        if (!error.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(error ?: "Unknown error", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun OrdersScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Orders", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Your order history will appear here.")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack) { Text("Back") }
    }
}

private fun AppError.toUiMessage(): String = when (this) {
    is AppError.Network -> message ?: "Network request failed"
    is AppError.Unauthorized -> message
    is AppError.Validation -> fieldErrors.values.flatten().firstOrNull() ?: "Please check your input"
    is AppError.Unknown -> cause ?: "Something went wrong"
}
