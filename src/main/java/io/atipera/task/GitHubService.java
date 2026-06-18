package io.atipera.task;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.ThreadFactory;

import static java.util.concurrent.StructuredTaskScope.Joiner;
import static java.util.concurrent.StructuredTaskScope.Subtask;

@SuppressWarnings("preview")
@Slf4j
@Service
@RequiredArgsConstructor
public class GitHubService {
    private final GitHubHttpService gitHubHttpService;
    private final GitHubMapper gitHubMapper;
    private final ThreadFactory virtualThreadFactory;

    public List<RepoResponse> fetchReposByUsername(String username) {
        log.info("Fetching repositories for user: {}", username);
        List<GitHubRepo> gitHubRepos = fetchNonForkGitHubRepos(username);
        try (StructuredTaskScope<Object, Void> scope = createTaskScope()) {
            List<RepoResponse> repos = buildRepos(username, gitHubRepos, scope);
            log.info("Successfully fetched and built {} repositories for user: {}", repos.size(), username);
            return repos;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw ApiException.internalServer("Failed to fetch GitHub repositories", e);
        }
    }

    private List<GitHubRepo> fetchNonForkGitHubRepos(String username) {
        try {
            return gitHubHttpService.getNonForkRepos(username);
        } catch (HttpClientErrorException.NotFound e) {
            throw ApiException.notFound("GitHub User not found", e);
        }
    }

    private StructuredTaskScope<Object, Void> createTaskScope() {
        return StructuredTaskScope.open(Joiner.awaitAllSuccessfulOrThrow(),
                configuration -> configuration.withThreadFactory(virtualThreadFactory));
    }

    private List<RepoResponse> buildRepos(
            String username,
            List<GitHubRepo> gitHubRepos,
            StructuredTaskScope<Object, Void> scope
    ) throws InterruptedException {
        List<Subtask<RepoResponse>> tasks = scheduleRepos(username, gitHubRepos, scope);
        scope.join();
        return collectRepos(tasks);
    }

    private List<Subtask<RepoResponse>> scheduleRepos(
            String username,
            List<GitHubRepo> gitHubRepos,
            StructuredTaskScope<Object, Void> scope
    ) {
        return gitHubRepos.stream()
                .map(gitHubRepo -> scope.fork(() -> buildRepo(username, gitHubRepo)))
                .toList();
    }

    private RepoResponse buildRepo(String username, GitHubRepo gitHubRepo) {
        List<GitHubBranch> githubBranches = gitHubHttpService.getBranches(username, gitHubRepo.name());
        return gitHubMapper.toRepoResponse(gitHubRepo, githubBranches);
    }

    private List<RepoResponse> collectRepos(List<Subtask<RepoResponse>> tasks) {
        return tasks.stream()
                .map(Subtask::get)
                .toList();
    }
}
