package com.junglyst.customer.platform

import android.app.Activity
import com.razorpay.Checkout
import org.json.JSONObject

object RazorpayGateway {
    private var callback: ((RazorpayResult) -> Unit)? = null

    fun openCheckout(
        activity: Activity,
        payload: RazorpayPayload,
        onResult: (RazorpayResult) -> Unit,
    ) {
        callback = onResult
        val checkout = Checkout()
        payload.razorpayKeyId?.let { checkout.setKeyID(it) }
        val options = JSONObject().apply {
            put("name", payload.merchantName)
            put("description", payload.description)
            put("currency", "INR")
            put("amount", payload.amountPaise)
            put("order_id", payload.razorpayOrderId)
            put("prefill", JSONObject().apply {
                put("email", payload.email)
                put("contact", payload.contact)
            })
        }
        checkout.open(activity, options)
    }

    fun onPaymentSuccess(razorpayPaymentId: String?) {
        callback?.invoke(
            RazorpayResult.Success(
                razorpayPaymentId = razorpayPaymentId.orEmpty(),
            )
        )
        callback = null
    }

    fun onPaymentFailure(code: Int, message: String?) {
        callback?.invoke(
            RazorpayResult.Failure(
                code = code,
                message = message ?: "Payment failed",
            )
        )
        callback = null
    }
}

data class RazorpayPayload(
    val merchantName: String,
    val description: String,
    val amountPaise: Int,
    val razorpayOrderId: String,
    val email: String,
    val contact: String,
    val razorpayKeyId: String? = null,
)

sealed interface RazorpayResult {
    data class Success(
        val razorpayPaymentId: String,
    ) : RazorpayResult

    data class Failure(
        val code: Int,
        val message: String,
    ) : RazorpayResult
}
