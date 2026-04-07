package com.spatialforge.gittrainer.shared.core.essentials.exception

import com.spatialforge.gittrainer.shared.core.essentials.exception.base.AbstractCoreAppException
import com.spatialforge.gittrainer.shared.core.essentials.resources.CoreStringProvider

class ConnectionException(
    cause: Throwable? = null,
) : AbstractCoreAppException("Network error", cause) {
    override fun getLocalizedErrorMessage(stringProvider: CoreStringProvider): String {
        return stringProvider.connectionErrorMessage
    }
}
