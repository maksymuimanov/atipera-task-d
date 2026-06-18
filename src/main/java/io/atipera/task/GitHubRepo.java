package io.atipera.task;

public record GitHubRepo(
    String name,
    GitHubOwner owner,
    boolean fork
) {
}
