package com.spatialforge.gittrainer.shared.core.essentials.exception.mapper

import com.spatialforge.gittrainer.shared.core.essentials.exception.base.WithLocalizedMessage
import com.spatialforge.gittrainer.shared.core.essentials.resources.CoreStringProvider
import com.spatialforge.gittrainer.shared.core.essentials.resources.StringProviderStore
import javax.inject.Inject

class DefaultExceptionToMessageMapper @Inject constructor(
    private val stringProviderStore: StringProviderStore,
) : ExceptionToMessageMapper {
    override fun getLocalizedMessage(exception: Exception): String {
        return if (exception is WithLocalizedMessage) {
            exception.getLocalizedErrorMessage(stringProviderStore)
        } else {
            stringProviderStore<CoreStringProvider>().unknownErrorMessage
        }
    }
}
