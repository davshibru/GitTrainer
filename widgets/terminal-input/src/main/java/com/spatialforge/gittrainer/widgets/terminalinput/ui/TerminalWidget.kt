package com.spatialforge.gittrainer.widgets.terminalinput.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.spatialforge.gittrainer.widgets.terminalinput.model.ConsoleMessage
import com.spatialforge.gittrainer.widgets.terminalinput.model.ConsoleMessageType
import com.spatialforge.gittrainer.widgets.terminalinput.model.TerminalState

@Composable
fun TerminalWidget(
    state: TerminalState,
    onCommand: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var inputValue by remember { mutableStateOf(state.currentInput) }

    LaunchedEffect(state.currentInput) {
        inputValue = state.currentInput
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(state.history) { message ->
                ConsoleMessageItem(message = message)
            }
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
            items(state.availableSuggestions) { suggestion ->
                AssistChip(
                    onClick = { inputValue = suggestion },
                    label = {
                        Text(
                            text = suggestion,
                            fontFamily = FontFamily.Monospace,
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.primary,
                    ),
                    border = AssistChipDefaults.assistChipBorder(
                        enabled = true,
                        borderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
            }
        }

        TerminalInputField(
            value = inputValue,
            onValueChange = { inputValue = it },
            onExecuteCommand = {
                val command = inputValue.trim()
                if (command.isNotEmpty()) {
                    onCommand(command)
                    inputValue = ""
                }
            },
        )
    }
}

@Composable
private fun ConsoleMessageItem(
    message: ConsoleMessage,
    modifier: Modifier = Modifier,
) {
    Text(
        text = message.text,
        modifier = modifier.fillMaxWidth(),
        color = message.type.consoleColor(),
        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
    )
}

@Composable
private fun ConsoleMessageType.consoleColor(): Color {
    val colorScheme = MaterialTheme.colorScheme
    return when (this) {
        ConsoleMessageType.COMMAND -> colorScheme.tertiary
        ConsoleMessageType.SUCCESS -> colorScheme.primary
        ConsoleMessageType.ERROR -> colorScheme.error
        ConsoleMessageType.INFO -> colorScheme.onSurfaceVariant
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF050805)
@Composable
private fun TerminalWidgetPreview() {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Color(0xFF050805),
            surface = Color(0xFF081008),
            surfaceVariant = Color(0xFF101A10),
            onSurface = Color(0xFFE5FFE5),
            onSurfaceVariant = Color(0xFF90A890),
            primary = Color(0xFF39FF14),
            tertiary = Color(0xFFFFD166),
            error = Color(0xFFFF4D6D),
            outline = Color(0xFF1F6F35),
        ),
    ) {
        Surface {
            TerminalWidget(
                state = TerminalState(
                    history = listOf(
                        ConsoleMessage(
                            text = "~/project $ git status",
                            type = ConsoleMessageType.COMMAND,
                        ),
                        ConsoleMessage(
                            text = "On branch main. Working tree clean.",
                            type = ConsoleMessageType.SUCCESS,
                        ),
                        ConsoleMessage(
                            text = "hint: try git commit -m \"initial graph\"",
                            type = ConsoleMessageType.INFO,
                        ),
                        ConsoleMessage(
                            text = "fatal: not a git repository",
                            type = ConsoleMessageType.ERROR,
                        ),
                    ),
                    currentInput = "git checkout -b feature/terminal",
                    availableSuggestions = listOf("commit", "branch", "rebase", "status", "log"),
                ),
                onCommand = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
