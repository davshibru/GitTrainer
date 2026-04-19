package com.spatialforge.gittrainer.features.sandbox.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spatialforge.gittrainer.widgets.gitgraphviewer.GitGraphCanvas
import com.spatialforge.gittrainer.widgets.gitgraphviewer.GitGraphCommit
import com.spatialforge.gittrainer.widgets.terminalinput.model.ConsoleMessage
import com.spatialforge.gittrainer.widgets.terminalinput.model.ConsoleMessageType
import com.spatialforge.gittrainer.widgets.terminalinput.model.TerminalState
import com.spatialforge.gittrainer.widgets.terminalinput.ui.TerminalWidget

@Composable
fun SandboxScreen(
    viewModel: SandboxViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    SandboxContent(
        state = state,
        onCommand = viewModel::onCommandEntered,
        modifier = modifier,
    )
}

@Composable
private fun SandboxContent(
    state: SandboxState,
    onCommand: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                .sandboxGridBackground()
                .padding(24.dp),
        ) {
            GitGraphCanvas(
                commits = state.graphState,
                modifier = Modifier.fillMaxSize(),
            )
        }

        TerminalWidget(
            state = state.terminalState,
            onCommand = onCommand,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 220.dp, max = 320.dp)
                .clip(RoundedCornerShape(20.dp)),
        )
    }
}

private fun Modifier.sandboxGridBackground(
    gridSize: Dp = 24.dp,
    gridColor: Color = Color.White.copy(alpha = 0.08f),
): Modifier = drawBehind {
    val step = gridSize.toPx()
    val stroke = Stroke(width = 1.dp.toPx())

    var x = 0f
    while (x <= size.width) {
        drawLine(
            color = gridColor,
            start = Offset(x = x, y = 0f),
            end = Offset(x = x, y = size.height),
            strokeWidth = stroke.width,
        )
        x += step
    }

    var y = 0f
    while (y <= size.height) {
        drawLine(
            color = gridColor,
            start = Offset(x = 0f, y = y),
            end = Offset(x = size.width, y = y),
            strokeWidth = stroke.width,
        )
        y += step
    }
}

@Preview(showBackground = true, widthDp = 420, heightDp = 720)
@Composable
private fun SandboxScreenPreview() {
    MaterialTheme {
        Surface {
            SandboxContent(
                state = SandboxState(
                    graphState = listOf(
                        GitGraphCommit(
                            id = "c3",
                            parentIds = listOf("c1", "c2"),
                            generation = 2,
                            branchName = "main",
                            message = "Merge feature/login into main",
                        ),
                        GitGraphCommit(
                            id = "c2",
                            parentIds = listOf("c1"),
                            generation = 1,
                            branchName = "feature/login",
                            message = "Add login screen",
                        ),
                        GitGraphCommit(
                            id = "c1",
                            parentIds = emptyList(),
                            generation = 0,
                            branchName = "main",
                            message = "Initial sandbox commit",
                        ),
                    ),
                    terminalState = TerminalState(
                        history = listOf(
                            ConsoleMessage(
                                text = "Sandbox ready. Type a Git command.",
                                type = ConsoleMessageType.INFO,
                            ),
                            ConsoleMessage(
                                text = "$ status",
                                type = ConsoleMessageType.COMMAND,
                            ),
                            ConsoleMessage(
                                text = "On branch main. Working tree clean.",
                                type = ConsoleMessageType.SUCCESS,
                            ),
                        ),
                        availableSuggestions = listOf("status", "branch", "commit -m \"Update sandbox\""),
                    ),
                ),
                onCommand = {},
            )
        }
    }
}
