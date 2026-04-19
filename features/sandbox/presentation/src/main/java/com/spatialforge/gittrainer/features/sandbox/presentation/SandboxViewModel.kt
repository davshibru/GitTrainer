package com.spatialforge.gittrainer.features.sandbox.presentation

import com.spatialforge.gittrainer.features.sandbox.domain.GitCommandResult
import com.spatialforge.gittrainer.features.sandbox.domain.GitEngineApi
import com.spatialforge.gittrainer.features.sandbox.domain.GitGraphState
import com.spatialforge.gittrainer.shared.core.presentation.WithInitCallBack
import com.spatialforge.gittrainer.shared.core.presentation.WithMviState
import com.spatialforge.gittrainer.shared.core.presentation.base.AbstractViewModel
import com.spatialforge.gittrainer.widgets.gitgraphviewer.GitGraphCommit
import com.spatialforge.gittrainer.widgets.terminalinput.model.ConsoleMessage
import com.spatialforge.gittrainer.widgets.terminalinput.model.ConsoleMessageType
import com.spatialforge.gittrainer.widgets.terminalinput.model.TerminalState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class SandboxState(
    val graphState: List<GitGraphCommit> = emptyList(),
    val terminalState: TerminalState = TerminalState(
        availableSuggestions = SandboxCommandSuggestions,
    ),
)

private val SandboxCommandSuggestions = listOf(
    "status",
    "branch",
    "checkout main",
    "checkout -b feature/demo",
    "commit -m \"Update sandbox\"",
    "log",
)

@HiltViewModel
class SandboxViewModel @Inject constructor(
    private val gitEngine: GitEngineApi,
) : AbstractViewModel(),
    WithMviState<SandboxState>,
    WithInitCallBack {

    private val _stateFlow = MutableStateFlow(SandboxState())
    val stateFlow: StateFlow<SandboxState> = _stateFlow

    override suspend fun onInitialized() {
        _stateFlow.update { state ->
            state.copy(
                graphState = gitEngine.getGraphState().toCanvasState(),
                terminalState = state.terminalState.appendInfo("Sandbox ready. Type a Git command."),
            )
        }
    }

    fun onCommandEntered(cmd: String) {
        val command = cmd.trim()
        if (command.isEmpty()) return

        _stateFlow.update { state ->
            state.copy(
                terminalState = state.terminalState.appendCommand(command),
            )
        }

        launch {
            when (val result = runCatching { gitEngine.execute(command) }.getOrElse { error ->
                GitCommandResult.Error(error.message ?: "Command failed")
            }) {
                is GitCommandResult.Success -> {
                    _stateFlow.update { state ->
                        state.copy(
                            graphState = result.graphState.toCanvasState(),
                            terminalState = state.terminalState.appendSuccess(result.message),
                        )
                    }
                }

                is GitCommandResult.Error -> {
                    _stateFlow.update { state ->
                        state.copy(
                            terminalState = state.terminalState.appendError(result.message),
                        )
                    }
                }
            }
        }
    }
}

private fun GitGraphState.toCanvasState(): List<GitGraphCommit> =
    commits.mapIndexed { index, commit ->
        GitGraphCommit(
            id = commit.id,
            parentIds = commit.parentIds,
            generation = commits.lastIndex - index,
            branchName = commit.branchName,
            message = commit.message,
        )
    }

private fun TerminalState.appendCommand(command: String): TerminalState =
    appendMessage(
        ConsoleMessage(
            text = "$ $command",
            type = ConsoleMessageType.COMMAND,
        ),
    ).copy(currentInput = "")

private fun TerminalState.appendSuccess(message: String): TerminalState =
    appendMessage(
        ConsoleMessage(
            text = message,
            type = ConsoleMessageType.SUCCESS,
        ),
    )

private fun TerminalState.appendError(message: String): TerminalState =
    appendMessage(
        ConsoleMessage(
            text = message,
            type = ConsoleMessageType.ERROR,
        ),
    )

private fun TerminalState.appendInfo(message: String): TerminalState =
    appendMessage(
        ConsoleMessage(
            text = message,
            type = ConsoleMessageType.INFO,
        ),
    )

private fun TerminalState.appendMessage(message: ConsoleMessage): TerminalState =
    copy(history = history + message)
