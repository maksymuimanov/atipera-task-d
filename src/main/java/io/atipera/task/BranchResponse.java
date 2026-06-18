package io.atipera.task;

public record BranchResponse(
    String name,
    String lastCommitSha
) {
}
