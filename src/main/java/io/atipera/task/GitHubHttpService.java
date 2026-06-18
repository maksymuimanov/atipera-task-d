package io.atipera.task;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

import java.util.List;

public interface GitHubHttpService {
    default List<GitHubRepo> getNonForkRepos(final String username) {
        return this.getRepos(username)
                .stream()
                .filter(repo -> !repo.fork())
                .toList();
    }

    @GetExchange("/users/{username}/repos")
    List<GitHubRepo> getRepos(@PathVariable final String username);

    @GetExchange("/repos/{username}/{repoName}/branches")
    List<GitHubBranch> getBranches(@PathVariable final String username, @PathVariable final String repoName);
}
