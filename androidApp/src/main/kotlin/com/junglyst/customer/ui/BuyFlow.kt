package com.junglyst.customer.ui

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.unit.dp
import com.junglyst.customer.platform.RazorpayGateway
import com.junglyst.customer.platform.RazorpayPayload
import com.junglyst.customer.platform.RazorpayResult
import com.junglyst.customer.sharedLogic.core.CrashReporter
import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Address
import com.junglyst.customer.sharedLogic.domain.model.Cart
import com.junglyst.customer.sharedLogic.domain.model.CheckoutQuote
import com.junglyst.customer.sharedLogic.domain.model.PaymentStatus
import com.junglyst.customer.sharedLogic.domain.usecase.CheckoutUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.CreateAddressUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.GetCartUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.GetPaymentStatusUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListAddressesUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.VerifyRazorpayPaymentUseCase
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private enum class BuyStep { Cart, Address, Payment, Confirmation, Tracking }

@Composable
fun BuyFlowScreen(onBack: () -> Unit) {
    val getCartUseCase: GetCartUseCase = koinInject()
    val listAddressesUseCase: ListAddressesUseCase = koinInject()
    val createAddressUseCase: CreateAddressUseCase = koinInject()
    val checkoutUseCase: CheckoutUseCase = koinInject()
    val verifyRazorpayPaymentUseCase: VerifyRazorpayPaymentUseCase = koinInject()
    val getPaymentStatusUseCase: GetPaymentStatusUseCase = koinInject()
    val crashReporter: CrashReporter = koinInject()

    var step by rememberSaveable { mutableStateOf(BuyStep.Cart) }
    var cart by remember { mutableStateOf<Cart?>(null) }
    val addresses = remember { mutableStateListOf<Address>() }
    var selectedAddressId by rememberSaveable { mutableStateOf<Int?>(null) }
    var quote by remember { mutableStateOf<CheckoutQuote?>(null) }
    var paymentStatus by remember { mutableStateOf<PaymentStatus?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun loadCart() {
        scope.launch {
            crashReporter.breadcrumb("buy_cart_load_started")
            loading = true
            error = null
            when (val result = getCartUseCase(GetCartUseCase.Params())) {
                is AppResult.Success -> cart = result.value
                is AppResult.Failure -> {
                    crashReporter.breadcrumb("buy_cart_load_failed", mapOf("reason" to "repository_failure"))
                    error = "Unable to load cart"
                }
            }
            loading = false
        }
    }

    fun loadAddresses() {
        scope.launch {
            crashReporter.breadcrumb("buy_addresses_load_started")
            loading = true
            error = null
            when (val result = listAddressesUseCase(Unit)) {
                is AppResult.Success -> {
                    addresses.clear()
                    addresses.addAll(result.value)
                    selectedAddressId = result.value.firstOrNull { it.isDefault }?.id ?: result.value.firstOrNull()?.id
                }
                is AppResult.Failure -> {
                    crashReporter.breadcrumb("buy_addresses_load_failed", mapOf("reason" to "repository_failure"))
                    error = "Unable to load addresses"
                }
            }
            loading = false
        }
    }

    when (step) {
        BuyStep.Cart -> CartStep(
            cart = cart,
            loading = loading,
            error = error,
            onBack = onBack,
            onRefresh = { loadCart() },
            onContinue = {
                step = BuyStep.Address
                loadAddresses()
            },
            onFirstLoad = { if (cart == null && !loading) loadCart() },
        )

        BuyStep.Address -> AddressStep(
            addresses = addresses,
            selectedAddressId = selectedAddressId,
            loading = loading,
            error = error,
            onBack = { step = BuyStep.Cart },
            onSelectAddress = { selectedAddressId = it },
            onAddAddress = { name, phone, line1, city, state, pincode ->
                scope.launch {
                    loading = true
                    error = null
                    val newAddress = Address(
                        id = 0,
                        name = name,
                        phone = phone,
                        line1 = line1,
                        line2 = null,
                        city = city,
                        state = state,
                        pincode = pincode,
                        isDefault = addresses.isEmpty(),
                    )
                    when (val result = createAddressUseCase(newAddress)) {
                        is AppResult.Success -> {
                            addresses.add(0, result.value)
                            selectedAddressId = result.value.id
                        }
                        is AppResult.Failure -> {
                            crashReporter.breadcrumb("buy_address_create_failed")
                            error = "Unable to create address"
                        }
                    }
                    loading = false
                }
            },
            onContinue = {
                step = BuyStep.Payment
            },
        )

        BuyStep.Payment -> PaymentStep(
            total = cart?.total ?: 0.0,
            loading = loading,
            error = error,
            onBack = { step = BuyStep.Address },
            onPay = {
                val addressId = selectedAddressId ?: return@PaymentStep
                val cartId = cart?.id ?: return@PaymentStep
                val pincode = addresses.firstOrNull { it.id == addressId }?.pincode ?: return@PaymentStep
                val activity = context as? Activity ?: return@PaymentStep
                scope.launch {
                    crashReporter.breadcrumb("buy_checkout_started", mapOf("address_id" to addressId.toString()))
                    loading = true
                    error = null
                    when (
                        val checkout = checkoutUseCase(
                            CheckoutUseCase.Params(
                                cartId = cartId,
                                addressId = addressId,
                                pincode = pincode,
                            )
                        )
                    ) {
                        is AppResult.Success -> {
                            quote = checkout.value
                            val gatewayOrderId = checkout.value.razorpayOrderId
                            if (gatewayOrderId.isNullOrBlank()) {
                                loading = false
                                crashReporter.breadcrumb("buy_checkout_missing_gateway_order_id")
                                error = "Missing Razorpay order id"
                                return@launch
                            }
                            loading = false
                            runCatching {
                                RazorpayGateway.openCheckout(
                                    activity = activity,
                                    payload = RazorpayPayload(
                                        merchantName = "Junglyst",
                                        description = "Aquascaping order ${checkout.value.order.orderNumber}",
                                        amountPaise = (checkout.value.amount * 100).toInt(),
                                        razorpayOrderId = gatewayOrderId,
                                        email = checkout.value.order.shippingAddress.email,
                                        contact = checkout.value.order.shippingAddress.phone,
                                        razorpayKeyId = checkout.value.razorpayKeyId,
                                    )
                                ) { paymentResult ->
                                    scope.launch {
                                        loading = true
                                        when (paymentResult) {
                                            is RazorpayResult.Success -> {
                                                crashReporter.breadcrumb("buy_payment_success", mapOf("payment_id" to paymentResult.razorpayPaymentId))
                                                when (
                                                    val verify = verifyRazorpayPaymentUseCase(
                                                        VerifyRazorpayPaymentUseCase.Params(
                                                            orderId = checkout.value.order.id,
                                                            razorpayOrderId = gatewayOrderId,
                                                            razorpayPaymentId = paymentResult.razorpayPaymentId,
                                                            razorpaySignature = "",
                                                        )
                                                    )
                                                ) {
                                                    is AppResult.Success -> {
                                                        step = BuyStep.Confirmation
                                                        error = if (verify.value.verified) null else verify.value.message
                                                    }
                                                    is AppResult.Failure -> {
                                                        crashReporter.breadcrumb("buy_payment_verify_failed")
                                                        error = "Payment verification failed"
                                                    }
                                                }
                                            }

                                            is RazorpayResult.Failure -> {
                                                crashReporter.breadcrumb("buy_payment_failed", mapOf("code" to paymentResult.code.toString()))
                                                error = paymentResult.message
                                            }
                                        }
                                        loading = false
                                    }
                                }
                            }
                                .onFailure { throwable ->
                                    crashReporter.record(
                                        throwable,
                                        metadata = mapOf("stage" to "razorpay_open_checkout"),
                                    )
                                    error = "Unable to open payment gateway"
                                }
                        }

                        is AppResult.Failure -> {
                            loading = false
                            crashReporter.breadcrumb("buy_checkout_failed")
                            error = "Unable to initiate checkout"
                        }
                    }
                }
            },
        )

        BuyStep.Confirmation -> ConfirmationStep(
            quote = quote,
            loading = loading,
            error = error,
            onBackToPayment = { step = BuyStep.Payment },
            onTrack = {
                val orderNumber = quote?.order?.orderNumber ?: return@ConfirmationStep
                scope.launch {
                    loading = true
                    error = null
                    when (val result = getPaymentStatusUseCase(orderNumber)) {
                        is AppResult.Success -> {
                            paymentStatus = result.value
                            step = BuyStep.Tracking
                        }
                        is AppResult.Failure -> {
                            crashReporter.breadcrumb("buy_tracking_initial_fetch_failed")
                            error = "Unable to fetch tracking status"
                        }
                    }
                    loading = false
                }
            },
        )

        BuyStep.Tracking -> TrackingStep(
            status = paymentStatus,
            onBackToHome = onBack,
            onRefresh = {
                val orderNumber = quote?.order?.orderNumber ?: return@TrackingStep
                scope.launch {
                    loading = true
                    when (val result = getPaymentStatusUseCase(orderNumber)) {
                        is AppResult.Success -> paymentStatus = result.value
                        is AppResult.Failure -> {
                            crashReporter.breadcrumb("buy_tracking_refresh_failed")
                            error = "Unable to refresh tracking"
                        }
                    }
                    loading = false
                }
            },
        )
    }
}

@Composable
private fun CartStep(
    cart: Cart?,
    loading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onContinue: () -> Unit,
    onFirstLoad: () -> Unit,
) {
    androidx.compose.runtime.LaunchedEffect(Unit) { onFirstLoad() }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onBack) { Text("Back") }
            Button(onClick = onRefresh) { Text("Refresh") }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("Your cart", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))
        when {
            loading -> CircularProgressIndicator()
            error != null -> Text(error, color = MaterialTheme.colorScheme.error)
            cart == null -> Text("Cart is empty")
            else -> {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cart.items, key = { it.id }) { item ->
                        Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                            Text(item.name)
                            Text("Qty ${item.quantity} · ${item.totalPrice}")
                        }
                    }
                }
                Text("Subtotal: ${cart.subtotal}")
                Text("Shipping: ${cart.shipping}")
                Text("Total: ${cart.total}", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text("Continue to address") }
            }
        }
    }
}

