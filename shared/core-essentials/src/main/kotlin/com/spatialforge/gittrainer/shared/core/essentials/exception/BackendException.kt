package com.spatialforge.gittrainer.shared.core.essentials.exception

import com.spatialforge.gittrainer.shared.core.essentials.exception.base.AbstractCoreAppException
import com.spatialforge.gittrainer.shared.core.essentials.resources.CoreStringProvider

class BackendException(
    val code: Int = 400,
    val backendMessage: String = "",
    cause: Throwable? = null,
) : AbstractCoreAppException("Server error", cause) {
    override fun getLocalizedErrorMessage(stringProvider: CoreStringProvider): String {
        return stringProvider.backendErrorMessage(code, backendMessage)
    }
}
