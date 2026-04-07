package com.spatialforge.gittrainer.features.sandbox.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.spatialforge.gittrainer.features.sandbox.domain.GitBranch
import com.spatialforge.gittrainer.features.sandbox.domain.GitCommit
import com.spatialforge.gittrainer.features.sandbox.domain.GitGraphState

@Composable
fun SandboxScreen(
    state: GitGraphState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Git Sandbox",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Current branch: ${state.currentBranchName}",
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                state.branches.forEach { branch ->
                    AssistChip(
                        onClick = {},
                        label = { Text("${branch.name} -> ${branch.headCommitId}") },
                    )
                }
            }
        }

        items(state.commits) { commit ->
            CommitCard(commit = commit)
        }
    }
}

@Composable
private fun CommitCard(commit: GitCommit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = commit.message,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(text = "Commit: ${commit.id}")
            Text(text = "Author: ${commit.author}")
            Text(text = "Branch: ${commit.branchName}")
            Text(
                text = "Parents: ${commit.parentIds.ifEmpty { listOf("none") }.joinToString()}",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SandboxScreenPreview() {
    MaterialTheme {
        Surface {
            SandboxScreen(
                state = GitGraphState(
                    branches = listOf(
                        GitBranch(name = "main", headCommitId = "c3"),
                        GitBranch(name = "feature/login", headCommitId = "c2"),
                    ),
                    commits = listOf(
                        GitCommit(
                            id = "c3",
                            message = "Merge feature/login into main",
                            author = "Demo Bot",
                            parentIds = listOf("c1", "c2"),
                            branchName = "main",
                        ),
                        GitCommit(
                            id = "c2",
                            message = "Add login screen",
                            author = "Demo Bot",
                            parentIds = listOf("c1"),
                            branchName = "feature/login",
                        ),
                        GitCommit(
                            id = "c1",
                            message = "Initial sandbox commit",
                            author = "Demo Bot",
                            parentIds = emptyList(),
                            branchName = "main",
                        ),
                    ),
                    currentBranchName = "main",
                )
            )
        }
    }
}
