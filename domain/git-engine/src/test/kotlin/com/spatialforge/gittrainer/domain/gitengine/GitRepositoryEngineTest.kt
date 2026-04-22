package com.spatialforge.gittrainer.domain.gitengine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GitRepositoryEngineTest {
    private val engine = GitRepositoryEngine()

    @Test
    fun `initialize creates repository attached to main branch without commits`() {
        val repository = engine.initialize()

        assertEquals(HeadState.Attached("main"), repository.head)
        assertTrue(repository.commits.isEmpty())
        assertEquals(null, repository.currentCommitId())
    }

    @Test
    fun `commit updates current attached branch and stores parent history`() {
        val repository = engine.initialize()
        val rootTree = Tree(id = "tree-1")
        val changedTree = Tree(id = "tree-2")

        val afterFirstCommit = engine.commit(
            repository = engine.addTree(repository, rootTree),
            commitId = "commit-1",
            treeId = rootTree.id,
            message = "Initial commit",
        )
        val afterSecondCommit = engine.commit(
            repository = engine.addTree(afterFirstCommit, changedTree),
            commitId = "commit-2",
            treeId = changedTree.id,
            message = "Second commit",
        )

        assertEquals("commit-2", afterSecondCommit.branches["main"])
        assertEquals(listOf("commit-1"), afterSecondCommit.commits.getValue("commit-2").parents)
    }

    @Test
    fun `createBranch uses current commit and checkoutBranch attaches HEAD`() {
        val repository = repositoryWithSingleCommit()

        val withBranch = engine.createBranch(repository, branchName = "feature/graph")
        val checkedOut = engine.checkoutBranch(withBranch, branchName = "feature/graph")

        assertEquals("commit-1", withBranch.branches["feature/graph"])
        assertEquals(HeadState.Attached("feature/graph"), checkedOut.head)
    }

    @Test
    fun `checkoutCommit detaches HEAD and commit from detached head keeps branch untouched`() {
        val repository = repositoryWithSingleCommit()
        val detached = engine.checkoutCommit(repository, commitId = "commit-1")
        val nextTree = Tree(id = "tree-2")
        val afterDetachedCommit = engine.commit(
            repository = engine.addTree(detached, nextTree),
            commitId = "commit-2",
            treeId = nextTree.id,
            message = "Detached experiment",
        )

        assertEquals(HeadState.Detached("commit-2"), afterDetachedCommit.head)
        assertEquals("commit-1", afterDetachedCommit.branches["main"])
    }

    @Test
    fun `log returns commits from HEAD following first parent chain`() {
        val repository = repositoryWithTwoCommits()

        val commits = engine.log(repository)

        assertEquals(listOf("commit-2", "commit-1"), commits.map(Commit::id))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `addTree fails when referenced blob does not exist`() {
        val repository = engine.initialize()
        val tree = Tree(
            id = "tree-1",
            entries = mapOf(
                "README.md" to TreeEntry.BlobRef("blob-missing"),
            ),
        )

        engine.addTree(repository, tree)
    }

    private fun repositoryWithSingleCommit(): Repository {
        val repository = engine.initialize()
        val tree = Tree(id = "tree-1")

        return engine.commit(
            repository = engine.addTree(repository, tree),
            commitId = "commit-1",
            treeId = tree.id,
            message = "Initial commit",
        )
    }

    private fun repositoryWithTwoCommits(): Repository {
        val initial = repositoryWithSingleCommit()
        val secondTree = Tree(id = "tree-2")

        return engine.commit(
            repository = engine.addTree(initial, secondTree),
            commitId = "commit-2",
            treeId = secondTree.id,
            message = "Second commit",
        )
    }
}
