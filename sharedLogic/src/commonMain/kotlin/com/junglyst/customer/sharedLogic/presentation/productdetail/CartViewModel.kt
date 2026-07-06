package com.junglyst.customer.sharedLogic.presentation.productdetail


import com.junglyst.customer.sharedLogic.domain.model.Cart
import com.junglyst.customer.sharedLogic.domain.usecase.GetCartUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

class CartViewModel(
    val cartUseCase: GetCartUseCase
) : ViewModel() {

    val currentCartState: MutableStateFlow<Cart?> = MutableStateFlow(null)

     fun getCartDetails(sessionId: String) {
        viewModelScope.launch {
           val cartApiResult = cartUseCase.invoke(GetCartUseCase.Params(sessionId = sessionId))
              if (cartApiResult is com.junglyst.customer.sharedLogic.core.AppResult.Success) {
                 currentCartState.value = cartApiResult.value
                } else {
                 // Handle error case
                 currentCartState.value = null
                }
        }
    }



}