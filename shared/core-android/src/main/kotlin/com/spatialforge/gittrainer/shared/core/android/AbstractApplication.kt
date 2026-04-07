package com.spatialforge.gittrainer.shared.core.android

import android.app.Application
import com.spatialforge.gittrainer.shared.core.essentials.exception.mapper.ExceptionToMessageMapper
import com.spatialforge.gittrainer.shared.core.essentials.logger.Logger
import timber.log.Timber
import javax.inject.Inject

abstract class AbstractApplication : Application() {
    @Inject
    lateinit var logger: Logger

    @Inject
    lateinit var exceptionToMessageMapper: ExceptionToMessageMapper

    override fun onCreate() {
        super.onCreate()

        if (Timber.forest().isEmpty()) {
            Timber.plant(Timber.DebugTree())
        }

        Logger.set(logger)
        ExceptionToMessageMapper.set(exceptionToMessageMapper)
    }
}
