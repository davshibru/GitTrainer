package com.spatialforge.gittrainer.features.sandbox.demo.data

import com.spatialforge.gittrainer.features.sandbox.domain.GitCommandResult
import com.spatialforge.gittrainer.features.sandbox.domain.GitBranch
import com.spatialforge.gittrainer.features.sandbox.domain.GitCommit
import com.spatialforge.gittrainer.features.sandbox.domain.GitEngineApi
import com.spatialforge.gittrainer.features.sandbox.domain.GitGraphState
import javax.inject.Inject

class FakeGitEngineImpl @Inject constructor() : GitEngineApi {
    private var currentBranchName = "main"
    private val commits = mutableListOf(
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
    )
    private val branches = linkedMapOf(
        "main" to "c3",
        "feature/login" to "c2",
    )

    override fun getGraphState(): GitGraphState = snapshot()

    override fun execute(command: String): GitCommandResult {
        val tokens = command.removePrefix("git ").trim().split(Regex("\\s+")).filter(String::isNotBlank)
        if (tokens.isEmpty()) {
            return GitCommandResult.Error("Command is empty.")
        }

        return when (tokens.first()) {
            "status" -> success("On branch $currentBranchName. Working tree clean.")
            "log" -> success(commits.joinToString(separator = "\n") { "${it.id} ${it.message}" })
            "branch" -> executeBranch(tokens)
            "checkout", "switch" -> executeCheckout(tokens)
            "commit" -> executeCommit(command)
            else -> GitCommandResult.Error("git: '${tokens.first()}' is not a supported sandbox command.")
        }
    }

    private fun executeBranch(tokens: List<String>): GitCommandResult {
        if (tokens.size == 1) {
            val message = branches.keys.joinToString(separator = "\n") { branchName ->
                if (branchName == currentBranchName) "* $branchName" else "  $branchName"
            }
            return success(message)
        }

        val branchName = tokens[1]
        if (branchName in branches) {
            return GitCommandResult.Error("fatal: branch '$branchName' already exists.")
        }

        branches[branchName] = branches.getValue(currentBranchName)
        return success("Created branch '$branchName'.")
    }

    private fun executeCheckout(tokens: List<String>): GitCommandResult {
        val branchName = when {
            tokens.size >= 3 && tokens[1] == "-b" -> tokens[2]
            tokens.size >= 2 -> tokens[1]
            else -> return GitCommandResult.Error("fatal: branch name is required.")
        }

        if (tokens.getOrNull(1) == "-b") {
            if (branchName in branches) {
                return GitCommandResult.Error("fatal: branch '$branchName' already exists.")
            }
            branches[branchName] = branches.getValue(currentBranchName)
        } else if (branchName !in branches) {
            return GitCommandResult.Error("fatal: branch '$branchName' not found.")
        }

        currentBranchName = branchName
        return success("Switched to branch '$branchName'.")
    }

    private fun executeCommit(command: String): GitCommandResult {
        val message = Regex("""-m\s+(?:"([^"]+)"|'([^']+)'|(.+))""")
            .find(command)
            ?.let { match -> match.groupValues.drop(1).first(String::isNotBlank).trim() }
            ?: "Sandbox commit ${commits.size + 1}"
        val parentId = branches.getValue(currentBranchName)
        val commitId = "c${commits.size + 1}"
        val commit = GitCommit(
            id = commitId,
            message = message,
            author = "Demo Bot",
            parentIds = listOf(parentId),
            branchName = currentBranchName,
        )

        commits.add(0, commit)
        branches[currentBranchName] = commitId
        return success("[$currentBranchName $commitId] $message")
    }

    private fun success(message: String): GitCommandResult.Success =
        GitCommandResult.Success(
            message = message,
            graphState = snapshot(),
        )

    private fun snapshot(): GitGraphState =
        GitGraphState(
            branches = listOf(
                *branches.map { (name, headCommitId) ->
                    GitBranch(name = name, headCommitId = headCommitId)
                }.toTypedArray(),
            ),
            commits = commits.toList(),
            currentBranchName = currentBranchName,
        )
}
