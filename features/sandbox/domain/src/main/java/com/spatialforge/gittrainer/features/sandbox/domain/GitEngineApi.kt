package com.spatialforge.gittrainer.features.sandbox.domain

interface GitEngineApi {
    fun getGraphState(): GitGraphState

    fun execute(command: String): GitCommandResult
}

sealed interface GitCommandResult {
    data class Success(
        val message: String,
        val graphState: GitGraphState,
    ) : GitCommandResult

    data class Error(
        val message: String,
    ) : GitCommandResult
}

data class GitGraphState(
    val branches: List<GitBranch>,
    val commits: List<GitCommit>,
    val currentBranchName: String,
)

data class GitBranch(
    val name: String,
    val headCommitId: String,
)

data class GitCommit(
    val id: String,
    val message: String,
    val author: String,
    val parentIds: List<String>,
    val branchName: String,
)
