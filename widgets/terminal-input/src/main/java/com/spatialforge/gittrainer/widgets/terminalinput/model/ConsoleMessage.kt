package com.spatialforge.gittrainer.widgets.terminalinput.model

data class ConsoleMessage(
    val text: String,
    val type: ConsoleMessageType,
)

enum class ConsoleMessageType {
    COMMAND,
    SUCCESS,
    ERROR,
    INFO,
}
