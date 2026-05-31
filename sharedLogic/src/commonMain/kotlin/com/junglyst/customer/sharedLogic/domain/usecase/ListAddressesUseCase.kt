package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Address
import com.junglyst.customer.sharedLogic.domain.repository.CheckoutRepository

class ListAddressesUseCase(
    private val checkoutRepository: CheckoutRepository,
) : UseCase<Unit, List<Address>> {
    override suspend fun invoke(params: Unit): AppResult<List<Address>> = checkoutRepository.listAddresses()
}
