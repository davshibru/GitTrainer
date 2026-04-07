package com.spatialforge.gittrainer.widgets.terminalinput.model

data class TerminalState(
    val history: List<ConsoleMessage> = emptyList(),
    val currentInput: String = "",
    val availableSuggestions: List<String> = emptyList(),
)
