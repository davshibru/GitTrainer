package com.spatialforge.gittrainer.domain.gitengine

data class Repository(
    val blobs: Map<String, Blob> = emptyMap(),
    val trees: Map<String, Tree> = emptyMap(),
    val commits: Map<String, Commit> = emptyMap(),
    val branches: Map<String, String> = emptyMap(),
    val head: HeadState = HeadState.Attached("main"),
) {
    fun currentCommitId(): String? = when (head) {
        is HeadState.Attached -> branches[head.branchName]
        is HeadState.Detached -> head.commitId
    }
}

sealed interface HeadState {
    data class Attached(
        val branchName: String,
    ) : HeadState

    data class Detached(
        val commitId: String,
    ) : HeadState
}
