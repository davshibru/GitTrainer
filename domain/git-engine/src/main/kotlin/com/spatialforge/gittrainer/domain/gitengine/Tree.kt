package com.spatialforge.gittrainer.domain.gitengine

data class Tree(
    val id: String,
    val entries: Map<String, TreeEntry> = emptyMap(),
)

sealed interface TreeEntry {
    val targetId: String

    data class BlobRef(
        override val targetId: String,
    ) : TreeEntry

    data class TreeRef(
        override val targetId: String,
    ) : TreeEntry
}
