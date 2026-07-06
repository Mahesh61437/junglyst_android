package com.junglyst.customer.sharedLogic.presentation.address

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Address
import com.junglyst.customer.sharedLogic.domain.usecase.CreateAddressUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListAddressesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddressListUiState(
    val isLoading: Boolean = false,
    val addresses: List<Address> = emptyList(),
    val selectedAddressId: Int? = null,
    val errorMessage: String? = null,
)

data class AddressFormErrors(
    val fullName: String? = null,
    val phone: String? = null,
    val line1: String? = null,
    val line2: String? = null,
    val city: String? = null,
    val state: String? = null,
    val pincode: String? = null,
)

data class AddressFormState(
    val fullName: String = "",
    val phone: String = "",
    val line1: String = "",
    val line2: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val errors: AddressFormErrors = AddressFormErrors(),
)

data class CreateAddressUiState(
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
)

class AddressViewModel(
    private val listAddressesUseCase: ListAddressesUseCase,
    private val createAddressUseCase: CreateAddressUseCase,
) : ViewModel() {
    private val _listState = MutableStateFlow(AddressListUiState())
    val listState: StateFlow<AddressListUiState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow(AddressFormState())
    val formState: StateFlow<AddressFormState> = _formState.asStateFlow()

    private val _createState = MutableStateFlow(CreateAddressUiState())
    val createState: StateFlow<CreateAddressUiState> = _createState.asStateFlow()

    fun loadAddresses() {
        if (_listState.value.isLoading) return
        viewModelScope.launch {
            _listState.value = _listState.value.copy(isLoading = true, errorMessage = null)
            when (val result = listAddressesUseCase(Unit)) {
                is AppResult.Success -> {
                    val selectedId = result.value.firstOrNull { it.isDefault }?.id
                        ?: result.value.firstOrNull()?.id
                    _listState.value = AddressListUiState(
                        isLoading = false,
                        addresses = result.value,
                        selectedAddressId = selectedId,
                    )
                }
                is AppResult.Failure -> {
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        errorMessage = "Unable to load addresses",
                    )
                }
            }
        }
    }

    fun selectAddress(addressId: Int) {
        _listState.value = _listState.value.copy(selectedAddressId = addressId)
    }

    fun updateFullName(value: String) {
        _formState.value = _formState.value.copy(
            fullName = value,
            errors = _formState.value.errors.copy(fullName = null),
        )
    }

    fun updatePhone(value: String) {
        _formState.value = _formState.value.copy(
            phone = value,
            errors = _formState.value.errors.copy(phone = null),
        )
    }

    fun updateLine1(value: String) {
        _formState.value = _formState.value.copy(
            line1 = value,
            errors = _formState.value.errors.copy(line1 = null),
        )
    }

    fun updateLine2(value: String) {
        _formState.value = _formState.value.copy(
            line2 = value,
            errors = _formState.value.errors.copy(line2 = null),
        )
    }

    fun updateCity(value: String) {
        _formState.value = _formState.value.copy(
            city = value,
            errors = _formState.value.errors.copy(city = null),
        )
    }

    fun updateState(value: String) {
        _formState.value = _formState.value.copy(
            state = value,
            errors = _formState.value.errors.copy(state = null),
        )
    }

    fun updatePincode(value: String) {
        _formState.value = _formState.value.copy(
            pincode = value,
            errors = _formState.value.errors.copy(pincode = null),
        )
    }

    fun submitCreateAddress() {
        val form = _formState.value
        val errors = validateForm(form)
        if (errors != null) {
            _formState.value = form.copy(errors = errors)
            return
        }

        if (_createState.value.isSubmitting) return
        viewModelScope.launch {
            _createState.value = CreateAddressUiState(isSubmitting = true)
            val address = Address(
                id = 0,
                name = form.fullName.trim(),
                phone = form.phone.trim(),
                line1 = form.line1.trim(),
                line2 = form.line2.trim(),
                city = form.city.trim(),
                state = form.state.trim(),
                pincode = form.pincode.trim(),
                isDefault = _listState.value.addresses.isEmpty(),
            )
            when (val result = createAddressUseCase(address)) {
                is AppResult.Success -> {
                    val updated = listOf(result.value) + _listState.value.addresses
                    _listState.value = _listState.value.copy(
                        addresses = updated,
                        selectedAddressId = result.value.id,
                    )
                    _formState.value = AddressFormState()
                    _createState.value = CreateAddressUiState(isSubmitting = false, isSuccess = true)
                }
                is AppResult.Failure -> {
                    _createState.value = CreateAddressUiState(
                        isSubmitting = false,
                        errorMessage = "Unable to create address",
                    )
                }
            }
        }
    }

    fun consumeCreateSuccess() {
        _createState.value = _createState.value.copy(isSuccess = false)
    }

    private fun validateForm(form: AddressFormState): AddressFormErrors? {
        val fullName = form.fullName.trim()
        val phone = form.phone.trim()
        val line1 = form.line1.trim()
        val line2 = form.line2.trim()
        val city = form.city.trim()
        val state = form.state.trim()
        val pincode = form.pincode.trim()

        val errors = AddressFormErrors(
            fullName = when {
                fullName.isBlank() -> "Full name is required"
                !fullName.matches(Regex("^[A-Za-z][A-Za-z .'-]*$")) -> "Enter a valid name"
                else -> null
            },
            phone = when {
                phone.isBlank() -> "Phone number is required"
                !phone.matches(Regex("^\\d{10}$")) -> "Enter a valid mobile number"
                else -> null
            },
            line1 = if (line1.isBlank()) "Address line 1 is required" else null,
            line2 = if (line2.isBlank()) "Address line 2 is required" else null,
            city = if (city.isBlank()) "City is required" else null,
            state = if (state.isBlank()) "State is required" else null,
            pincode = when {
                pincode.isBlank() -> "Pincode is required"
                !pincode.matches(Regex("^\\d{6}$")) -> "Enter a valid pincode"
                else -> null
            },
        )

        return if (
            errors.fullName != null ||
            errors.phone != null ||
            errors.line1 != null ||
            errors.line2 != null ||
            errors.city != null ||
            errors.state != null ||
            errors.pincode != null
        ) {
            errors
        } else {
            null
        }
    }
}
