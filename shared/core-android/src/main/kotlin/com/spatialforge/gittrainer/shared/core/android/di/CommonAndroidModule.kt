package com.spatialforge.gittrainer.shared.core.android.di

import com.spatialforge.gittrainer.shared.core.android.logger.AndroidLogger
import com.spatialforge.gittrainer.shared.core.android.resources.CoreStringProviderImpl
import com.spatialforge.gittrainer.shared.core.essentials.exception.mapper.DefaultExceptionToMessageMapper
import com.spatialforge.gittrainer.shared.core.essentials.exception.mapper.ExceptionToMessageMapper
import com.spatialforge.gittrainer.shared.core.essentials.logger.Logger
import com.spatialforge.gittrainer.shared.core.essentials.resources.CoreStringProvider
import com.spatialforge.gittrainer.shared.core.essentials.resources.StringProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface CommonAndroidModule {
    @Binds
    @Singleton
    fun bindLogger(logger: AndroidLogger): Logger

    @Binds
    @IntoMap
    @ClassKey(CoreStringProvider::class)
    fun bindCoreStringProvider(impl: CoreStringProviderImpl): StringProvider

    @Binds
    @Singleton
    fun bindExceptionToMessageMapper(
        impl: DefaultExceptionToMessageMapper,
    ): ExceptionToMessageMapper
}
