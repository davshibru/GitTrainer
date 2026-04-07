package com.spatialforge.gittrainer.widgets.terminalinput.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

@Composable
fun TerminalInputField(
    value: String,
    onValueChange: (String) -> Unit,
    onExecuteCommand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val terminalTextStyle = MaterialTheme.typography.bodyMedium.copy(
        color = colorScheme.onSurface,
        fontFamily = FontFamily.Monospace,
    )
    val prompt = buildAnnotatedString {
        withStyle(SpanStyle(color = colorScheme.primary)) {
            append("~/project ")
        }
        withStyle(SpanStyle(color = colorScheme.tertiary)) {
            append("$ ")
        }
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.Enter) {
                    onExecuteCommand()
                    true
                } else {
                    false
                }
            },
        textStyle = terminalTextStyle,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onExecuteCommand() }),
        cursorBrush = SolidColor(colorScheme.primary),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .background(color = colorScheme.surface)
                    .border(width = 1.dp, color = colorScheme.outline)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = prompt,
                    style = terminalTextStyle,
                )
                Box(modifier = Modifier.weight(1f)) {
                    innerTextField()
                }
            }
        },
    )
}
