package com.spatialforge.gittrainer.shared.core.android.exception

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.res.stringResource
import com.spatialforge.gittrainer.shared.core.android.R
import com.spatialforge.gittrainer.shared.core.essentials.exception.ExceptionHandler
import com.spatialforge.gittrainer.shared.core.essentials.exception.mapper.ExceptionToMessageMapper
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class AndroidExceptionHandler @Inject constructor(
    private val exceptionToMessageMapper: ExceptionToMessageMapper,
) : ExceptionHandler {
    private val errorMessageState = mutableStateOf<String?>(null)

    override fun handleException(exception: Exception) {
        errorMessageState.value = exceptionToMessageMapper.getLocalizedMessage(exception)
    }

    @Composable
    fun ErrorDialog() {
        errorMessageState.value?.let { message ->
            AlertDialog(
                onDismissRequest = { errorMessageState.value = null },
                confirmButton = {
                    TextButton(
                        onClick = { errorMessageState.value = null },
                    ) {
                        Text(text = stringResource(R.string.ok))
                    }
                },
                title = {
                    Text(text = stringResource(R.string.error))
                },
                text = {
                    Text(text = message)
                },
            )
        }
    }
}
