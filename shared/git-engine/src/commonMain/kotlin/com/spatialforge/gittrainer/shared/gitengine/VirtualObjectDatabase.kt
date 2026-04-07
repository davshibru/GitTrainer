package com.spatialforge.gittrainer.shared.gitengine

class VirtualObjectDatabase {
    private val objects: MutableMap<String, GitObject> = mutableMapOf()

    val size: Int
        get() = objects.size

    fun saveObject(gitObject: GitObject): String {
        val hash = HashGenerator.sha1(gitObject.toGitPayload())
        val objectToStore = when (gitObject) {
            is GitCommit -> gitObject.copy(hash = hash)
            is GitTree -> gitObject
            is GitBlob -> gitObject
        }

        objects[hash] = objectToStore
        return hash
    }

    fun saveCommit(commit: GitCommit): GitCommit {
        val hash = saveObject(commit)
        return requireNotNull(getCommit(hash))
    }

    fun saveTree(tree: GitTree): String = saveObject(tree)

    fun saveBlob(blob: GitBlob): String = saveObject(blob)

    fun getObject(hash: String): GitObject? = objects[hash]

    fun getCommit(hash: String): GitCommit? = getObject(hash) as? GitCommit

    fun getTree(hash: String): GitTree? = getObject(hash) as? GitTree

    fun getBlob(hash: String): GitBlob? = getObject(hash) as? GitBlob

    fun contains(hash: String): Boolean = hash in objects

    private fun GitObject.toGitPayload(): String {
        val content = canonicalContent()
        return "$typeName ${content.encodeToByteArray().size}\u0000$content"
    }
}
