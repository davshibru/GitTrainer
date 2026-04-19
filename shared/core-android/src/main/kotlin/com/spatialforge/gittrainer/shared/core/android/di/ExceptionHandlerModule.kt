package com.spatialforge.gittrainer.shared.core.android.di

import com.spatialforge.gittrainer.shared.core.android.exception.AndroidExceptionHandler
import com.spatialforge.gittrainer.shared.core.essentials.exception.ExceptionHandler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent

@Module
@InstallIn(ActivityRetainedComponent::class)
interface ExceptionHandlerModule {
    @Binds
    fun bindExceptionHandler(impl: AndroidExceptionHandler): ExceptionHandler
}
