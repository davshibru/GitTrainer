package com.spatialforge.gittrainer.shared.core.essentials.exception

import com.spatialforge.gittrainer.shared.core.essentials.exception.base.AbstractCoreAppException
import com.spatialforge.gittrainer.shared.core.essentials.resources.CoreStringProvider

class InvalidBackendResponseException(
    cause: Throwable,
) : AbstractCoreAppException("Can't parse server response", cause) {
    override fun getLocalizedErrorMessage(stringProvider: CoreStringProvider): String {
        return stringProvider.invalidBackendResponseMessage
    }
}
