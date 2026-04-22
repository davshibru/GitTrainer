package com.spatialforge.gittrainer.domain.gitengine

data class Commit(
    val id: String,
    val treeId: String,
    val parents: List<String>,
    val message: String,
)
