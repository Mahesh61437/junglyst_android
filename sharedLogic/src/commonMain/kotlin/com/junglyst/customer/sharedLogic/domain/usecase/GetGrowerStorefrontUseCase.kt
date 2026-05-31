package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.GrowerStorefront
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository

class GetGrowerStorefrontUseCase(
    private val catalogRepository: CatalogRepository,
) : UseCase<String, GrowerStorefront> {
    override suspend fun invoke(params: String): AppResult<GrowerStorefront> =
        catalogRepository.getGrowerStorefront(params)
}
