package com.junglyst.customer.sharedLogic.di

import androidx.lifecycle.viewmodel.viewModelFactory
import com.junglyst.customer.sharedLogic.core.AnalyticsTracker
import com.junglyst.customer.sharedLogic.core.AppLogger
import com.junglyst.customer.sharedLogic.core.CrashReporter
import com.junglyst.customer.sharedLogic.core.DefaultDispatchersProvider
import com.junglyst.customer.sharedLogic.core.DispatchersProvider
import com.junglyst.customer.sharedLogic.core.SecureStorage
import com.junglyst.customer.sharedLogic.data.SessionManager
import com.junglyst.customer.sharedLogic.data.GuestSessionManager
import com.junglyst.customer.sharedLogic.data.remote.AuthApi
import com.junglyst.customer.sharedLogic.data.remote.CartApi
import com.junglyst.customer.sharedLogic.data.remote.CatalogApi
import com.junglyst.customer.sharedLogic.data.remote.CheckoutApi
import com.junglyst.customer.sharedLogic.data.remote.OrderApi
import com.junglyst.customer.sharedLogic.data.repository.AuthRepositoryImpl
import com.junglyst.customer.sharedLogic.data.repository.CartRepositoryImpl
import com.junglyst.customer.sharedLogic.data.repository.CatalogRepositoryImpl
import com.junglyst.customer.sharedLogic.data.repository.CheckoutRepositoryImpl
import com.junglyst.customer.sharedLogic.data.repository.OnboardingRepositoryImpl
import com.junglyst.customer.sharedLogic.data.repository.OrderRepositoryImpl
import com.junglyst.customer.sharedLogic.domain.repository.AuthRepository
import com.junglyst.customer.sharedLogic.domain.repository.CartRepository
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository
import com.junglyst.customer.sharedLogic.domain.repository.CheckoutRepository
import com.junglyst.customer.sharedLogic.domain.repository.OnboardingRepository
import com.junglyst.customer.sharedLogic.domain.repository.OrderRepository
import com.junglyst.customer.sharedLogic.domain.usecase.CheckoutUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.CreateAddressUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.GetCartUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.GetHomeAggregateUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.GetPaymentStatusUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListCategoriesUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListAddressesUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListOrdersUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListProductsUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListGrowersUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListReviewsUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.GetGrowerStorefrontUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.LoginUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.VerifyRazorpayPaymentUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.auth.ForgotPasswordUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.auth.LoginAndSyncGuestCartUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.auth.RefreshSessionUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.auth.RegisterUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.auth.ResetPasswordUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.onboarding.GetOnboardingPreferencesUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.onboarding.SaveOnboardingPreferencesUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.product.ProductDetailUseCase
import com.junglyst.customer.sharedLogic.network.HttpClientFactory
import com.junglyst.customer.sharedLogic.network.ApiConfig
import com.junglyst.customer.sharedLogic.presentation.address.AddressViewModel
import com.junglyst.customer.sharedLogic.presentation.productdetail.CartViewModel
import com.junglyst.customer.sharedLogic.presentation.payment.PaymentsViewModel
import com.junglyst.customer.sharedLogic.presentation.productdetail.ProductDetailViewModel
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

fun sharedModules(
    appLogger: AppLogger,
    analyticsTracker: AnalyticsTracker,
    crashReporter: CrashReporter,
    secureStorage: SecureStorage,
): List<Module> = listOf(
    module {
        single<AppLogger> { appLogger }
        single<AnalyticsTracker> { analyticsTracker }
        single<CrashReporter> { crashReporter }
        single<SecureStorage> { secureStorage }
        single<DispatchersProvider> { DefaultDispatchersProvider() }
        single { SessionManager(get()) }
        single { GuestSessionManager(get()) }
        single { ApiConfig.BASE_URL }
        single { HttpClientFactory(get()) }
        single<HttpClient> { get<HttpClientFactory>().create() }

        single { AuthApi(get(), get()) }
        single { CatalogApi(get(), get()) }
        single { CartApi(get(), get()) }
        single { OrderApi(get(), get()) }
        single { CheckoutApi(get(), get()) }

        single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
        single<CatalogRepository> { CatalogRepositoryImpl(get()) }
        single<CartRepository> { CartRepositoryImpl(get(), get()) }
        single<OrderRepository> { OrderRepositoryImpl(get(), get()) }
        single<CheckoutRepository> { CheckoutRepositoryImpl(get(), get()) }
        single<OnboardingRepository> { OnboardingRepositoryImpl(get()) }

        factory { LoginUseCase(get()) }
        factory { RegisterUseCase(get()) }
        factory { RefreshSessionUseCase(get(), get()) }
        factory { ForgotPasswordUseCase(get()) }
        factory { ResetPasswordUseCase(get()) }
        factory { LoginAndSyncGuestCartUseCase(get(), get(), get()) }
        factory { SaveOnboardingPreferencesUseCase(get()) }
        factory { GetOnboardingPreferencesUseCase(get()) }
        factory { ListProductsUseCase(get()) }
        factory { GetHomeAggregateUseCase(get()) }
        factory { ListCategoriesUseCase(get()) }
        factory { ListGrowersUseCase(get()) }
        factory { GetGrowerStorefrontUseCase(get()) }
        factory { ListReviewsUseCase(get()) }
        factory { ListAddressesUseCase(get()) }
        factory { CreateAddressUseCase(get()) }
        factory { CheckoutUseCase(get()) }
        factory { VerifyRazorpayPaymentUseCase(get()) }
        factory { GetPaymentStatusUseCase(get()) }
        factory { GetCartUseCase(get()) }
        factory { ListOrdersUseCase(get()) }
        factory { ProductDetailUseCase(get()) }

        viewModel { CartViewModel(cartUseCase = get()) }
        viewModel { PaymentsViewModel(checkoutUseCase = get(), verifyRazorpayPaymentUseCase = get()) }

        viewModel { AddressViewModel(listAddressesUseCase = get(), createAddressUseCase = get()) }

        viewModel { ProductDetailViewModel(productDetailUseCase = get(), getCartUseCase = get()) }


    }
)
