package com.spatialforge.gittrainer.shared.core.android.resources

import android.content.Context
import com.spatialforge.gittrainer.shared.core.android.R
import com.spatialforge.gittrainer.shared.core.essentials.resources.CoreStringProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class CoreStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CoreStringProvider {
    override val connectionErrorMessage: String
        get() = context.getString(R.string.connection_error_message)

    override val unknownErrorMessage: String
        get() = context.getString(R.string.unknown_error_message)

    override val invalidBackendResponseMessage: String
        get() = context.getString(R.string.invalid_response_from_the_remote_server)

    override fun backendErrorMessage(code: Int, backendMessage: String): String {
        return context.getString(R.string.backend_error_message, code, backendMessage)
    }
}
