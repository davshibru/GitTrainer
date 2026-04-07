package com.spatialforge.gittrainer.shared.core.presentation

import com.spatialforge.gittrainer.shared.core.essentials.logger.Logger
import com.spatialforge.gittrainer.shared.core.presentation.base.ViewModelMixin
import kotlinx.coroutines.launch
import javax.inject.Inject

interface WithInitCallBack : ViewModelMixin {
    @Inject
    fun initializeViewModel(
        logger: Logger,
    ) {
        logger.d("ViewModel '${this::class.simpleName}' is initialized")
        coroutineScope.launch {
            if (this@WithInitCallBack is WithCommonDependencies) {
                awaitDependencies()
            }
            onInitialized()
        }
    }

    suspend fun onInitialized()
}
