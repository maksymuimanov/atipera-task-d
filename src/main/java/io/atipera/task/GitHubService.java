package io.atipera.task;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.concurrent.ThreadFactory;

@Slf4j
@Service
@RequiredArgsConstructor
public class GitHubService {
    private final GitHubHttpService gitHubHttpService;
    private final GitHubMapper gitHubMapper;
    private final ThreadFactory virtualThreadFactory;

    public List<RepoResponse> fetchReposByUsername(final String username) {
        log.info("Fetching repositories for user: {}", username);
        final var gitHubRepos = fetchNonForkGitHubRepos(username);
        final var repos = StructuredConcurrencyUtils.processItems(virtualThreadFactory, gitHubRepos,
                gitHubRepo -> buildRepo(username, gitHubRepo));
        log.info("Successfully fetched and built {} repositories for user: {}", repos.size(), username);
        return repos;
    }

    private List<GitHubRepo> fetchNonForkGitHubRepos(final String username) {
        try {
            return gitHubHttpService.getNonForkRepos(username);
        } catch (HttpClientErrorException.NotFound e) {
            throw ApiException.notFound("GitHub User not found", e);
        }
    }

    private RepoResponse buildRepo(final String username, final GitHubRepo gitHubRepo) {
        final var githubBranches = gitHubHttpService.getBranches(username, gitHubRepo.name());
        return gitHubMapper.toRepoResponse(gitHubRepo, githubBranches);
    }
}
