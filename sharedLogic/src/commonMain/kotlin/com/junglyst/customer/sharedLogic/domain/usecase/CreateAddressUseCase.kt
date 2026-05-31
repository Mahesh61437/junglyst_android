package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Address
import com.junglyst.customer.sharedLogic.domain.repository.CheckoutRepository

class CreateAddressUseCase(
    private val checkoutRepository: CheckoutRepository,
) : UseCase<Address, Address> {
    override suspend fun invoke(params: Address): AppResult<Address> = checkoutRepository.createAddress(params)
}
