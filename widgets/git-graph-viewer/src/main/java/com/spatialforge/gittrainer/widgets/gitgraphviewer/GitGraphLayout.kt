package com.spatialforge.gittrainer.widgets.gitgraphviewer

import androidx.compose.ui.geometry.Offset

data class GitGraphCommit(
    val id: String,
    val parentIds: List<String>,
    val generation: Int,
    val branchName: String,
    val message: String,
)

data class GitGraphNode(
    val commit: GitGraphCommit,
    val laneIndex: Int,
    val center: Offset,
)

data class GitGraphEdge(
    val child: GitGraphNode,
    val parent: GitGraphNode,
)

data class GitGraphLayout(
    val nodes: List<GitGraphNode>,
    val edges: List<GitGraphEdge>,
    val laneCount: Int,
)

fun calculateGitGraphLayout(
    commits: List<GitGraphCommit>,
    laneSpacingPx: Float,
    rowSpacingPx: Float,
    horizontalPaddingPx: Float,
    verticalPaddingPx: Float,
): GitGraphLayout {
    if (commits.isEmpty()) {
        return GitGraphLayout(nodes = emptyList(), edges = emptyList(), laneCount = 0)
    }

    val commitsById = commits.associateBy(GitGraphCommit::id)
    val maxGeneration = commits.maxOf(GitGraphCommit::generation)
    val activeLanes = mutableListOf<String?>()
    val nodesById = linkedMapOf<String, GitGraphNode>()
    var maxLaneIndex = 0

    commits
        .sortedWith(
            compareByDescending<GitGraphCommit> { it.generation }
                .thenBy { it.branchName }
                .thenBy { it.id },
        )
        .forEach { commit ->
            val laneIndex = findLaneForCommit(activeLanes, commit.id)
            activeLanes[laneIndex] = commit.id
            maxLaneIndex = maxOf(maxLaneIndex, laneIndex)

            // A larger generation is newer, so subtracting from maxGeneration keeps descendants
            // visually higher and pushes ancestors lower on the Y axis.
            val y = verticalPaddingPx + (maxGeneration - commit.generation) * rowSpacingPx
            val x = horizontalPaddingPx + laneIndex * laneSpacingPx

            nodesById[commit.id] = GitGraphNode(
                commit = commit,
                laneIndex = laneIndex,
                center = Offset(x = x, y = y),
            )

            // Active lanes are updated top-to-bottom: after a commit is placed, its parents
            // become the commits expected on those lanes further down the graph.
            updateActiveLanes(
                activeLanes = activeLanes,
                currentLane = laneIndex,
                parentIds = commit.parentIds.filter(commitsById::containsKey),
            )
            trimInactiveTail(activeLanes)
            maxLaneIndex = maxOf(maxLaneIndex, activeLanes.lastIndex)
        }

    val edges = buildList {
        nodesById.values.forEach { child ->
            child.commit.parentIds.forEach { parentId ->
                val parent = nodesById[parentId] ?: return@forEach
                add(GitGraphEdge(child = child, parent = parent))
            }
        }
    }

    return GitGraphLayout(
        nodes = nodesById.values.toList(),
        edges = edges,
        laneCount = maxLaneIndex + 1,
    )
}

private fun findLaneForCommit(activeLanes: MutableList<String?>, commitId: String): Int {
    val existingLane = activeLanes.indexOf(commitId)
    if (existingLane != -1) {
        return existingLane
    }

    val emptyLane = activeLanes.indexOfFirst { it == null }
    if (emptyLane != -1) {
        return emptyLane
    }

    activeLanes += null
    return activeLanes.lastIndex
}

private fun updateActiveLanes(
    activeLanes: MutableList<String?>,
    currentLane: Int,
    parentIds: List<String>,
) {
    if (parentIds.isEmpty()) {
        activeLanes[currentLane] = null
        return
    }

    placeParentOrReleaseLane(
        activeLanes = activeLanes,
        laneIndex = currentLane,
        parentId = parentIds.first(),
    )

    parentIds.drop(1).forEach { parentId ->
        if (activeLanes.indexOf(parentId) != -1) {
            return@forEach
        }

        // Merge parents and newly opened side branches are assigned to the closest free lane
        // near the current branch, which keeps branch transitions compact and avoids overlap.
        val parentLane = findNearestFreeLane(activeLanes, currentLane)
        activeLanes[parentLane] = parentId
    }
}

private fun placeParentOrReleaseLane(
    activeLanes: MutableList<String?>,
    laneIndex: Int,
    parentId: String,
) {
    val existingLane = activeLanes.indexOf(parentId)
    if (existingLane != -1 && existingLane != laneIndex) {
        activeLanes[laneIndex] = null
    } else {
        activeLanes[laneIndex] = parentId
    }
}

private fun findNearestFreeLane(activeLanes: MutableList<String?>, fromLane: Int): Int {
    var distance = 1
    while (distance <= activeLanes.size) {
        val right = fromLane + distance
        if (right >= activeLanes.size) {
            activeLanes += null
            return activeLanes.lastIndex
        }
        if (activeLanes[right] == null) {
            return right
        }

        val left = fromLane - distance
        if (left >= 0 && activeLanes[left] == null) {
            return left
        }

        distance++
    }

    activeLanes += null
    return activeLanes.lastIndex
}

private fun trimInactiveTail(activeLanes: MutableList<String?>) {
    while (activeLanes.isNotEmpty() && activeLanes.last() == null) {
        activeLanes.removeAt(activeLanes.lastIndex)
    }
}
