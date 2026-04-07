package com.spatialforge.gittrainer.shared.gitengine

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class VirtualObjectDatabaseTest {
    @Test
    fun `database stores commit by generated hash`() {
        val database = VirtualObjectDatabase()
        val commit = GitCommit(
            message = "Initial commit",
            parentHashes = emptyList(),
            author = "David",
            timestamp = 1_775_548_800L,
        )

        val savedCommit = database.saveCommit(commit)
        val loadedCommit = database.getCommit(savedCommit.hash)

        assertNotNull(loadedCommit)
        assertEquals(savedCommit, loadedCommit)
        assertTrue(database.contains(savedCommit.hash))
        assertEquals(1, database.size)
    }

    @Test
    fun `same commit content is stored under stable hash`() {
        val database = VirtualObjectDatabase()
        val commit = GitCommit(
            message = "Add README",
            parentHashes = listOf("9f2e1d"),
            author = "David",
            timestamp = 1_775_548_900L,
            treeHash = "abc123",
        )

        val firstHash = database.saveCommit(commit).hash
        val secondHash = database.saveCommit(commit.copy(hash = "ignored-by-hasher")).hash

        assertEquals(firstHash, secondHash)
        assertEquals(1, database.size)
    }
}
