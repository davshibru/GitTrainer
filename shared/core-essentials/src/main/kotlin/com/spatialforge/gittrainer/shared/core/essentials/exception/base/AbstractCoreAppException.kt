package com.spatialforge.gittrainer.shared.core.essentials.exception.base

import com.spatialforge.gittrainer.shared.core.essentials.resources.CoreStringProvider
import com.spatialforge.gittrainer.shared.core.essentials.resources.StringProviderStore

abstract class AbstractCoreAppException(
    message: String,
    cause: Throwable? = null,
) : AbstractAppException(message, cause), WithLocalizedMessage {
    override fun getLocalizedErrorMessage(stringProvider: StringProviderStore): String {
        return getLocalizedErrorMessage(stringProvider<CoreStringProvider>())
    }

    abstract fun getLocalizedErrorMessage(stringProvider: CoreStringProvider): String
}