@Composable
private fun AddressStep(
    addresses: List<Address>,
    selectedAddressId: Int?,
    loading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onSelectAddress: (Int) -> Unit,
    onAddAddress: (String, String, String, String, String, String) -> Unit,
    onContinue: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var line1 by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var state by rememberSaveable { mutableStateOf("") }
    var pincode by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onBack) { Text("Back") }
        Spacer(modifier = Modifier.height(12.dp))
        Text("Shipping address", style = MaterialTheme.typography.headlineSmall)

        if (loading) CircularProgressIndicator()
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(addresses, key = { it.id }) { address ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RadioButton(selected = address.id == selectedAddressId, onClick = { onSelectAddress(address.id) })
                    Column {
                        Text(address.name)
                        Text("${address.line1}, ${address.city} ${address.pincode}")
                    }
                }
            }
        }

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = line1, onValueChange = { line1 = it }, label = { Text("Address line") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = pincode, onValueChange = { pincode = it }, label = { Text("Pincode") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { onAddAddress(name, phone, line1, city, state, pincode) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Save address") }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth(), enabled = selectedAddressId != null) {
            Text("Continue to payment")
        }
    }
}

@Composable
private fun PaymentStep(
    total: Double,
    loading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onPay: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onBack) { Text("Back") }
        Spacer(modifier = Modifier.height(12.dp))
        Text("Payment", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Method: UPI / Card via Razorpay")
    Text(
        "Payable: ${String.format(LocalLocale.current.platformLocale, "₹%,.0f", total)}",
        style = MaterialTheme.typography.titleMedium
    )
        Spacer(modifier = Modifier.height(12.dp))
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
        if (loading) CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onPay, modifier = Modifier.fillMaxWidth(), enabled = !loading) {
            Text("Confirm payment")
        }
    }
}

@Composable
private fun ConfirmationStep(
    quote: CheckoutQuote?,
    loading: Boolean,
    error: String?,
    onBackToPayment: () -> Unit,
    onTrack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Order confirmed", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Order: ${quote?.order?.orderNumber ?: "-"}")
        Text("Total: ${quote?.order?.totalAmount ?: "-"}")
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
        if (loading) CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onTrack, modifier = Modifier.fillMaxWidth()) { Text("Track") }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onBackToPayment, modifier = Modifier.fillMaxWidth()) { Text("Back to payment") }
    }
}

@Composable
private fun TrackingStep(
    status: PaymentStatus?,
    onBackToHome: () -> Unit,
    onRefresh: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Tracking", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Order: ${status?.orderNumber ?: "-"}")
        Text("Status: ${status?.status ?: "Pending"}")
        Text("Payment: ${status?.paymentStatus ?: "Pending"}")
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) { Text("Refresh status") }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onBackToHome, modifier = Modifier.fillMaxWidth()) { Text("Back to discover") }
    }
}
