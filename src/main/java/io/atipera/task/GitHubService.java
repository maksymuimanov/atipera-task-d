package io.atipera.task;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.ThreadFactory;

import static java.util.concurrent.StructuredTaskScope.Joiner;

@Service
@RequiredArgsConstructor
public class GitHubService {
    private final GitHubHttpService gitHubHttpService;
    private final GitHubMapper gitHubMapper;
    private final ThreadFactory virtualThreadFactory;

    @SuppressWarnings("preview")
    public List<RepoResponse> fetchReposByUsername(String username) {
        List<GitHubRepo> repositories = gitHubHttpService.getNonForkRepos(username);
        try (var scope = StructuredTaskScope.open(Joiner.awaitAllSuccessfulOrThrow(),
                configuration -> configuration.withThreadFactory(virtualThreadFactory))) {
            var tasks = repositories.stream()
                    .map(repo -> scope.fork(() -> {
                        List<GitHubBranch> githubBranches = gitHubHttpService.getBranches(username, repo.name());
                        return gitHubMapper.toRepoResponse(repo, githubBranches);
                    }))
                    .toList();
            scope.join();
            return tasks.stream()
                    .map(StructuredTaskScope.Subtask::get)
                    .toList();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw ApiException.internalServer("Failed to fetch GitHub repositories", e);
        }
    }
}
