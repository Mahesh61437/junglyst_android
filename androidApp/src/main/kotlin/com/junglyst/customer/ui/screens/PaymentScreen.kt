package com.junglyst.customer.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.junglyst.customer.platform.RazorpayGateway
import com.junglyst.customer.platform.RazorpayPayload
import com.junglyst.customer.platform.RazorpayResult
import com.junglyst.customer.sharedLogic.presentation.payment.PaymentGatewayResult
import com.junglyst.customer.sharedLogic.presentation.payment.PaymentsViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    cartId: String,
    addressId: Int,
    pincode: String,
    onBackClick: () -> Unit,
    onBackToHome: () -> Unit,
    viewModel: PaymentsViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val launchRequest by viewModel.launchRequest.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(cartId, addressId, pincode) {
        viewModel.startCheckout(cartId = cartId, addressId = addressId, pincode = pincode)
    }

    LaunchedEffect(launchRequest) {
        val request = launchRequest ?: return@LaunchedEffect
        val activity = context as? Activity
        if (activity == null) {
            viewModel.onPaymentResult(PaymentGatewayResult.Failure("Unable to start payment"))
            viewModel.consumeLaunchRequest()
            return@LaunchedEffect
        }
        RazorpayGateway.openCheckout(
            activity = activity,
            payload = RazorpayPayload(
                merchantName = "Junglyst",
                description = "Order ${request.orderNumber}",
                amountPaise = request.amountPaise,
                razorpayOrderId = request.razorpayOrderId,
                email = request.email,
                contact = request.phone,
                razorpayKeyId = request.razorpayKeyId,
            ),
        ) { result ->
            when (result) {
                is RazorpayResult.Success -> viewModel.onPaymentResult(
                    PaymentGatewayResult.Success(result.razorpayPaymentId)
                )
                is RazorpayResult.Failure -> viewModel.onPaymentResult(
                    PaymentGatewayResult.Failure(result.message)
                )
            }
        }
        viewModel.consumeLaunchRequest()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Payment",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = Color.Black,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when {
                uiState.isPaymentVerified -> {
                    Text(
                        text = "Order Confirmed",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onBackToHome, modifier = Modifier.fillMaxWidth()) {
                        Text("Go Back to Home")
                    }
                }
                uiState.isLoading -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Processing payment...")
                }
                uiState.errorMessage != null -> {
                    Text(text = uiState.errorMessage ?: "", color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) {
                        Text("Back")
                    }
                }
                else -> {
                    Text("Preparing payment...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}