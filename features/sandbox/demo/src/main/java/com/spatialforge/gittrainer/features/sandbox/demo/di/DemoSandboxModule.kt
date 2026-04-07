package com.spatialforge.gittrainer.features.sandbox.demo.di

import com.spatialforge.gittrainer.features.sandbox.demo.data.FakeGitEngineImpl
import com.spatialforge.gittrainer.features.sandbox.domain.GitEngineApi
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DemoSandboxModule {
    @Binds
    @Singleton
    abstract fun bindGitEngine(impl: FakeGitEngineImpl): GitEngineApi
}
