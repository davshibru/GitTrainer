package com.spatialforge.gittrainer.features.sandbox.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.spatialforge.gittrainer.features.sandbox.domain.GitEngineApi
import com.spatialforge.gittrainer.features.sandbox.presentation.SandboxScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DemoMainActivity : ComponentActivity() {
    @Inject
    lateinit var gitEngine: GitEngineApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                Surface {
                    SandboxScreen(state = gitEngine.getGraphState())
                }
            }
        }
    }
}
