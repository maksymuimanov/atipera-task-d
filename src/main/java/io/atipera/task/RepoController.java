package io.atipera.task;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping(path = "/api/{version}/repos", version = "1")
@RequiredArgsConstructor
public class RepoController {
    private final GitHubService gitHubService;

    @GetMapping("/{username}")
    public List<RepoResponse> getReposByUsername(@PathVariable String username) {
        log.info("Request received for repositories of user: {}", username);
        List<RepoResponse> response = gitHubService.fetchReposByUsername(username);
        log.info("Returning {} repositories for user: {}", response.size(), username);
        return response;
    }
}
