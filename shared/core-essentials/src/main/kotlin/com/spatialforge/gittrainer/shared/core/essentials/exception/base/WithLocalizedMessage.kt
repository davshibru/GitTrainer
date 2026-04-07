package com.spatialforge.gittrainer.shared.core.essentials.exception.base

import com.spatialforge.gittrainer.shared.core.essentials.resources.StringProviderStore

interface WithLocalizedMessage {
    fun getLocalizedErrorMessage(stringProvider: StringProviderStore): String
}
