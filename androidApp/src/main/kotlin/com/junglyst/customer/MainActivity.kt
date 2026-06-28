package com.junglyst.customer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.junglyst.customer.navigation.AppNavigationManager
import com.junglyst.customer.platform.RazorpayGateway
import com.razorpay.PaymentResultListener

class MainActivity : ComponentActivity(), PaymentResultListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppNavigationManager()
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?) {
        RazorpayGateway.onPaymentSuccess(razorpayPaymentId)
    }

    override fun onPaymentError(code: Int, response: String?) {
        RazorpayGateway.onPaymentFailure(code, response)
    }
}
