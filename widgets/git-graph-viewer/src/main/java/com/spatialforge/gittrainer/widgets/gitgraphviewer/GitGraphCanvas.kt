package com.spatialforge.gittrainer.widgets.gitgraphviewer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GitGraphCanvas(
    commits: List<GitGraphCommit>,
    modifier: Modifier = Modifier.fillMaxWidth(),
    laneSpacing: Dp = 64.dp,
    rowSpacing: Dp = 72.dp,
    nodeRadius: Dp = 7.dp,
    strokeWidth: Dp = 3.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 28.dp, vertical = 24.dp),
) {
    val branchColors = listOf(
        Color(0xFF7C3AED),
        Color(0xFF0EA5E9),
        Color(0xFF22C55E),
        Color(0xFFF97316),
        Color(0xFFEC4899),
    )
    val nodeBorderColor = MaterialTheme.colorScheme.surface
    val nodeShadowColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
    val generationSpan = commits
        .takeIf { it.isNotEmpty() }
        ?.let { items ->
            items.maxOf(GitGraphCommit::generation) - items.minOf(GitGraphCommit::generation)
        }
        ?: 0
    val minHeight = contentPadding.calculateTopPadding() +
        contentPadding.calculateBottomPadding() +
        nodeRadius * 2 +
        rowSpacing * generationSpan

    Box(
        modifier = modifier.heightIn(min = minHeight).drawWithCache {
            val layout = calculateGitGraphLayout(
                commits = commits,
                laneSpacingPx = laneSpacing.toPx(),
                rowSpacingPx = rowSpacing.toPx(),
                horizontalPaddingPx = contentPadding.calculateLeftPadding(layoutDirection).toPx(),
                verticalPaddingPx = contentPadding.calculateTopPadding().toPx(),
            )
            val nodeRadiusPx = nodeRadius.toPx()
            val strokeWidthPx = strokeWidth.toPx()
            val branchColorByName = layout.nodes
                .map { it.commit.branchName }
                .distinct()
                .withIndex()
                .associate { (index, branchName) ->
                    branchName to branchColors[index % branchColors.size]
                }
            val edgePaths = layout.edges.map { edge ->
                edge to createBezierBranchPath(
                    start = edge.child.center,
                    end = edge.parent.center,
                )
            }

            onDrawBehind {
                edgePaths.forEach { (edge, path) ->
                    drawPath(
                        path = path,
                        color = branchColorByName.getValue(edge.colorBranchName),
                        style = Stroke(
                            width = strokeWidthPx,
                            cap = StrokeCap.Round,
                        ),
                    )
                }

                layout.nodes.forEach { node ->
                    val color = branchColorByName.getValue(node.commit.branchName)
                    drawCircle(
                        color = nodeShadowColor,
                        radius = nodeRadiusPx + strokeWidthPx,
                        center = node.center + Offset(x = 0f, y = strokeWidthPx / 2f),
                    )
                    drawCircle(
                        color = nodeBorderColor,
                        radius = nodeRadiusPx + strokeWidthPx,
                        center = node.center,
                    )
                    drawCircle(
                        color = color,
                        radius = nodeRadiusPx,
                        center = node.center,
                    )
                }
            }
        },
    )
}

private val GitGraphEdge.colorBranchName: String
    get() = if (child.commit.parentIds.firstOrNull() == parent.commit.id) {
        child.commit.branchName
    } else {
        parent.commit.branchName
    }

private fun createBezierBranchPath(start: Offset, end: Offset): Path {
    val verticalDelta = end.y - start.y
    val controlOffsetY = verticalDelta * 0.58f

    // Both control points keep the same X as their nearest node. That makes the curve leave
    // and enter commits vertically, while the different X values smoothly absorb lane changes.
    val firstControl = Offset(
        x = start.x,
        y = start.y + controlOffsetY,
    )
    val secondControl = Offset(
        x = end.x,
        y = end.y - controlOffsetY,
    )

    return Path().apply {
        moveTo(start.x, start.y)
        cubicTo(
            x1 = firstControl.x,
            y1 = firstControl.y,
            x2 = secondControl.x,
            y2 = secondControl.y,
            x3 = end.x,
            y3 = end.y,
        )
    }
}

private fun previewGitGraphCommits(): List<GitGraphCommit> = listOf(
    GitGraphCommit(
        id = "m1",
        parentIds = listOf("c4", "f3"),
        generation = 6,
        branchName = "main",
        message = "Merge feature/search",
    ),
    GitGraphCommit(
        id = "c4",
        parentIds = listOf("c3"),
        generation = 5,
        branchName = "main",
        message = "Polish home screen",
    ),
    GitGraphCommit(
        id = "f3",
        parentIds = listOf("f2"),
        generation = 5,
        branchName = "feature/search",
        message = "Add search empty state",
    ),
    GitGraphCommit(
        id = "f2",
        parentIds = listOf("f1"),
        generation = 4,
        branchName = "feature/search",
        message = "Index lesson cards",
    ),
    GitGraphCommit(
        id = "c3",
        parentIds = listOf("c2"),
        generation = 4,
        branchName = "main",
        message = "Refactor lesson list",
    ),
    GitGraphCommit(
        id = "f1",
        parentIds = listOf("c2"),
        generation = 3,
        branchName = "feature/search",
        message = "Start search branch",
    ),
    GitGraphCommit(
        id = "c2",
        parentIds = listOf("c1"),
        generation = 2,
        branchName = "main",
        message = "Add commit details",
    ),
    GitGraphCommit(
        id = "c1",
        parentIds = listOf("c0"),
        generation = 1,
        branchName = "main",
        message = "Create graph screen",
    ),
    GitGraphCommit(
        id = "c0",
        parentIds = emptyList(),
        generation = 0,
        branchName = "main",
        message = "Initial commit",
    ),
)

@Preview(showBackground = true, widthDp = 420, heightDp = 560)
@Composable
private fun GitGraphCanvasPreview() {
    MaterialTheme {
        Surface {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp),
            ) {
                GitGraphCanvas(
                    commits = previewGitGraphCommits(),
                    modifier = Modifier
                        .width(220.dp)
                        .height(500.dp),
                )
            }
        }
    }
}
