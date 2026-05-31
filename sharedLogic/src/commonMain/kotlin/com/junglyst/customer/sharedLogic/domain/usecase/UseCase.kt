package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult

fun interface UseCase<in P, R> {
    suspend operator fun invoke(params: P): AppResult<R>
}

object NoParams
