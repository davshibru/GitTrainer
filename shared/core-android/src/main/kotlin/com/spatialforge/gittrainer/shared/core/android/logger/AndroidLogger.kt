package com.spatialforge.gittrainer.shared.core.android.logger

import com.spatialforge.gittrainer.shared.core.essentials.logger.Logger
import timber.log.Timber
import javax.inject.Inject

class AndroidLogger @Inject constructor() : Logger {
    override fun d(message: String) {
        Timber.d(message)
    }

    override fun e(exception: Exception, message: String) {
        Timber.e(exception, message)
    }
}
