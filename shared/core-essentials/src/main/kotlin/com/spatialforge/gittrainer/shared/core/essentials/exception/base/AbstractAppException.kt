package com.spatialforge.gittrainer.shared.core.essentials.exception.base

abstract class AbstractAppException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)
