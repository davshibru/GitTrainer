package com.spatialforge.gittrainer.shared.gitengine

sealed interface GitObject {
    val typeName: String

    fun canonicalContent(): String
}

data class GitCommit(
    val hash: String = "",
    val message: String,
    val parentHashes: List<String> = emptyList(),
    val author: String,
    val timestamp: Long,
    val treeHash: String? = null,
) : GitObject {
    override val typeName: String = "commit"

    override fun canonicalContent(): String = buildString {
        treeHash?.let { appendLine("tree $it") }
        parentHashes.forEach { appendLine("parent $it") }
        appendLine("author $author")
        appendLine("timestamp $timestamp")
        appendLine()
        append(message)
    }
}

data class GitTree(
    val entries: Map<String, GitTreeEntry> = emptyMap(),
) : GitObject {
    override val typeName: String = "tree"

    override fun canonicalContent(): String =
        entries.entries
            .sortedBy { it.key }
            .joinToString(separator = "\n") { (path, entry) ->
                "${entry.typeName} ${entry.hash} $path"
            }
}

sealed interface GitTreeEntry {
    val typeName: String
    val hash: String

    data class Blob(override val hash: String) : GitTreeEntry {
        override val typeName: String = "blob"
    }

    data class Tree(override val hash: String) : GitTreeEntry {
        override val typeName: String = "tree"
    }
}

data class GitBlob(
    val content: String,
) : GitObject {
    override val typeName: String = "blob"

    override fun canonicalContent(): String = content
}

sealed class HeadState {
    data class Attached(val branch: String) : HeadState()

    data class Detached(val hash: String) : HeadState()
}
