package com.spatialforge.gittrainer.domain.gitengine

class GitRepositoryEngine {
    fun initialize(defaultBranch: String = DEFAULT_BRANCH): Repository {
        return Repository(
            head = HeadState.Attached(defaultBranch),
        )
    }

    fun addBlob(repository: Repository, blob: Blob): Repository {
        require(blob.id !in repository.blobs) { "Blob '${blob.id}' already exists." }

        return repository.copy(
            blobs = repository.blobs + (blob.id to blob),
        )
    }

    fun addTree(repository: Repository, tree: Tree): Repository {
        require(tree.id !in repository.trees) { "Tree '${tree.id}' already exists." }
        validateTreeEntries(repository, tree)

        return repository.copy(
            trees = repository.trees + (tree.id to tree),
        )
    }

    fun commit(
        repository: Repository,
        commitId: String,
        treeId: String,
        message: String,
    ): Repository {
        require(commitId !in repository.commits) { "Commit '$commitId' already exists." }
        require(treeId in repository.trees) { "Tree '$treeId' must exist before commit." }

        val parentCommitId = repository.currentCommitId()
        val commit = Commit(
            id = commitId,
            treeId = treeId,
            parents = listOfNotNull(parentCommitId),
            message = message,
        )

        val commits = repository.commits + (commitId to commit)
        return when (val head = repository.head) {
            is HeadState.Attached -> repository.copy(
                commits = commits,
                branches = repository.branches + (head.branchName to commitId),
            )

            is HeadState.Detached -> repository.copy(
                commits = commits,
                head = HeadState.Detached(commitId),
            )
        }
    }

    fun createBranch(
        repository: Repository,
        branchName: String,
        fromCommitId: String = repository.currentCommitId()
            ?: error("Cannot create branch '$branchName' without a current commit."),
    ): Repository {
        require(branchName !in repository.branches) { "Branch '$branchName' already exists." }
        require(fromCommitId in repository.commits) {
            "Commit '$fromCommitId' must exist before branch creation."
        }

        return repository.copy(
            branches = repository.branches + (branchName to fromCommitId),
        )
    }

    fun checkoutBranch(repository: Repository, branchName: String): Repository {
        require(branchName in repository.branches) { "Branch '$branchName' does not exist." }

        return repository.copy(
            head = HeadState.Attached(branchName),
        )
    }

    fun checkoutCommit(repository: Repository, commitId: String): Repository {
        require(commitId in repository.commits) { "Commit '$commitId' does not exist." }

        return repository.copy(
            head = HeadState.Detached(commitId),
        )
    }

    fun log(repository: Repository, fromCommitId: String? = repository.currentCommitId()): List<Commit> {
        val startCommitId = fromCommitId ?: return emptyList()
        require(startCommitId in repository.commits) { "Commit '$startCommitId' does not exist." }

        val commits = mutableListOf<Commit>()
        var currentCommitId: String? = startCommitId

        while (currentCommitId != null) {
            val commit = repository.commits.getValue(currentCommitId)
            commits += commit
            currentCommitId = commit.parents.firstOrNull()
        }

        return commits
    }

    private fun validateTreeEntries(repository: Repository, tree: Tree) {
        tree.entries.forEach { (_, entry) ->
            when (entry) {
                is TreeEntry.BlobRef -> require(entry.targetId in repository.blobs) {
                    "Blob '${entry.targetId}' must exist before tree '${tree.id}' is added."
                }

                is TreeEntry.TreeRef -> require(entry.targetId in repository.trees) {
                    "Tree '${entry.targetId}' must exist before tree '${tree.id}' is added."
                }
            }
        }
    }

    companion object {
        const val DEFAULT_BRANCH = "main"
    }
}
