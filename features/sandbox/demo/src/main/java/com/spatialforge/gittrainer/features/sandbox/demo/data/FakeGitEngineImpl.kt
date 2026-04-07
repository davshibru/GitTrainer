package com.spatialforge.gittrainer.features.sandbox.demo.data

import com.spatialforge.gittrainer.features.sandbox.domain.GitBranch
import com.spatialforge.gittrainer.features.sandbox.domain.GitCommit
import com.spatialforge.gittrainer.features.sandbox.domain.GitEngineApi
import com.spatialforge.gittrainer.features.sandbox.domain.GitGraphState
import javax.inject.Inject

class FakeGitEngineImpl @Inject constructor() : GitEngineApi {
    override fun getGraphState(): GitGraphState =
        GitGraphState(
            branches = listOf(
                GitBranch(name = "main", headCommitId = "c3"),
                GitBranch(name = "feature/login", headCommitId = "c2"),
            ),
            commits = listOf(
                GitCommit(
                    id = "c3",
                    message = "Merge feature/login into main",
                    author = "Demo Bot",
                    parentIds = listOf("c1", "c2"),
                    branchName = "main",
                ),
                GitCommit(
                    id = "c2",
                    message = "Add login screen",
                    author = "Demo Bot",
                    parentIds = listOf("c1"),
                    branchName = "feature/login",
                ),
                GitCommit(
                    id = "c1",
                    message = "Initial sandbox commit",
                    author = "Demo Bot",
                    parentIds = emptyList(),
                    branchName = "main",
                ),
            ),
            currentBranchName = "main",
        )
}
