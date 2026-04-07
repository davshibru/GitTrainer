package com.spatialforge.gittrainer.shared.core.essentials.exception

import com.spatialforge.gittrainer.shared.core.essentials.exception.base.AbstractAppException

class UnknownException(
    cause: Throwable,
) : AbstractAppException("Unknown exception", cause)
