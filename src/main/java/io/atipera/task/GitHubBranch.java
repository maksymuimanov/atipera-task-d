package io.atipera.task;

public record GitHubBranch(
    String name,
    GitHubCommit commit
) {
}
