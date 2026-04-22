package com.spatialforge.gittrainer.domain.gitengine

data class Blob(
    val id: String,
    val content: String,
    val kind: BlobKind = BlobKind.Dummy,
)

enum class BlobKind {
    Dummy,
    Real,
}
