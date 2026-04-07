package com.spatialforge.gittrainer.features.sandbox.domain

interface GitEngineApi {
    fun getGraphState(): GitGraphState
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
