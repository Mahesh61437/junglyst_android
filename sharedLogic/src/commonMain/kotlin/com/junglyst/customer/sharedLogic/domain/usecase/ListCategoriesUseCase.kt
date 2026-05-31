package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Category
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository

class ListCategoriesUseCase(
    private val catalogRepository: CatalogRepository,
) : UseCase<Unit, List<Category>> {
    override suspend fun invoke(params: Unit): AppResult<List<Category>> =
        catalogRepository.listCategories()
}
